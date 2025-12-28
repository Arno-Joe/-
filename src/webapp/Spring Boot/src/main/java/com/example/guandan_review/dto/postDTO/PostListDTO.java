package com.example.guandan_review.dto.postDTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostListDTO {
    private Long id;
    private Long userId;
    private String username;
    private String avatar;
    private String title;
    private String content;
    private String postType; // TEXT, IMAGE, VIDEO, GAME_RECORD, CONVERSATION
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
}
