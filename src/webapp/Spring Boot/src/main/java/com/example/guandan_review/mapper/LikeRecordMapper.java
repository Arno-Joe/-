package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.LikeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LikeRecordMapper extends BaseMapper<LikeRecord> {

    @Select("SELECT COUNT(*) FROM LikeRecord WHERE user_id = #{userId} AND target_id = #{targetId} AND target_type = #{targetType}")
    int checkUserLike(@Param("userId") Long userId,
                      @Param("targetId") Long targetId,
                      @Param("targetType") String targetType);

    @Select("DELETE FROM LikeRecord WHERE user_id = #{userId} AND target_id = #{targetId} AND target_type = #{targetType}")
    Integer deleteByUserTarget(@Param("userId") Long userId,
                           @Param("targetId") Long targetId,
                           @Param("targetType") String targetType);
}
