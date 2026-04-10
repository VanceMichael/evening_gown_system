package com.dress.rental.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dress.rental.common.Constants;
import com.dress.rental.dto.CartItemDTO;
import com.dress.rental.entity.Cart;
import com.dress.rental.entity.CartItem;
import com.dress.rental.entity.Dress;
import com.dress.rental.entity.DressSize;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.mapper.CartItemMapper;
import com.dress.rental.mapper.CartMapper;
import com.dress.rental.mapper.DressMapper;
import com.dress.rental.mapper.DressSizeMapper;
import com.dress.rental.service.CartService;
import com.dress.rental.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 购物车服务实现
 */
@Slf4j
@Service
public class CartServiceImpl implements CartService {

    @Resource
    private CartMapper cartMapper;

    @Resource
    private CartItemMapper cartItemMapper;

    @Resource
    private DressMapper dressMapper;

    @Resource
    private DressSizeMapper dressSizeMapper;

    @Override
    public Cart getCart() {
        Long userId = UserContext.getUserId();
        Cart cart = getOrCreateCart(userId);
        
        // 查询购物车项
        List<CartItem> items = cartItemMapper.selectCartItems(cart.getId());
        cart.setItems(items);
        
        return cart;
    }

    @Override
    public void addItem(CartItemDTO dto) {
        Long userId = UserContext.getUserId();
        Cart cart = getOrCreateCart(userId);

        // 验证礼服
        Dress dress = dressMapper.selectById(dto.getDressId());
        if (dress == null) {
            throw new BusinessException("礼服不存在");
        }
        if (dress.getStatus() != Constants.Status.ENABLED) {
            throw new BusinessException("礼服已下架");
        }
        
        // 验证尺码库存
        DressSize dressSize = dressSizeMapper.selectOne(new LambdaQueryWrapper<DressSize>()
                .eq(DressSize::getDressId, dto.getDressId())
                .eq(DressSize::getSize, dto.getSize()));
        if (dressSize == null) {
            throw new BusinessException("该尺码不存在");
        }
        if (dressSize.getStock() < dto.getQuantity()) {
            throw new BusinessException("该尺码库存不足");
        }

        // 验证类型：1-购买，2-租赁
        if (dto.getType() == null || (dto.getType() != 1 && dto.getType() != 2)) {
            throw new BusinessException("请选择购买或租赁");
        }
        
        // 如果是租赁，验证租赁天数
        int rentalDays = 0;
        if (dto.getType() == 2) {
            if (dto.getRentalDays() == null || dto.getRentalDays() < 1) {
                throw new BusinessException("请选择租赁天数");
            }
            rentalDays = dto.getRentalDays();
        }

        // 检查是否已在购物车（相同礼服、尺码、类型、租赁天数视为同一项）
        LambdaQueryWrapper<CartItem> queryWrapper = new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getCartId, cart.getId())
                .eq(CartItem::getDressId, dto.getDressId())
                .eq(CartItem::getSize, dto.getSize())
                .eq(CartItem::getType, dto.getType());
        
        // 租赁类型还需要匹配租赁天数
        if (dto.getType() == 2) {
            queryWrapper.eq(CartItem::getRentalDays, rentalDays);
        }
        
        CartItem existItem = cartItemMapper.selectOne(queryWrapper);

        if (existItem != null) {
            // 已存在，更新数量
            int newQuantity = existItem.getQuantity() + dto.getQuantity();
            if (newQuantity > dressSize.getStock()) {
                throw new BusinessException("该尺码库存不足");
            }
            existItem.setQuantity(newQuantity);
            cartItemMapper.updateById(existItem);
        } else {
            // 不存在，新增
            CartItem item = new CartItem();
            item.setCartId(cart.getId());
            item.setDressId(dto.getDressId());
            item.setSize(dto.getSize());
            item.setQuantity(dto.getQuantity());
            item.setType(dto.getType());
            item.setRentalDays(rentalDays);
            item.setSelected(1);
            cartItemMapper.insert(item);
        }

        log.info("添加购物车: userId={}, dressId={}, type={}, rentalDays={}", userId, dto.getDressId(), dto.getType(), rentalDays);
    }

    @Override
    public void updateItemQuantity(Long itemId, Integer quantity) {
        CartItem item = cartItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("购物车项不存在");
        }

        // 验证尺码库存
        DressSize dressSize = dressSizeMapper.selectOne(new LambdaQueryWrapper<DressSize>()
                .eq(DressSize::getDressId, item.getDressId())
                .eq(DressSize::getSize, item.getSize()));
        if (dressSize != null && quantity > dressSize.getStock()) {
            throw new BusinessException("该尺码库存不足");
        }

        if (quantity <= 0) {
            cartItemMapper.deleteById(itemId);
        } else {
            item.setQuantity(quantity);
            cartItemMapper.updateById(item);
        }

        log.info("更新购物车数量: itemId={}, quantity={}", itemId, quantity);
    }

    @Override
    public void removeItem(Long itemId) {
        cartItemMapper.deleteById(itemId);
        log.info("删除购物车项: itemId={}", itemId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart() {
        Long userId = UserContext.getUserId();
        Cart cart = getOrCreateCart(userId);

        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getCartId, cart.getId()));

        log.info("清空购物车: userId={}", userId);
    }

    @Override
    public void updateSelected(Long itemId, Integer selected) {
        CartItem item = cartItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("购物车项不存在");
        }
        item.setSelected(selected);
        cartItemMapper.updateById(item);
    }

    @Override
    public void selectAll(Integer selected) {
        Long userId = UserContext.getUserId();
        Cart cart = getOrCreateCart(userId);

        cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getCartId, cart.getId()))
                .forEach(item -> {
                    item.setSelected(selected);
                    cartItemMapper.updateById(item);
                });
    }

    private Cart getOrCreateCart(Long userId) {
        Cart cart = cartMapper.selectOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId));
        
        if (cart == null) {
            cart = new Cart();
            cart.setUserId(userId);
            cartMapper.insert(cart);
        }
        
        return cart;
    }
}
