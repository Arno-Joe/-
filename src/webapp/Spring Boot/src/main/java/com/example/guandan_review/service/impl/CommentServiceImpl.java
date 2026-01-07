package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.dto.postDTO.CommentCreateReq;
import com.example.guandan_review.dto.postDTO.CommentDTO;
import com.example.guandan_review.entity.Comment;
import com.example.guandan_review.entity.Post;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.enums.UserRole;
import com.example.guandan_review.mapper.CommentMapper;
import com.example.guandan_review.mapper.PostMapper;
import com.example.guandan_review.mapper.UserMapper;
import com.example.guandan_review.service.CommentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Comment> createComment(CommentCreateReq req) {
        try {
            Post post = postMapper.selectById(req.getPostId());
            if (post == null) {
                return CommonResp.fail("帖子不存在");
            }

            User user = userMapper.selectById(req.getUserId());
            if (user == null) {
                return CommonResp.fail("用户不存在");
            }

            if (req.getParentId() != null) {
                Comment parentComment = commentMapper.selectById(req.getParentId());
                if (parentComment == null) {
                    return CommonResp.fail("被回复的评论不存在");
                }
            }

            if (req.getReplyToUserId() != null) {
                User replyToUser = userMapper.selectById(req.getReplyToUserId());
                if (replyToUser == null) {
                    return CommonResp.fail("被回复的用户不存在");
                }
            }

            Comment comment = new Comment();
            BeanUtils.copyProperties(req, comment);
            comment.setCreateTime(LocalDateTime.now());
            comment.setUpdateTime(LocalDateTime.now());
            comment.setLikeCount(0);
            comment.setIsAdopted(0);
            comment.setIsDeleted(0);

            commentMapper.insert(comment);

            post.setCommentCount(post.getCommentCount() + 1);
            postMapper.updateById(post);

            return CommonResp.success(comment);
        } catch (Exception e) {
            return CommonResp.fail("创建评论失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> deleteComment(Long commentId, Long userId) {
        try {
            Comment comment = commentMapper.selectById(commentId);
            if (comment == null) {
                return CommonResp.fail("评论不存在");
            }

            if (!comment.getUserId().equals(userId) || userMapper.selectById(userId).getRole().equals(UserRole.ADMIN)) {
                return CommonResp.fail("没有权限删除此评论");
            }

            comment.setIsDeleted(1);
            commentMapper.updateById(comment);

            Post post = postMapper.selectById(comment.getPostId());
            if (post != null) {
                post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
                postMapper.updateById(post);
            }

            return CommonResp.success();
        } catch (Exception e) {
            return CommonResp.fail("删除评论失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<List<CommentDTO>> getCommentsByPostId(Long postId) {
        try {
            List<CommentDTO> comments = commentMapper.selectCommentsByPostId(postId);

            for (CommentDTO comment : comments) {
                List<CommentDTO> replies = commentMapper.selectRepliesByParentId(comment.getId());
                comment.setReplies(replies);
            }

            return CommonResp.success(comments);
        } catch (Exception e) {
            return CommonResp.fail("获取评论列表失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<List<CommentDTO>> getRepliesByParentId(Long parentId) {
        try {
            List<CommentDTO> replies = commentMapper.selectRepliesByParentId(parentId);
            return CommonResp.success(replies);
        } catch (Exception e) {
            return CommonResp.fail("获取评论回复失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<Integer> getCommentCount(Long userId) {
        try {
            Integer count = commentMapper.countByUserId(userId);
            return CommonResp.success(count);
        } catch (Exception e) {
            return CommonResp.fail("获取评论数量失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<Integer> getCommentLikeCount(Long userId) {
        try {
            Integer count = commentMapper.likeCountByUserId(userId);
            return CommonResp.success(count);
        } catch (Exception e) {
            return CommonResp.fail("获取评论数量失败：" + e.getMessage());
        }
    }
}
