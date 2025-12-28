package com.example.guandan_review.dto;

import lombok.Data;

@Data
public class GameOperationReq {
    private String roomId;
    private Long userId;
    private String opType;
    private Object data;
}