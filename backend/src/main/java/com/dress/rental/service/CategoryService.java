package com.dress.rental.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dress.rental.entity.Category;

import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService extends IService<Category> {

    /**
     * 获取所有分类
     */
    List<Category> listAll();

    /**
     * 获取启用的分类
     */
    List<Category> listEnabled();
}
