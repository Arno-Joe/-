package com.example.guandan_review.service;

public interface MailService {
    public String sendVerifyCode(String toEmail);
    public boolean verifyCode(String email, String code);
}
