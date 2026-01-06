package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.MessageSendReq;
import com.example.guandan_review.dto.MessageResp;
import com.example.guandan_review.entity.Message;
import reactor.core.publisher.Flux;

import java.util.List;

public interface MessageService extends IService<Message> {
    MessageResp sendMessage(Long userId, MessageSendReq req);
    List<MessageResp> getConversationMessages(Long conversationId, Long userId);
    void deleteByConversationId(Long conversationId);
}
