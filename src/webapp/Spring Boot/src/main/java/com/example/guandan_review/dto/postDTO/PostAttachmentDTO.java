package com.example.guandan_review.dto.postDTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostAttachmentDTO {
    private Long id;
    private Long postId;
    private String attachmentType; // IMAGE, VIDEO, FILE
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private String mimeType;
    private LocalDateTime createTime;
}
