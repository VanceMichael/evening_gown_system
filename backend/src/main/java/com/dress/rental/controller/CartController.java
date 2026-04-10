package com.dress.rental.controller;

import com.dress.rental.common.Result;
import com.dress.rental.dto.CartItemDTO;
import com.dress.rental.entity.Cart;
import com.dress.rental.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Resource
    private CartService cartService;

    /**
     * 获取购物车
     */
    @GetMapping
    public Result<Cart> getCart() {
        return Result.success(cartService.getCart());
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public Result<Void> addItem(@Valid @RequestBody CartItemDTO dto) {
        cartService.addItem(dto);
        return Result.success();
    }

    /**
     * 更新购物车项数量
     */
    @PutMapping("/item/{id}")
    public Result<Void> updateQuantity(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        cartService.updateItemQuantity(id, params.get("quantity"));
        return Result.success();
    }

    /**
     * 删除购物车项
     */
    @DeleteMapping("/item/{id}")
    public Result<Void> removeItem(@PathVariable Long id) {
        cartService.removeItem(id);
        return Result.success();
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<Void> clearCart() {
        cartService.clearCart();
        return Result.success();
    }

    /**
     * 更新选中状态
     */
    @PutMapping("/item/{id}/selected")
    public Result<Void> updateSelected(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        cartService.updateSelected(id, params.get("selected"));
        return Result.success();
    }

    /**
     * 全选/取消全选
     */
    @PutMapping("/select-all")
    public Result<Void> selectAll(@RequestBody Map<String, Integer> params) {
        cartService.selectAll(params.get("selected"));
        return Result.success();
    }
}
