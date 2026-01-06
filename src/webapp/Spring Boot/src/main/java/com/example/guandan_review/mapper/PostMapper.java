package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.Post;
import com.example.guandan_review.dto.postDTO.PostListDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostMapper extends BaseMapper<Post> {
    List<PostListDTO> selectPostList(@Param("keyword") String keyword,
                                     @Param("postType") String postType,
                                     @Param("userId") Long userId,
                                     @Param("tagNames") List<String> tagNames,
                                     @Param("tagCount") Integer tagCount,
                                     @Param("fuzzyTagSearch") Boolean fuzzyTagSearch);
    PostListDTO selectPostDetail(@Param("postId") Long postId);
    int incrementViewCount(@Param("postId") Long postId);
    Integer countByUserId(@Param("userId") Long userId);
    List<PostListDTO> selectHotPosts(@Param("limit") int limit);
    List<PostListDTO> selectLatestPosts(@Param("limit") int limit);
    Integer getTotalLikeCountByUserId(@Param("userId") Long userId);
}
