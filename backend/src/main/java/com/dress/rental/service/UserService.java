package com.dress.rental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dress.rental.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 分页查询用户
     */
    IPage<User> pageUsers(Integer pageNum, Integer pageSize, String keyword, Integer status);

    /**
     * 更新用户状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 更新个人资料
     */
    void updateProfile(User user);

    /**
     * 修改密码
     */
    void updatePassword(String oldPassword, String newPassword);
}
