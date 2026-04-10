package com.dress.rental.controller;

import com.dress.rental.annotation.AdminOnly;
import com.dress.rental.annotation.OperationLog;
import com.dress.rental.common.Result;
import com.dress.rental.entity.Category;
import com.dress.rental.service.CategoryService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Resource
    private CategoryService categoryService;

    /**
     * 分类列表
     */
    @GetMapping("/list")
    public Result<List<Category>> list(@RequestParam(required = false) Boolean all) {
        if (Boolean.TRUE.equals(all)) {
            return Result.success(categoryService.listAll());
        }
        return Result.success(categoryService.listEnabled());
    }

    /**
     * 分类详情
     */
    @GetMapping("/{id}")
    public Result<Category> detail(@PathVariable Long id) {
        return Result.success(categoryService.getById(id));
    }

    @AdminOnly
    @PostMapping
    @OperationLog(module = "分类管理", operation = "创建分类")
    public Result<Void> create(@RequestBody Category category) {
        categoryService.save(category);
        return Result.success();
    }

    @AdminOnly
    @PutMapping("/{id}")
    @OperationLog(module = "分类管理", operation = "更新分类")
    public Result<Void> update(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.updateById(category);
        return Result.success();
    }

    @AdminOnly
    @DeleteMapping("/{id}")
    @OperationLog(module = "分类管理", operation = "删除分类")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.success();
    }
}
