package com.example.guandan_review.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建对话请求
 */
@Data
public class ConversationCreateReq {
    @NotBlank(message = "对话名称不能为空")
    private String conversationName;
}