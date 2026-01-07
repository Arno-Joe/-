package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.PostAttachment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PostAttachmentMapper extends BaseMapper<PostAttachment> {
    @Select("SELECT * FROM PostAttachment WHERE post_id = #{postId} AND is_deleted = 0 ORDER BY create_time ASC")
    List<PostAttachment> selectByPostId(@Param("postId") Long postId);

    @Select("UPDATE PostAttachment SET is_deleted = 1 WHERE post_id = #{postId}")
    Integer deleteByPostId(@Param("postId") Long postId);
}
