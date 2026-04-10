package com.dress.rental.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 购物车项请求
 */
@Data
public class CartItemDTO {

    @NotNull(message = "礼服ID不能为空")
    private Long dressId;

    @NotBlank(message = "尺码不能为空")
    private String size;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量最少为1")
    private Integer quantity;

    /**
     * 类型：1-购买，2-租赁
     */
    @NotNull(message = "类型不能为空")
    private Integer type;

    /**
     * 租赁天数（租赁时必填）
     */
    private Integer rentalDays;
}
