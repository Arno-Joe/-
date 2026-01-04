package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.dto.postDTO.TagCreateReq;
import com.example.guandan_review.entity.Tag;
import com.example.guandan_review.mapper.TagMapper;
import com.example.guandan_review.service.TagService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Override
    public CommonResp<Tag> createTag(TagCreateReq req) {
        try {
            Tag existingTag = tagMapper.selectByTagName(req.getTagName());
            if (existingTag != null) {
                return CommonResp.fail("标签已存在");
            }

            Tag tag = new Tag();
            BeanUtils.copyProperties(req, tag);
            tag.setCreateTime(LocalDateTime.now());
            tag.setIsDeleted(0);
            tag.setPostCount(0);

            tagMapper.insert(tag);

            return CommonResp.success(tag);
        } catch (Exception e) {
            return CommonResp.fail("创建标签失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<List<Tag>> getTagsByPostId(Long postId) {
        try {
            List<Tag> tags = tagMapper.selectByPostId(postId);
            return CommonResp.success(tags);
        } catch (Exception e) {
            return CommonResp.fail("获取帖子标签失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<List<Tag>> getHotTags(int limit) {
        try {
            List<Tag> hotTags = baseMapper.selectList(
                    new LambdaQueryWrapper<Tag>()
                            .eq(Tag::getIsDeleted, 0)
                            .orderByDesc(Tag::getPostCount)
                            .last("LIMIT " + limit)
            );
            return CommonResp.success(hotTags);
        } catch (Exception e) {
            return CommonResp.fail("获取热门标签失败：" + e.getMessage());
        }
    }

    @Override
    public CommonResp<List<Tag>> getAllTags() {
        try {
            List<Tag> allTags = baseMapper.selectList(
                    new LambdaQueryWrapper<Tag>()
                            .eq(Tag::getIsDeleted, 0)
                            .orderByDesc(Tag::getPostCount)
            );
            return CommonResp.success(allTags);
        } catch (Exception e) {
            return CommonResp.fail("获取所有标签失败：" + e.getMessage());
        }
    }
}
