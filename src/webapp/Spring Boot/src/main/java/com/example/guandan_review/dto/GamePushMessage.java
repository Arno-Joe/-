package com.example.guandan_review.dto;

import lombok.Data;

@Data
public class GamePushMessage {
    private String type;
    private String roomId;
    private Object data;
}