package com.dress.rental.controller;

import com.dress.rental.annotation.OperationLog;
import com.dress.rental.common.Constants;
import com.dress.rental.common.Result;
import com.dress.rental.dto.LoginDTO;
import com.dress.rental.dto.RegisterDTO;
import com.dress.rental.entity.User;
import com.dress.rental.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @PostMapping("/register")
    @OperationLog(module = "用户管理", operation = "用户注册")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success();
    }

    @PostMapping("/admin/login")
    public Result<Map<String, Object>> adminLogin(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.adminLogin(dto));
    }

    @GetMapping("/info")
    public Result<User> info() {
        return Result.success(authService.getCurrentUser());
    }

    /**
     * 退出登录，将当前 Token 加入黑名单
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = request.getHeader(Constants.Token.HEADER);
        if (StringUtils.hasText(token) && token.startsWith(Constants.Token.PREFIX)) {
            token = token.substring(Constants.Token.PREFIX.length());
            try {
                String blacklistKey = Constants.RedisKey.TOKEN_BLACKLIST + token;
                redisTemplate.opsForValue().set(blacklistKey, "1", 24, TimeUnit.HOURS);
            } catch (Exception ignored) {
            }
        }
        return Result.success();
    }
}
