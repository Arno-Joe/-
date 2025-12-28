package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.UserListDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.mapper.AdminMapper;
import com.example.guandan_review.service.AdminService;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, User> implements AdminService {

    @Override
    public IPage<UserInfoDTO> getUserList(UserListDTO userListDTO) {
        Page<UserInfoDTO> page = new Page<>(userListDTO.getCurrent(), userListDTO.getSize());
        return this.baseMapper.selectUserList(page, userListDTO.getKeyword(), userListDTO.getStatus());
    }
}
