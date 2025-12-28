package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.entity.PostAttachment;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PostAttachmentService extends IService<PostAttachment> {
    /**
     * 上传帖子附件
     */
    CommonResp<PostAttachment> uploadAttachment(Long postId, MultipartFile file, Long userId);

    /**
     * 批量上传帖子附件
     */
    CommonResp<List<PostAttachment>> batchUploadAttachments(Long postId, MultipartFile[] files, Long userId);

    /**
     * 根据帖子ID获取附件列表
     */
    CommonResp<List<PostAttachment>> getAttachmentsByPostId(Long postId);

    /**
     * 删除附件
     */
    CommonResp<Void> deleteAttachment(Long attachmentId, Long userId);
}
