package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.entity.OperationLog;
import com.example.guandan_review.dto.LogListDTO;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
    List<OperationLog> selectOperationLogPage(@Param("logListDTO") LogListDTO logListDTO,
                                              @Param("offset") int offset,
                                              @Param("size") int size);

    long selectOperationLogPageCount(@Param("logListDTO") LogListDTO logListDTO);
}


