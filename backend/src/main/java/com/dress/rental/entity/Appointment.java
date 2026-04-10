package com.dress.rental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预约实体
 */
@Data
@TableName("appointment")
public class Appointment implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long dressId;

    /**
     * 预约时间
     */
    private LocalDateTime appointmentTime;

    private String contactName;

    private String contactPhone;

    private String remark;

    /**
     * 状态：0-待确认，1-已确认，2-已完成，3-已取消
     */
    private Integer status;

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
     * 礼服名称（非数据库字段）
     */
    @TableField(exist = false)
    private String dressName;

    /**
     * 礼服图片（非数据库字段）
     */
    @TableField(exist = false)
    private String dressImage;
}
