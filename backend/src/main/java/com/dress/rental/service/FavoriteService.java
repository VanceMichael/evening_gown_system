package com.dress.rental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dress.rental.entity.Favorite;

/**
 * 收藏服务接口
 */
public interface FavoriteService extends IService<Favorite> {

    /**
     * 获取收藏列表
     */
    IPage<Favorite> getMyFavorites(Integer pageNum, Integer pageSize);

    /**
     * 添加收藏
     */
    void addFavorite(Long dressId);

    /**
     * 取消收藏
     */
    void removeFavorite(Long dressId);

    /**
     * 检查是否收藏
     */
    boolean checkFavorite(Long dressId);
}
