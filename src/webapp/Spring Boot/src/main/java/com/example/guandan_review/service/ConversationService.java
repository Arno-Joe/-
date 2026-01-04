package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.entity.Conversation;

import java.util.List;

public interface ConversationService extends IService<Conversation> {
    Conversation createConversation(Long userId, String conversationName);
    List<Conversation> getUserConversations(Long userId);
    boolean deleteConversation(Long userId, Long conversationId);
    void changeConversationName(Long userId, Long conversationId, String newName);
}
