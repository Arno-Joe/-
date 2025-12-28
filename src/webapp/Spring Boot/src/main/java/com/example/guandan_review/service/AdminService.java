package com.example.guandan_review.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.UserListDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;

public interface AdminService extends IService<User> {
    IPage<UserInfoDTO> getUserList(UserListDTO userListDTO);
}