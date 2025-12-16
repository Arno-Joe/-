package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    public CommonResp<String> register(User user);
    public CommonResp<Map<String, Object>> login(String username, String password);
}
