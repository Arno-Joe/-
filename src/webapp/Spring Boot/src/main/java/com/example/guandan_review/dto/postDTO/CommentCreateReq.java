package com.example.guandan_review.dto.postDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentCreateReq {
    @NotNull(message = "帖子ID不能为空")
    private Long postId;
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    @NotBlank(message = "评论内容不能为空")
    private String content;
    private Long parentId; // 父评论ID
    private Long replyToUserId; // 回复的用户ID
}
