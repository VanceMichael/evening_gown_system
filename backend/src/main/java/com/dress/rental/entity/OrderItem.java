package com.dress.rental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单项实体
 */
@Data
@TableName("dress_order_item")
public class OrderItem implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long dressId;

    private String dressName;

    private String dressImage;

    private String size;

    private Integer quantity;

    /**
     * 类型：1-购买，2-租赁
     */
    private Integer type;

    /**
     * 租赁天数
     */
    private Integer rentalDays;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 小计
     */
    private BigDecimal subtotal;
}
