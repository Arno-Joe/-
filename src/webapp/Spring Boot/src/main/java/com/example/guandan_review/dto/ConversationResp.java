package com.example.guandan_review.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConversationResp {
    private Long id;
    private String conversationName;
    private LocalDateTime lastInteractTime;
    private LocalDateTime createTime;
}
