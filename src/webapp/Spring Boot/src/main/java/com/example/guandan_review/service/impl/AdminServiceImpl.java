package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.UserListDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.enums.OperationResult;
import com.example.guandan_review.enums.UserStatus;
import com.example.guandan_review.mapper.AdminMapper;
import com.example.guandan_review.service.AdminService;
import com.example.guandan_review.service.OperationLogService;
import com.example.guandan_review.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, User> implements AdminService {
    @Autowired
    private OperationLogService operationLogService;
    @Override
    public IPage<UserInfoDTO> getUserList(UserListDTO userListDTO) {
        int offset = (userListDTO.getCurrent() - 1) * userListDTO.getSize();
        List<UserInfoDTO> records = this.baseMapper.selectUserList(
                userListDTO.getKeyword(),
                userListDTO.getStatus(),
                offset,
                userListDTO.getSize()
        );

        long total = this.baseMapper.selectUserListCount(userListDTO.getKeyword(), userListDTO.getStatus());

        Page<UserInfoDTO> page = new Page<>();
        page.setRecords(records);
        page.setTotal(total);
        page.setCurrent(userListDTO.getCurrent());
        page.setSize(userListDTO.getSize());
        page.setPages((int) Math.ceil((double) total / userListDTO.getSize()));
        return page;
    }

    @Override
    @Transactional
    public boolean deleteUser(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            return false;
        }
        operationLogService.recordOperationLog(userId, null, "删除用户", "删除用户ID为" + userId + "的用户", "未知", OperationResult.SUCCESS);
        return this.removeById(userId);
    }

    @Override
    @Transactional
    public boolean banUser(Long userId, UserStatus status) {
        User user = this.getById(userId);
        if (user == null) {
            return false;
        }
        user.setStatus(status);
        if (status == UserStatus.DISABLED) {
            operationLogService.recordOperationLog(userId, null, "封禁用户", "封禁用户ID为" + userId + "的用户", "未知", OperationResult.SUCCESS);
        }
        else {
            operationLogService.recordOperationLog(userId, null, "解封用户", "解封用户ID为" + userId + "的用户", "未知", OperationResult.SUCCESS);
        }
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
        operationLogService.recordOperationLog(userId, null, "重置密码", "重置用户ID为" + userId + "的密码", "未知", OperationResult.SUCCESS);
        return this.updateById(user);
    }
}
