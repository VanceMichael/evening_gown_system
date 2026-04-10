package com.dress.rental.controller;

import com.dress.rental.annotation.AdminOnly;
import com.dress.rental.annotation.OperationLog;
import com.dress.rental.common.PageResult;
import com.dress.rental.common.Result;
import com.dress.rental.dto.ReviewDTO;
import com.dress.rental.entity.Review;
import com.dress.rental.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/review")
public class ReviewController {

    @Resource
    private ReviewService reviewService;

    @AdminOnly
    @GetMapping("/list")
    public Result<PageResult<Review>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long dressId,
            @RequestParam(required = false) Integer status) {
        return Result.success(PageResult.of(reviewService.pageReviews(pageNum, pageSize, dressId, status)));
    }

    /**
     * 礼服评价
     */
    @GetMapping("/dress/{dressId}")
    public Result<PageResult<Review>> dressReviews(
            @PathVariable Long dressId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(PageResult.of(reviewService.getDressReviews(pageNum, pageSize, dressId)));
    }

    /**
     * 创建评价
     */
    @PostMapping
    @OperationLog(module = "评价管理", operation = "创建评价")
    public Result<Void> create(@Valid @RequestBody ReviewDTO dto) {
        reviewService.createReview(dto);
        return Result.success();
    }

    @AdminOnly
    @PutMapping("/{id}/status")
    @OperationLog(module = "评价管理", operation = "审核评价")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer status = (Integer) params.get("status");
        String reply = (String) params.get("reply");
        reviewService.auditReview(id, status, reply);
        return Result.success();
    }

    @AdminOnly
    @DeleteMapping("/{id}")
    @OperationLog(module = "评价管理", operation = "删除评价")
    public Result<Void> delete(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return Result.success();
    }
}
