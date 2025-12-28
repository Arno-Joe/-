package com.example.guandan_review.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("Post")
public class Post {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("title")
    private String title;

    @TableField("content")
    private String content;

    @TableField("post_type")
    private String postType = "TEXT"; // TEXT, IMAGE, VIDEO, GAME_RECORD, CONVERSATION

    @TableField("game_record_id")
    private Long gameRecordId;

    @TableField("conversation_id")
    private Long conversationId;

    @TableField("view_count")
    private Integer viewCount = 0;

    @TableField("like_count")
    private Integer likeCount = 0;

    @TableField("comment_count")
    private Integer commentCount = 0;

    @TableField("is_top")
    private Integer isTop = 0;

    @TableField("is_essence")
    private Integer isEssence = 0;

    @TableField("status")
    private String status = "NORMAL";

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted = 0;
}
