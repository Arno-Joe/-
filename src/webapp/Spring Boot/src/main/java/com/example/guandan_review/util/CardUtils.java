package com.example.guandan_review.util;

import java.util.*;

public class CardUtils {
    private static final Map<String, Integer> CARD_VALUES = new HashMap<>();
    static {
        // 数字牌
        for (int i = 2; i <= 10; i++) {
            CARD_VALUES.put(String.valueOf(i), i);
        }
        // 字母牌
        CARD_VALUES.put("J", 11);
        CARD_VALUES.put("Q", 12);
        CARD_VALUES.put("K", 13);
        CARD_VALUES.put("A", 14);
        // 大小王
        CARD_VALUES.put("BJ", 16);
        CARD_VALUES.put("RJ", 17);
    }

    public static boolean checkCardType(List<String> cards) {
        if (cards == null || cards.isEmpty()) {
            return true;
        }
        int size = cards.size();
        if (size == 1) {
            return true;
        }
        if (size == 2 && isSameValue(cards)) {
            return true;
        }
        if (size == 3 && isSameValue(cards)) {
            return true;
        }
        // 三带对
        if (size == 4 && isThreeWithOne(cards)) {
            return true;
        }
        // 顺子 - 五张连续单牌
        if (size == 5 && isStraight(cards)) {
            return true;
        }
        // 三连对 - 三个连续对子
        if (size == 6 && isDoubleStraightWithThree(cards)) {
            return true;
        }
        // 三同连张 - 两个连续三张
        if (size == 6 && isTripleStraight(cards)) {
            return true;
        }
        // 炸弹 - 四张及以上相同牌
        if (size >= 4 && isSameValue(cards)) {
            return true;
        }
        // 王炸 - 四个王
        if (size == 4 && isFourKings(cards)) {
            return true;
        }
        return false;
    }

    /**
     * 检查是否可以出牌（当前牌是否比上家牌大）
     */
    public static boolean canPlayCard(List<String> lastCards, List<String> currentCards) {
        if (lastCards == null || lastCards.isEmpty()) {
            return true;
        }
        // 四大天王最大
        if (isFourKings(currentCards)) {
            return true;
        }
        // 五张及以上炸弹
        else if (isBigBomb(currentCards)) {
            return true;
        }
        // 同花顺
        if (isStraightFlush(currentCards) &&
                (!isBigBomb(lastCards) || compareBomb(currentCards, lastCards)) &&
                !isFourKings(lastCards)) {
            return true;
        }
        // 五张炸弹
        if (isFiveBomb(currentCards) &&
                (!isBigBomb(lastCards) || compareBomb(currentCards, lastCards)) &&
                !isFourKings(lastCards) &&
                !isStraightFlush(lastCards)) {
            return true;
        }
        // 四张炸弹
        if (isFourBomb(currentCards) &&
                !isFiveBomb(lastCards) &&
                !isBigBomb(lastCards) &&
                !isStraightFlush(lastCards) &&
                !isFourKings(lastCards)) {
            return true;
        }
        // 非炸弹牌型，必须牌数相同，牌型相同，且值更大
        if (lastCards.size() == currentCards.size() &&
                getCardType(lastCards) == getCardType(currentCards)) {
            return compareSameType(currentCards, lastCards);
        }
        return false;
    }

    private static boolean isSameValue(List<String> cards) {
        if (cards.isEmpty()) return true;
        String firstValue = getCardValue(cards.get(0));
        return cards.stream().allMatch(card -> getCardValue(card).equals(firstValue));
    }

    private static String getCardValue(String card) {
        if (card.length() >= 2) {
            String value = card.substring(1); // 提取花色后的牌值
            // 特殊处理10
            if (value.equals("10")) {
                return "10";
            }
            return value;
        }
        return card;
    }

    private static String getSuit(String card) {
        // 获取牌的花色
        if (card.length() >= 2) {
            return card.substring(0, 1);
        }
        return "";
    }

    private static boolean isThreeWithOne(List<String> cards) {
        Map<String, Integer> valueCount = getValueCount(cards);
        return valueCount.size() == 2 &&
                valueCount.containsValue(3) &&
                valueCount.containsValue(1);
    }

    private static boolean isStraight(List<String> cards) {
        List<Integer> values = getSortedCardValues(cards);
        if (values.size() != 5) return false;

        if (values.stream().anyMatch(v -> v >= 16)) {
            return false;
        }

        for (int i = 1; i < values.size(); i++) {
            if (values.get(i) != values.get(i - 1) + 1) {
                return false;
            }
        }
        return true;
    }

    private static boolean isDoubleStraightWithThree(List<String> cards) {
        // 三连对：三个牌点相邻的对子牌型
        Map<String, Integer> valueCount = getValueCount(cards);
        if (valueCount.size() != 3) return false;

        // 检查所有牌都是对子
        if (valueCount.values().stream().anyMatch(count -> count != 2)) {
            return false;
        }

        // 检查是否连续
        List<Integer> values = new ArrayList<>(valueCount.keySet().stream()
                .map(CARD_VALUES::get)
                .sorted()
                .toList());

        for (int i = 1; i < values.size(); i++) {
            if (values.get(i) != values.get(i - 1) + 1) {
                return false;
            }
        }
        return true;
    }

    private static boolean isTripleStraight(List<String> cards) {
        // 三同连张：两个牌点相邻的三同张牌型
        Map<String, Integer> valueCount = getValueCount(cards);
        if (valueCount.size() != 2) return false;

        // 检查所有牌都是三张
        if (valueCount.values().stream().anyMatch(count -> count != 3)) {
            return false;
        }

        // 检查是否连续
        List<Integer> values = new ArrayList<>(valueCount.keySet().stream()
                .map(CARD_VALUES::get)
                .sorted()
                .toList());

        for (int i = 1; i < values.size(); i++) {
            if (values.get(i) != values.get(i - 1) + 1) {
                return false;
            }
        }
        return true;
    }

    private static boolean isBomb(List<String> cards) {
        return cards.size() >= 4 && isSameValue(cards);
    }

    private static boolean isFourKings(List<String> cards) {
        // 四大天王：大王、小王各两张牌
        long jokerCount = cards.stream().filter(c -> c.equals("BJ") || c.equals("RJ")).count();
        return cards.size() == 4 && jokerCount == 4;
    }

    private static boolean isBigBomb(List<String> cards) {
        // 五张及以上炸弹
        return cards.size() >= 5 && isSameValue(cards);
    }

    private static boolean isFiveBomb(List<String> cards) {
        // 五张炸弹
        return cards.size() == 5 && isSameValue(cards);
    }

    private static boolean isFourBomb(List<String> cards) {
        // 四张炸弹
        return cards.size() == 4 && isSameValue(cards);
    }

    private static boolean isStraightFlush(List<String> cards) {
        // 同花顺：花色相同的顺子
        if (!isStraight(cards)) {
            return false;
        }
        // 检查所有牌的花色是否相同
        String firstSuit = getSuit(cards.get(0));
        return cards.stream().allMatch(card -> getSuit(card).equals(firstSuit));
    }

    private static Map<String, Integer> getValueCount(List<String> cards) {
        Map<String, Integer> count = new HashMap<>();
        for (String card : cards) {
            String value = getCardValue(card);
            count.put(value, count.getOrDefault(value, 0) + 1);
        }
        return count;
    }

    private static List<Integer> getSortedCardValues(List<String> cards) {
        return cards.stream()
                .map(CardUtils::getCardValue)
                .map(CARD_VALUES::get)
                .sorted()
                .toList();
    }

    private static int getCardType(List<String> cards) {
        if (cards.size() == 1) return 1; // 单张
        if (cards.size() == 2) {
            if (isSameValue(cards)) return 2; // 对子
            return 0; // 无效牌型
        }
        if (cards.size() == 3) {
            if (isSameValue(cards)) return 3; // 三同张
            return 0; // 无效牌型
        }
        if (cards.size() == 4) {
            if (isFourBomb(cards)) return 7; // 四张炸弹
            if (isThreeWithOne(cards)) return 4; // 三带对
            return 0; // 无效牌型
        }
        if (cards.size() == 5 && isStraight(cards)) return 5; // 顺子
        if (cards.size() == 6) {
            if (isDoubleStraightWithThree(cards)) return 6; // 三连对
            if (isTripleStraight(cards)) return 8; // 三同连张
        }
        if (isBigBomb(cards)) return 9; // 五张及以上炸弹
        if (isStraightFlush(cards)) return 10; // 同花顺
        if (isFourKings(cards)) return 11; // 四大天王
        return 0; // 无效牌型
    }

    private static boolean compareSameType(List<String> currentCards, List<String> lastCards) {
        // 比较相同牌型的大小
        List<Integer> currentValues = getSortedCardValues(currentCards);
        List<Integer> lastValues = getSortedCardValues(lastCards);

        // 对于炸弹，比较炸弹本身的值
        if (isBomb(currentCards) && isBomb(lastCards)) {
            return currentValues.get(0) > lastValues.get(0);
        }

        // 三带对：仅比较三同张牌点大小
        if (isThreeWithOne(currentCards) && isThreeWithOne(lastCards)) {
            // 找出三张牌的值进行比较
            Map<String, Integer> currentCounts = getValueCount(currentCards);
            Map<String, Integer> lastCounts = getValueCount(lastCards);
            String currentTripleValue = currentCounts.entrySet().stream()
                    .filter(entry -> entry.getValue() == 3)
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse("");
            String lastTripleValue = lastCounts.entrySet().stream()
                    .filter(entry -> entry.getValue() == 3)
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse("");
            return CARD_VALUES.get(currentTripleValue) > CARD_VALUES.get(lastTripleValue);
        }

        // 其他牌型比较最大牌
        return currentValues.get(currentValues.size() - 1) >
                lastValues.get(lastValues.size() - 1);
    }

    private static boolean compareBomb(List<String> currentCards, List<String> lastCards) {
        // 炸弹：张数多者大，张数相同则比较牌点大小
        if (currentCards.size() > lastCards.size()) {
            return true;
        } else if (currentCards.size() == lastCards.size()) {
            List<Integer> currentValues = getSortedCardValues(currentCards);
            List<Integer> lastValues = getSortedCardValues(lastCards);
            return currentValues.get(0) > lastValues.get(0);
        }
        return false;
    }
}
