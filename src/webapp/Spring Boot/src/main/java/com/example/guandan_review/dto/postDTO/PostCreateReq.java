package com.example.guandan_review.dto.postDTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class PostCreateReq {
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    @NotBlank(message = "标题不能为空")
    private String title;
    private String content;
    private String postType = "TEXT"; // TEXT, IMAGE, VIDEO, GAME_RECORD, CONVERSATION
    private Long gameRecordId; // 关联对局记录ID
    private Long conversationId; // 关联对话ID
    private List<String> tags; // 标签列表
    private List<String> attachmentUrls; // 附件URL列表
}
