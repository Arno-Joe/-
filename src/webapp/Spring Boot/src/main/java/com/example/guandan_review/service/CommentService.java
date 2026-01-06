package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.dto.postDTO.CommentCreateReq;
import com.example.guandan_review.dto.postDTO.CommentDTO;
import com.example.guandan_review.entity.Comment;

import java.util.List;

public interface CommentService extends IService<Comment> {

    /**
     * 创建评论
     */
    CommonResp<Comment> createComment(CommentCreateReq req);

    /**
     * 删除评论
     */
    CommonResp<Void> deleteComment(Long commentId, Long userId);

    /**
     * 获取帖子评论列表
     */
    CommonResp<List<CommentDTO>> getCommentsByPostId(Long postId);

    /**
     * 获取评论回复列表
     */
    CommonResp<List<CommentDTO>> getRepliesByParentId(Long parentId);

    CommonResp<Integer> getCommentCount(Long userId);
    CommonResp<Integer> getCommentLikeCount(Long userId);
}
