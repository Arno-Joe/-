package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.*;
import com.example.guandan_review.dto.postDTO.*;
import com.example.guandan_review.entity.Post;

import java.util.List;

public interface PostService extends IService<Post> {
    /**
     * 创建帖子
     */
    CommonResp<Post> createPost(PostCreateReq req);

    /**
     * 更新帖子
     */
    CommonResp<Post> updatePost(PostUpdateReq req);

    /**
     * 删除帖子
     */
    CommonResp<Void> deletePost(Long postId, Long userId);

    /**
     * 获取帖子详情
     */
    CommonResp<PostDetailDTO> getPostDetail(Long postId);

    /**
     * 分页查询帖子列表
     */
    CommonResp<PageResultDTO<PostListDTO>> getPostList(PostListQueryDTO query);

    /**
     * 查询热门帖子
     */
    CommonResp<List<PostListDTO>> getHotPosts(int limit);

    /**
     * 查询最新帖子
     */
    CommonResp<List<PostListDTO>> getLatestPosts(int limit);

    /**
     * 增加帖子浏览数
     */
    void incrementViewCount(Long postId);
    CommonResp<Integer> getPostCount(Long userId);
    CommonResp<Integer> getPostLikeCount(Long userId);
}
