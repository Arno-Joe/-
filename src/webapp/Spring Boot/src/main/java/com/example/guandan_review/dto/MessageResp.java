package com.example.guandan_review.dto;

import com.example.guandan_review.enums.SenderType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageResp {
    private Long id;
    private SenderType senderType;
    private String content;
    private Integer sequence;
    private LocalDateTime sendTime;

    private Boolean isFileMessage = false;
    private Long inputSourceId;
    private String fileName;
    private String fileUrl;
    private String fileType;
}