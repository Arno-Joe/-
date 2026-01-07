package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.InputSource;
import com.example.guandan_review.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface InputSourceMapper extends BaseMapper<InputSource> {
    @Select("SELECT * FROM Message WHERE conversation_id = #{conversationId} AND sender_type = 'MODEL' ORDER BY send_time DESC LIMIT 1")
    Message findLatestModelMessage(Long conversationId);
}