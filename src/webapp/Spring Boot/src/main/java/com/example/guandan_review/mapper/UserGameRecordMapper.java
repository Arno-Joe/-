package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.guandan_review.entity.UserGameRecord;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserGameRecordMapper extends BaseMapper<UserGameRecord> {

    default List<UserGameRecord> findByUserIdAndNotDeleted(Long userId) {
        return selectList(new LambdaQueryWrapper<UserGameRecord>()
                .eq(UserGameRecord::getUserId, userId)
                .eq(UserGameRecord::getIsDeleted, 0)
                .orderByDesc(UserGameRecord::getCreateTime));
    }

    default List<UserGameRecord> findByGameRecordIdAndNotDeleted(Long gameRecordId) {
        return selectList(new LambdaQueryWrapper<UserGameRecord>()
                .eq(UserGameRecord::getGameRecordId, gameRecordId)
                .eq(UserGameRecord::getIsDeleted, 0)
                .orderByAsc(UserGameRecord::getFinalRank));
    }

    default List<UserGameRecord> findByUserIdAndTimeRange(Long userId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime) {
        return selectList(new LambdaQueryWrapper<UserGameRecord>()
                .eq(UserGameRecord::getUserId, userId)
                .ge(UserGameRecord::getCreateTime, startTime)
                .le(UserGameRecord::getCreateTime, endTime)
                .eq(UserGameRecord::getIsDeleted, 0)
                .orderByDesc(UserGameRecord::getCreateTime));
    }
}
