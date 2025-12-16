package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.InputSource;
import com.example.guandan_review.entity.Message;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InputSourceMapper extends BaseMapper<InputSource> {
}