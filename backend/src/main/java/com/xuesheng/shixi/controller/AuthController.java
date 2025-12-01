package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.annotation.OperationLog;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.dto.ChangePasswordRequest;
import com.xuesheng.shixi.dto.LoginRequest;
import com.xuesheng.shixi.dto.LoginResponse;
import com.xuesheng.shixi.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    @OperationLog(module = "系统认证", operationType = "登录", description = "用户登录系统")
    public Result<LoginResponse> login(@Validated @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return Result.success("登录成功", response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 修改密码
     */
    @PostMapping("/change-password")
    @OperationLog(module = "系统认证", operationType = "修改密码", description = "用户修改登录密码")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordRequest request,
                                        HttpServletRequest httpRequest) {
        try {
            Long userId = (Long) httpRequest.getAttribute("userId");
            authService.changePassword(userId, request);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 重置密码（管理员功能）
     */
    @PostMapping("/reset-password/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> resetPassword(@PathVariable Long userId) {
        try {
            authService.resetPassword(userId);
            return Result.success("密码重置成功，新密码为：123456");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

