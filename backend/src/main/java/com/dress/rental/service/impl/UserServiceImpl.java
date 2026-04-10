package com.dress.rental.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dress.rental.entity.User;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.mapper.UserMapper;
import com.dress.rental.service.UserService;
import com.dress.rental.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户服务实现
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public IPage<User> pageUsers(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword));
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        updateById(user);
        log.info("更新用户状态: userId={}, status={}", id, status);
    }

    @Override
    public void updateProfile(User user) {
        Long userId = UserContext.getUserId();
        User existUser = getById(userId);
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }

        existUser.setNickname(user.getNickname());
        existUser.setPhone(user.getPhone());
        existUser.setEmail(user.getEmail());
        existUser.setAvatar(user.getAvatar());
        existUser.setGender(user.getGender());
        existUser.setBirthday(user.getBirthday());
        existUser.setAddress(user.getAddress());

        updateById(existUser);
        log.info("更新用户资料: userId={}", userId);
    }

    @Override
    public void updatePassword(String oldPassword, String newPassword) {
        Long userId = UserContext.getUserId();
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }

        user.setPassword(BCrypt.hashpw(newPassword));
        updateById(user);
        log.info("修改密码成功: userId={}", userId);
    }
}
