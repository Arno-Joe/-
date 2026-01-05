package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.entity.Conversation;
import com.example.guandan_review.enums.OperationResult;
import com.example.guandan_review.mapper.ConversationMapper;
import com.example.guandan_review.service.ConversationService;
import com.example.guandan_review.service.InputSourceService;
import com.example.guandan_review.service.MessageService;
import com.example.guandan_review.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConversationServiceImpl extends ServiceImpl<ConversationMapper, Conversation> implements ConversationService {

    @Autowired
    private MessageService messageService;
    @Autowired
    private InputSourceService inputSourceService;
    @Autowired
    private OperationLogService operationLogService;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Conversation createConversation(Long userId, String conversationName) {
        Conversation conversation = new Conversation();
        conversation.setUserId(userId);
        conversation.setConversationName(conversationName);
        conversation.setLastInteractTime(LocalDateTime.now());
        baseMapper.insert(conversation);
        operationLogService.recordOperationLog(userId, conversation.getId(), "创建对话",
                "创建对话：" + conversationName, "未知", OperationResult.SUCCESS);
        return conversation;
    }

    @Override
    public List<Conversation> getUserConversations(Long userId) {
        return baseMapper.findByUserIdAndNotDeleted(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteConversation(Long userId, Long conversationId) {
        if (!baseMapper.existsByUserIdAndConversationId(userId, conversationId)) {
            throw new RuntimeException("无权限删除该对话");
        }
        messageService.deleteByConversationId(conversationId);
        inputSourceService.deleteByConversationId(conversationId);
        operationLogService.recordOperationLog(userId, conversationId, "删除对话",
                "删除对话：" + conversationId, "未知", OperationResult.SUCCESS);
        return removeById(conversationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeConversationName(Long userId, Long conversationId, String newName) {
        if (!baseMapper.existsByUserIdAndConversationId(userId, conversationId)) {
            throw new RuntimeException("无权限修改该对话");
        }
        Conversation conversation = new Conversation();
        conversation.setId(conversationId);
        conversation.setConversationName(newName);
        baseMapper.updateById(conversation);
        operationLogService.recordOperationLog(userId, conversationId, "修改对话名称",
                "修改对话名称：" + conversationId + "->" + newName, "未知", OperationResult.SUCCESS);
    }
}