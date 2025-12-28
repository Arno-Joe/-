package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.dto.postDTO.LikeReq;
import com.example.guandan_review.entity.*;
import com.example.guandan_review.mapper.*;
import com.example.guandan_review.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LikeServiceImpl extends ServiceImpl<LikeRecordMapper, LikeRecord> implements LikeService {

    @Autowired
    private LikeRecordMapper likeRecordMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<Void> toggleLike(LikeReq req) {
        try {
            if ("POST".equals(req.getTargetType())) {
                Post post = postMapper.selectById(req.getTargetId());
                if (post == null) {
                    return CommonResp.fail("帖子不存在");
                }
            } else if ("COMMENT".equals(req.getTargetType())) {
                Comment comment = commentMapper.selectById(req.getTargetId());
                if (comment == null) {
                    return CommonResp.fail("评论不存在");
                }
            } else {
                return CommonResp.fail("目标类型不支持");
            }

            int existingLike = likeRecordMapper.checkUserLike(req.getUserId(),
                    req.getTargetId(), req.getTargetType());

            if (existingLike > 0) {
                likeRecordMapper.deleteByUserTarget(req.getUserId(),
                        req.getTargetId(), req.getTargetType());

                if ("POST".equals(req.getTargetType())) {
                    Post post = postMapper.selectById(req.getTargetId());
                    post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
                    postMapper.updateById(post);
                } else if ("COMMENT".equals(req.getTargetType())) {
                    Comment comment = commentMapper.selectById(req.getTargetId());
                    comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
                    commentMapper.updateById(comment);
                }
            } else {
                LikeRecord likeRecord = new LikeRecord();
                likeRecord.setUserId(req.getUserId());
                likeRecord.setTargetId(req.getTargetId());
                likeRecord.setTargetType(req.getTargetType());
                likeRecord.setCreateTime(LocalDateTime.now());

                likeRecordMapper.insert(likeRecord);

                if ("POST".equals(req.getTargetType())) {
                    Post post = postMapper.selectById(req.getTargetId());
                    post.setLikeCount(post.getLikeCount() + 1);
                    postMapper.updateById(post);
                } else if ("COMMENT".equals(req.getTargetType())) {
                    Comment comment = commentMapper.selectById(req.getTargetId());
                    comment.setLikeCount(comment.getLikeCount() + 1);
                    commentMapper.updateById(comment);
                }
            }

            return CommonResp.success();
        } catch (Exception e) {
            return CommonResp.fail("操作失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<Boolean> checkUserLike(Long userId, Long targetId, String targetType) {
        try {
            int count = likeRecordMapper.checkUserLike(userId, targetId, targetType);
            return CommonResp.success(count > 0);
        } catch (Exception e) {
            return CommonResp.fail("检查点赞状态失败：" + e.getMessage());
        }
    }
}
