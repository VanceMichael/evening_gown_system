package com.dress.rental.service;

import com.dress.rental.dto.CartItemDTO;
import com.dress.rental.entity.Cart;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 获取购物车
     */
    Cart getCart();

    /**
     * 添加商品到购物车
     */
    void addItem(CartItemDTO dto);

    /**
     * 更新购物车项数量
     */
    void updateItemQuantity(Long itemId, Integer quantity);

    /**
     * 删除购物车项
     */
    void removeItem(Long itemId);

    /**
     * 清空购物车
     */
    void clearCart();

    /**
     * 更新选中状态
     */
    void updateSelected(Long itemId, Integer selected);

    /**
     * 全选/取消全选
     */
    void selectAll(Integer selected);
}
