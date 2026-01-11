import random
import json
from collections import defaultdict
from typing import List, Dict, Tuple, Optional

# ============================== 掼蛋核心规则常量 ===============================
CARD_SUITS = ["红桃", "方片", "黑桃", "梅花"]  # 花色（2字长度）
CARD_RANKS_BASE = ["2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"]  # 牌点
JOKERS = ["小王", "大王"]  # 王（特殊牌）

# 全量牌型定义 + 优先级（四大天王 > 炸弹(≥6张) > 同花顺 > 炸弹(5张) > 炸弹(4张) > 基础牌型）
CARD_TYPE_ALL = [
    "四大天王", "炸弹(≥6张)", "同花顺", "炸弹(5张)", "炸弹(4张)",
    "单张", "对子", "三连对", "三同张", "三同连张", "三带对", "顺子"
]
CARD_TYPE_PRIORITY = {
    "四大天王": 10,
    "炸弹(≥6张)": 9,
    "同花顺": 8,
    "炸弹(5张)": 7,
    "炸弹(4张)": 6,
    "单张": 5,
    "对子": 5,
    "三连对": 5,
    "三同张": 5,
    "三同连张": 5,
    "三带对": 5,
    "顺子": 5
}

# ============================== 核心工具函数 ===============================
def get_card_rank_value(card: str, current_level: str) -> int:
    """
    获取牌点价值（严格类型校验）
    规则：大王(17) > 小王(16) > 级牌(15) > A(14) > K(13) > Q(12) > J(11) > 10(10) > ... > 2(2)
    """
    if not isinstance(card, str):
        card = str(card) if card is not None else ""

    # 特殊牌（王）
    if card == "大王":
        return 17
    elif card == "小王":
        return 16

    # 提取花色和牌点（处理"红桃10"等长度为4的字符串）
    suit = card[:2] if card[:2] in CARD_SUITS else ""
    rank = card[2:] if suit else card

    # 级牌判断（牌点等于当前级）
    if rank == current_level:
        return 15

    # 普通牌点映射
    rank_map = {
        "A": 14, "K": 13, "Q": 12, "J": 11,
        "10": 10, "9": 9, "8": 8, "7": 7,
        "6": 6, "5": 5, "4": 4, "3": 3, "2": 2
    }
    return rank_map.get(rank, 0)


def get_card_display_name(card: str, current_level: str) -> str:
    """生成带级牌标注的牌名"""
    if not isinstance(card, str):
        card = str(card)
    rank = card[2:] if card[:2] in CARD_SUITS else card
    if rank == current_level:
        if card.startswith("红桃"):
            return f"{card}（红桃级牌，可替代）"
        return f"{card}（级牌）"
    return card


def generate_random_cards(
    current_level: str,
    num: int = 12,
    include_red_heart_level: bool = True,
    required_cards: List[str] = None
) -> List[str]:
    """生成随机合法手牌（两副牌，含8张级牌、4张王）"""
    required_cards = required_cards or []
    red_heart_level = f"红桃{current_level}"

    # 生成两副完整牌库
    deck = []
    # 两副普通牌（非级牌）
    for _ in range(2):
        for suit in CARD_SUITS:
            for rank in CARD_RANKS_BASE:
                if rank != current_level:
                    deck.append(f"{suit}{rank}")
    # 8张级牌（两副×4花色）
    deck.extend([f"{suit}{current_level}" for suit in CARD_SUITS] * 2)
    # 4张王（2小2大）
    deck.extend(["小王", "小王", "大王", "大王"])

    # 确保必须包含的牌有效
    valid_required = []
    for card in required_cards:
        if isinstance(card, str) and card in deck and card not in valid_required:
            valid_required.append(card)
            deck.remove(card)

    # 确保包含红桃级牌
    if include_red_heart_level and red_heart_level not in valid_required and red_heart_level in deck:
        valid_required.append(red_heart_level)
        deck.remove(red_heart_level)

    # 补充随机牌至指定数量
    remaining = max(0, num - len(valid_required))
    random.shuffle(deck)
    additional_cards = deck[:remaining]

    # 合并并打乱
    final_cards = valid_required + additional_cards
    random.shuffle(final_cards)
    return final_cards


# ============================== 全量牌型判断逻辑（修复递归错误） ===============================
def judge_card_type(cards: List[str], current_level: str) -> str:
    """
    完整牌型判断（覆盖所有掼蛋牌型，修复无限递归）
    返回值：四大天王/炸弹(≥6张)/同花顺/炸弹(5张)/炸弹(4张)/单张/对子/三连对/三同张/三同连张/三带对/顺子/无效牌型
    """
    # 输入校验
    if not cards or not all(isinstance(c, str) for c in cards):
        return "无效牌型"

    # 基础处理
    unique_cards = list(set(cards))  # 去重
    card_count = len(unique_cards)
    jokers = [c for c in unique_cards if c in JOKERS]
    joker_count = len(jokers)
    non_jokers = [c for c in unique_cards if c not in JOKERS]
    non_joker_count = len(non_jokers)

    # 内部辅助函数：判断是否是同花顺（避免递归调用）
    def is_flush_straight(cards_list: List[str]) -> bool:
        """内部函数：判断是否是同花顺（无递归）"""
        if len(cards_list) != 5 or joker_count > 0:
            return False
        # 检查同花色
        suits = [c[:2] for c in cards_list if c[:2] in CARD_SUITS]
        if len(set(suits)) != 1:
            return False
        # 检查连续牌点
        ranks = [c[2:] for c in cards_list]
        rank_indices = []
        for r in ranks:
            if r == "A":
                rank_indices.append(1)  # A可作为1
            elif r.isdigit():
                rank_indices.append(int(r))
            else:
                rank_indices.append({"J": 11, "Q": 12, "K": 13}[r])
        rank_indices.sort()
        return rank_indices == list(range(rank_indices[0], rank_indices[-1] + 1))

    # 内部辅助函数：判断是否是顺子（无递归）
    def is_straight(cards_list: List[str]) -> bool:
        """内部函数：判断是否是顺子（排除同花顺）"""
        if len(cards_list) != 5 or joker_count > 0:
            return False
        # 先排除同花顺
        if is_flush_straight(cards_list):
            return False
        # 检查连续牌点
        ranks = [c[2:] for c in cards_list if c[:2] in CARD_SUITS]
        rank_indices = []
        for r in ranks:
            if r == "A":
                rank_indices.append(1)
            elif r.isdigit():
                rank_indices.append(int(r))
            else:
                rank_indices.append({"J": 11, "Q": 12, "K": 13}[r])
        rank_indices.sort()
        return rank_indices == list(range(rank_indices[0], rank_indices[-1] + 1))

    # 1. 四大天王（4张王，无其他牌）
    if card_count == 4 and joker_count == 4:
        return "四大天王"

    # 2. 炸弹（同点牌，张数≥4，无王）
    if non_joker_count >= 4 and joker_count == 0:
        ranks = [c[2:] if c[:2] in CARD_SUITS else c for c in non_jokers]
        rank_counts = defaultdict(int)
        for r in ranks:
            rank_counts[r] += 1
        max_same = max(rank_counts.values(), default=0)

        if max_same >= 4:
            if card_count == 4:
                return "炸弹(4张)"
            elif card_count == 5:
                return "炸弹(5张)"
            elif card_count >= 6:
                return "炸弹(≥6张)"

    # 3. 同花顺（5张同花色连续牌，无王）
    if is_flush_straight(non_jokers):
        return "同花顺"

    # 4. 顺子（5张连续牌，无王，非同花顺）
    if is_straight(non_jokers):
        return "顺子"

    # 5. 三带对（5张：3同+2同，无王）
    if card_count == 5 and joker_count == 0:
        ranks = [c[2:] if c[:2] in CARD_SUITS else c for c in non_jokers]
        rank_counts = defaultdict(int)
        for r in ranks:
            rank_counts[r] += 1
        counts = sorted(rank_counts.values())
        if counts == [2, 3]:
            return "三带对"

    # 6. 三同连张（6张：2组连续三同张，无王）
    if card_count == 6 and joker_count == 0:
        ranks = [c[2:] if c[:2] in CARD_SUITS else c for c in non_jokers]
        rank_counts = defaultdict(int)
        for r in ranks:
            rank_counts[r] += 1
        counts = sorted(rank_counts.values())
        # 必须是2组三同张
        if counts == [3, 3]:
            # 检查牌点连续
            rank_list = sorted(rank_counts.keys(), key=lambda x: get_card_rank_value(f"红桃{x}", current_level))
            if len(rank_list) == 2 and get_card_rank_value(f"红桃{rank_list[1]}", current_level) - get_card_rank_value(f"红桃{rank_list[0]}", current_level) == 1:
                return "三同连张"

    # 7. 三连对（6张：3组连续对子，无王）
    if card_count == 6 and joker_count == 0:
        ranks = [c[2:] if c[:2] in CARD_SUITS else c for c in non_jokers]
        rank_counts = defaultdict(int)
        for r in ranks:
            rank_counts[r] += 1
        counts = sorted(rank_counts.values())
        # 必须是3组对子
        if counts == [2, 2, 2]:
            # 检查牌点连续
            rank_list = sorted(rank_counts.keys(), key=lambda x: get_card_rank_value(f"红桃{x}", current_level))
            if len(rank_list) == 3 and all(
                get_card_rank_value(f"红桃{rank_list[i+1]}", current_level) - get_card_rank_value(f"红桃{rank_list[i]}", current_level) == 1
                for i in range(2)
            ):
                return "三连对"

    # 8. 三同张（3张同点，无王）
    if card_count == 3 and joker_count == 0:
        ranks = [c[2:] if c[:2] in CARD_SUITS else c for c in non_jokers]
        if len(set(ranks)) == 1:
            return "三同张"

    # 9. 对子（2张同点，无王）
    if card_count == 2 and joker_count == 0:
        ranks = [c[2:] if c[:2] in CARD_SUITS else c for c in non_jokers]
        if len(set(ranks)) == 1:
            return "对子"

    # 10. 单张（1张牌）
    if card_count == 1:
        return "单张"

    # 无效牌型
    return "无效牌型"


# ============================== 上家出牌生成（覆盖全量牌型） ===============================
def generate_upper_play(current_level: str) -> Tuple[List[str], str]:
    """
    生成上家出牌（覆盖所有掼蛋牌型）
    返回：(出牌列表, 牌型名称)
    """
    # 随机选择牌型（排除四大天王，概率过低）
    card_type_choices = [
        "单张", "对子", "三连对", "三同张", "三同连张", "三带对", 
        "顺子", "同花顺", "炸弹(4张)", "炸弹(5张)", "炸弹(≥6张)"
    ]
    selected_type = random.choice(card_type_choices)

    # 1. 单张
    if selected_type == "单张":
        card = generate_random_cards(current_level, num=1, include_red_heart_level=False)[0]
        return [card], "单张"

    # 2. 对子
    elif selected_type == "对子":
        for _ in range(10):
            rank = random.choice(CARD_RANKS_BASE + [current_level])
            suit1, suit2 = random.sample(CARD_SUITS, 2)
            pair = [f"{suit1}{rank}", f"{suit2}{rank}"]
            if judge_card_type(pair, current_level) == "对子":
                return pair, "对子"
        return generate_upper_play(current_level)  # 重试

    # 3. 三连对（如334455，6张）
    elif selected_type == "三连对":
        for _ in range(10):
            # 随机选起始牌点（确保能组成3组连续对子）
            start_idx = random.randint(0, len(CARD_RANKS_BASE)-3)
            ranks = CARD_RANKS_BASE[start_idx:start_idx+3]
            # 生成3组对子
            triple_pair = []
            for r in ranks:
                suits = random.sample(CARD_SUITS, 2)
                triple_pair.extend([f"{suits[0]}{r}", f"{suits[1]}{r}"])
            if judge_card_type(triple_pair, current_level) == "三连对":
                return triple_pair, "三连对"
        return generate_upper_play(current_level)  # 重试

    # 4. 三同张（如666，3张）
    elif selected_type == "三同张":
        rank = random.choice(CARD_RANKS_BASE + [current_level])
        suits = random.sample(CARD_SUITS, 3)
        triple = [f"{s}{rank}" for s in suits]
        return triple, "三同张"

    # 5. 三同连张（如333444，6张）
    elif selected_type == "三同连张":
        for _ in range(10):
            # 随机选2个连续牌点
            start_idx = random.randint(0, len(CARD_RANKS_BASE)-2)
            ranks = CARD_RANKS_BASE[start_idx:start_idx+2]
            # 生成2组三同张
            triple_chain = []
            for r in ranks:
                suits = random.sample(CARD_SUITS, 3)
                triple_chain.extend([f"{s}{r}" for s in suits])
            if judge_card_type(triple_chain, current_level) == "三同连张":
                return triple_chain, "三同连张"
        return generate_upper_play(current_level)  # 重试

    # 6. 三带对（如666+77，5张）
    elif selected_type == "三带对":
        for _ in range(10):
            # 三同张牌点
            triple_rank = random.choice(CARD_RANKS_BASE + [current_level])
            # 对子牌点（与三同张不同）
            pair_rank = random.choice([r for r in CARD_RANKS_BASE + [current_level] if r != triple_rank])
            # 生成三同张+对子
            triple_suits = random.sample(CARD_SUITS, 3)
            pair_suits = random.sample(CARD_SUITS, 2)
            three_with_two = [f"{s}{triple_rank}" for s in triple_suits] + [f"{s}{pair_rank}" for s in pair_suits]
            if judge_card_type(three_with_two, current_level) == "三带对":
                return three_with_two, "三带对"
        return generate_upper_play(current_level)  # 重试

    # 7. 顺子（5张连牌）
    elif selected_type == "顺子":
        for _ in range(10):
            start_idx = random.randint(0, len(CARD_RANKS_BASE)-5)
            ranks = CARD_RANKS_BASE[start_idx:start_idx+5]
            if "A" not in ranks:  # 避免A开头的特殊情况
                straight = [f"{random.choice(CARD_SUITS)}{r}" for r in ranks]
                if judge_card_type(straight, current_level) == "顺子":
                    return straight, "顺子"
        return generate_upper_play(current_level)  # 重试

    # 8. 同花顺（5张同花色连牌）
    elif selected_type == "同花顺":
        for _ in range(10):
            suit = random.choice(CARD_SUITS)
            start_idx = random.randint(0, len(CARD_RANKS_BASE)-5)
            ranks = CARD_RANKS_BASE[start_idx:start_idx+5]
            if "A" not in ranks:
                flush_straight = [f"{suit}{r}" for r in ranks]
                if judge_card_type(flush_straight, current_level) == "同花顺":
                    return flush_straight, "同花顺"
        return generate_upper_play(current_level)  # 重试

    # 9. 炸弹(4张)
    elif selected_type == "炸弹(4张)":
        rank = random.choice(CARD_RANKS_BASE + [current_level])
        suits = random.sample(CARD_SUITS * 2, 4)  # 两副牌取4个花色
        bomb = [f"{s}{rank}" for s in suits]
        return bomb, "炸弹(4张)"

    # 10. 炸弹(5张)
    elif selected_type == "炸弹(5张)":
        rank = random.choice(CARD_RANKS_BASE + [current_level])
        suits = random.sample(CARD_SUITS * 2, 5)  # 两副牌取5个花色
        bomb = [f"{s}{rank}" for s in suits]
        return bomb, "炸弹(5张)"

    # 11. 炸弹(≥6张)
    elif selected_type == "炸弹(≥6张)":
        rank = random.choice(CARD_RANKS_BASE + [current_level])
        suits = random.sample(CARD_SUITS * 2, 6)  # 6张同点
        bomb = [f"{s}{rank}" for s in suits]
        return bomb, "炸弹(≥6张)"

    # 默认返回单张（兜底）
    card = generate_random_cards(current_level, num=1)[0]
    return [card], "单张"


# ============================== 全量牌型压制逻辑 ===============================
def can_suppress(upper_cards: List[str], my_cards: List[str], upper_type: str, current_level: str) -> bool:
    """
    完整压制判断（适配所有牌型）
    规则：优先级高直接压制；同优先级需同牌型且牌点更大
    """
    # 基础校验
    if not upper_cards or not my_cards:
        return False
    my_type = judge_card_type(my_cards, current_level)
    if my_type == "无效牌型":
        return False

    # 优先级判断
    upper_prio = CARD_TYPE_PRIORITY.get(upper_type, 0)
    my_prio = CARD_TYPE_PRIORITY.get(my_type, 0)
    
    if my_prio > upper_prio:
        return True  # 高优先级直接压制
    if my_prio < upper_prio:
        return False  # 低优先级无法压制
    if my_type != upper_type:
        return False  # 同优先级需同牌型

    # 同牌型大小比较
    # 1. 单张
    if upper_type == "单张":
        return get_card_rank_value(my_cards[0], current_level) > get_card_rank_value(upper_cards[0], current_level)

    # 2. 对子
    elif upper_type == "对子":
        my_val = get_card_rank_value(my_cards[0], current_level)
        upper_val = get_card_rank_value(upper_cards[0], current_level)
        return my_val > upper_val

    # 3. 三连对
    elif upper_type == "三连对":
        # 取最大牌点比较
        def get_max_rank(cards):
            ranks = [c[2:] if c[:2] in CARD_SUITS else c for c in cards]
            return max(ranks, key=lambda x: get_card_rank_value(f"红桃{x}", current_level))
        my_max = get_max_rank(my_cards)
        upper_max = get_max_rank(upper_cards)
        return get_card_rank_value(f"红桃{my_max}", current_level) > get_card_rank_value(f"红桃{upper_max}", current_level)

    # 4. 三同张
    elif upper_type == "三同张":
        my_val = get_card_rank_value(my_cards[0], current_level)
        upper_val = get_card_rank_value(upper_cards[0], current_level)
        return my_val > upper_val

    # 5. 三同连张
    elif upper_type == "三同连张":
        # 取最大三同张牌点比较
        def get_max_triple_rank(cards):
            ranks = [c[2:] if c[:2] in CARD_SUITS else c for c in cards]
            rank_counts = defaultdict(int)
            for r in ranks:
                rank_counts[r] += 1
            triple_ranks = [r for r, cnt in rank_counts.items() if cnt == 3]
            return max(triple_ranks, key=lambda x: get_card_rank_value(f"红桃{x}", current_level))
        my_max = get_max_triple_rank(my_cards)
        upper_max = get_max_triple_rank(upper_cards)
        return get_card_rank_value(f"红桃{my_max}", current_level) > get_card_rank_value(f"红桃{upper_max}", current_level)

    # 6. 三带对（仅比较三同张部分）
    elif upper_type == "三带对":
        # 提取三同张牌点
        def get_triple_rank(cards):
            ranks = [c[2:] if c[:2] in CARD_SUITS else c for c in cards]
            rank_counts = defaultdict(int)
            for r in ranks:
                rank_counts[r] += 1
            return [r for r, cnt in rank_counts.items() if cnt == 3][0]
        my_triple = get_triple_rank(my_cards)
        upper_triple = get_triple_rank(upper_cards)
        return get_card_rank_value(f"红桃{my_triple}", current_level) > get_card_rank_value(f"红桃{upper_triple}", current_level)

    # 7. 顺子
    elif upper_type == "顺子":
        # 比较最大牌点
        my_max = max(my_cards, key=lambda x: get_card_rank_value(x, current_level))
        upper_max = max(upper_cards, key=lambda x: get_card_rank_value(x, current_level))
        return get_card_rank_value(my_max, current_level) > get_card_rank_value(upper_max, current_level)

    # 8. 同花顺
    elif upper_type == "同花顺":
        # 比较最大牌点
        my_max = max(my_cards, key=lambda x: get_card_rank_value(x, current_level))
        upper_max = max(upper_cards, key=lambda x: get_card_rank_value(x, current_level))
        return get_card_rank_value(my_max, current_level) > get_card_rank_value(upper_max, current_level)

    # 9. 炸弹(4张/5张/≥6张)
    elif upper_type.startswith("炸弹"):
        # 先比张数，再比牌点
        if len(my_cards) > len(upper_cards):
            return True
        if len(my_cards) < len(upper_cards):
            return False
        # 张数相同比牌点
        my_val = get_card_rank_value(my_cards[0], current_level)
        upper_val = get_card_rank_value(upper_cards[0], current_level)
        return my_val > upper_val

    # 10. 四大天王（仅能被更大的优先级压制，但四大天王是最高优先级）
    elif upper_type == "四大天王":
        return False

    return False


def find_all_suppress_plays(upper_cards: List[str], upper_type: str, my_hand: List[str], current_level: str) -> List[List[str]]:
    """
    查找所有可压制的出牌组合（覆盖所有牌型）
    返回：所有合法压制组合的列表
    """
    suppress_plays = []
    unique_hand = list(set(my_hand))  # 去重
    upper_prio = CARD_TYPE_PRIORITY.get(upper_type, 0)

    # 1. 生成所有可能的牌型组合（按牌型遍历）
    # 1.1 单张
    if CARD_TYPE_PRIORITY["单张"] >= upper_prio:
        for card in unique_hand:
            if can_suppress(upper_cards, [card], upper_type, current_level):
                suppress_plays.append([card])

    # 1.2 对子
    if CARD_TYPE_PRIORITY["对子"] >= upper_prio:
        rank_groups = defaultdict(list)
        for card in unique_hand:
            rank = card[2:] if card[:2] in CARD_SUITS else card
            rank_groups[rank].append(card)
        for rank, cards in rank_groups.items():
            if len(cards) >= 2:
                for i in range(len(cards)):
                    for j in range(i+1, len(cards)):
                        pair = [cards[i], cards[j]]
                        if can_suppress(upper_cards, pair, upper_type, current_level) and pair not in suppress_plays:
                            suppress_plays.append(pair)

    # 1.3 三同张
    if CARD_TYPE_PRIORITY["三同张"] >= upper_prio:
        rank_groups = defaultdict(list)
        for card in unique_hand:
            rank = card[2:] if card[:2] in CARD_SUITS else card
            rank_groups[rank].append(card)
        for rank, cards in rank_groups.items():
            if len(cards) >= 3:
                # 生成所有三同张组合
                for i in range(len(cards)):
                    for j in range(i+1, len(cards)):
                        for k in range(j+1, len(cards)):
                            triple = [cards[i], cards[j], cards[k]]
                            if can_suppress(upper_cards, triple, upper_type, current_level) and triple not in suppress_plays:
                                suppress_plays.append(triple)

    # 1.4 三带对
    if CARD_TYPE_PRIORITY["三带对"] >= upper_prio:
        # 先找所有三同张
        triple_groups = defaultdict(list)
        for card in unique_hand:
            rank = card[2:] if card[:2] in CARD_SUITS else card
            triple_groups[rank].append(card)
        triples = []
        for rank, cards in triple_groups.items():
            if len(cards) >= 3:
                triples.append((rank, cards[:3]))
        # 再找所有对子（与三同张不同牌点）
        pair_groups = defaultdict(list)
        for card in unique_hand:
            rank = card[2:] if card[:2] in CARD_SUITS else card
            pair_groups[rank].append(card)
        pairs = []
        for rank, cards in pair_groups.items():
            if len(cards) >= 2:
                pairs.append((rank, cards[:2]))
        # 组合三同张+对子
        for t_rank, triple in triples:
            for p_rank, pair in pairs:
                if t_rank != p_rank:
                    three_with_two = triple + pair
                    if can_suppress(upper_cards, three_with_two, upper_type, current_level) and three_with_two not in suppress_plays:
                        suppress_plays.append(three_with_two)

    # 1.5 顺子（5张）
    if CARD_TYPE_PRIORITY["顺子"] >= upper_prio:
        # 简化处理：生成所有5张连续牌组合
        # 提取手牌所有牌点
        hand_ranks = []
        for card in unique_hand:
            if card in JOKERS:
                continue
            rank = card[2:] if card[:2] in CARD_SUITS else card
            hand_ranks.append(rank)
        # 去重并排序
        unique_ranks = sorted(list(set(hand_ranks)), key=lambda x: get_card_rank_value(f"红桃{x}", current_level))
        # 查找连续5张的组合
        for i in range(len(unique_ranks)-4):
            consecutive_ranks = unique_ranks[i:i+5]
            # 检查是否连续
            is_consecutive = True
            for j in range(4):
                if get_card_rank_value(f"红桃{consecutive_ranks[j+1]}", current_level) - get_card_rank_value(f"红桃{consecutive_ranks[j]}", current_level) != 1:
                    is_consecutive = False
                    break
            if is_consecutive:
                # 生成顺子组合
                straight = []
                for r in consecutive_ranks:
                    # 随机选一张该牌点的牌
                    candidates = [c for c in unique_hand if c[2:] == r]
                    if candidates:
                        straight.append(random.choice(candidates))
                if len(straight) == 5 and can_suppress(upper_cards, straight, upper_type, current_level) and straight not in suppress_plays:
                    suppress_plays.append(straight)

    # 1.6 炸弹（4/5/6+张）
    bomb_types = ["炸弹(4张)", "炸弹(5张)", "炸弹(≥6张)"]
    for bomb_type in bomb_types:
        if CARD_TYPE_PRIORITY[bomb_type] >= upper_prio:
            rank_groups = defaultdict(list)
            for card in unique_hand:
                if card in JOKERS:
                    continue
                rank = card[2:] if card[:2] in CARD_SUITS else card
                rank_groups[rank].append(card)
            # 生成对应张数的炸弹
            min_count = 4 if bomb_type == "炸弹(4张)" else 5 if bomb_type == "炸弹(5张)" else 6
            for rank, cards in rank_groups.items():
                if len(cards) >= min_count:
                    bomb = cards[:min_count]
                    if can_suppress(upper_cards, bomb, upper_type, current_level) and bomb not in suppress_plays:
                        suppress_plays.append(bomb)

    # 1.7 同花顺（5张同花色连续）
    if CARD_TYPE_PRIORITY["同花顺"] >= upper_prio:
        # 按花色分组
        suit_groups = defaultdict(list)
        for card in unique_hand:
            if card in JOKERS:
                continue
            suit = card[:2]
            suit_groups[suit].append(card)
        # 遍历每个花色
        for suit, cards in suit_groups.items():
            # 提取该花色的牌点
            ranks = [c[2:] for c in cards]
            unique_ranks = sorted(list(set(ranks)), key=lambda x: get_card_rank_value(f"红桃{x}", current_level))
            # 查找连续5张
            for i in range(len(unique_ranks)-4):
                consecutive_ranks = unique_ranks[i:i+5]
                is_consecutive = True
                for j in range(4):
                    if get_card_rank_value(f"红桃{consecutive_ranks[j+1]}", current_level) - get_card_rank_value(f"红桃{consecutive_ranks[j]}", current_level) != 1:
                        is_consecutive = False
                        break
                if is_consecutive:
                    # 生成同花顺
                    flush_straight = [f"{suit}{r}" for r in consecutive_ranks]
                    if can_suppress(upper_cards, flush_straight, upper_type, current_level) and flush_straight not in suppress_plays:
                        suppress_plays.append(flush_straight)

    # 1.8 三连对/三同连张（简化处理，保证核心逻辑）
    # 三连对
    if CARD_TYPE_PRIORITY["三连对"] >= upper_prio:
        rank_groups = defaultdict(list)
        for card in unique_hand:
            rank = card[2:] if card[:2] in CARD_SUITS else card
            rank_groups[rank].append(card)
        # 找3个连续的对子
        pair_ranks = [r for r, c in rank_groups.items() if len(c) >= 2]
        pair_ranks_sorted = sorted(pair_ranks, key=lambda x: get_card_rank_value(f"红桃{x}", current_level))
        for i in range(len(pair_ranks_sorted)-2):
            r1, r2, r3 = pair_ranks_sorted[i:i+3]
            if (get_card_rank_value(f"红桃{r2}", current_level) - get_card_rank_value(f"红桃{r1}", current_level) == 1 and
                get_card_rank_value(f"红桃{r3}", current_level) - get_card_rank_value(f"红桃{r2}", current_level) == 1):
                # 生成三连对
                triple_pair = []
                triple_pair.extend(rank_groups[r1][:2])
                triple_pair.extend(rank_groups[r2][:2])
                triple_pair.extend(rank_groups[r3][:2])
                if can_suppress(upper_cards, triple_pair, upper_type, current_level) and triple_pair not in suppress_plays:
                    suppress_plays.append(triple_pair)

    # 三同连张
    if CARD_TYPE_PRIORITY["三同连张"] >= upper_prio:
        rank_groups = defaultdict(list)
        for card in unique_hand:
            rank = card[2:] if card[:2] in CARD_SUITS else card
            rank_groups[rank].append(card)
        # 找2个连续的三同张
        triple_ranks = [r for r, c in rank_groups.items() if len(c) >= 3]
        triple_ranks_sorted = sorted(triple_ranks, key=lambda x: get_card_rank_value(f"红桃{x}", current_level))
        for i in range(len(triple_ranks_sorted)-1):
            r1, r2 = triple_ranks_sorted[i:i+2]
            if get_card_rank_value(f"红桃{r2}", current_level) - get_card_rank_value(f"红桃{r1}", current_level) == 1:
                # 生成三同连张
                triple_chain = []
                triple_chain.extend(rank_groups[r1][:3])
                triple_chain.extend(rank_groups[r2][:3])
                if can_suppress(upper_cards, triple_chain, upper_type, current_level) and triple_chain not in suppress_plays:
                    suppress_plays.append(triple_chain)

    # 2. 去重（按内容去重，不按顺序）
    seen = set()
    final_plays = []
    for play in suppress_plays:
        play_tuple = tuple(sorted(play))
        if play_tuple not in seen:
            seen.add(play_tuple)
            final_plays.append(play)

    return final_plays


# ============================== 数据集生成主函数 ===============================
def generate_guandan_dataset(num_samples: int = 100, max_retries: int = 5) -> List[Dict[str, str]]:
    """生成掼蛋训练数据集（覆盖全量牌型）"""
    dataset = []

    for idx in range(num_samples):
        # 1. 随机生成当前级牌（2-A）
        current_level = random.choice(CARD_RANKS_BASE)
        success = False
        upper_play = []
        upper_type = ""
        my_hand = []
        suppress_plays = []

        # 2. 生成有效样本（确保有可压制组合）
        for _ in range(max_retries):
            # 生成上家出牌（全量牌型）
            upper_play, upper_type = generate_upper_play(current_level)
            # 生成我的手牌（10-15张）
            # 确保包含至少一张能压制的牌
            required_cards = []
            # 针对不同牌型生成保底压制牌
            if upper_type in ["单张", "对子", "三同张", "顺子", "三连对", "三同连张", "三带对", "同花顺"]:
                # 保底生成炸弹
                bomb_rank = random.choice(CARD_RANKS_BASE + [current_level])
                required_cards.append(f"红桃{bomb_rank}")
                required_cards.append(f"方片{bomb_rank}")
                required_cards.append(f"黑桃{bomb_rank}")
                required_cards.append(f"梅花{bomb_rank}")
            elif upper_type.startswith("炸弹"):
                # 炸弹需要更大的炸弹
                upper_bomb_rank = upper_play[0][2:] if len(upper_play) > 0 else ""
                if upper_bomb_rank:
                    bigger_ranks = [r for r in CARD_RANKS_BASE + [current_level] if get_card_rank_value(f"红桃{r}", current_level) > get_card_rank_value(f"红桃{upper_bomb_rank}", current_level)]
                    if bigger_ranks:
                        bomb_rank = random.choice(bigger_ranks)
                        required_cards.append(f"红桃{bomb_rank}")
                        required_cards.append(f"方片{bomb_rank}")
                        required_cards.append(f"黑桃{bomb_rank}")
                        required_cards.append(f"梅花{bomb_rank}")
                    else:
                        # 无更大炸弹则加王
                        required_cards.append("大王")
                else:
                    required_cards.append("大王")

            # 生成手牌
            my_hand = generate_random_cards(
                current_level=current_level,
                num=random.randint(10, 15),
                required_cards=required_cards
            )
            # 查找所有可压制组合
            suppress_plays = find_all_suppress_plays(upper_play, upper_type, my_hand, current_level)
            if suppress_plays:
                success = True
                break

        # 3. 构造样本
        if not success:
            output = "无法压制"
        else:
            # 生成带标注的输出
            play_options = []
            for i, play in enumerate(suppress_plays, 1):
                play_type = judge_card_type(play, current_level)
                # 牌名带级牌标注
                display_play = [get_card_display_name(c, current_level) for c in play]
                play_options.append(f"{i}. {play_type}：{', '.join(display_play)}")
            output = f"可压制的出牌：{'； '.join(play_options)}"

        # 构造输入（带级牌标注）
        display_upper = [get_card_display_name(c, current_level) for c in upper_play]
        display_my_hand = [get_card_display_name(c, current_level) for c in my_hand]
        input_str = f"当前级：{current_level}，上家出牌：{upper_type}【{', '.join(display_upper)}】，我的手牌：{', '.join(display_my_hand)}"

        sample = {
            "instruction": "给你一个掼蛋对局中，上家出牌以及我的手牌，请给出所有能压制上家的出牌方式",
            "input": input_str,
            "output": output
        }
        dataset.append(sample)

        # 打印进度
        print(f"生成样本 {idx+1}/{num_samples} | 级牌：{current_level} | 上家牌型：{upper_type} | 可压制组合：{len(suppress_plays) if success else 0}")

    return dataset


# ============================== 运行入口 ===============================
if __name__ == "__main__":
    # 增加递归深度限制（兜底保护）
    import sys
    sys.setrecursionlimit(10000)
    
    # 生成数据集
    dataset = generate_guandan_dataset(num_samples=100)
    # 保存到文件
    output_path = "yazhi.json"
    with open(output_path, "w", encoding="utf-8") as f:
        json.dump(dataset, f, ensure_ascii=False, indent=2)
    print(f"\n数据集生成完成！保存路径：{output_path}")
    print(f"共生成 {len(dataset)} 条样本，覆盖所有掼蛋牌型")