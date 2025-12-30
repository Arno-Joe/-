package com.example.guandan_review.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.enums.UserRole;
import com.example.guandan_review.enums.UserStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("User")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("username")
    private String username;

    @TableField("password")
    private String password;

    @TableField("phone")
    private String phone;

    @TableField("email")
    private String email;

    @TableField("role")
    private UserRole role = UserRole.USER;

    @TableField("avatar")
    private String avatar;

    @TableField("status")
    private UserStatus status = UserStatus.ENABLED;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted = 0;

    public UserInfoDTO mapToUserInfoDTO() {
        UserInfoDTO dto = new UserInfoDTO();
        dto.setId(this.id);
        dto.setUsername(this.username);
        dto.setPhone(this.phone);
        dto.setEmail(this.email);
        dto.setRole(this.role);
        dto.setAvatar(this.avatar);
        dto.setStatus(this.status);
        dto.setCreateTime(this.createTime);
        dto.setLastLoginTime(this.lastLoginTime);
        dto.setUpdateTime(this.updateTime);
        return dto;
    }
}