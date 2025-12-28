package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.entity.Post;
import com.example.guandan_review.entity.PostAttachment;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.mapper.PostAttachmentMapper;
import com.example.guandan_review.mapper.PostMapper;
import com.example.guandan_review.mapper.UserMapper;
import com.example.guandan_review.service.PostAttachmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class PostAttachmentServiceImpl extends ServiceImpl<PostAttachmentMapper, PostAttachment> implements PostAttachmentService {

    @Autowired
    private PostAttachmentMapper postAttachmentMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserMapper userMapper;

    @Value("${comment_file.upload.post-attachment-path}")
    private String attachmentUploadPath;

    @Value("${comment_file.post-attachment-access-prefix}")
    private String attachmentAccessPrefix;

    @Value("${comment_file.allowed-types}")
    private String[] allowedTypes;

    @Value("${comment_file.max-size}")
    private Integer maxSizeMB;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<PostAttachment> uploadAttachment(Long postId, MultipartFile file, Long userId) {
        try {
            Post post = postMapper.selectById(postId);
            if (post == null) {
                return CommonResp.fail("帖子不存在");
            }

            if (!post.getUserId().equals(userId)) {
                User user = userMapper.selectById(userId);
                if (user == null || !user.getRole().name().equals("ADMIN")) {
                    return CommonResp.fail("没有权限上传附件到此帖子");
                }
            }

            CommonResp<String> validation = validateFile(file);
            if (!validation.getCode().equals(200)) {
                return CommonResp.fail(validation.getMsg());
            }

            String originalFilename = file.getOriginalFilename();
            String fileExtension = null;
            if (originalFilename != null) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFileName = UUID.randomUUID() + fileExtension;

            File uploadDir = new File(attachmentUploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            File destFile = new File(attachmentUploadPath + newFileName);
            file.transferTo(destFile);

            String fileAccessUrl = attachmentAccessPrefix + newFileName;

            PostAttachment attachment = new PostAttachment();
            attachment.setPostId(postId);
            attachment.setAttachmentType(determineAttachmentType(fileExtension));
            attachment.setFileUrl(fileAccessUrl);
            attachment.setFileName(originalFilename);
            attachment.setFileSize(file.getSize());
            attachment.setMimeType(file.getContentType());
            attachment.setCreateTime(LocalDateTime.now());
            attachment.setIsDeleted(0);

            postAttachmentMapper.insert(attachment);

            return CommonResp.success(attachment);
        } catch (IOException e) {
            return CommonResp.fail("文件上传失败：" + e.getMessage());
        } catch (Exception e) {
            return CommonResp.fail("上传附件失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<List<PostAttachment>> batchUploadAttachments(Long postId, MultipartFile[] files, Long userId) {
        try {
            List<PostAttachment> attachments = new ArrayList<>();

            for (MultipartFile file : files) {
                CommonResp<PostAttachment> result = uploadAttachment(postId, file, userId);
                if (result.getCode().equals(200)) {
                    attachments.add(result.getData());
                } else {
                    return CommonResp.fail("批量上传失败：" + result.getMsg());
                }
            }

            return CommonResp.success(attachments);
        } catch (Exception e) {
            return CommonResp.fail("批量上传附件失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<List<PostAttachment>> getAttachmentsByPostId(Long postId) {
        try {
            List<PostAttachment> attachments = postAttachmentMapper.selectByPostId(postId);
            return CommonResp.success(attachments);
        } catch (Exception e) {
            return CommonResp.fail("获取附件列表失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> deleteAttachment(Long attachmentId, Long userId) {
        try {
            PostAttachment attachment = postAttachmentMapper.selectById(attachmentId);
            if (attachment == null) {
                return CommonResp.fail("附件不存在");
            }

            Post post = postMapper.selectById(attachment.getPostId());
            if (post == null) {
                return CommonResp.fail("附件对应的帖子不存在");
            }

            if (!post.getUserId().equals(userId)) {
                User user = userMapper.selectById(userId);
                if (user == null || !user.getRole().name().equals("ADMIN")) {
                    return CommonResp.fail("没有权限删除此附件");
                }
            }

            attachment.setIsDeleted(1);
            postAttachmentMapper.updateById(attachment);

            String filePath = attachment.getFileUrl().replace(attachmentAccessPrefix, "");
            File file = new File(attachmentUploadPath + filePath);
            if (file.exists()) {
                file.delete();
            }

            return CommonResp.success();
        } catch (Exception e) {
            return CommonResp.fail("删除附件失败：" + e.getMessage());
        }
    }

    private CommonResp<String> validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            return CommonResp.fail("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));

        if (!Arrays.asList(allowedTypes).contains(suffix.toLowerCase())) {
            return CommonResp.fail("仅支持" + String.join(",", allowedTypes) + "文件");
        }

        long maxSizeBytes = maxSizeMB * 1024 * 1024L;
        if (file.getSize() > maxSizeBytes) {
            return CommonResp.fail("文件大小不能超过" + maxSizeMB + "MB");
        }

        return CommonResp.success();
    }

    private String determineAttachmentType(String fileExtension) {
        String extension = fileExtension.toLowerCase();
        if (extension.equals(".jpg") || extension.equals(".jpeg") || extension.equals(".png") ||
                extension.equals(".gif") || extension.equals(".bmp")) {
            return "IMAGE";
        } else if (extension.equals(".mp4") || extension.equals(".avi") ||
                extension.equals(".mov") || extension.equals(".wmv")) {
            return "VIDEO";
        } else {
            return "FILE";
        }
    }
}
