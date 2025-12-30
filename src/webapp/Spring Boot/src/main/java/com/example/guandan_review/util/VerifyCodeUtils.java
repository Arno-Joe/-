package com.example.guandan_review.util;

import cn.hutool.core.util.RandomUtil;

public class VerifyCodeUtils {
    public static String generate6DigitCode() {
        return RandomUtil.randomNumbers(6);
    }
}
