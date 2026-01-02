package com.example.guandan_review.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.guandan_review.annotation.RequireAdmin;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.dto.LogListDTO;
import com.example.guandan_review.dto.UserListDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.OperationLog;
import com.example.guandan_review.enums.UserStatus;
import com.example.guandan_review.service.AdminService;
import com.example.guandan_review.service.OperationLogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminService adminService;
    @Autowired
    private OperationLogService operationLogService;
    @GetMapping("/user/list")
    //@RequireAdmin
    public CommonResp<IPage<UserInfoDTO>> getUserList(@Valid UserListDTO userListDTO) {
        IPage<UserInfoDTO> userPage = adminService.getUserList(userListDTO);
        return CommonResp.success(userPage);
    }

    @DeleteMapping("/user/{userId}")
    //@RequireAdmin
    public CommonResp<Boolean> deleteUser(@PathVariable Long userId) {
        boolean result = adminService.deleteUser(userId);
        if (result) {
            return CommonResp.success(result);
        } else {
            return CommonResp.fail("用户删除失败或用户不存在");
        }
    }

    @PutMapping("/user/{userId}/status")
    //@RequireAdmin
    public CommonResp<Boolean> banUser(@PathVariable Long userId, @RequestParam String status) {
        UserStatus userStatus = UserStatus.fromString(status);
        if (userStatus == null) {
            return CommonResp.fail("无效的用户状态");
        }
        boolean result = adminService.banUser(userId, userStatus);
        if (result) {
            return CommonResp.success(result);
        } else {
            return CommonResp.fail("用户" + (userStatus == UserStatus.ENABLED ? "启用" : "封禁") + "失败或用户不存在");
        }
    }

    @PutMapping("/user/{userId}/reset-password")
    //@RequireAdmin
    public CommonResp<Boolean> resetPassword(@PathVariable Long userId, @RequestParam String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            return CommonResp.fail("密码长度不能少于6位");
        }
        boolean result = adminService.resetPassword(userId, newPassword);
        if (result) {
            return CommonResp.success(result);
        } else {
            return CommonResp.fail("密码重置失败或用户不存在");
        }
    }

    @GetMapping
    //@RequireAdmin
    public CommonResp<IPage<OperationLog>> getLogList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @Valid LogListDTO logListDTO) {
        Page<OperationLog> page = new Page<>(current, size);
        IPage<OperationLog> logPage = operationLogService.getLogList(page, logListDTO);
        return CommonResp.success(logPage);
    }
}
