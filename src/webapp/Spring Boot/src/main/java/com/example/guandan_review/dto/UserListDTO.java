package com.example.guandan_review.dto;

import lombok.Data;

@Data
public class UserListDTO {
    private Integer current = 1;  // 当前页
    private Integer size = 10;    // 每页大小
    private String keyword;       // 搜索关键词
    private Integer status;       // 用户状态筛选
}