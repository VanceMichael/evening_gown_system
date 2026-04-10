package com.dress.rental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;

/**
 * 礼服尺码实体
 */
@Data
@TableName("dress_size")
public class DressSize implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long dressId;

    private String size;

    private Integer stock;
}
