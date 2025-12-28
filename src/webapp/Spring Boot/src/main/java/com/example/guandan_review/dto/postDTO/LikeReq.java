package com.example.guandan_review.dto.postDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LikeReq {
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "目标ID不能为空")
    private Long targetId;

    @NotBlank(message = "目标类型不能为空")
    private String targetType; // POST, COMMENT
}
