package com.example.guandan_review.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.example.guandan_review.enums.SenderType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("Message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("conversation_id")
    private Long conversationId;

    @TableField("input_source_id")
    private Long inputSourceId;

    @TableField("sender_type")
    private SenderType senderType;

    @TableField("content")
    private String content;

    @TableField("sequence")
    private Integer sequence;

    @TableField("send_time")
    private LocalDateTime sendTime;

    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted = 0;

    @TableField(exist = false)
    private String fileName;

    @TableField(exist = false)
    private String fileUrl;
}
