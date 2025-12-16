package com.example.guandan_review.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class FileUploadReq {
    MultipartFile file;
    MessageSendReq messageSendReq;
}
