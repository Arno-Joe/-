package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.enums.UserRole;
import com.example.guandan_review.mapper.UserMapper;
import com.example.guandan_review.service.UserService;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.util.JwtUtil;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public CommonResp<String> register(User user) {
        if (userMapper.findByUsername(user.getUsername()) != null) {
            return CommonResp.fail("用户名已存在");
        }

        if (userMapper.findByEmail(user.getEmail()) != null) {
            return CommonResp.fail("邮箱已被注册");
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

        return CommonResp.success(data);
    }
}
