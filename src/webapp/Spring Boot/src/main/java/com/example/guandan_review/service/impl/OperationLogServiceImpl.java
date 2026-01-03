package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.LogListDTO;
import com.example.guandan_review.entity.OperationLog;
import com.example.guandan_review.enums.OperationResult;
import com.example.guandan_review.mapper.OperationLogMapper;
import com.example.guandan_review.service.OperationLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog>
        implements OperationLogService {

    @Override
    public IPage<OperationLog> getLogList(Page<OperationLog> page, LogListDTO logListDTO) {
        return this.baseMapper.selectOperationLogPage(page, logListDTO);
    }

    @Override
    public boolean recordOperationLog(Long userId, Long conversationId, String operationType,
                                      String operationDetail, String operationIp,
                                      OperationResult operationResult) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setConversationId(conversationId);
        log.setOperationType(operationType);
        log.setOperationDetail(operationDetail);
        log.setOperationIp(operationIp);
        log.setOperationResult(operationResult);
        log.setOperationTime(LocalDateTime.now());

        return this.save(log);
    }
}
