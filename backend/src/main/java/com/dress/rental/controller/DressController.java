package com.dress.rental.controller;

import com.dress.rental.annotation.AdminOnly;
import com.dress.rental.annotation.AdminOnly;
import com.dress.rental.annotation.OperationLog;
import com.dress.rental.common.PageResult;
import com.dress.rental.common.Result;
import com.dress.rental.dto.DressDTO;
import com.dress.rental.entity.Dress;
import com.dress.rental.service.DressService;
import com.dress.rental.util.UserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 礼服控制器
 */
@RestController
@RequestMapping("/api/dress")
public class DressController {

    @Resource
    private DressService dressService;

    /**
     * 礼服列表
     */
    @GetMapping("/list")
    public Result<PageResult<Dress>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(PageResult.of(dressService.pageDress(pageNum, pageSize, categoryId, keyword, status)));
    }

    /**
     * 礼服详情
     */
    @GetMapping("/{id}")
    public Result<Dress> detail(@PathVariable Long id) {
        return Result.success(dressService.getDetail(id));
    }

    @AdminOnly
    @PostMapping
    @OperationLog(module = "礼服管理", operation = "创建礼服")
    public Result<Void> create(@Valid @RequestBody DressDTO dto) {
        dressService.createDress(dto);
        return Result.success();
    }

    @AdminOnly
    @PutMapping("/{id}")
    @OperationLog(module = "礼服管理", operation = "更新礼服")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody DressDTO dto) {
        dto.setId(id);
        dressService.updateDress(dto);
        return Result.success();
    }

    @AdminOnly
    @DeleteMapping("/{id}")
    @OperationLog(module = "礼服管理", operation = "删除礼服")
    public Result<Void> delete(@PathVariable Long id) {
        dressService.deleteDress(id);
        return Result.success();
    }

    @AdminOnly
    @PutMapping("/{id}/status")
    @OperationLog(module = "礼服管理", operation = "更新礼服状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        dressService.updateStatus(id, params.get("status"));
        return Result.success();
    }

    /**
     * 热门礼服
     */
    @GetMapping("/hot")
    public Result<List<Dress>> hot(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(dressService.getHotDress(limit));
    }

    /**
     * 新品礼服
     */
    @GetMapping("/new")
    public Result<List<Dress>> newDress(@RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(dressService.getNewDress(limit));
    }

    /**
     * 智能推荐
     */
    @GetMapping("/recommend")
    public Result<List<Dress>> recommend(@RequestParam(defaultValue = "10") Integer limit) {
        Long userId = UserContext.getUserId();
        return Result.success(dressService.getRecommend(userId, limit));
    }
}
