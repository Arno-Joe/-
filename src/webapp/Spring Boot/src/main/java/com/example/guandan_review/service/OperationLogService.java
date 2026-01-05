package com.example.guandan_review.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.LogListDTO;
import com.example.guandan_review.entity.OperationLog;
import com.example.guandan_review.enums.OperationResult;

public interface OperationLogService extends IService<OperationLog> {
    IPage<OperationLog> getLogList(Page<OperationLog> page, LogListDTO logListDTO);
    boolean recordOperationLog(Long userId, Long conversationId, String operationType,
                               String operationDetail, String operationIp,
                               OperationResult operationResult);
}
