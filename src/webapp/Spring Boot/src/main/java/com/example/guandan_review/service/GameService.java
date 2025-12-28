package com.example.guandan_review.service;

import com.example.guandan_review.entity.GameMessage;
import com.example.guandan_review.entity.RoomInfo;

import java.util.List;

public interface GameService {
    GameMessage handlePlayCard(String roomId, Long userId, List<String> playCards);
    GameMessage handlePassCard(String roomId, Long userId);
}
