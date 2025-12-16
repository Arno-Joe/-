package com.example.guandan_review.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.example.guandan_review.enums.SourceType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("Input_source")
public class InputSource {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("conversation_id")
    private Long conversationId;

    @TableField("source_type")
    private SourceType sourceType;

    @TableField("original_content")
    private Object originalContent;

    @TableField("parsed_text")
    private String parsedText;

    @TableField("source_name")
    private String sourceName;

    @TableField("sequence")
    private Integer sequence;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted = 0;
}
