package com.example.guandan_review.controller;

import com.example.guandan_review.dto.*;
import com.example.guandan_review.service.InputSourceService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
            @Valid @RequestBody FileUploadReq req) {
        return inputSourceService.dealFileUpload(uploadPath, fileAccessPrefix, req);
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
