package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {

    @Select("SELECT * FROM Tag WHERE id IN " +
            "(SELECT tag_id FROM PostTag WHERE post_id = #{postId} AND is_deleted = 0) " +
            "AND is_deleted = 0")
    List<Tag> selectByPostId(@Param("postId") Long postId);

    @Select("SELECT * FROM Tag WHERE tag_name = #{tagName} AND is_deleted = 0")
    Tag selectByTagName(@Param("tagName") String tagName);
}
