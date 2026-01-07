package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    default User findByUsername(String username) {
        return selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getIsDeleted, 0));
    }

    default User findById(Long id) {
        return selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getId, id)
                .eq(User::getIsDeleted, 0));
    }

    default User findByEmail(String email) {
        return selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getEmail, email)
                .eq(User::getIsDeleted, 0));
    }

    default User findByPhone(String phone) {
        return selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, phone)
                .eq(User::getIsDeleted, 0));
    }

    default UserInfoDTO findUserInfoById(Long id) {
        return selectOne(new LambdaQueryWrapper<User>()
                .select(User::getId,
                        User::getUsername,
                        User::getPhone,
                        User::getEmail,
                        User::getRole,
                        User::getAvatar,
                        User::getStatus,
                        User::getCreateTime,
                        User::getLastLoginTime,
                        User::getUpdateTime)
                .eq(User::getId, id)
                .eq(User::getIsDeleted, 0))
                .mapToUserInfoDTO();
    }
}
