package com.example.guandan_review.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.UserListDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.enums.UserStatus;

public interface AdminService extends IService<User> {
    IPage<UserInfoDTO> getUserList(UserListDTO userListDTO);
    boolean deleteUser(Long userId);
    boolean banUser(Long userId, UserStatus status);
    boolean resetPassword(Long userId, String newPassword);
}