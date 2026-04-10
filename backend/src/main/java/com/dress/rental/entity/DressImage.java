package com.dress.rental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;

/**
 * 礼服图片实体
 */
@Data
@TableName("dress_image")
public class DressImage implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long dressId;

    private String url;

    private Integer sortOrder;

    /**
     * 是否主图：0-否，1-是
     */
    private Integer isMain;
}
