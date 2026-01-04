package com.example.guandan_review.service;

import com.example.guandan_review.entity.RoomInfo;

import java.util.List;

public interface GameRoomService {
    String createRoom(Long userId, String userName,String avatar);
    boolean joinRoom(String roomId, Long userId, String userName, String avatar);
    RoomInfo updatePlayerReady(String roomId, Long userId, boolean isReady);
    RoomInfo getRoomInfo(String roomId);
    RoomInfo startGame(String roomId);
    void endGame(String roomId);
    void updateRoomInfo(String roomId, RoomInfo roomInfo);
    List<RoomInfo> getAllRooms(Boolean includeFull, Boolean includePlaying);
}
