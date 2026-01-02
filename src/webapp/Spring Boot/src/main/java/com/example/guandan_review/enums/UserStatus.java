package com.example.guandan_review.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserStatus {
    ENABLED("ENABLED", "启用"),
    DISABLED("DISABLED", "禁用");

    private final String code;
    private final String desc;

    public static UserStatus fromString(String status) {
        for (UserStatus value : UserStatus.values()) {
            if (value.code.equals(status)) {
                return value;
            }
        }
        return null;
    }
}