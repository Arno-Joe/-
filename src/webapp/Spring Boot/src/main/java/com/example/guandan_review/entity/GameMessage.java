package com.example.guandan_review.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.Date;

@Data
@AllArgsConstructor
public class GameMessage {
    private String msgType;
    private String content;
    private String roomId;
    private Date sendTime = new Date();
    private Object data;

    public GameMessage(String type,String content, String roomId, Object data) {
        this.msgType = type;
        this.content = content;
        this.roomId = roomId;
        this.data = data;
    }
}