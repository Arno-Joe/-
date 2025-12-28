package com.example.guandan_review.util;

import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

public class FileNameEncodeUtils {
    public static String encodeDisposition(String dispositionType, String originalFileName) {
        String encodedFileName = UriUtils.encode(originalFileName, StandardCharsets.UTF_8);
        return String.format("%s; filename=\"%s\"; filename*=UTF-8''%s",
                dispositionType, encodedFileName, encodedFileName);
    }
}
