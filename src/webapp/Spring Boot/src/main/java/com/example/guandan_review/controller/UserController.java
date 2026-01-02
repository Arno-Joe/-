package com.example.guandan_review.controller;

import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public CommonResp<String> register(@RequestBody User user) {
        return userService.register(user);
    }

    @PostMapping("/login")
    public CommonResp<Map<String, Object>> login(@RequestBody User user) {
        return userService.login(user.getUsername(), user.getPassword());
    }
}
