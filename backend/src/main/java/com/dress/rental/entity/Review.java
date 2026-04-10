package com.dress.rental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评价实体
 */
@Data
@TableName("review")
public class Review implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long dressId;

    private Long orderId;

    /**
     * 评分：1-5
     */
    private Integer rating;

    private String content;

    /**
     * 图片，多个用逗号分隔
     */
    private String images;

    /**
     * 状态：0-待审核，1-已通过，2-已拒绝
     */
    private Integer status;

    /**
     * 管理员回复
     */
    private String adminReply;

    private LocalDateTime replyTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    /**
     * 用户名（非数据库字段）
     */
    @TableField(exist = false)
    private String username;

    /**
     * 用户头像（非数据库字段）
     */
    @TableField(exist = false)
    private String userAvatar;

    /**
     * 礼服名称（非数据库字段）
     */
    @TableField(exist = false)
    private String dressName;
}
