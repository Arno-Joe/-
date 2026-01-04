package com.example.guandan_review.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.MessageSendReq;
import com.example.guandan_review.dto.MessageResp;
import com.example.guandan_review.entity.Conversation;
import com.example.guandan_review.entity.Message;
import com.example.guandan_review.enums.OperationResult;
import com.example.guandan_review.enums.SenderType;
import com.example.guandan_review.mapper.ConversationMapper;
import com.example.guandan_review.mapper.MessageMapper;
import com.example.guandan_review.service.InputSourceService;
import com.example.guandan_review.service.MessageService;
import com.example.guandan_review.service.OperationLogService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final ConversationMapper conversationMapper;
    @Resource
    private RestTemplate restTemplate;

    @Resource
    private InputSourceService inputSourceService;

    @Value("${model.api-url}")
    private String modelApiUrl;

    public MessageServiceImpl(ConversationMapper conversationMapper) {
        this.conversationMapper = conversationMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageResp sendMessage(Long userId, MessageSendReq req) {
        if (!conversationMapper.existsByUserIdAndConversationId(userId, req.getConversationId())) {
            throw new RuntimeException("无权限操作该对话");
        }

        Integer maxSeq = baseMapper.findMaxSequenceByConversationId(req.getConversationId());
        Integer userSeq = (maxSeq == null || maxSeq < 0) ? 0 : maxSeq + 1;

        Message userMessage = new Message();
        userMessage.setConversationId(req.getConversationId());
        userMessage.setSenderType(SenderType.USER);
        userMessage.setContent(req.getContent());
        userMessage.setSequence(userSeq);
        userMessage.setSendTime(LocalDateTime.now());
        userMessage.setInputSourceId(null);
        baseMapper.insert(userMessage);

        String modelReply = callModelApiByRestTemplate(req);

        Integer modelSeq = userSeq + 1;
        Message modelMessage = new Message();
        modelMessage.setConversationId(req.getConversationId());
        modelMessage.setSenderType(SenderType.MODEL);
        modelMessage.setContent(modelReply);
        modelMessage.setSequence(modelSeq);
        modelMessage.setSendTime(LocalDateTime.now());
        baseMapper.insert(modelMessage);

        Conversation conversation = new Conversation();
        conversation.setId(req.getConversationId());
        conversation.setLastInteractTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);

        MessageResp resp = new MessageResp();
        resp.setId(modelMessage.getId());
        resp.setSenderType(modelMessage.getSenderType());
        resp.setContent(modelMessage.getContent());
        resp.setSequence(modelMessage.getSequence());
        resp.setSendTime(modelMessage.getSendTime());
        return resp;
    }

    private String callModelApiByRestTemplate(MessageSendReq req) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("chat_id", req.getConversationId().toString());
            paramMap.put("query", req.getContent());
            paramMap.put("history", req.getHistory() == null ? List.of() : req.getHistory());

            HttpEntity<String> requestEntity = new HttpEntity<>(
                    JSON.toJSONString(paramMap),
                    headers
            );

            String responseStr = restTemplate.postForObject(
                    modelApiUrl,
                    requestEntity,
                    String.class
            );

            Map<String, Object> responseMap = JSON.parseObject(responseStr, Map.class);
            if (responseMap.get("response") == null) {
                throw new RuntimeException("模型接口返回异常：" + responseStr);
            }
            return responseMap.get("response").toString();

        } catch (Exception e) {
            throw new RuntimeException("模型 API 调用失败：" + e.getMessage());
        }
    }

    @Override
    public List<MessageResp> getConversationMessages(Long conversationId, Long userId) {
        if (!conversationMapper.existsByUserIdAndConversationId(userId, conversationId)) {
            throw new RuntimeException("无权限查看该对话消息");
        }
        return baseMapper.findByConversationIdWithInputSource(conversationId).stream()
                .map(message -> {
                    MessageResp resp = new MessageResp();
                    resp.setId(message.getId());
                    resp.setSenderType(message.getSenderType());
                    resp.setContent(message.getContent());
                    resp.setSequence(message.getSequence());
                    resp.setSendTime(message.getSendTime());

                    if (message.getInputSourceId() != null && message.getFileName() != null) {
                        resp.setIsFileMessage(true);
                        resp.setInputSourceId(message.getInputSourceId());
                        resp.setFileName(message.getFileName());
                        resp.setFileUrl(message.getFileUrl());
                        String fileName = message.getFileName();
                        if (fileName != null && fileName.contains(".")) {
                            resp.setFileType(fileName.substring(fileName.lastIndexOf(".") + 1));
                        }
                    }
                    return resp;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByConversationId(Long conversationId) {
        LambdaUpdateWrapper<Message> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Message::getConversationId, conversationId)
                .set(Message::getIsDeleted, 1);
        baseMapper.update(null, updateWrapper);
    }
}