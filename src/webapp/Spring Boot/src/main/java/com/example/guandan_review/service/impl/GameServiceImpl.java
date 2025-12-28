package com.example.guandan_review.service.impl;

import com.example.guandan_review.entity.*;
import com.example.guandan_review.service.GameRecordService;
import com.example.guandan_review.service.GameRoomService;
import com.example.guandan_review.service.GameService;
import com.example.guandan_review.util.CardUtils;
import com.example.guandan_review.util.RedisLockUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class GameServiceImpl implements GameService {

    @Autowired
    private GameRoomService gameRoomService;
    @Autowired
    private RedisLockUtils redisLockUtils;
    @Autowired
    private GameRecordService gameRecordService;

    @Override
    public GameMessage handlePlayCard(String roomId, Long userId, List<String> playCards) {
        if (!redisLockUtils.lock(roomId, 5)) {
            return new GameMessage("ERROR", "操作太频繁，请稍后重试", roomId, null);
        }

        try {
            RoomInfo room = gameRoomService.getRoomInfo(roomId);
            if (room == null) {
                return new GameMessage("ERROR", "房间不存在", roomId, null);
            }
            if (room.getStatus() != RoomInfo.RoomStatus.PLAYING) {
                return new GameMessage("ERROR", "当前房间未开始游戏", roomId, null);
            }

            Player player = room.getPlayers().stream()
                    .filter(p -> p.getUserId().equals(userId))
                    .findFirst()
                    .orElse(null);
            if (player == null) {
                return new GameMessage("ERROR", "你不是该房间玩家", roomId, null);
            }

            if (!isCurrentPlayer(room, userId)) {
                return new GameMessage("ERROR", "还未轮到你出牌", roomId, null);
            }

            if (playCards.isEmpty()) {
                return handlePassCard(room, userId);
            }

            if (!CardUtils.checkCardType(playCards)) {
                return new GameMessage("ERROR", "牌型无效，请重新出牌", roomId, null);
            }

            // 3. 校验手牌是否包含这些牌
            List<String> handCards = player.getHandCards();
            boolean hasAllCards = playCards.stream().allMatch(handCards::contains);
            if (!hasAllCards) {
                return new GameMessage("ERROR", "你没有这些牌", roomId, null);
            }

            if (!CardUtils.canPlayCard(room.getLastPlayedCards(), playCards)) {
                return new GameMessage("ERROR", "出牌不符合规则，需要比上家的牌大", roomId, null);
            }

            handCards.removeAll(playCards);
            player.setHandCards(handCards);
            player.setPlayCount(player.getPlayCount() + 1);

            // 6. 更新房间最后出牌信息
            room.setLastPlayedCards(playCards);
            room.setCurrentPlayerIndex(getNextPlayerIndex(room, userId));

            // 7. 记录操作日志
            GameMessage logMsg = new GameMessage("STATE", userId + "出牌：" + playCards, roomId, player);
            room.getOperationLogs().add(logMsg);

            // 8. 检查是否出完牌（游戏结束）
            if (handCards.isEmpty()) {
                gameRoomService.endGame(roomId);
                return new GameMessage("STATE", userId + "出完牌，游戏结束！", roomId, room);
            }

            // 9. 保存房间状态到Redis
            gameRoomService.updateRoomInfo(roomId, room);
            return new GameMessage("STATE", "出牌成功", roomId, room);
        } finally {
            redisLockUtils.unlock(roomId);
        }
    }

    @Override
    public GameMessage handlePassCard(String roomId, Long userId) {
        RoomInfo room = gameRoomService.getRoomInfo(roomId);
        room.setCurrentPlayerIndex(getNextPlayerIndex(room, userId));
        GameMessage logMsg = new GameMessage("STATE", userId + "选择不要牌", room.getRoomId(), null);
        room.getOperationLogs().add(logMsg);
        gameRoomService.updateRoomInfo(room.getRoomId(), room);
        return new GameMessage("STATE", "PASS成功", room.getRoomId(), room);
    }

    // 处理PASS（不要牌）操作
    private GameMessage handlePassCard(RoomInfo room, Long userId) {
        room.setCurrentPlayerIndex(getNextPlayerIndex(room, userId));
        GameMessage logMsg = new GameMessage("STATE", userId + "选择不要牌", room.getRoomId(), null);
        room.getOperationLogs().add(logMsg);
        gameRoomService.updateRoomInfo(room.getRoomId(), room);
        return new GameMessage("STATE", "PASS成功", room.getRoomId(), room);
    }

    // 检查是否轮到当前玩家
    private boolean isCurrentPlayer(RoomInfo room, Long userId) {
        if (room.getCurrentPlayerIndex() < 0) {
            return room.getLastPlayedCards() == null || room.getLastPlayedCards().isEmpty();
        }

        Player currentPlayer = room.getPlayers().get(room.getCurrentPlayerIndex());
        return currentPlayer.getUserId().equals(userId);
    }

    // 获取下一个玩家索引
    private int getNextPlayerIndex(RoomInfo room, Long currentPlayerId) {
        int currentIndex = -1;
        for (int i = 0; i < room.getPlayers().size(); i++) {
            if (room.getPlayers().get(i).getUserId().equals(currentPlayerId)) {
                currentIndex = i;
                break;
            }
        }
        return (currentIndex + 1) % room.getPlayers().size();
    }

    private void saveGameRecord(RoomInfo room, Long winnerUserId) {
        try {
            GameRecord gameRecord = new GameRecord();
            gameRecord.setRoomId(room.getRoomId());
            gameRecord.setGameMode("经典");
            gameRecord.setWinnerTeam(getWinnerTeam(room, winnerUserId));
            gameRecord.setGameResult(createGameResult(room, winnerUserId));
            gameRecord.setGameDuration(calculateGameDuration(room));
            gameRecord.setGameData(createGameData(room));
            gameRecord.setCreateTime(LocalDateTime.now());

            List<UserGameRecord> userGameRecords = createUserGameRecords(room, winnerUserId);
            gameRecordService.saveGameRecord(gameRecord, userGameRecords);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getWinnerTeam(RoomInfo room, Long winnerUserId) {
        Player winner = room.getPlayers().stream()
                .filter(p -> p.getUserId().equals(winnerUserId))
                .findFirst()
                .orElse(null);
        return winner != null ? winner.getUserName() : "Unknown";
    }

    private String createGameResult(RoomInfo room, Long winnerUserId) {
        StringBuilder result = new StringBuilder();
        result.append("赢家: ").append(getPlayerNameById(room, winnerUserId));

        List<Player> sortedPlayers = getSortedPlayersByPlayCount(room);
        for (int i = 0; i < sortedPlayers.size(); i++) {
            result.append(", ").append(i + 1).append("游: ").append(sortedPlayers.get(i).getUserName());
        }
        return result.toString();
    }

    private Integer calculateGameDuration(RoomInfo room) {
        if (room.getGameStartTime() != null) {
            return (int) (LocalDateTime.now().toEpochSecond(java.time.ZoneOffset.UTC) -
                    room.getGameStartTime().toEpochSecond(java.time.ZoneOffset.UTC));
        }
        return 0;
    }

    private String createGameData(RoomInfo room) {
        StringBuilder data = new StringBuilder();
        int count=0;
        data.append("Game data for room ").append(room.getRoomId()).append("\n");
        for (GameMessage temp : room.getOperationLogs()){
            data.append(count).append(temp.getMsgType()).append(" ").append(temp.getContent()).append(" ").append(temp.getData());
            count++;
        }
        return data.toString();
    }

    // 创建用户游戏记录列表
    private List<UserGameRecord> createUserGameRecords(RoomInfo room, Long winnerUserId) {
        List<UserGameRecord> userGameRecords = new ArrayList<>();

        List<Player> sortedPlayers = getSortedPlayersByPlayCount(room);

        for (int i = 0; i < sortedPlayers.size(); i++) {
            UserGameRecord userRecord = new UserGameRecord();
            userRecord.setUserId(sortedPlayers.get(i).getUserId());
            userRecord.setPlayerName(sortedPlayers.get(i).getUserName());
            userRecord.setTeamId(getTeamId(room, sortedPlayers.get(i).getUserId()));
            userRecord.setFinalRank(i + 1);
            userRecord.setScoreChange(calculateScoreChange(i + 1));
            userRecord.setCreateTime(LocalDateTime.now());

            userGameRecords.add(userRecord);
        }

        return userGameRecords;
    }

    // 根据出牌次数排序玩家（出牌次数少的先出完，排名靠前）
    private List<Player> getSortedPlayersByPlayCount(RoomInfo room) {
        List<Player> sorted = new ArrayList<>(room.getPlayers());
        sorted.sort((p1, p2) -> Integer.compare(p1.getPlayCount(), p2.getPlayCount()));
        return sorted;
    }

    // 获取玩家姓名
    private String getPlayerNameById(RoomInfo room, Long userId) {
        return room.getPlayers().stream()
                .filter(p -> p.getUserId().equals(userId))
                .map(Player::getUserName)
                .findFirst()
                .orElse("Unknown");
    }

    // 获取队伍ID
    private String getTeamId(RoomInfo room, Long userId) {
        int playerIndex = -1;
        for (int i = 0; i < room.getPlayers().size(); i++) {
            if (room.getPlayers().get(i).getUserId().equals(userId)) {
                playerIndex = i;
                break;
            }
        }

        if (playerIndex % 2 == 0) {
            return "南北";
        } else {
            return "东西";
        }
    }

    // 计算积分变化（根据掼蛋规则）
    private Integer calculateScoreChange(int finalRank) {
        // 简化实现：头游+3分，二游+2分，三游+1分，下游0分
        switch (finalRank) {
            case 1: return 3;
            case 2: return 2;
            case 3: return 1;
            case 4: return 0;
            default: return 0;
        }
    }

}
