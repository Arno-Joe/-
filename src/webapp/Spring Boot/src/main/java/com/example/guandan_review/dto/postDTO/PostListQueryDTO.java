package com.example.guandan_review.dto.postDTO;

import lombok.Data;

import java.util.List;

@Data
public class PostListQueryDTO {
    private Integer current ;  // 当前页
    private Integer size ;    // 每页大小
    private String keyword;       // 搜索关键词
    private String postType;      // 帖子类型筛选
    private Long userId;          // 用户ID筛选
    private String sortField;     // 排序字段
    private String sortOrder;     // 排序方向，ASC/DESC
    private List<String> tagNames;
    private Boolean fuzzyTagSearch = false;
}
