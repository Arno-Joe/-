package com.example.guandan_review.controller;

import com.example.guandan_review.entity.GameMessage;
import com.example.guandan_review.dto.GameOperationReq;
import com.example.guandan_review.service.GameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GameController {
    @Autowired
    private GameService guandanGameService;

    /**
     * 处理玩家操作（准备/出牌等）
     * 前端发送地址：/app/game/operation/{roomId}
     * 广播地址：/topic/game/{roomId}
     */
    @MessageMapping("/game/operation/{roomId}")
    @SendTo("/topic/game/{roomId}")
    public GameMessage handleGameOperation(
            @DestinationVariable String roomId,
            GameOperationReq req
    ) {
        String opType = req.getOpType();
        Long userId = req.getUserId();
        Object data = req.getData();

        return switch (opType) {
            case "PLAY_CARD" -> guandanGameService.handlePlayCard(roomId, userId, (List<String>) data);
            case "PASS" -> guandanGameService.handlePassCard(roomId, userId);
            case "READY" -> new GameMessage("TIP", userId + "已准备", roomId, null);
            case "CANCEL_READY" -> new GameMessage("TIP", userId + "取消准备", roomId, null);
            case "LEAD_OUT" -> new GameMessage("TIP", userId + "领出牌", roomId, null);
            case "CONTRIBUTE_CARD" -> new GameMessage("TIP", userId + "进贡", roomId, data);
            case "RETURN_CARD" -> new GameMessage("TIP", userId + "还牌", roomId, data);
            default -> new GameMessage("TIP", "未知操作：" + opType, roomId, null);
        };
    }
}
