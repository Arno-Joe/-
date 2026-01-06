package com.example.guandan_review.service.impl;

import com.alibaba.fastjson.JSON;
import com.example.guandan_review.dto.GamePushMessage;
import com.example.guandan_review.entity.Player;
import com.example.guandan_review.entity.RoomInfo;
import com.example.guandan_review.service.GameRoomService;
import com.example.guandan_review.util.RedisLockUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class GameRoomServiceImpl implements GameRoomService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private RedisLockUtils redisLockUtils;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private static final String ROOM_PREFIX = "game:room:";
    private static final long ROOM_EXPIRE_HOURS = 4;

    @Override
    public String createRoom(Long userId, String userName,String avatar) {
        String roomId = UUID.randomUUID().toString().substring(0, 6);
        RoomInfo room = new RoomInfo();
        room.setRoomId(roomId);
        room.setOwnerId(userId);
        room.setScores(new int[]{2,2});
        Player owner = new Player();
        owner.setUserId(userId);
        owner.setUserName(userName);
        owner.setReady(false);
        owner.setAvatar(avatar);
        room.getPlayers().add(owner);
        stringRedisTemplate.opsForValue().set(
                ROOM_PREFIX + roomId,
                JSON.toJSONString(room),
                ROOM_EXPIRE_HOURS,
                TimeUnit.HOURS
        );
        return roomId;
    }

    @Override
    public boolean joinRoom(String roomId, Long userId, String userName,String avatar) {
        String roomKey = ROOM_PREFIX + roomId;
        if (!redisLockUtils.lock(roomId, 5)) {
            throw new RuntimeException("操作太频繁，请稍后重试");
        }

        try {
            String roomStr = stringRedisTemplate.opsForValue().get(roomKey);
            if (roomStr == null) {
                return false;
            }

            RoomInfo room = JSON.parseObject(roomStr, RoomInfo.class);
            if (room.getStatus() != RoomInfo.RoomStatus.WAIT) {
                return false;
            }
            boolean isJoined = room.getPlayers().stream().anyMatch(p -> p.getUserId().equals(userId));
            if (isJoined) {
                return true;
            }
            if (room.getPlayers().size() >= 4) {
                return false;
            }

            Player player = new Player();
            player.setUserId(userId);
            player.setUserName(userName);
            player.setReady(false);
            player.setAvatar(avatar);
            room.getPlayers().add(player);

            stringRedisTemplate.opsForValue().set(roomKey, JSON.toJSONString(room), ROOM_EXPIRE_HOURS, TimeUnit.HOURS);
            return true;
        } finally {
            redisLockUtils.unlock(roomId);
        }
    }

    @Override
    public RoomInfo updatePlayerReady(String roomId, Long userId, boolean isReady) {
        String roomKey = ROOM_PREFIX + roomId;
        if (!redisLockUtils.lock(roomId, 5)) {
            throw new RuntimeException("操作太频繁，请稍后重试");
        }

        try {
            String roomStr = stringRedisTemplate.opsForValue().get(roomKey);
            if (roomStr == null) {
                throw new RuntimeException("房间不存在");
            }

            RoomInfo room = JSON.parseObject(roomStr, RoomInfo.class);
            room.getPlayers().stream()
                    .filter(p -> p.getUserId().equals(userId))
                    .findFirst()
                    .ifPresent(p -> p.setReady(isReady));

            stringRedisTemplate.opsForValue().set(roomKey, JSON.toJSONString(room), ROOM_EXPIRE_HOURS, TimeUnit.HOURS);
            return room;
        } finally {
            redisLockUtils.unlock(roomId);
        }
    }

    @Override
    public RoomInfo getRoomInfo(String roomId) {
        String roomStr = stringRedisTemplate.opsForValue().get(ROOM_PREFIX + roomId);
        return roomStr == null ? null : JSON.parseObject(roomStr, RoomInfo.class);
    }

    @Override
    public RoomInfo startGame(String roomId) {
        String roomKey = ROOM_PREFIX + roomId;
        if (!redisLockUtils.lock(roomId, 5)) {
            throw new RuntimeException("操作太频繁，请稍后重试");
        }
        try {
            String roomStr = stringRedisTemplate.opsForValue().get(roomKey);
            if (roomStr == null) {
                throw new RuntimeException("房间不存在");
            }

            RoomInfo room = JSON.parseObject(roomStr, RoomInfo.class);
            if (room.getStatus() != RoomInfo.RoomStatus.WAIT) {
                throw new RuntimeException("当前房间无法开始游戏");
            }
            if (room.getPlayers().size() != 4) {
                throw new RuntimeException("需要4人才能开始游戏");
            }
            boolean allReady = room.getPlayers().stream().allMatch(Player::isReady);
            if (!allReady) {
                throw new RuntimeException("还有玩家未准备");
            }

            List<String> deck = generateDeck();
            Collections.shuffle(deck);
            List<String>[] playerCards = new ArrayList[4];
            for (int i = 0; i < 4; i++) {
                playerCards[i] = new ArrayList<>();
            }
            int cardIndex = 0;
            for (int i = 0; i < 27; i++) {
                for (int j = 0; j < 4; j++) {
                    if (cardIndex < deck.size()) {
                        playerCards[j].add(deck.get(cardIndex++));
                    }
                }
            }

            List<Player> players = room.getPlayers();
            for (int i = 0; i < players.size(); i++) {
                Player player = players.get(i);
                Long userId = player.getUserId();

                GamePushMessage handCardMsg = new GamePushMessage();
                handCardMsg.setType("HAND_CARDS");
                handCardMsg.setRoomId(roomId);
                handCardMsg.setData(playerCards[i]);

                // 推送至玩家专属通道（/user/queue/handCards/{userId}）
                messagingTemplate.convertAndSendToUser(
                        userId.toString(),
                        "/queue/handCards",
                        handCardMsg
                );
            }

            GamePushMessage startMsg = getGamePushMessage(roomId, players);
            messagingTemplate.convertAndSend("/topic/room/" + roomId, startMsg);
            room.setStatus(RoomInfo.RoomStatus.PLAYING);
            stringRedisTemplate.opsForValue().set(roomKey, JSON.toJSONString(room), ROOM_EXPIRE_HOURS, TimeUnit.HOURS);
            return room;
        } finally {
            redisLockUtils.unlock(roomId);
        }
    }

    private static GamePushMessage getGamePushMessage(String roomId, List<Player> players) {
        GamePushMessage startMsg = new GamePushMessage();
        startMsg.setType("GAME_START");
        startMsg.setRoomId(roomId);
        startMsg.setData(new HashMap<String, Object>() {{
            put("status", "PLAYING");
            put("players", players.stream().map(p -> {
                Map<String, Object> playerInfo = new HashMap<>();
                playerInfo.put("userId", p.getUserId());
                playerInfo.put("userName", p.getUserName());
                playerInfo.put("avatar", p.getAvatar());
                playerInfo.put("ready", p.isReady());
                return playerInfo;
            }).collect(Collectors.toList()));
            put("startTime", new Date());
        }});
        return startMsg;
    }

    @Override
    public void endGame(String roomId) {
        String roomKey = ROOM_PREFIX + roomId;
        if (!redisLockUtils.lock(roomId, 5)) {
            throw new RuntimeException("操作太频繁，请稍后重试");
        }

        try {
            String roomStr = stringRedisTemplate.opsForValue().get(roomKey);
            if (roomStr == null) {
                throw new RuntimeException("房间不存在");
            }

            RoomInfo room = JSON.parseObject(roomStr, RoomInfo.class);
            room.setStatus(RoomInfo.RoomStatus.END);
            stringRedisTemplate.opsForValue().set(roomKey, JSON.toJSONString(room), ROOM_EXPIRE_HOURS, TimeUnit.HOURS);
        } finally {
            redisLockUtils.unlock(roomId);
        }
    }

    @Override
    public void updateRoomInfo(String roomId, RoomInfo roomInfo) {
        String roomKey = ROOM_PREFIX + roomId;
        if (!redisLockUtils.lock(roomId, 5)) {
            throw new RuntimeException("操作太频繁，请稍后重试");
        }

        try {
            stringRedisTemplate.opsForValue().set(
                    roomKey,
                    JSON.toJSONString(roomInfo),
                    ROOM_EXPIRE_HOURS,
                    TimeUnit.HOURS
            );
        } finally {
            redisLockUtils.unlock(roomId);
        }
    }

    @Override
    public List<RoomInfo> getAllRooms(Boolean includeFull, Boolean includePlaying) {
        if (includeFull == null) {
            includeFull = true;
        }
        if (includePlaying == null) {
            includePlaying = true;
        }

        Set<String> keys = stringRedisTemplate.keys(ROOM_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return new ArrayList<>();
        }

        List<RoomInfo> allRooms = new ArrayList<>();
        for (String key : keys) {
            String roomStr = stringRedisTemplate.opsForValue().get(key);
            if (roomStr != null) {
                RoomInfo room = JSON.parseObject(roomStr, RoomInfo.class);

                boolean isFull = room.getPlayers().size() >= 4;
                boolean isPlaying = room.getStatus() != RoomInfo.RoomStatus.WAIT;

                if (!includeFull && isFull) {
                    continue;
                }
                if (!includePlaying && isPlaying) {
                    continue;
                }
                allRooms.add(room);
            }
        }
        return allRooms;
    }



    private List<String> generateDeck() {
        List<String> deck = new ArrayList<>();
        String[] suits = {"H", "S", "C", "D"}; // 红桃、黑桃、梅花、方块
        String[] values = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
        for (int deckNum = 0; deckNum < 2; deckNum++) {
            for (String suit : suits) {
                for (String value : values) {
                    deck.add(suit + value);
                }
            }
            // 大小王
            deck.add("BJ");
            deck.add("RJ");
        }
        return deck;
    }
}
