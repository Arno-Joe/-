package com.example.guandan_review.dto;

import lombok.Data;

@Data
public class MessageStreamResp {
    private String chatId;
    private String chunk;
    private String fullResponse;
    private String status;
    private String error;

    private Long messageId;
    private Integer sequence;
}
