package com.example.guandan_review.dto.postDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class PostUpdateReq {
    @NotNull(message = "帖子ID不能为空")
    private Long id;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;

    private List<String> tags; // 标签列表

    private List<String> attachmentUrls; // 附件URL列表
}
