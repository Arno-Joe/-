package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.OperationLog;
import com.example.guandan_review.dto.LogListDTO;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
    IPage<OperationLog> selectOperationLogPage(Page<OperationLog> page, LogListDTO logListDTO);
}
