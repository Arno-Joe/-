package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import org.apache.ibatis.annotations.Param;

public interface AdminMapper extends BaseMapper<User> {
    IPage<UserInfoDTO> selectUserList(Page<UserInfoDTO> page,
                                      @Param("keyword") String keyword,
                                      @Param("status") Integer status);
}
