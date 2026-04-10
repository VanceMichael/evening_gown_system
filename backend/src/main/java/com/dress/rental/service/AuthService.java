package com.dress.rental.service;

import com.dress.rental.dto.LoginDTO;
import com.dress.rental.dto.RegisterDTO;
import com.dress.rental.entity.User;

import java.util.Map;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     */
    Map<String, Object> login(LoginDTO dto);

    /**
     * 用户注册
     */
    void register(RegisterDTO dto);

    /**
     * 管理员登录
     */
    Map<String, Object> adminLogin(LoginDTO dto);

    /**
     * 获取当前用户信息
     */
    User getCurrentUser();
}
