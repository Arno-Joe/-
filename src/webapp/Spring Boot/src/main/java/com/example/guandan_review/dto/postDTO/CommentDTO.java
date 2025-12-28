package com.example.guandan_review.dto.postDTO;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentDTO {
    private Long id;
    private Long postId;
    private Long userId;
    private String username;
    private String avatar;
    private Long parentId;
    private Long replyToUserId;
    private String replyToUsername;
    private String content;
    private Integer likeCount;
    private Integer isAdopted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<CommentDTO> replies; // 回复列表
}
