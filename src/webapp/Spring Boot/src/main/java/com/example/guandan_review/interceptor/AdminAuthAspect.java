package com.example.guandan_review.interceptor;

/*
import com.example.guandan_review.entity.User;
import com.example.guandan_review.enums.UserRole;
import com.example.guandan_review.service.UserService;
import com.example.guandan_review.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
*/

//@Component
//@Aspect
public class AdminAuthAspect {
    /*


    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @Around("@annotation(com.example.guandan_review.annotation.RequireAdmin)")
    public Object checkAdminAuth(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        String token = request.getHeader("Authorization");
        if (token == null || !jwtUtil.validateToken(token)) {
            throw new RuntimeException("未授权访问");
        }

        Long userId = jwtUtil.getUserIdFromToken(token);
        User user = userService.getById(userId);
        if (user == null || user.getRole() != UserRole.ADMIN) {
            throw new RuntimeException("权限不足，仅管理员可访问");
        }

        return joinPoint.proceed();
    }
    */
}

