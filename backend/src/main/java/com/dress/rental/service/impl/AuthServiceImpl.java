package com.dress.rental.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dress.rental.common.Constants;
import com.dress.rental.dto.LoginDTO;
import com.dress.rental.dto.RegisterDTO;
import com.dress.rental.entity.User;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.mapper.UserMapper;
import com.dress.rental.service.AuthService;
import com.dress.rental.util.JwtUtil;
import com.dress.rental.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务实现
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private JwtUtil jwtUtil;

    /**
     * 验证密码
     * 前端传入 SHA-256 哈希后的密码，数据库存储 BCrypt(SHA256(原始密码))
     */
    private boolean verifyPassword(String inputPassword, String storedPassword) {
        try {
            return BCrypt.checkpw(inputPassword, storedPassword);
        } catch (Exception e) {
            log.error("密码验证异常", e);
            return false;
        }
    }

    @Override
    public Map<String, Object> login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!verifyPassword(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() != Constants.UserStatus.ENABLED) {
            throw new BusinessException("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);

        log.info("用户登录成功: {}", user.getUsername());
        return result;
    }

    @Override
    public void register(RegisterDTO dto) {
        // 检查用户名是否存在
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 检查手机号是否存在（空字符串视为未填写）
        String phone = dto.getPhone();
        if (phone != null && !phone.isEmpty()) {
            count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, phone));
            if (count > 0) {
                throw new BusinessException("手机号已被注册");
            }
        } else {
            phone = null; // 空字符串转为 null
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setPhone(phone);
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setRole(Constants.UserRole.USER);
        user.setStatus(Constants.UserStatus.ENABLED);

        userMapper.insert(user);
        log.info("用户注册成功: {}", user.getUsername());
    }

    @Override
    public Map<String, Object> adminLogin(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!verifyPassword(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getRole() < Constants.UserRole.ADMIN) {
            throw new BusinessException("无管理员权限");
        }

        if (user.getStatus() != Constants.UserStatus.ENABLED) {
            throw new BusinessException("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);

        log.info("管理员登录成功: {}", user.getUsername());
        return result;
    }

    @Override
    public User getCurrentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return userMapper.selectById(userId);
    }
}
