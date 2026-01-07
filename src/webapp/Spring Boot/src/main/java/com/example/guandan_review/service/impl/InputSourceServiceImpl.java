package com.example.guandan_review.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.entity.Conversation;
import com.example.guandan_review.entity.InputSource;
import com.example.guandan_review.entity.Message;
import com.example.guandan_review.enums.OperationResult;
import com.example.guandan_review.enums.SenderType;
import com.example.guandan_review.enums.SourceType;
import com.example.guandan_review.mapper.ConversationMapper;
import com.example.guandan_review.mapper.InputSourceMapper;
import com.example.guandan_review.mapper.MessageMapper;
import com.example.guandan_review.service.InputSourceService;
import com.example.guandan_review.service.OperationLogService;
import com.example.guandan_review.util.GuandanJsonParser;
import com.example.guandan_review.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import com.example.guandan_review.util.FileNameEncodeUtils;

@Service
public class InputSourceServiceImpl extends ServiceImpl<InputSourceMapper, InputSource> implements InputSourceService {
    @Autowired
    private InputSourceMapper inputSourceMapper;
    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private ConversationMapper conversationMapper;
    @Autowired
    private OperationLogService operationLogService;

    @Value("${file.allowed-types}")
    private String[] allowedTypes;

    @Value("${file.max-size}")
    private Integer maxSizeMB;

    @Value("${model.api-url}")
    private String modelApiUrl;

    @Autowired
    private RestTemplate restTemplate;

    public void createInputSource(Integer maxSeq, Long conversationId, SourceType sourceType, Object originalContent, String parsedText, String sourceName, String content) {
        InputSource inputSource = new InputSource();
        inputSource.setConversationId(conversationId);
        inputSource.setSourceType(sourceType);
        inputSource.setOriginalContent(originalContent);
        inputSource.setParsedText(parsedText);
        inputSource.setSourceName(sourceName);
        inputSource.setSequence(maxSeq);
        inputSource.setIsDeleted(0);

        inputSourceMapper.insert(inputSource);

        Message userMessage = new Message();
        userMessage.setConversationId(conversationId);
        userMessage.setSenderType(SenderType.USER);
        userMessage.setContent(content==null ? "": content);
        userMessage.setSequence(maxSeq);
        userMessage.setSendTime(LocalDateTime.now());
        userMessage.setInputSourceId(inputSource.getId());
        messageMapper.insert(userMessage);
    }

    private Message createModelMessage(Integer userSeq, MessageSendReq msgReq, String modelReply) {
        Integer modelSeq = userSeq + 1;
        Message modelMessage = new Message();
        modelMessage.setConversationId(msgReq.getConversationId());
        modelMessage.setSenderType(SenderType.MODEL);
        modelMessage.setContent(modelReply);
        modelMessage.setSequence(modelSeq);
        modelMessage.setSendTime(LocalDateTime.now());
        messageMapper.insert(modelMessage);

        Conversation conversation = new Conversation();
        conversation.setId(msgReq.getConversationId());
        conversation.setLastInteractTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);

        return modelMessage;
    }

    public CommonResp<MessageResp> dealFileUpload(
            String uploadPath,
            String fileAccessPrefix,
            FileUploadReq req) {
        try {
            MultipartFile file = req.getFile();
            if (file.isEmpty()) {
                return CommonResp.fail("文件不能为空");
            }
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            if (!Arrays.asList(allowedTypes).contains(suffix.toLowerCase())) {
                return CommonResp.fail("仅支持" + String.join(",", allowedTypes) + "文件");
            }
            long maxSizeBytes = maxSizeMB * 1024 * 1024;
            if (file.getSize() > maxSizeBytes) {
                return CommonResp.fail("文件大小不能超过" + maxSizeMB + "MB");
            }
            String newFileName = UUID.randomUUID().toString() + suffix;
            File destFile = new File(uploadPath + newFileName);
            if (!destFile.getParentFile().exists()) {
                destFile.getParentFile().mkdirs();
            }
            file.transferTo(destFile);
            String fileAccessUrl = fileAccessPrefix + newFileName;

            MessageSendReq msgReq=req.getMessageSendReq();
            String parsedText = parseFileContent(destFile,msgReq.getContent());
            Integer maxSeq = messageMapper.findMaxSequenceByConversationId(msgReq.getConversationId());
            Integer userSeq = (maxSeq == null || maxSeq < 0) ? 0 : maxSeq + 1;
            createInputSource(userSeq, msgReq.getConversationId(), SourceType.FILE, fileAccessUrl, parsedText, originalFilename, msgReq.getContent());
            msgReq.setContent(parsedText);
            String modelReply = callModelApiByRestTemplate(msgReq);
            if (modelReply == null || modelReply.isEmpty()) {
                operationLogService.recordOperationLog(UserContext.getUserId(),
                        msgReq.getConversationId(), "FILE_MESSAGE_SEND", "用户发送文件消息，但模型调用失败", "未知", OperationResult.FAIL);
                return CommonResp.fail("模型调用失败");
            }
            Message modelMsg=createModelMessage(userSeq, msgReq, modelReply);

            MessageResp resp = new MessageResp();
            resp.setId(modelMsg.getId());
            resp.setSenderType(modelMsg.getSenderType());
            resp.setContent(modelMsg.getContent());
            resp.setSequence(modelMsg.getSequence());
            resp.setSendTime(modelMsg.getSendTime());
            Long id = UserContext.getUserId();
            operationLogService.recordOperationLog(id,
                    msgReq.getConversationId(), "FILE_MESSAGE_SEND", "用户发送文件消息", "未知", OperationResult.SUCCESS);
            return CommonResp.success(resp);
        } catch (IOException e) {
            return CommonResp.fail("文件上传失败：" + e.getMessage());
        }
    }

    public ResponseEntity<Resource> previewFile(Long inputSourceId,String fileAccessPrefix, String uploadPath) throws MalformedURLException {
        InputSource inputSource = getById(inputSourceId);
        if (inputSource == null) {
            throw new RuntimeException("文件不存在");
        }
        String filePath = inputSource.getOriginalContent().toString();
        String actualFilePath = filePath.replace(fileAccessPrefix, "");
        Path path = Paths.get(uploadPath, actualFilePath);
        UrlResource resource = new UrlResource(path.toUri());
        String type = getFileType(inputSource.getSourceName());
        if (resource.exists()) {
            String encodedDisposition = FileNameEncodeUtils.encodeDisposition("inline", inputSource.getSourceName());
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(type))
                    .header(HttpHeaders.CONTENT_DISPOSITION, encodedDisposition)
                    .body(resource);
        } else {
            throw new RuntimeException("文件不存在");
        }
    }

    public ResponseEntity<Resource> downloadFile(Long inputSourceId,String fileAccessPrefix, String uploadPath) throws IOException{
        InputSource inputSource = getById(inputSourceId);
        if (inputSource == null) {
            throw new RuntimeException("文件不存在");
        }
        String filePath = inputSource.getOriginalContent().toString();
        String actualFilePath = filePath.replace(fileAccessPrefix, "");
        Path path = Paths.get(uploadPath, actualFilePath);
        UrlResource resource = new UrlResource(path.toUri());
        if (resource.exists()) {
            String encodedDisposition = FileNameEncodeUtils.encodeDisposition("attachment", inputSource.getSourceName());
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, encodedDisposition)
                    .body(resource);
        } else {
            throw new RuntimeException("文件不存在");
        }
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

    private String parseFileContent(File file, String content) {
        if (file.getName().endsWith(".txt")) {
            try (FileReader reader = new FileReader(file);
                 BufferedReader br = new BufferedReader(reader)) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                String fileContent = sb.toString().trim();
                return content == null ? fileContent : (content + "\n" + fileContent);
            } catch (IOException e) {
                return "文件解析失败：" + e.getMessage();
            }
        } else if (file.getName().endsWith(".json")) {
            try (FileReader reader = new FileReader(file);
                 BufferedReader br = new BufferedReader(reader)) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                String jsonContent = sb.toString().trim();
                if (isSpecialGuandanJson(jsonContent)) {
                    String parsedContent = GuandanJsonParser.parseGuandanJson(jsonContent);
                    return content == null ? parsedContent : (content + "\n" + parsedContent);
                } else {
                    return content == null ? jsonContent : (content + "\n" + jsonContent);
                }
            } catch (IOException e) {
                return "JSON文件解析失败：" + e.getMessage();
            }
        } else {
            return "非文本文件";
        }
    }

    private boolean isSpecialGuandanJson(String jsonContent) {
        try {
            com.alibaba.fastjson2.JSONObject jsonObject = com.alibaba.fastjson2.JSON.parseObject(jsonContent);
            String dataType = jsonObject.getString("__dataType");
            String format = jsonObject.getString("__format");

            return "guandan_match_data".equals(dataType) && "special_guandan_format".equals(format);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByConversationId(Long conversationId) {
        LambdaUpdateWrapper<InputSource> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(InputSource::getConversationId, conversationId)
                .set(InputSource::getIsDeleted, 1);
        baseMapper.update(null, updateWrapper);
    }

    private String getFileType(String sourceName) {
        if (sourceName != null && sourceName.contains(".")) {
            int lastDotIndex = sourceName.lastIndexOf(".");
            String extension = sourceName.substring(lastDotIndex + 1).toLowerCase();
            switch (extension) {
                case "txt":
                    return "text/plain";
                case "json":
                    return "application/json";
                case "pdf":
                    return "application/pdf";
                case "jpg":
                case "jpeg":
                    return "image/jpeg";
                case "png":
                    return "image/png";
                default:
                    return "application/octet-stream";
            }
        }
        return "application/octet-stream";
    }
}
