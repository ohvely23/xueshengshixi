package com.xuesheng.shixi.controller;

import com.xuesheng.shixi.annotation.OperationLog;
import com.xuesheng.shixi.common.PageResult;
import com.xuesheng.shixi.common.Result;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.service.UserService;
import com.xuesheng.shixi.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 创建用户（管理员）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @OperationLog(module = "用户管理", operationType = "创建", description = "创建新用户")
    public Result<User> createUser(@RequestBody User user, @RequestParam String roleCode) {
        try {
            User created = userService.createUser(user, roleCode);
            return Result.success("用户创建成功", created);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    @OperationLog(module = "用户管理", operationType = "更新", description = "更新用户信息")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            user.setId(id);
            userService.updateUser(user);
            return Result.success("用户信息更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除用户（管理员）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return Result.success("用户删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 封禁/解封用户（管理员）
     */
    @PutMapping("/{id}/ban")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> banUser(@PathVariable Long id, @RequestParam Integer status) {
        try {
            userService.banUser(id, status);
            return Result.success(status == 1 ? "用户已封禁" : "用户已解封");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 分页查询用户
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PageResult<UserVO>> listUsers(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String roleCode) {
        try {
            PageResult<UserVO> result = userService.listUsers(current, size, keyword, roleCode);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public Result<com.xuesheng.shixi.vo.UserProfileVO> getCurrentUserProfile() {
        try {
            com.xuesheng.shixi.vo.UserProfileVO profile = userService.getCurrentUserProfile();
            return Result.success(profile);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新当前用户信息
     */
    @PutMapping("/profile")
    public Result<Void> updateCurrentUserProfile(@RequestBody User user) {
        try {
            userService.updateCurrentUserProfile(user);
            return Result.success("个人信息更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 修改当前用户密码
     */
    @PutMapping("/change-password")
    public Result<Void> changePassword(@RequestBody java.util.Map<String, String> passwordMap) {
        try {
            String oldPassword = passwordMap.get("oldPassword");
            String newPassword = passwordMap.get("newPassword");
            userService.changePassword(oldPassword, newPassword);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

