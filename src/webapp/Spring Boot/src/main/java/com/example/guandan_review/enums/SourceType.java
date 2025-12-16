package com.example.guandan_review.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SourceType {
    TEXT("TEXT", "文字输入"),
    FILE("FILE", "文件上传"),
    GAME("GAME", "手打牌局");

    private final String code;
    private final String desc;
}