package com.dress.rental.controller;

import com.dress.rental.annotation.SuperAdminOnly;
import com.dress.rental.annotation.OperationLog;
import com.dress.rental.common.PageResult;
import com.dress.rental.common.Result;
import com.dress.rental.entity.User;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.service.UserService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    @SuperAdminOnly
    @GetMapping("/list")
    public Result<PageResult<User>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(PageResult.of(userService.pageUsers(pageNum, pageSize, keyword, status)));
    }

    @SuperAdminOnly
    @GetMapping("/{id}")
    public Result<User> detail(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    @SuperAdminOnly
    @PutMapping("/{id}")
    @OperationLog(module = "用户管理", operation = "更新用户")
    public Result<Void> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        user.setPassword(null);
        user.setRole(null);
        userService.updateById(user);
        return Result.success();
    }

    @SuperAdminOnly
    @DeleteMapping("/{id}")
    @OperationLog(module = "用户管理", operation = "删除用户")
    public Result<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }

    @SuperAdminOnly
    @PutMapping("/{id}/status")
    @OperationLog(module = "用户管理", operation = "更新用户状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        userService.updateStatus(id, params.get("status"));
        return Result.success();
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody User user) {
        userService.updateProfile(user);
        return Result.success();
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new BusinessException("密码不能为空");
        }
        userService.updatePassword(oldPassword, newPassword);
        return Result.success();
    }
}
