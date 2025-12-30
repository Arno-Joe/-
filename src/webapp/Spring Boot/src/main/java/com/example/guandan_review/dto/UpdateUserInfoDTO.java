package com.example.guandan_review.dto;

import lombok.Data;

@Data
public class UpdateUserInfoDTO {
    private String username;
    private String phone;
    private String email;
    private String avatar;
}
