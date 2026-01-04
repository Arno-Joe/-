package com.example.guandan_review.controller;

import com.example.guandan_review.dto.ConversationCreateReq;
import com.example.guandan_review.dto.MessageSendReq;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.dto.ConversationResp;
import com.example.guandan_review.dto.MessageResp;
import com.example.guandan_review.entity.Conversation;
import com.example.guandan_review.service.ConversationService;
import com.example.guandan_review.service.MessageService;
import com.example.guandan_review.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/conver")
@RequiredArgsConstructor
public class ConversationController {
    private final ConversationService conversationService;
    private final MessageService messageService;

    @PostMapping
    public CommonResp<ConversationResp> createConversation(@Valid @RequestBody ConversationCreateReq req) {
        Long userId = UserContext.getUserId();
        Conversation conversation = conversationService.createConversation(userId, req.getConversationName());
        ConversationResp resp = new ConversationResp();
        resp.setId(conversation.getId());
        resp.setConversationName(conversation.getConversationName());
        resp.setLastInteractTime(conversation.getLastInteractTime());
        resp.setCreateTime(conversation.getCreateTime());
        return CommonResp.success(resp);
    }

    @GetMapping("/list")
    public CommonResp<List<ConversationResp>> getUserConversations() {
        Long userId = UserContext.getUserId();
        List<Conversation> conversations = conversationService.getUserConversations(userId);
        List<ConversationResp> respList = conversations.stream()
                .map(conversation -> {
                    ConversationResp resp = new ConversationResp();
                    resp.setId(conversation.getId());
                    resp.setConversationName(conversation.getConversationName());
                    resp.setLastInteractTime(conversation.getLastInteractTime());
                    resp.setCreateTime(conversation.getCreateTime());
                    return resp;
                })
                .collect(Collectors.toList());
        return CommonResp.success(respList);
    }

    @DeleteMapping("/{conversationId}")
    public CommonResp<Void> deleteConversation(@PathVariable Long conversationId) {
        Long userId = UserContext.getUserId();
        boolean success = conversationService.deleteConversation(userId, conversationId);
        return success ? CommonResp.success() : CommonResp.fail("删除失败");
    }

    @PutMapping("/{conversationId}/name")
    public CommonResp<Void> changeConversationName(@PathVariable Long conversationId, @RequestParam String newName) {
        Long userId = UserContext.getUserId();
        conversationService.changeConversationName(userId, conversationId, newName);
        return CommonResp.success();
    }

    @PostMapping("/message/send")
    public CommonResp<MessageResp> sendMessage(@Valid @RequestBody MessageSendReq req) {
        Long userId = UserContext.getUserId();
        MessageResp resp = messageService.sendMessage(userId, req);
        return CommonResp.success(resp);
    }

    @GetMapping("/{conversationId}/messages")
    public CommonResp<List<MessageResp>> getConversationMessages(@PathVariable Long conversationId) {
        Long userId = UserContext.getUserId();
        List<MessageResp> respList = messageService.getConversationMessages(conversationId, userId);
        return CommonResp.success(respList);
    }
}
