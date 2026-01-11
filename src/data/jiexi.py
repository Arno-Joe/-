import json
import os
import sys
from collections import OrderedDict

# 玩家位置到方向的映射
POSITION_TO_DIRECTION = {
    0: "东",
    1: "南", 
    2: "西",
    3: "北"
}

# 牌值编码映射（面值编码，用于手牌）
CARD_VALUE_MAP = {
    2: "方片2", 3: "方片3", 4: "方片4", 5: "方片5", 6: "方片6", 7: "方片7", 8: "方片8", 9: "方片9", 10: "方片10", 
    11: "方片J", 12: "方片Q", 13: "方片K", 14: "方片A",
    18: "梅花2", 19: "梅花3", 20: "梅花4", 21: "梅花5", 22: "梅花6", 23: "梅花7", 24: "梅花8", 25: "梅花9", 26: "梅花10",
    27: "梅花J", 28: "梅花Q", 29: "梅花K", 30: "梅花A",
    34: "红桃2", 35: "红桃3", 36: "红桃4", 37: "红桃5", 38: "红桃6", 39: "红桃7", 40: "红桃8", 41: "红桃9", 42: "红桃10",
    43: "红桃J", 44: "红桃Q", 45: "红桃K", 46: "红桃A",
    50: "黑桃2", 51: "黑桃3", 52: "黑桃4", 53: "黑桃5", 54: "黑桃6", 55: "黑桃7", 56: "黑桃8", 57: "黑桃9", 58: "黑桃10",
    59: "黑桃J", 60: "黑桃Q", 61: "黑桃K", 62: "黑桃A",
    239: "小王", 255: "大王"
}

# ID到牌面映射（1-108，用于出牌、进贡等）
ID_TO_CARD_MAP = {}
# 第一副牌
for i in range(1, 55):
    if i <= 13:  # 方片
        ID_TO_CARD_MAP[i] = f"方片{['A','2','3','4','5','6','7','8','9','10','J','Q','K'][i-1]}"
    elif i <= 26:  # 梅花
        ID_TO_CARD_MAP[i] = f"梅花{['A','2','3','4','5','6','7','8','9','10','J','Q','K'][i-14]}"
    elif i <= 39:  # 红桃
        ID_TO_CARD_MAP[i] = f"红桃{['A','2','3','4','5','6','7','8','9','10','J','Q','K'][i-27]}"
    elif i <= 52:  # 黑桃
        ID_TO_CARD_MAP[i] = f"黑桃{['A','2','3','4','5','6','7','8','9','10','J','Q','K'][i-40]}"
    elif i == 53:
        ID_TO_CARD_MAP[i] = "小王"
    elif i == 54:
        ID_TO_CARD_MAP[i] = "大王"

# 第二副牌
for i in range(55, 109):
    if i <= 67:  # 方片
        ID_TO_CARD_MAP[i] = f"方片{['A','2','3','4','5','6','7','8','9','10','J','Q','K'][i-55]}"
    elif i <= 80:  # 梅花
        ID_TO_CARD_MAP[i] = f"梅花{['A','2','3','4','5','6','7','8','9','10','J','Q','K'][i-68]}"
    elif i <= 93:  # 红桃
        ID_TO_CARD_MAP[i] = f"红桃{['A','2','3','4','5','6','7','8','9','10','J','Q','K'][i-81]}"
    elif i <= 106:  # 黑桃
        ID_TO_CARD_MAP[i] = f"黑桃{['A','2','3','4','5','6','7','8','9','10','J','Q','K'][i-94]}"
    elif i == 107:
        ID_TO_CARD_MAP[i] = "小王"
    elif i == 108:
        ID_TO_CARD_MAP[i] = "大王"

# 牌值到点数的映射（用于判断级牌）
CARD_TO_POINT = {
    2: 2, 3: 3, 4: 4, 5: 5, 6: 6, 7: 7, 8: 8, 9: 9, 10: 10, 11: 11, 12: 12, 13: 13, 14: 14,
    18: 2, 19: 3, 20: 4, 21: 5, 22: 6, 23: 7, 24: 8, 25: 9, 26: 10, 27: 11, 28: 12, 29: 13, 30: 14,
    34: 2, 35: 3, 36: 4, 37: 5, 38: 6, 39: 7, 40: 8, 41: 9, 42: 10, 43: 11, 44: 12, 45: 13, 46: 14,
    50: 2, 51: 3, 52: 4, 53: 5, 54: 6, 55: 7, 56: 8, 57: 9, 58: 10, 59: 11, 60: 12, 61: 13, 62: 14,
    239: 0, 255: 0  # 大小王没有点数
}

# 牌型映射
CARD_TYPE_MAP = {
    "SINGLE": "单张",
    "PAIR": "对子",
    "PAIR_SEQUENCE": "连对",
    "TRIPLE": "三张",
    "TRIPLE_WITH_TWO": "三带二",
    "TRIPLE_SEQUENCE": "三顺",
    "STRAIGHT": "顺子",
    "BOMB": "炸弹",
    "FOUR_BOMB": "四炸弹",
    "FIVE_BOMB": "五炸弹",
    "SIX_BOMB": "六炸弹",
    "SEVEN_BOMB": "七炸弹",
    "EIGHT_BOMB": "八炸弹",
    "NIME_BOMB": "九炸弹",
    "TEN_BOMB": "十炸弹",
    "FOUR_KINGS": "四王炸",
    "ROYAL_FLUSH": "同花顺",
    "INVALID": "无效牌型",
    "NORMAL": "常规",
    "PASS": "过牌",
    "TRIBUTE": "进贡",
    "RETURN_TRIBUTE": "还贡"
}

# 游戏阶段映射
GAME_PERIOD_MAP = {
    -1: "准备阶段",
    0: "发牌阶段",
    1: "出牌阶段",
    2: "结算阶段",
    3: "亮一张牌",
    4: "亮两张牌",
    5: "换位阶段"
}

# 游戏状态映射
GAME_STATE_MAP = {
    0: "等待",
    1: "开局",
    2: "进行中",
    3: "已结束"
}

# 进还贡状态映射
TRIBUTE_STATE_MAP = {
    0: "默认",
    1: "进贡状态",
    2: "还贡状态",
    3: "抗贡"
}

def get_player_display_name(player_data):
    """获取玩家的显示名称（方向+名字）"""
    pos = player_data.get("pos", -1)
    name = player_data.get("name", "未知玩家")
    direction = POSITION_TO_DIRECTION.get(pos, f"未知({pos})")
    return f"{direction}({name})"

def decode_hand_cards(card_ids, current_level=None):
    """将手牌ID转换为可读的牌名，并标注级牌（使用面值编码）"""
    if not card_ids:
        return []
    
    result = []
    for card_id in card_ids:
        card_name = CARD_VALUE_MAP.get(card_id, f"未知牌({card_id})")
        
        # 标注级牌
        if current_level is not None and CARD_TO_POINT.get(card_id) == current_level:
            card_name = f"【{card_name}】"  # 用特殊标记表示级牌
        
        result.append(card_name)
    
    return result

def decode_play_cards(card_ids, current_level=None):
    """将出牌/进贡ID转换为可读的牌名，并标注级牌（使用ID编码）"""
    if not card_ids:
        return []
    
    result = []
    for card_id in card_ids:
        card_name = ID_TO_CARD_MAP.get(card_id, f"未知ID({card_id})")
        
        # 标注级牌
        if current_level is not None:
            # 从ID_TO_CARD_MAP中提取点数
            card_point = None
            if "方片" in card_name:
                card_point = int(card_name.replace("方片", "")) if card_name.replace("方片", "").isdigit() else {"A": 14, "J": 11, "Q": 12, "K": 13}.get(card_name.replace("方片", ""), 0)
            elif "梅花" in card_name:
                card_point = int(card_name.replace("梅花", "")) if card_name.replace("梅花", "").isdigit() else {"A": 14, "J": 11, "Q": 12, "K": 13}.get(card_name.replace("梅花", ""), 0)
            elif "红桃" in card_name:
                card_point = int(card_name.replace("红桃", "")) if card_name.replace("红桃", "").isdigit() else {"A": 14, "J": 11, "Q": 12, "K": 13}.get(card_name.replace("红桃", ""), 0)
            elif "黑桃" in card_name:
                card_point = int(card_name.replace("黑桃", "")) if card_name.replace("黑桃", "").isdigit() else {"A": 14, "J": 11, "Q": 12, "K": 13}.get(card_name.replace("黑桃", ""), 0)
            elif "小王" in card_name:
                card_point = 0
            elif "大王" in card_name:
                card_point = 0
                
            if card_point == current_level:
                card_name = f"【{card_name}】"  # 用特殊标记表示级牌
        
        result.append(card_name)
    
    return result

def parse_player_info(player_data, is_current_player=False, current_level=None, show_all_cards=False):
    """解析玩家信息"""
    player_display_name = get_player_display_name(player_data)
    player_id = player_data.get("id", "")
    
    card_info = player_data.get("cardInfo", {})
    remain_cards_num = card_info.get("remainCardsNum", 0)
    discard_list = card_info.get("discardList", [])
    discard_type = card_info.get("discardType", "")
    
    result = f"{player_display_name}"
    
    if is_current_player or show_all_cards:
        # 当前视角玩家或上帝视角，显示详细信息
        remain_cards = card_info.get("remainCards", [])
        
        result += f"，手牌数: {remain_cards_num}"
        if remain_cards:
            result += f"，手牌: {decode_hand_cards(remain_cards, current_level)}"
    else:
        # 其他玩家，只显示手牌数（当手牌数<=10时）
        result=""
        if remain_cards_num <= 10:
            result = f"{player_display_name}"
            result += f"，剩余手牌: {remain_cards_num}张"
    
    '''
    if discard_list and discard_type:
        result += f"，出牌: {CARD_TYPE_MAP.get(discard_type, discard_type)} {decode_play_cards(discard_list, current_level)}"
    '''

    return result

def parse_tribute_info(tribute_data, current_level=None, player_id_to_info=None):
    """解析进还贡信息"""
    if not tribute_data:
        return ""
    
    tribute_state = tribute_data.get("tributeState", 0)
    tribute_list = tribute_data.get("tributeList", [])
    tribute_card_map = tribute_data.get("tributeCardMap", {})
    
    result = f"进还贡状态: {TRIBUTE_STATE_MAP.get(tribute_state, tribute_state)}"

    if tribute_state == 3:
        two_king_owner = tribute_data.get("twoKingInfo",[])
        result += f"，双王拥有者："
        for owner in two_king_owner:
            if player_id_to_info:
                if owner in player_id_to_info:
                    owner_name = get_player_display_name(player_id_to_info[owner])
                    result += f"{owner_name}"
        return result

    if tribute_list:
        # 将进还贡关系中的ID转换为玩家显示名称
        formatted_tribute_list = []
        for tribute_pair in tribute_list:
            if len(tribute_pair) >= 2:
                tribute_giver_id = tribute_pair[0]
                tribute_receiver_id = tribute_pair[1]
                
                # 查找玩家信息
                tribute_giver_name = tribute_giver_id
                tribute_receiver_name = tribute_receiver_id
                
                if player_id_to_info:
                    if tribute_giver_id in player_id_to_info:
                        tribute_giver_name = get_player_display_name(player_id_to_info[tribute_giver_id])
                    if tribute_receiver_id in player_id_to_info:
                        tribute_receiver_name = get_player_display_name(player_id_to_info[tribute_receiver_id])
                
                formatted_tribute_list.append(f"[{tribute_giver_name}进贡给{tribute_receiver_name}]")
        
        result += f"，进还贡关系: {formatted_tribute_list}"
    
    if tribute_card_map:
        card_desc = []
        for player_id, card in tribute_card_map.items():
            player_name = player_id
            if player_id_to_info and player_id in player_id_to_info:
                player_name = get_player_display_name(player_id_to_info[player_id])
            card_desc.append(f"{player_name}: {decode_play_cards([card], current_level)[0]}")
        result += f"，选牌: {card_desc}"
    
    return result

def analyze_player_action(prev_record, current_record, player_id_to_info=None):
    """分析玩家动作：比较两个连续记录，确定发生了什么动作"""
    if not prev_record:
        return None
    
    prev_op_id = prev_record.get("opId", "")
    current_op_id = current_record.get("opId", "")
    cur_discard_player = current_record.get("curDiscardPlayer", "")
    cur_discard_type = current_record.get("curDiscardType", "")
    cur_discard_list = current_record.get("curDiscardList", [])
    prev_pass_list = prev_record.get("curPassList", [])
    current_pass_list = current_record.get("curPassList", [])
    
    # 如果opId变化了，说明有动作发生
    if prev_op_id and prev_op_id != current_op_id:
        # 检查是否是过牌
        if (prev_op_id != cur_discard_player):
            # 查找玩家信息
            player_name = prev_op_id
            if player_id_to_info and prev_op_id in player_id_to_info:
                player_name = get_player_display_name(player_id_to_info[prev_op_id])
            
            return {
                "type": "PASS",
                "player_id": prev_op_id,
                "player_name": player_name,
                "description": "过牌"
            }
        
        # 检查是否是出牌
        if cur_discard_player == prev_op_id and cur_discard_type and cur_discard_list:
            # 查找玩家信息
            player_name = prev_op_id
            if player_id_to_info and prev_op_id in player_id_to_info:
                player_name = get_player_display_name(player_id_to_info[prev_op_id])
            
            return {
                "type": "PLAY",
                "player_id": prev_op_id,
                "player_name": player_name,
                "card_type": cur_discard_type,
                "cards": cur_discard_list,
                "description": f"出牌: {CARD_TYPE_MAP.get(cur_discard_type, cur_discard_type)} {decode_play_cards(cur_discard_list)}"
            }
    
    return None

def process_game_file(input_file, output_file):
    """处理游戏记录文件"""
    try:
        with open(input_file, 'r', encoding='utf-8') as f:
            content = f.read().strip()
        
        if not content.startswith('{') or not content.endswith('}'):
            print(f"文件 {input_file} 不是有效的JSON格式")
            return
        
        # 解析JSON数据
        data = json.loads(content)
        
        # 获取所有玩家ID（从第一条记录中）
        first_timestamp = next(iter(data.keys()))
        first_record = data[first_timestamp]
        players = first_record.get("playerInfo", [])
        player_ids = [p.get("id") for p in players if p.get("id")]
        
        if len(player_ids) != 4:
            print(f"玩家数量不为4，无法处理: {len(player_ids)}")
            return
        
        # 构建玩家ID到玩家信息的映射
        player_id_to_info = {}
        for player in players:
            player_id_to_info[player.get("id")] = player
        
        # 为每个玩家创建视角记录和上帝视角
        player_records = {pid: [] for pid in player_ids}
        god_view_records = []
        
        # 按时间戳排序处理记录
        sorted_timestamps = sorted(data.keys(), key=lambda x: int(x))
        
        # 为每个视角记录编号（只记录有效动作）
        player_record_counts = {pid: 0 for pid in player_ids}
        god_view_count = 0
        
        # 保存上一个记录用于动作分析
        prev_record = None
        
        for timestamp in sorted_timestamps:
            record = data[timestamp]
            current_level = record.get("curLevelPoint")
            game_period = record.get("gamePeriod", -1)
            
            # 分析玩家动作
            action = analyze_player_action(prev_record, record, player_id_to_info)
            
            # 确定是否需要记录此记录
            should_record = False
            record_type = ""
            
            if game_period != 1:  # 非出牌阶段，总是记录
                should_record = True
                record_type = "STAGE"
            elif action:  # 出牌阶段且有动作，记录
                should_record = True
                record_type = "ACTION"
            
            if should_record:
                # 处理上帝视角
                god_view_count += 1
                god_view_desc = parse_god_view_record(god_view_count, timestamp, record, current_level, action, player_id_to_info, record_type)
                god_view_records.append(god_view_desc)
                
                # 处理每个玩家视角
                for player_id in player_ids:
                    player_record_counts[player_id] += 1
                    record_num = player_record_counts[player_id]
                    
                    op_id = record.get("opId", "")
                    cur_discard_player = record.get("curDiscardPlayer", "")
                    is_over = record.get("isOver", False)
                    
                    # 查找当前视角玩家
                    current_player_info = None
                    player_infos = []
                    for p in record.get("playerInfo", []):
                        if p.get("id") == player_id:
                            current_player_info = p
                        player_infos.append(p)
                    
                    # 构建记录描述
                    description = f"第{record_num}手 - "
                    
                    if game_period != 1:  # 非出牌阶段
                        description += f"{GAME_PERIOD_MAP.get(game_period, f'未知阶段({game_period})')} - "
                        
                        if game_period == -1:  # 准备阶段
                            description += "游戏准备中"
                        elif game_period == 0:  # 发牌阶段
                            description += "发牌完成"
                        elif game_period == 2:  # 结算阶段
                            if is_over:
                                # 找出获胜玩家
                                winners = []
                                for p in player_infos:
                                    if p.get("state") == 3:  # 出完牌结束
                                        winners.append(get_player_display_name(p))
                                if winners:
                                    description += f"游戏结束，获胜方: {', '.join(winners)}"
                                else:
                                    description += "游戏结束"
                            else:
                                description += "回合结算"
                        elif game_period == 3:  # 亮一张牌
                            description += "亮一张牌"
                        elif game_period == 4:  # 亮两张牌
                            description += "亮两张牌"
                        elif game_period == 5:  # 换位阶段
                            description += "玩家换位"
                        
                        # 添加当前级信息
                        if current_level is not None:
                            description += f"，当前级: {current_level}"
                        
                        # 添加玩家信息
                        player_descs = []
                        for p in player_infos:
                            is_current = p.get("id") == player_id
                            if parse_player_info(p, is_current, current_level) != "":
                                player_descs.append(parse_player_info(p, is_current, current_level))
                        description += f" | 玩家状态: [{', '.join(player_descs)}]"

                        # 添加进还贡信息
                        tribute_info = record.get("tributeInfo", {})
                        if tribute_info:
                            tribute_desc = parse_tribute_info(tribute_info, current_level, player_id_to_info)
                            if tribute_desc:
                                description += f" | {tribute_desc}"
                        
                    else:  # 出牌阶段
                        # 添加当前级信息
                        if current_level is not None:
                            description += f"当前级: {current_level} - "
                        
                        # 显示动作
                        if action and action["player_id"] == player_id:
                            # 当前玩家执行了动作
                            description += f"{action['player_name']}{action['description']}"
                            for p in record.get("playerInfo", []):
                                if p.get("id") == action["player_id"]:
                                    if "剩余手牌" in parse_player_info(p, False, current_level,False):
                                        description += f"，{parse_player_info(p, False, current_level,False)}"
                        elif action and action["player_id"] != player_id:
                            # 其他玩家执行了动作
                            description += f"{action['player_name']}{action['description']}"
                            for p in record.get("playerInfo", []):
                                if p.get("id") == action["player_id"]:
                                    if "剩余手牌" in parse_player_info(p, False, current_level,False):
                                        description += f"，{parse_player_info(p, False, current_level,False)}"
                            
                            # 显示当前玩家信息
                            '''
                            if current_player_info:
                                current_desc = parse_player_info(current_player_info, True, current_level)
                                description += f" | 你的状态: {current_desc}"
                            '''
                    
                    player_records[player_id].append(description)
            
            # 更新上一个记录
            prev_record = record
        
        # 准备输出数据
        output_data = {}
        
        # 添加上帝视角
        output_data["上帝视角"] = god_view_records
        
        # 添加玩家视角
        for i, player_id in enumerate(player_ids):
            player_name = f"玩家{i+1}"
            for p in players:
                if p.get("id") == player_id:
                    player_name = get_player_display_name(p)
                    break
            
            output_data[f"{player_name}"] = player_records[player_id]
        
        # 写入输出文件
        with open(output_file, 'w', encoding='utf-8') as f:
            json.dump(output_data, f, ensure_ascii=False, indent=2)
        
        print(f"成功处理文件: {input_file} -> {output_file}")
        
    except Exception as e:
        print(f"处理文件 {input_file} 时出错: {str(e)}")

def parse_god_view_record(record_num, timestamp, record_data, current_level, action, player_id_to_info=None, record_type="ACTION"):
    """解析上帝视角记录"""
    game_period = record_data.get("gamePeriod", -1)
    cur_discard_player = record_data.get("curDiscardPlayer", "")
    cur_discard_type = record_data.get("curDiscardType", "")
    cur_discard_list = record_data.get("curDiscardList", [])
    is_over = record_data.get("isOver", False)
    
    player_infos = record_data.get("playerInfo", [])
    
    # 构建记录描述
    description = f"第{record_num}手 - "
    
    if game_period != 1:  # 非出牌阶段
        description += f"{GAME_PERIOD_MAP.get(game_period, f'未知阶段({game_period})')} - "
        
        if game_period == -1:  # 准备阶段
            description += "游戏准备中"
        elif game_period == 0:  # 发牌阶段
            description += "发牌完成"
        elif game_period == 2:  # 结算阶段
            if is_over:
                # 找出获胜玩家
                winners = []
                for p in player_infos:
                    if p.get("state") == 3:  # 出完牌结束
                        winners.append(get_player_display_name(p))
                if winners:
                    description += f"游戏结束，获胜方: {', '.join(winners)}"
                else:
                    description += "游戏结束"
            else:
                description += "回合结算"
        elif game_period == 3:  # 亮一张牌
            description += "亮一张牌"
        elif game_period == 4:  # 亮两张牌
            description += "亮两张牌"
        elif game_period == 5:  # 换位阶段
            description += "玩家换位"
        
        # 添加当前级信息
        if current_level is not None:
            description += f"，当前级: {current_level}"

        # 添加所有玩家信息
        player_descs = []
        for p in player_infos:
            if record_num == 1: 
                player_descs.append(parse_player_info(p, True, current_level, True))
                description += f" | 玩家状态: [{', '.join(player_descs)}]"

        # 添加进还贡信息
        tribute_info = record_data.get("tributeInfo", {})
        if tribute_info:
            tribute_desc = parse_tribute_info(tribute_info, current_level, player_id_to_info)
            if tribute_desc:
                description += f" | {tribute_desc}"   
        
    else:  # 出牌阶段
        # 添加当前级信息
        if current_level is not None:
            description += f"当前级: {current_level} - "
        
        # 显示动作
        if action:
            description += f"{action['player_name']}{action['description']}"
    
        # 添加所有玩家信息
        player_descs = []
        for p in player_infos:
            if p['name'] in action['player_name']:
                player_descs.append(parse_player_info(p, False, current_level, False))
            else:
                if parse_player_info(p, False, current_level, False) != "":
                    player_descs.append(parse_player_info(p, False, current_level, False))
        description += f"，{'，'.join(player_descs)}"            
    
    return description

def process_directory(input_dir, output_dir):
    """处理目录中的所有JSON文件"""
    if not os.path.exists(input_dir):
        print(f"输入目录不存在: {input_dir}")
        return
    
    os.makedirs(output_dir, exist_ok=True)
    
    for filename in os.listdir(input_dir):
        if filename.endswith('.json'):
            input_file = os.path.join(input_dir, filename)
            output_filename = f"{filename}"
            output_file = os.path.join(output_dir, output_filename)
            
            process_game_file(input_file, output_file)

def main():
    if len(sys.argv) < 3:
        print("牌局记录解析工具")
        print("用法:")
        print("  python parse_game.py <输入文件或目录> <输出文件或目录>")
        print("")
        print("示例:")
        print("  python parse_game.py game_record.json parsed_record.json")
        print("  python parse_game.py ./records ./parsed_records")
        sys.exit(1)
    
    input_path = sys.argv[1]
    output_path = sys.argv[2]
    
    if os.path.isfile(input_path):
        process_game_file(input_path, output_path)
    elif os.path.isdir(input_path):
        process_directory(input_path, output_path)
    else:
        print(f"路径不存在: {input_path}")

if __name__ == "__main__":
    main()