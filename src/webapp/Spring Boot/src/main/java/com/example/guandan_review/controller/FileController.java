package com.example.guandan_review.controller;

import com.alibaba.fastjson2.JSON;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.entity.InputSource;
import com.example.guandan_review.service.InputSourceService;
import com.example.guandan_review.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.IOException;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {
    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.access-prefix}")
    private String fileAccessPrefix;

    private final InputSourceService inputSourceService;

    @PostMapping("/upload")
    public CommonResp<MessageResp> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("messageSendReq") String messageSendReqJson) {
        try {
            MessageSendReq messageSendReq = JSON.parseObject(messageSendReqJson, MessageSendReq.class);

            FileUploadReq req = new FileUploadReq();
            req.setFile(file);
            req.setMessageSendReq(messageSendReq);

            return inputSourceService.dealFileUpload(uploadPath, fileAccessPrefix, req);
        } catch (Exception e) {
            return CommonResp.fail("文件上传失败：" + e.getMessage());
        }
    }

    @GetMapping("/preview/{inputSourceId}")
    public ResponseEntity<org.springframework.core.io.Resource> previewFile(@PathVariable Long inputSourceId) throws IOException {
        return inputSourceService.previewFile(inputSourceId, fileAccessPrefix, uploadPath);
    }

    @GetMapping("/download/{inputSourceId}")
    public ResponseEntity<org.springframework.core.io.Resource> downloadFile(@PathVariable Long inputSourceId) throws IOException {
        return inputSourceService.downloadFile(inputSourceId, fileAccessPrefix, uploadPath);
    }
}
