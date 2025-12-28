package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.dto.postDTO.LikeReq;
import com.example.guandan_review.entity.LikeRecord;

public interface LikeService extends IService<LikeRecord> {

    /**
     * 点赞/取消点赞
     */
    CommonResp<Void> toggleLike(LikeReq req);

    /**
     * 检查是否已点赞
     */
    CommonResp<Boolean> checkUserLike(Long userId, Long targetId, String targetType);
}
