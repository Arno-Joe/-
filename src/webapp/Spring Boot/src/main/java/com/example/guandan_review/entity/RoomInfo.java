package com.example.guandan_review.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class RoomInfo {
    private String roomId;
    private Long ownerId;
    private List<Player> players = new ArrayList<>();
    private RoomStatus status = RoomStatus.WAIT;
    private List<String> bottomCards = new ArrayList<>();
    private List<GameMessage> operationLogs = new ArrayList<>();

    private Integer currentPlayerIndex = -1;
    private List<String> lastPlayedCards;
    private LocalDateTime gameStartTime;
    private int roundNumber = 0;

    public enum RoomStatus {
        WAIT, PLAYING, END
    }
}