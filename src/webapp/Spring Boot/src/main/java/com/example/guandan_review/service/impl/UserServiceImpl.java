package com.example.guandan_review.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.guandan_review.dto.NewPasswordDTO;
import com.example.guandan_review.dto.UserInfoDTO;
import com.example.guandan_review.entity.User;
import com.example.guandan_review.enums.OperationResult;
import com.example.guandan_review.enums.UserStatus;
import com.example.guandan_review.mapper.UserMapper;
import com.example.guandan_review.service.MailService;
import com.example.guandan_review.service.OperationLogService;
import com.example.guandan_review.service.UserService;
import com.example.guandan_review.dto.CommonResp;
import com.example.guandan_review.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private MailService mailService;
    @Autowired
    private OperationLogService operationLogService;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Value("${avatar.upload.path}")
    private String avatarUploadPath;

    @Value("${avatar.upload.max-size}")
    private long avatarMaxSizeMB;

    @Value("${avatar.default-avatar}")
    private String defaultAvatar;

    @Value("${avatar.full-url-prefix}")
    private String avatarFullUrlPrefix;

    public UserServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public CommonResp<String> register(User user,String code) {
        if (userMapper.findByUsername(user.getUsername()) != null) {
            operationLogService.recordOperationLog(null, null, "REGISTER", "用户注册，用户名已存在", "未知", OperationResult.FAIL);
            return CommonResp.fail("用户名已存在");
        }

        if (userMapper.findByEmail(user.getEmail()) != null) {
            operationLogService.recordOperationLog(null, null, "REGISTER", "用户注册，邮箱已存在", "未知", OperationResult.FAIL);
            return CommonResp.fail("邮箱已被注册");
        }

        if (!mailService.verifyCode(user.getEmail(), code)) {
            operationLogService.recordOperationLog(null, null, "REGISTER", "用户注册，无效验证码", "未知", OperationResult.FAIL);
            return CommonResp.fail("验证码无效或已过期");
        }

        user.setPassword(JwtUtil.PASSWORD_ENCODER.encode(user.getPassword()));
        user.setAvatar(defaultAvatar);

        if (save(user)) {
            operationLogService.recordOperationLog(user.getId(), null, "REGISTER", "用户注册", "未知", OperationResult.SUCCESS);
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
            operationLogService.recordOperationLog(user.getId(), null, "LOGIN", "用户登录，错误密码", "未知", OperationResult.FAIL);
            return CommonResp.fail("密码错误");
        }

        if (user.getStatus()== UserStatus.DISABLED){
            operationLogService.recordOperationLog(user.getId(), null, "LOGIN", "用户登录，用户已禁用", "未知", OperationResult.FAIL);
            return CommonResp.fail("用户已禁用，请联系管理员");
        }

        String token = jwtUtil.generateToken(user.getId(),user.getRole().getCode());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("role", user.getRole());

        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);
        operationLogService.recordOperationLog(user.getId(), null, "LOGIN", "用户登录", "未知", OperationResult.SUCCESS);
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
            operationLogService.recordOperationLog(null, null, "UPDATE", "用户信息更新，用户不存在", "未知", OperationResult.FAIL);
            return CommonResp.fail("用户不存在");
        }

        if (userInfo.getEmail() != null && !userInfo.getEmail().equals(existingUser.getEmail())) {
            User emailUser = userMapper.findByEmail(userInfo.getEmail());
            if (emailUser != null && !emailUser.getId().equals(userId)) {
                operationLogService.recordOperationLog(userId, null, "UPDATE", "用户信息更新，邮箱已存在", "未知", OperationResult.FAIL);
                return CommonResp.fail("邮箱已被其他用户使用");
            }
        }

        if (userInfo.getPhone() != null && !userInfo.getPhone().equals(existingUser.getPhone())) {
            User phoneUser = userMapper.findByPhone(userInfo.getPhone());
            if (phoneUser != null && !phoneUser.getId().equals(userId)) {
                operationLogService.recordOperationLog(userId, null, "UPDATE", "用户信息更新，手机号已存在", "未知", OperationResult.FAIL);
                return CommonResp.fail("手机号已被其他用户使用");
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
            operationLogService.recordOperationLog(userId, null, "UPDATE", "用户信息更新", "未知", OperationResult.SUCCESS);
            return CommonResp.success("用户信息更新成功");
        } else {
            return CommonResp.fail("用户信息更新失败");
        }
    }

    @Override
    public CommonResp<String> changePassword(NewPasswordDTO newPasswordDTO) {
        Long id = newPasswordDTO.getUserId();
        String code = newPasswordDTO.getCode();
        String oldPassword = newPasswordDTO.getOldPassword();
        String newPassword = newPasswordDTO.getNewPassword();
        String confirmPassword = newPasswordDTO.getConfirmPassword();
        String email = newPasswordDTO.getEmail();

        User User = userMapper.findById(id);
        if (User == null) {
            return CommonResp.fail("用户不存在");
        }
        if (!mailService.verifyCode(email, code)) {
            operationLogService.recordOperationLog(null, null, "CHANGE_PASSWORD", "用户密码修改，验证码无效或已过期", "未知", OperationResult.FAIL);
            return CommonResp.fail("验证码无效或已过期");
        }
        if (!JwtUtil.PASSWORD_ENCODER.matches(oldPassword, User.getPassword())) {
            operationLogService.recordOperationLog(User.getId(), null, "CHANGE_PASSWORD", "用户密码修改，错误旧密码", "未知", OperationResult.FAIL);
            return CommonResp.fail("旧密码错误");
        }
        if (!newPassword.equals(confirmPassword)) {
            operationLogService.recordOperationLog(User.getId(), null, "CHANGE_PASSWORD", "用户密码修改，两次输入的密码不一致", "未知", OperationResult.FAIL);
            return CommonResp.fail("两次输入的密码不一致");
        }

        User updateUser = new User();
        updateUser.setId(User.getId());
        updateUser.setPassword(JwtUtil.PASSWORD_ENCODER.encode(newPassword));
        updateUser.setUpdateTime(LocalDateTime.now());

        if (updateById(updateUser)) {
            operationLogService.recordOperationLog(User.getId(), null, "CHANGE_PASSWORD", "用户密码修改", "未知", OperationResult.SUCCESS);
            return CommonResp.success("密码修改成功");
        } else {
            return CommonResp.fail("密码修改失败");
        }
    }


    public CommonResp<String> uploadAvatar(Long userId, MultipartFile file) {
        try {
            User existingUser = userMapper.findById(userId);
            if (existingUser == null) {
                return CommonResp.fail("用户不存在");
            }
            String oldAvatarPath = existingUser.getAvatar();
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || file.isEmpty()) {
                return CommonResp.fail("文件名无效或文件为空");
            }
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            String allowedImageTypes = ".jpg,.jpeg,.png,.gif,.bmp";
            if (!allowedImageTypes.toLowerCase().contains(fileExtension)) {
                return CommonResp.fail("仅支持图片格式: JPG, PNG, GIF, BMP");
            }
            long maxSize = avatarMaxSizeMB * 1024 * 1024;
            if (file.getSize() > maxSize) {
                operationLogService.recordOperationLog(userId, null, "UPLOAD_AVATAR", "用户上传头像，文件大小超出限制", "未知", OperationResult.FAIL);
                return CommonResp.fail("文件大小不能超过" + avatarMaxSizeMB + "MB");
            }
            String uniqueFilename = "avatar_" + userId + "_" +
                    UUID.randomUUID().toString() + fileExtension;
            String filePath = Paths.get(avatarUploadPath, uniqueFilename).toString();

            File avatarDir = new File(avatarUploadPath);
            if (!avatarDir.exists()) {
                avatarDir.mkdirs();
            }
            File destFile = new File(filePath);
            file.transferTo(destFile);

            String avatarUrl = avatarFullUrlPrefix + uniqueFilename;

            User user = new User();
            user.setId(userId);
            user.setAvatar(avatarUrl);
            user.setUpdateTime(LocalDateTime.now());
            boolean updateResult = updateById(user);
            if (updateResult) {
                deleteOldAvatar(oldAvatarPath);
                operationLogService.recordOperationLog(userId, null, "UPLOAD_AVATAR", "用户上传头像", "未知", OperationResult.SUCCESS);
                return CommonResp.success(avatarUrl);
            } else {
                return CommonResp.fail("更新用户信息失败");
            }
        } catch (Exception e) {
            return CommonResp.fail("头像上传失败: " + e.getMessage());
        }
    }

    private void deleteOldAvatar(String oldAvatarPath) {
        if (oldAvatarPath != null && !oldAvatarPath.isEmpty() && !oldAvatarPath.equals(defaultAvatar)) {
            try {
                String fileName = Paths.get(oldAvatarPath).getFileName().toString();
                String filePath = Paths.get(avatarUploadPath, fileName).toString();
                File oldFile = new File(filePath);
                if (oldFile.exists()) {
                    boolean deleted = oldFile.delete();
                    if (!deleted) {
                        System.out.println("未能删除旧头像文件: " + filePath);
                    }
                }
            } catch (Exception e) {
                System.out.println("删除旧头像时发生错误: " + e.getMessage());
            }
        }
    }

}
