package com.example.guandan_review.dto;

import com.example.guandan_review.enums.SourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class MessageSendReq {
    @NotNull(message = "对话ID不能为空")
    private Long conversationId;

    @NotBlank(message = "消息内容不能为空")
    private String content;

    private SourceType sourceType;

    private Object originalContent;

    private String parsedText;

    private String sourceName;

    private List<HistoryMsg> history;

    @Data
    public static class HistoryMsg {
        private String role;
        private String content;
    }
}