package com.example.guandan_review.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("UserGameRecord")
public class UserGameRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("game_record_id")
    private Long gameRecordId;

    @TableField("team_id")
    private String teamId;

    @TableField("player_name")
    private String playerName;

    @TableField("final_rank")
    private Integer finalRank;

    @TableField("score_change")
    private Integer scoreChange;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted = 0;
}
