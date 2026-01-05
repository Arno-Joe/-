package com.example.guandan_review.controller;

import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.dto.NewPasswordDTO;
import com.example.guandan_review.dto.UpdateUserInfoDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.service.MailService;
import com.example.guandan_review.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private MailService mailService;

    @PostMapping("/register")
    public CommonResp<String> register(@RequestBody User user,@RequestParam String code) {
        return userService.register(user,code);
    }

    @PostMapping("/login")
    public CommonResp<Map<String, Object>> login(@RequestBody User user) {
        return userService.login(user.getUsername(), user.getPassword());
    }

    @GetMapping("/info")
    public CommonResp<UserInfoDTO> getUserInfo(@RequestParam Long userId) {
        return userService.getUserInfo(userId);
    }

    @PutMapping("/info")
    public CommonResp<String> updateUserInfo(@RequestParam Long userId, @RequestBody UpdateUserInfoDTO updateUserInfo) {
        User userInfo = new User();
        userInfo.setUsername(updateUserInfo.getUsername());
        userInfo.setPhone(updateUserInfo.getPhone());
        userInfo.setEmail(updateUserInfo.getEmail());
        userInfo.setAvatar(updateUserInfo.getAvatar());
        return userService.updateUserInfo(userId, userInfo);
    }

    @PostMapping("/new-password")
    public CommonResp<String> updatePassword(@RequestBody NewPasswordDTO newPassword) {
        return userService.changePassword(newPassword);
    }

    @PostMapping("/send-code")
    public CommonResp<String> sendVerifyCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        try {
            mailService.sendVerifyCode(email);
            return CommonResp.success("验证码发送成功，请查收！");
        } catch (Exception e) {
            return CommonResp.fail("发送失败：" + e.getMessage());
        }
    }

    @PostMapping("/upload-avatar")
    public CommonResp<String> uploadAvatar(@RequestParam("avatar") MultipartFile file,
                                           @RequestParam Long userId) {
        return userService.uploadAvatar(userId, file);
    }
}
