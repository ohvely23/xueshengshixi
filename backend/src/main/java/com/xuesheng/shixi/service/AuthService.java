package com.xuesheng.shixi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xuesheng.shixi.dto.ChangePasswordRequest;
import com.xuesheng.shixi.dto.LoginRequest;
import com.xuesheng.shixi.dto.LoginResponse;
import com.xuesheng.shixi.entity.Role;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.entity.UserRole;
import com.xuesheng.shixi.mapper.RoleMapper;
import com.xuesheng.shixi.mapper.UserMapper;
import com.xuesheng.shixi.mapper.UserRoleMapper;
import com.xuesheng.shixi.utils.JwtUtils;
import com.xuesheng.shixi.utils.PasswordUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务
 */
@Service
public class AuthService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UserRoleMapper userRoleMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Value("${jwt.tokenHead}")
    private String tokenHead;
    
    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request) {
        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(queryWrapper);
        
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证密码
        if (!PasswordUtils.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 检查账号状态
        if (user.getStatus() == 1) {
            throw new RuntimeException("账号已被封禁");
        }
        
        // 获取用户角色
        LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRole::getUserId, user.getId());
        UserRole userRole = userRoleMapper.selectOne(urWrapper);
        
        if (userRole == null) {
            throw new RuntimeException("用户角色未分配");
        }
        
        Role role = roleMapper.selectById(userRole.getRoleId());
        
        // 生成token
        String token = jwtUtils.generateToken(user.getUsername(), user.getId(), role.getRoleCode());
        
        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setTokenHead(tokenHead);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setRoleCode(role.getRoleCode());
        response.setRoleName(role.getRoleName());
        response.setFirstLogin(user.getFirstLogin());
        
        return response;
    }
    
    /**
     * 修改密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证旧密码
        if (!PasswordUtils.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        
        // 更新密码
        user.setPassword(PasswordUtils.encode(request.getNewPassword()));
        user.setFirstLogin(0);
        userMapper.updateById(user);
    }
    
    /**
     * 重置密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 重置为默认密码
        String defaultPassword = PasswordUtils.generateDefaultPassword();
        user.setPassword(PasswordUtils.encode(defaultPassword));
        user.setFirstLogin(1);
        userMapper.updateById(user);
    }
}

