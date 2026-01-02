package com.example.guandan_review.dto;

import lombok.Data;

@Data
public class LogListDTO {
    private String operationType;    // 操作类型
    private String keyword;          // 搜索关键词
    private String startTime;        // 开始时间
    private String endTime;          // 结束时间
    private String operationResult;  // 操作结果
    private Long userId;             // 用户ID
}
