package com.example.guandan_review.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("GameRecord")
public class GameRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("room_id")
    private String roomId;

    @TableField("game_mode")
    private String gameMode;

    @TableField("winner_team")
    private String winnerTeam;

    @TableField("game_result")
    private String gameResult;

    @TableField("game_duration")
    private Integer gameDuration;

    @TableField("game_data")
    private String gameData;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted = 0;
}
