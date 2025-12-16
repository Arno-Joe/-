package com.example.guandan_review.dto;

import lombok.Data;

@Data
public class FileUploadResp {
    private String fileUrl;
    private Long inputSourceId;
    private String sourceName;
    private String parsedText;
}
