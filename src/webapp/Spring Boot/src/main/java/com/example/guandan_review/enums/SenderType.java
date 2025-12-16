package com.example.guandan_review.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SenderType {
    USER("USER", "用户"),
    MODEL("MODEL", "大模型"),
    SYSTEM("SYSTEM", "系统");

    private final String code;
    private final String desc;
}