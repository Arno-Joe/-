package com.example.guandan_review.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface AdminMapper extends BaseMapper<User> {
    List<UserInfoDTO> selectUserList(@Param("keyword") String keyword,
                                     @Param("status") String status,
                                     @Param("offset") int offset,
                                     @Param("size") int size);
    long selectUserListCount(@Param("keyword") String keyword,
                             @Param("status") String status);
}
