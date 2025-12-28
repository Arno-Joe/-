package com.example.guandan_review.controller;

import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.dto.UserGameStats;
import com.example.guandan_review.entity.GameRecord;
import com.example.guandan_review.entity.UserGameRecord;
import com.example.guandan_review.service.GameRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/game/record")
public class GameRecordController {

    @Autowired
    private GameRecordService gameRecordService;

    /**
     * 根据房间ID查询游戏记录
     */
    @GetMapping("/by-room/{roomId}")
    public CommonResp<List<GameRecord>> getGameRecordsByRoomId(@PathVariable String roomId) {
        List<GameRecord> records = gameRecordService.getGameRecordsByRoomId(roomId);
        return CommonResp.success(records);
    }

    /**
     * 根据用户ID查询用户游戏记录
     */
    @GetMapping("/by-user/{userId}")
    public CommonResp<List<UserGameRecord>> getUserGameRecordsByUserId(@PathVariable Long userId) {
        List<UserGameRecord> records = gameRecordService.getUserGameRecordsByUserId(userId);
        return CommonResp.success(records);
    }

    /**
     * 根据时间范围查询游戏记录
     */
    @GetMapping("/by-time-range")
    public CommonResp<List<GameRecord>> getGameRecordsByTimeRange(
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        List<GameRecord> records = gameRecordService.getGameRecordsByTimeRange(startTime, endTime);
        return CommonResp.success(records);
    }

    /**
     * 获取最近的游戏记录
     */
    @GetMapping("/recent/{limit}")
    public CommonResp<List<GameRecord>> getRecentGameRecords(@PathVariable int limit) {
        List<GameRecord> records = gameRecordService.getRecentGameRecords(limit);
        return CommonResp.success(records);
    }

    /**
     * 根据游戏记录ID获取用户游戏记录
     */
    @GetMapping("/user-records/{gameRecordId}")
    public CommonResp<List<UserGameRecord>> getUserGameRecordsByGameRecordId(@PathVariable Long gameRecordId) {
        List<UserGameRecord> records = gameRecordService.getUserGameRecordsByGameRecordId(gameRecordId);
        return CommonResp.success(records);
    }

    /**
     * 根据用户ID和时间范围查询用户游戏记录
     */
    @GetMapping("/by-user-time")
    public CommonResp<List<UserGameRecord>> getUserGameRecordsByUserIdAndTimeRange(
            @RequestParam Long userId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        List<UserGameRecord> records = gameRecordService.getUserGameRecordsByUserIdAndTimeRange(userId, startTime, endTime);
        return CommonResp.success(records);
    }

    /**
     * 获取用户统计数据
     */
    @GetMapping("/stats/{userId}")
    public CommonResp<UserGameStats> getUserStats(@PathVariable Long userId) {
        UserGameStats stats = gameRecordService.getUserStats(userId);
        return CommonResp.success(stats);
    }
}
