package com.dress.rental.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dress.rental.annotation.SuperAdminOnly;
import com.dress.rental.common.PageResult;
import com.dress.rental.common.Result;
import com.dress.rental.entity.OperationLog;
import com.dress.rental.mapper.OperationLogMapper;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 操作日志控制器
 */
@SuperAdminOnly
@RestController
@RequestMapping("/api/log")
public class OperationLogController {

    @Resource
    private OperationLogMapper operationLogMapper;

    /**
     * 日志列表
     */
    @GetMapping("/list")
    public Result<PageResult<OperationLog>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String username) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(module)) {
            wrapper.like(OperationLog::getModule, module);
        }
        if (StringUtils.hasText(username)) {
            wrapper.like(OperationLog::getUsername, username);
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);

        Page<OperationLog> page = operationLogMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(PageResult.of(page));
    }

    /**
     * 清空日志
     */
    @DeleteMapping("/clear")
    public Result<Void> clear() {
        operationLogMapper.delete(null);
        return Result.success();
    }
}
