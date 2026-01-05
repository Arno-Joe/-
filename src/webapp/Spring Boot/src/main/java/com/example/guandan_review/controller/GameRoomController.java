package com.example.guandan_review.controller;

import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.entity.RoomInfo;
import com.example.guandan_review.service.GameRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/game/room")
public class GameRoomController {
    @Autowired
    private GameRoomService gameRoomService;

    @PostMapping("/create")
    public CommonResp<String> createRoom(@RequestParam Long userId, @RequestParam String userName,@RequestParam String avatar) {
        String roomId = gameRoomService.createRoom(userId, userName,avatar);
        return CommonResp.success(roomId);
    }

    @PostMapping("/join")
    public CommonResp<Boolean> joinRoom(@RequestParam String roomId, @RequestParam Long userId, @RequestParam String userName, @RequestParam String avatar) {
        boolean success = gameRoomService.joinRoom(roomId, userId, userName,avatar);
        if (success) {
            return CommonResp.success();
        } else {
            return CommonResp.fail("加入房间失败（房间不存在/人数已满/游戏中）");
        }
    }

    @PostMapping("/ready")
    public CommonResp<RoomInfo> updateReady(@RequestParam String roomId, @RequestParam Long userId, @RequestParam boolean isReady) {
        RoomInfo room = gameRoomService.updatePlayerReady(roomId, userId, isReady);
        return CommonResp.success(room);
    }

    @GetMapping("/info")
    public CommonResp<RoomInfo> getRoomInfo(@RequestParam String roomId) {
        RoomInfo room = gameRoomService.getRoomInfo(roomId);
        if (room != null) {
            return CommonResp.success(room);
        } else {
            return CommonResp.fail("房间不存在");
        }
    }

    @PostMapping("/start")
    public CommonResp<RoomInfo> startGame(@RequestParam String roomId) {
        try {
            RoomInfo room = gameRoomService.startGame(roomId);
            return CommonResp.success(room);
        } catch (RuntimeException e) {
            return CommonResp.fail(e.getMessage());
        }
    }

    @PostMapping("/end")
    public CommonResp<Void> endGame(@RequestParam String roomId) {
        gameRoomService.endGame(roomId);
        return CommonResp.success();
    }

    @GetMapping("/list")
    public CommonResp<List<RoomInfo>> getAllRooms(
            @RequestParam(required = false) Boolean includeFull,
            @RequestParam(required = false) Boolean includePlaying) {
        List<RoomInfo> rooms = gameRoomService.getAllRooms(includeFull, includePlaying);
        return CommonResp.success(rooms);
    }
}