package com.example.guandan_review.dto.postDTO;

import com.example.guandan_review.entity.PostAttachment;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostDetailDTO {
    private Long id;
    private Long userId;
    private String username;
    private String avatar;
    private String title;
    private String content;
    private String postType;
    private Long gameRecordId;
    private Long conversationId;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer isTop;
    private Integer isEssence;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<PostAttachment> attachments; // 帖子附件
    private List<String> tags; // 帖子标签
}
