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
import java.util.List;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog>
        implements OperationLogService {

    @Override
    public IPage<OperationLog> getLogList(Page<OperationLog> page, LogListDTO logListDTO) {
        int offset = (int) ((page.getCurrent() - 1) * page.getSize());
        List<OperationLog> records = this.baseMapper.selectOperationLogPage(logListDTO, offset, (int) page.getSize());

        long total = this.baseMapper.selectOperationLogPageCount(logListDTO);

        page.setRecords(records);
        page.setTotal(total);
        page.setPages((int) Math.ceil((double) total / page.getSize()));

        return page;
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
