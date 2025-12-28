package com.example.guandan_review.dto;

import com.example.guandan_review.enums.UserRole;
import com.example.guandan_review.enums.UserStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserInfoDTO {
    private Long id;
    private String username;
    private String phone;
    private String email;
    private UserRole role;
    private String avatar;
    private UserStatus status;
    private LocalDateTime createTime;
    private LocalDateTime lastLoginTime;
    private LocalDateTime updateTime;
}
