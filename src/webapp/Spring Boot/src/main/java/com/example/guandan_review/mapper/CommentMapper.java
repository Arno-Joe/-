package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.Comment;
import com.example.guandan_review.dto.postDTO.CommentDTO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("<script>" +
            "SELECT c.*, u.username, u.avatar FROM Comment c " +
            "LEFT JOIN User u ON c.user_id = u.id " +
            "WHERE c.post_id = #{postId} AND c.is_deleted = 0 " +
            "AND (c.parent_id IS NULL OR c.parent_id = 0) " +
            "ORDER BY c.create_time ASC " +
            "</script>")
    List<CommentDTO> selectCommentsByPostId(@Param("postId") Long postId);

    @Select("SELECT c.*, u.username, u.avatar FROM Comment c " +
            "LEFT JOIN User u ON c.user_id = u.id " +
            "WHERE c.parent_id = #{parentId} AND c.is_deleted = 0 " +
            "ORDER BY c.create_time ASC")
    List<CommentDTO> selectRepliesByParentId(@Param("parentId") Long parentId);

    @Select("SELECT COUNT(*) FROM Comment WHERE post_id = #{postId} AND is_deleted = 0")
    int countByPostId(@Param("postId") Long postId);

    @Select("SELECT COUNT(*) FROM Comment WHERE user_id = #{userId} AND is_deleted = 0")
    Integer countByUserId(@Param("userId") Long userId);

    @Select("SELECT COALESCE(SUM(like_count), 0) FROM Comment WHERE user_id = #{userId} AND is_deleted = 0")
    Integer likeCountByUserId(@Param("parentId") Long userId);
}
