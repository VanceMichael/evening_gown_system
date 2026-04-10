package com.dress.rental.controller;

import com.dress.rental.common.PageResult;
import com.dress.rental.common.Result;
import com.dress.rental.entity.Favorite;
import com.dress.rental.service.FavoriteService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 收藏控制器
 */
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Resource
    private FavoriteService favoriteService;

    /**
     * 收藏列表
     */
    @GetMapping("/list")
    public Result<PageResult<Favorite>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(PageResult.of(favoriteService.getMyFavorites(pageNum, pageSize)));
    }

    /**
     * 添加收藏
     */
    @PostMapping("/{dressId}")
    public Result<Void> add(@PathVariable Long dressId) {
        favoriteService.addFavorite(dressId);
        return Result.success();
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/{dressId}")
    public Result<Void> remove(@PathVariable Long dressId) {
        favoriteService.removeFavorite(dressId);
        return Result.success();
    }

    /**
     * 检查是否收藏
     */
    @GetMapping("/check/{dressId}")
    public Result<Map<String, Boolean>> check(@PathVariable Long dressId) {
        return Result.success(Map.of("favorite", favoriteService.checkFavorite(dressId)));
    }
}
