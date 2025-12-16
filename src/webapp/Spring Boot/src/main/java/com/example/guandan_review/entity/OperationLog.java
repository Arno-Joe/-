package com.example.guandan_review.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.guandan_review.enums.OperationResult;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("Operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("conversation_id")
    private Long conversationId;

    @TableField("operation_type")
    private String operationType;

    @TableField("operation_detail")
    private String operationDetail;

    @TableField("operation_ip")
    private String operationIp;

    @TableField("operation_result")
    private OperationResult operationResult;

    @TableField("operation_time")
    private LocalDateTime operationTime;
}