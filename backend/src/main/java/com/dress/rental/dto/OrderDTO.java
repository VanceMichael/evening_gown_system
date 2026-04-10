package com.dress.rental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单请求
 */
@Data
public class OrderDTO {

    /**
     * 订单类型：1-购买，2-租赁
     */
    @NotNull(message = "订单类型不能为空")
    private Integer orderType;

    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    @NotBlank(message = "收货人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号格式")
    private String receiverPhone;

    @NotBlank(message = "收货地址不能为空")
    private String receiverAddress;

    private String remark;

    /**
     * 租赁开始时间
     */
    private LocalDateTime rentalStart;

    /**
     * 租赁结束时间
     */
    private LocalDateTime rentalEnd;

    @NotEmpty(message = "订单项不能为空")
    private List<OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        @NotNull(message = "礼服ID不能为空")
        private Long dressId;

        @NotBlank(message = "尺码不能为空")
        private String size;

        @NotNull(message = "数量不能为空")
        private Integer quantity;

        /**
         * 类型：1-购买，2-租赁
         */
        private Integer type;

        /**
         * 租赁天数
         */
        private Integer rentalDays;
    }
}
