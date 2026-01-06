package com.example.guandan_review.controller;

import com.example.guandan_review.dto.*;
import com.example.guandan_review.dto.postDTO.*;
import com.example.guandan_review.entity.*;
import com.example.guandan_review.service.*;
import com.example.guandan_review.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/forum")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private LikeService likeService;

    @Autowired
    private TagService tagService;

    @Autowired
    private PostAttachmentService postAttachmentService;

    @Value("${comment_file.upload.post-attachment-path}")
    private String attachmentUploadPath;

    @Value("${comment_file.post-attachment-access-prefix}")
    private String attachmentAccessPrefix;

    /**
     * 创建帖子
     */
    @PostMapping("/post")
    public CommonResp<Post> createPost(@RequestBody PostCreateReq req) {
        return postService.createPost(req);
    }

    /**
     * 更新帖子
     */
    @PutMapping("/post")
    public CommonResp<Post> updatePost(@RequestBody PostUpdateReq req) {
        return postService.updatePost(req);
    }

    /**
     * 删除帖子
     */
    @DeleteMapping("/post/{postId}")
    public CommonResp<Void> deletePost(@PathVariable Long postId) {
        Long userId = extractUserIdFromToken();
        return postService.deletePost(postId, userId);
    }

    /**
     * 获取帖子详情
     */
    @GetMapping("/post/{postId}")
    public CommonResp<PostDetailDTO> getPostDetail(@PathVariable Long postId) {
        return postService.getPostDetail(postId);
    }

    @GetMapping("/post/count/{userId}")
    public CommonResp<Integer> getPostCount(@PathVariable Long userId) {
        return postService.getPostCount(userId);
    }

    @GetMapping("/post/like-count/{userId}")
    public CommonResp<Integer> getPostLikeCount(@PathVariable Long userId) {
        return postService.getPostLikeCount(userId);
    }

    @GetMapping("/comment/count/{userId}")
    public CommonResp<Integer> getCommentCount(@PathVariable Long userId) {
        return commentService.getCommentCount(userId);
    }

    @GetMapping("/comment/like-count/{userId}")
    public CommonResp<Integer> getCommentLikeCount(@PathVariable Long userId) {
        return commentService.getCommentLikeCount(userId);
    }

    /**
     * 分页查询帖子列表
     */
    @GetMapping("/posts")
    public CommonResp<PageResultDTO<PostListDTO>> getPostList(PostListQueryDTO query) {
        return postService.getPostList(query);
    }

    /**
     * 获取热门帖子
     */
    @GetMapping("/posts/hot")
    public CommonResp<List<PostListDTO>> getHotPosts(@RequestParam(defaultValue = "10") int limit) {
        return postService.getHotPosts(limit);
    }

    /**
     * 获取最新帖子
     */
    @GetMapping("/posts/latest")
    public CommonResp<List<PostListDTO>> getLatestPosts(@RequestParam(defaultValue = "10") int limit) {
        return postService.getLatestPosts(limit);
    }

    /**
     * 创建评论
     */
    @PostMapping("/comment")
    public CommonResp<Comment> createComment(@RequestBody CommentCreateReq req) {
        Long userId = extractUserIdFromToken();
        req.setUserId(userId);
        return commentService.createComment(req);
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/comment/{commentId}")
    public CommonResp<Void> deleteComment(@PathVariable Long commentId) {
        Long userId = extractUserIdFromToken();
        return commentService.deleteComment(commentId, userId);
    }

    /**
     * 获取帖子评论列表
     */
    @GetMapping("/comments/post/{postId}")
    public CommonResp<List<CommentDTO>> getCommentsByPostId(@PathVariable Long postId) {
        return commentService.getCommentsByPostId(postId);
    }

    /**
     * 获取评论回复列表
     */
    @GetMapping("/comments/replies/{parentId}")
    public CommonResp<List<CommentDTO>> getRepliesByParentId(@PathVariable Long parentId) {
        return commentService.getRepliesByParentId(parentId);
    }

    /**
     * 点赞/取消点赞
     */
    @PostMapping("/like")
    public CommonResp<Void> toggleLike(@RequestBody LikeReq req) {
        Long userId = extractUserIdFromToken();
        req.setUserId(userId);
        return likeService.toggleLike(req);
    }

    /**
     * 检查是否已点赞
     */
    @GetMapping("/like/check")
    public CommonResp<Boolean> checkUserLike(@RequestParam Long targetId,
                                             @RequestParam String targetType) {
        Long userId = extractUserIdFromToken();
        return likeService.checkUserLike(userId, targetId, targetType);
    }

    /**
     * 创建标签
     */
    @PostMapping("/tag")
    public CommonResp<Tag> createTag(@RequestBody TagCreateReq req) {
        return tagService.createTag(req);
    }

    /**
     * 获取帖子关联的标签
     */
    @GetMapping("/tags/post/{postId}")
    public CommonResp<List<Tag>> getTagsByPostId(@PathVariable Long postId) {
        return tagService.getTagsByPostId(postId);
    }

    /**
     * 获取热门标签
     */
    @GetMapping("/tags/hot")
    public CommonResp<List<Tag>> getHotTags(@RequestParam(defaultValue = "10") int limit) {
        return tagService.getHotTags(limit);
    }

    @GetMapping("/tags")
    public CommonResp<List<Tag>> getAllTags() {
        return tagService.getAllTags();
    }

    /**
     * 上传帖子附件
     */
    @PostMapping("/attachment/{postId}")
    public CommonResp<PostAttachment> uploadPostAttachment(@PathVariable Long postId,
                                                           @RequestParam("file") MultipartFile file) {
        Long userId = extractUserIdFromToken();
        return postAttachmentService.uploadAttachment(postId, file, userId);
    }

    /**
     * 批量上传帖子附件
     */
    @PostMapping("/attachments/{postId}")
    public CommonResp<List<PostAttachment>> batchUploadPostAttachments(@PathVariable Long postId,
                                                                       @RequestParam("files") MultipartFile[] files) {
        Long userId = extractUserIdFromToken();
        return postAttachmentService.batchUploadAttachments(postId, files, userId);
    }

    /**
     * 获取帖子附件列表
     */
    @GetMapping("/attachments/post/{postId}")
    public CommonResp<List<PostAttachment>> getAttachmentsByPostId(@PathVariable Long postId) {
        return postAttachmentService.getAttachmentsByPostId(postId);
    }

    /**
     * 下载帖子附件
     */
    @GetMapping("/attachment/download/{attachmentId}")
    public ResponseEntity<Resource> downloadPostAttachment(@PathVariable Long attachmentId) {
        try {
            PostAttachment attachment = postAttachmentService.getById(attachmentId);

            if (attachment == null) {
                return ResponseEntity.notFound().build();
            }

            String filePath = attachment.getFileUrl().replace(attachmentAccessPrefix, "");
            Path path = Paths.get(attachmentUploadPath, filePath);
            UrlResource resource = new UrlResource(path.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
                if (attachment.getMimeType() != null) {
                    contentType = attachment.getMimeType();
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + attachment.getFileName() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/attachment/preview/{attachmentId}")
    public ResponseEntity<Resource> previewPostAttachment(@PathVariable Long attachmentId) {
        try {
            PostAttachment attachment = postAttachmentService.getById(attachmentId);

            if (attachment == null) {
                return ResponseEntity.notFound().build();
            }

            String filePath = attachment.getFileUrl().replace(attachmentAccessPrefix, "");
            Path path = Paths.get(attachmentUploadPath, filePath);
            UrlResource resource = new UrlResource(path.toUri());

            if (resource.exists() && resource.isReadable()) {
                String contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
                if (attachment.getMimeType() != null) {
                    contentType = attachment.getMimeType();
                }

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "inline; filename=\"" + attachment.getFileName() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 删除附件
     */
    @DeleteMapping("/attachment/{attachmentId}")
    public CommonResp<Void> deleteAttachment(@PathVariable Long attachmentId) {
        Long userId = extractUserIdFromToken();
        return postAttachmentService.deleteAttachment(attachmentId, userId);
    }

    /**
     * 从token中提取用户ID
     */
    private Long extractUserIdFromToken() {
        return UserContext.getUserId();
    }
}
