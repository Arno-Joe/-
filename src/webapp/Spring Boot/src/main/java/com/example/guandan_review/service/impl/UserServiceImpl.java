package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.enums.UserRole;
import com.example.guandan_review.mapper.UserMapper;
import com.example.guandan_review.service.MailService;
import com.example.guandan_review.service.UserService;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private MailService mailService;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public CommonResp<String> register(User user,String code) {
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return CommonResp.fail("用户名已存在");
        }

        if (userMapper.findByEmail(user.getEmail()) != null) {
            return CommonResp.fail("邮箱已被注册");
        }

        if (!mailService.verifyCode(user.getEmail(), code)) {
            return CommonResp.fail("验证码无效或已过期");
        }

        user.setPassword(JwtUtil.PASSWORD_ENCODER.encode(user.getPassword()));

        if (save(user)) {
            return CommonResp.success("注册成功");
        } else {
            return CommonResp.fail("注册失败");
        }
    }

    public CommonResp<Map<String, Object>> login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return CommonResp.fail("用户不存在");
        }

        if (!JwtUtil.PASSWORD_ENCODER.matches(password, user.getPassword())) {
            return CommonResp.fail("密码错误");
        }

        String token = jwtUtil.generateToken(user.getId());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("role", user.getRole());

        return CommonResp.success(data);
    }

    @Override
    public CommonResp<UserInfoDTO> getUserInfo(Long userId) {
        UserInfoDTO userInfo = userMapper.findById(userId).mapToUserInfoDTO();
        if (userInfo != null) {
            return CommonResp.success(userInfo);
        } else {
            return CommonResp.fail("用户不存在");
        }
    }

    @Override
    public CommonResp<String> updateUserInfo(Long userId, User userInfo) {
        User existingUser = userMapper.findById(userId);
        if (existingUser == null) {
            return CommonResp.fail("用户不存在");
        }

        if (userInfo.getEmail() != null && !userInfo.getEmail().equals(existingUser.getEmail())) {
            User emailUser = userMapper.findByEmail(userInfo.getEmail());
            if (emailUser != null && !emailUser.getId().equals(userId)) {
                return CommonResp.fail("邮箱已被其他用户使用");
            }
        }

        User updateUser = new User();
        updateUser.setId(userId);
        if (userInfo.getUsername() != null) {
            updateUser.setUsername(userInfo.getUsername());
        }
        if (userInfo.getPhone() != null) {
            updateUser.setPhone(userInfo.getPhone());
        }
        if (userInfo.getEmail() != null) {
            updateUser.setEmail(userInfo.getEmail());
        }
        if (userInfo.getAvatar() != null) {
            updateUser.setAvatar(userInfo.getAvatar());
        }
        if (userInfo.getRole() != null) {
            updateUser.setRole(userInfo.getRole());
        }

        updateUser.setUpdateTime(LocalDateTime.now());

        boolean result = updateById(updateUser);
        if (result) {
            return CommonResp.success("用户信息更新成功");
        } else {
            return CommonResp.fail("用户信息更新失败");
        }
    }
}
