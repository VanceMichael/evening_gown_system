package com.dress.rental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车项实体
 */
@Data
@TableName("cart_item")
public class CartItem implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long cartId;

    private Long dressId;

    private String size;

    private Integer quantity;

    /**
     * 类型：1-购买，2-租赁
     */
    private Integer type;

    /**
     * 租赁天数（租赁时有效）
     */
    private Integer rentalDays;

    /**
     * 是否选中
     */
    private Integer selected;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 礼服名称（非数据库字段）
     */
    @TableField(exist = false)
    private String dressName;

    /**
     * 礼服图片（非数据库字段）
     */
    @TableField(exist = false)
    private String dressImage;

    /**
     * 礼服价格（非数据库字段）
     */
    @TableField(exist = false)
    private BigDecimal dressPrice;

    /**
     * 租赁价格（非数据库字段）
     */
    @TableField(exist = false)
    private BigDecimal rentalPrice;

    /**
     * 库存（非数据库字段）
     */
    @TableField(exist = false)
    private Integer stock;
}
