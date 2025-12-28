package com.example.guandan_review.dto.postDTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TagDTO {
    private Long id;
    private String tagName;
    private String description;
    private Integer postCount;
    private LocalDateTime createTime;
}
