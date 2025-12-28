package com.example.guandan_review.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.dto.UserListDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminService adminService;
    @GetMapping("/user/list")
    public CommonResp<IPage<UserInfoDTO>> getUserList(@Valid UserListDTO userListDTO) {
        IPage<UserInfoDTO> userPage = adminService.getUserList(userListDTO);
        return CommonResp.success(userPage);
    }
}
