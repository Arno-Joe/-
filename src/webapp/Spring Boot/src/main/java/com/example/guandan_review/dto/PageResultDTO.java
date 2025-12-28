package com.example.guandan_review.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageResultDTO<T> {
    private List<T> records;
    private Long total;
    private Integer current;
    private Integer size;
    private Integer pages;
}
