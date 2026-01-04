package com.example.guandan_review.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.dto.NewPasswordDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface UserService extends IService<User> {
    CommonResp<String> register(User user,String code);
    CommonResp<Map<String, Object>> login(String username, String password);
    CommonResp<UserInfoDTO> getUserInfo(Long userId);
    CommonResp<String> updateUserInfo(Long userId, User userInfo);
    CommonResp<String> uploadAvatar(Long userId, MultipartFile file);
    CommonResp<String> changePassword(NewPasswordDTO newPasswordDTO);
}
