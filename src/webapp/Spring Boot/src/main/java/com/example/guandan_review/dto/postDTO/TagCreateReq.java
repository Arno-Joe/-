package com.example.guandan_review.dto.postDTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TagCreateReq {
    @NotBlank(message = "标签名不能为空")
    private String tagName;

    private String description;
}
