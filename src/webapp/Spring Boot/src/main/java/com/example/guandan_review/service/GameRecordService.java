package com.example.guandan_review.service;

import com.example.guandan_review.dto.UserGameStats;
import com.example.guandan_review.entity.GameRecord;
import com.example.guandan_review.entity.UserGameRecord;

import java.time.LocalDateTime;
import java.util.List;

public interface GameRecordService {
    Long saveGameRecord(GameRecord gameRecord, List<UserGameRecord> userGameRecords);
    List<GameRecord> getGameRecordsByRoomId(String roomId);
    List<UserGameRecord> getUserGameRecordsByUserId(Long userId);
    List<GameRecord> getGameRecordsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    List<GameRecord> getRecentGameRecords(int limit);
    List<UserGameRecord> getUserGameRecordsByGameRecordId(Long gameRecordId);
    UserGameStats getUserStats(Long userId);
    List<UserGameRecord> getUserGameRecordsByUserIdAndTimeRange(Long userId, LocalDateTime startTime, LocalDateTime endTime);
}
