package com.example.guandan_review.dto.postDTO;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostAttachmentCreateReq {
    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    private String attachmentType; // IMAGE, VIDEO, FILE

    private String fileUrl;

    private String fileName;

    private Long fileSize;

    private String mimeType;
}
