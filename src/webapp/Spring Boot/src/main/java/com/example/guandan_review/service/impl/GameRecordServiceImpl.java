package com.example.guandan_review.service.impl;

import com.example.guandan_review.entity.GameRecord;
import com.example.guandan_review.entity.UserGameRecord;
import com.example.guandan_review.mapper.GameRecordMapper;
import com.example.guandan_review.mapper.UserGameRecordMapper;
import com.example.guandan_review.service.GameRecordService;
import com.example.guandan_review.dto.UserGameStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class GameRecordServiceImpl implements GameRecordService {

    @Autowired
    private GameRecordMapper gameRecordMapper;

    @Autowired
    private UserGameRecordMapper userGameRecordMapper;

    @Override
    @Transactional
    public Long saveGameRecord(GameRecord gameRecord, List<UserGameRecord> userGameRecords) {
        // 保存游戏记录
        gameRecordMapper.insert(gameRecord);

        // 批量保存用户游戏记录
        for (UserGameRecord userGameRecord : userGameRecords) {
            userGameRecord.setGameRecordId(gameRecord.getId());
            userGameRecordMapper.insert(userGameRecord);
        }

        return gameRecord.getId();
    }

    @Override
    public List<GameRecord> getGameRecordsByRoomId(String roomId) {
        return gameRecordMapper.findByRoomIdAndNotDeleted(roomId);
    }

    @Override
    public List<UserGameRecord> getUserGameRecordsByUserId(Long userId) {
        return userGameRecordMapper.findByUserIdAndNotDeleted(userId);
    }

    @Override
    public List<GameRecord> getGameRecordsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return gameRecordMapper.findByTimeRangeAndNotDeleted(startTime, endTime);
    }

    @Override
    public List<GameRecord> getRecentGameRecords(int limit) {
        return gameRecordMapper.findRecentRecords(limit);
    }

    @Override
    public List<UserGameRecord> getUserGameRecordsByGameRecordId(Long gameRecordId) {
        return userGameRecordMapper.findByGameRecordIdAndNotDeleted(gameRecordId);
    }

    @Override
    public List<UserGameRecord> getUserGameRecordsByUserIdAndTimeRange(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        return userGameRecordMapper.findByUserIdAndTimeRange(userId, startTime, endTime);
    }

    @Override
    public UserGameStats getUserStats(Long userId) {
        List<UserGameRecord> records = userGameRecordMapper.findByUserIdAndNotDeleted(userId);

        if (records.isEmpty()) {
            return new UserGameStats(0, 0, 0,0, 0);
        }

        int totalGames = records.size();
        int wins = 0;
        int totalScore = 0;
        int firstPlace = 0;

        for (UserGameRecord record : records) {
            totalScore += record.getScoreChange();
            if (record.getFinalRank() == 1) {
                wins++;
                firstPlace++;
            }
        }
        double winRate = (double) wins / totalGames * 100;
        return new UserGameStats(totalGames, wins,totalScore,(int) winRate, firstPlace);
    }
}
