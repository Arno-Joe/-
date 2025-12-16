package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.entity.Conversation;
import com.example.guandan_review.mapper.ConversationMapper;
import com.example.guandan_review.service.ConversationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConversationServiceImpl extends ServiceImpl<ConversationMapper, Conversation> implements ConversationService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Conversation createConversation(Long userId, String conversationName) {
        Conversation conversation = new Conversation();
        conversation.setUserId(userId);
        conversation.setConversationName(conversationName);
        conversation.setLastInteractTime(LocalDateTime.now());
        baseMapper.insert(conversation);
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
        return removeById(conversationId);
    }
}