package com.example.guandan_review.dto;

import lombok.Data;

@Data
public class NewPasswordDTO {
    private Long userId;
    private String oldPassword;
    private String newPassword;
    private String confirmPassword;
    private String code;
    private String email;
}
