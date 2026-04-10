package com.dress.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dress.rental.entity.Favorite;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.mapper.DressMapper;
import com.dress.rental.mapper.FavoriteMapper;
import com.dress.rental.service.FavoriteService;
import com.dress.rental.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * 收藏服务实现
 */
@Slf4j
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    @Resource
    private FavoriteMapper favoriteMapper;

    @Resource
    private DressMapper dressMapper;

    @Override
    public IPage<Favorite> getMyFavorites(Integer pageNum, Integer pageSize) {
        Long userId = UserContext.getUserId();
        return favoriteMapper.selectFavoritePage(new Page<>(pageNum, pageSize), userId);
    }

    @Override
    public void addFavorite(Long dressId) {
        Long userId = UserContext.getUserId();

        // 检查礼服是否存在
        if (dressMapper.selectById(dressId) == null) {
            throw new BusinessException("礼服不存在");
        }

        // 检查是否已收藏
        Long count = count(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getDressId, dressId));
        if (count > 0) {
            throw new BusinessException("已收藏过此礼服");
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setDressId(dressId);
        
        try {
            save(favorite);
            log.info("添加收藏: userId={}, dressId={}", userId, dressId);
        } catch (DuplicateKeyException e) {
            // 处理并发情况下的唯一约束冲突
            log.warn("收藏重复: userId={}, dressId={}", userId, dressId);
            throw new BusinessException("已收藏过此礼服");
        }
    }

    @Override
    public void removeFavorite(Long dressId) {
        Long userId = UserContext.getUserId();

        remove(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getDressId, dressId));

        log.info("取消收藏: userId={}, dressId={}", userId, dressId);
    }

    @Override
    public boolean checkFavorite(Long dressId) {
        Long userId = UserContext.getUserId();
        Long count = count(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getDressId, dressId));
        return count > 0;
    }
}
