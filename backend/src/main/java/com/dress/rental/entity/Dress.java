package com.dress.rental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 礼服实体
 */
@Data
@TableName("dress")
public class Dress implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long categoryId;

    private String name;

    private String description;

    /**
     * 购买价格
     */
    private BigDecimal price;

    /**
     * 租赁价格（每天）
     */
    private BigDecimal rentalPrice;

    private String brand;

    private String color;

    private String material;

    private String mainImage;

    private Integer stock;

    private Integer sales;

    /**
     * 评分
     */
    private BigDecimal rating;

    /**
     * 状态：0-下架，1-上架
     */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    /**
     * 分类名称（非数据库字段）
     */
    @TableField(exist = false)
    private String categoryName;

    /**
     * 图片列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<DressImage> images;

    /**
     * 尺码列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<DressSize> sizes;
}
