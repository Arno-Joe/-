package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.dto.postDTO.TagCreateReq;
import com.example.guandan_review.entity.Tag;

import java.util.List;

public interface TagService extends IService<Tag> {

    /**
     * 创建标签
     */
    CommonResp<Tag> createTag(TagCreateReq req);

    /**
     * 获取帖子关联的标签
     */
    CommonResp<List<Tag>> getTagsByPostId(Long postId);

    /**
     * 获取热门标签
     */
    CommonResp<List<Tag>> getHotTags(int limit);

    CommonResp<List<Tag>> getAllTags();
}
