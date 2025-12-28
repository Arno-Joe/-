package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.guandan_review.entity.GameRecord;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface GameRecordMapper extends BaseMapper<GameRecord> {

    default List<GameRecord> findByRoomIdAndNotDeleted(String roomId) {
        return selectList(new LambdaQueryWrapper<GameRecord>()
                .eq(GameRecord::getRoomId, roomId)
                .eq(GameRecord::getIsDeleted, 0)
                .orderByDesc(GameRecord::getCreateTime));
    }

    default List<GameRecord> findByTimeRangeAndNotDeleted(LocalDateTime startTime, LocalDateTime endTime) {
        return selectList(new LambdaQueryWrapper<GameRecord>()
                .ge(GameRecord::getCreateTime, startTime)
                .le(GameRecord::getCreateTime, endTime)
                .eq(GameRecord::getIsDeleted, 0)
                .orderByDesc(GameRecord::getCreateTime));
    }

    default List<GameRecord> findRecentRecords(int limit) {
        return selectList(new LambdaQueryWrapper<GameRecord>()
                .eq(GameRecord::getIsDeleted, 0)
                .orderByDesc(GameRecord::getCreateTime)
                .last("LIMIT " + limit));
    }
}
