package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.UserListDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.enums.UserStatus;
import com.example.guandan_review.mapper.AdminMapper;
import com.example.guandan_review.service.AdminService;
import com.example.guandan_review.util.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, User> implements AdminService {

    @Override
    public IPage<UserInfoDTO> getUserList(UserListDTO userListDTO) {
        Page<UserInfoDTO> page = new Page<>(userListDTO.getCurrent(), userListDTO.getSize());
        return this.baseMapper.selectUserList(page, userListDTO.getKeyword(), userListDTO.getStatus());
    }

    @Override
    @Transactional
    public boolean deleteUser(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            return false;
        }
        user.setIsDeleted(1);
        return this.updateById(user);
    }

    @Override
    @Transactional
    public boolean banUser(Long userId, UserStatus status) {
        User user = this.getById(userId);
        if (user == null) {
            return false;
        }
        user.setStatus(status);
        return this.updateById(user);
    }

    @Override
    @Transactional
    public boolean resetPassword(Long userId, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            return false;
        }
        String encryptedPassword = JwtUtil.PASSWORD_ENCODER.encode(newPassword);
        user.setPassword(encryptedPassword);
        return this.updateById(user);
    }
}
