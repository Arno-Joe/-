package com.example.guandan_review.service.impl;

import com.example.guandan_review.service.MailService;
import com.example.guandan_review.util.VerifyCodeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
public class MailServiceImpl implements MailService {
    @Autowired
    private JavaMailSender javaMailSender;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Value("${spring.mail.username}")
    private String fromEmail;
    @Value("${verify.code.expire}")
    private Integer expireSeconds;

    @Override
    public String sendVerifyCode(String toEmail) {
        String verifyCode = VerifyCodeUtils.generate6DigitCode();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("【掼蛋智能复盘平台】验证码");
        message.setText(String.format("您的验证码是：%s，有效期5分钟，请及时验证！", verifyCode));

        try {
            javaMailSender.send(message);
            stringRedisTemplate.opsForValue()
                    .set("verify_code_" + toEmail, verifyCode, expireSeconds, TimeUnit.SECONDS);
            return verifyCode;
        } catch (Exception e) {
            throw new RuntimeException("邮件发送失败：" + e.getMessage());
        }
    }

    @Override
    public void sendNotice(String toEmail, String newPassword){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("【掼蛋智能复盘平台】通知");
        message.setText(String.format("您的密码已被重置为：%s，请及时登录并修改！", newPassword));

        try {
            javaMailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("邮件发送失败：" + e.getMessage());
        }
    }

    @Override
    public boolean verifyCode(String email, String code) {
        String key = "verify_code_" + email;
        String redisCode = stringRedisTemplate.opsForValue().get(key);
        if (redisCode == null || !redisCode.equals(code)) {
            return false;
        }
        stringRedisTemplate.delete(key);
        return true;
    }
}