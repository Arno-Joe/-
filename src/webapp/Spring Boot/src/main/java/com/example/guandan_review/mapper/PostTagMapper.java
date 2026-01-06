package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.PostTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PostTagMapper extends BaseMapper<PostTag> {

    @Select("DELETE FROM PostTag WHERE post_id = #{postId}")
    Integer deleteByPostId(@Param("postId") Long postId);

    @Select("DELETE FROM PostTag WHERE tag_id = #{tagId}")
    Integer deleteByTagId(@Param("tagId") Long tagId);

    @Select("SELECT COUNT(*) FROM PostTag pt " +
            "INNER JOIN Post p ON pt.post_id = p.id " +
            "WHERE pt.tag_id = #{tagId} AND p.is_deleted = 0 AND p.status = 'NORMAL'")
    int countPostsByTagId(@Param("tagId") Long tagId);
}
