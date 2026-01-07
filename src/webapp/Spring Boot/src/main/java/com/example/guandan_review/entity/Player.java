package com.example.guandan_review.entity;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Player {
    private Long userId;
    private String userName;
    private boolean isReady;
    private String avatar;
    private int playCount;
    private List<String> handCards = new ArrayList<>();
}