package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.dto.FileUploadReq;
import com.example.guandan_review.dto.MessageResp;
import com.example.guandan_review.entity.InputSource;
import com.example.guandan_review.enums.SourceType;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.net.MalformedURLException;

public interface InputSourceService extends IService<InputSource> {
    public void createInputSource(Integer maxSeq, Long conversationId, SourceType sourceType, Object originalContent, String parsedText, String sourceName,String content);
    public CommonResp<MessageResp> dealFileUpload(String uploadPath, String fileAccessPrefix, FileUploadReq req);
    public ResponseEntity<Resource> previewFile(Long inputSourceId, String fileAccessPrefix, String uploadPath) throws MalformedURLException;
    public ResponseEntity<Resource> downloadFile(Long inputSourceId,String fileAccessPrefix, String uploadPath) throws IOException;
    void deleteByConversationId(Long conversationId);
}
