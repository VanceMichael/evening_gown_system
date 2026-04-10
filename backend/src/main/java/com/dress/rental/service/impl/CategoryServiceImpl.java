package com.dress.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dress.rental.common.Constants;
import com.dress.rental.entity.Category;
import com.dress.rental.mapper.CategoryMapper;
import com.dress.rental.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务实现
 */
@Slf4j
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> listAll() {
        return list(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSortOrder)
                .orderByDesc(Category::getCreateTime));
    }

    @Override
    public List<Category> listEnabled() {
        return list(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, Constants.Status.ENABLED)
                .orderByAsc(Category::getSortOrder)
                .orderByDesc(Category::getCreateTime));
    }
}
