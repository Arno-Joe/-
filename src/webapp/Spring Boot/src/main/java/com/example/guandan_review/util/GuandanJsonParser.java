package com.example.guandan_review.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.util.*;

public class GuandanJsonParser {

    private static final Map<String, String> PLAYER_POSITIONS = new HashMap<>();
    static {
        PLAYER_POSITIONS.put("me", "南");
        PLAYER_POSITIONS.put("next", "东");
        PLAYER_POSITIONS.put("opposite", "北");
        PLAYER_POSITIONS.put("previous", "西");
    }

    private static final Map<String, String> SUIT_MAP = new HashMap<>();
    static {
        SUIT_MAP.put("spades", "黑桃");
        SUIT_MAP.put("hearts", "红桃");
        SUIT_MAP.put("clubs", "梅花");
        SUIT_MAP.put("diamonds", "方片");
        SUIT_MAP.put("joker-red", "大王");
        SUIT_MAP.put("joker-black", "小王");
    }

    public static String parseGuandanJson(String jsonContent) {
        try {
            JSONObject jsonObject = JSON.parseObject(jsonContent);

            String dataType = jsonObject.getString("__dataType");
            String format = jsonObject.getString("__format");

            if (!"guandan_match_data".equals(dataType) || !"special_guandan_format".equals(format)) {
                return "非特殊掼蛋数据格式";
            }

            StringBuilder result = new StringBuilder();

            String initialInfo = parseInitialState(jsonObject.getJSONObject("initialState"));
            result.append(initialInfo).append("\n\n");

            String timelineInfo = parseTimeline(jsonObject.getJSONArray("timeline"));
            result.append(timelineInfo);

            return result.toString();
        } catch (Exception e) {
            return "JSON文件解析失败：" + e.getMessage();
        }
    }

    private static String parseInitialState(JSONObject initialState) {
        if (initialState == null) {
            return "初始状态信息缺失";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("【发牌阶段】\n");

        String northHand = formatCards(initialState.getJSONArray("opposite"));
        String southHand = formatCards(initialState.getJSONArray("me"));
        String eastHand = formatCards(initialState.getJSONArray("next"));
        String westHand = formatCards(initialState.getJSONArray("previous"));

        sb.append("北玩家：").append(northHand).append("\n");
        sb.append("南玩家：").append(southHand).append("\n");
        sb.append("东玩家：").append(eastHand).append("\n");
        sb.append("西玩家：").append(westHand).append("\n");

        return sb.toString();
    }

    private static String parseTimeline(JSONArray timeline) {
        if (timeline == null || timeline.isEmpty()) {
            return "无出牌记录";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("【出牌记录】\n");

        for (int i = 0; i < timeline.size(); i++) {
            JSONObject step = timeline.getJSONObject(i);

            int stepNum = step.getIntValue("step");
            String player = step.getString("player");
            String action = step.getString("action");
            String cardType = step.getString("cardType");
            JSONArray cards = step.getJSONArray("cards");

            String playerPosition = PLAYER_POSITIONS.getOrDefault(player, player);

            if ("play".equals(action)) {
                String formattedCards = formatCards(cards);
                sb.append("第").append(stepNum).append("手：")
                        .append(playerPosition).append("玩家出牌，")
                        .append(cardType).append("，")
                        .append(formattedCards).append("\n");
            } else if ("pass".equals(action)) {
                sb.append("第").append(stepNum).append("手：")
                        .append(playerPosition).append("玩家过牌\n");
            }
        }

        return sb.toString();
    }


    private static String formatCards(JSONArray cards) {
        if (cards == null || cards.isEmpty()) {
            return "（无牌）";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            JSONObject card = cards.getJSONObject(i);
            String suit = card.getString("suit");
            String rank = card.getString("rank");

            String suitName = SUIT_MAP.get(suit);
            if ("joker-red".equals(suit) || "joker-black".equals(suit)) {
                sb.append(suitName);
            } else {
                sb.append(suitName).append(rank);
            }
        }
        return sb.toString();
    }
}
