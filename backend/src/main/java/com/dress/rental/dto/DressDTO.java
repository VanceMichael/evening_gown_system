package com.dress.rental.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 礼服请求
 */
@Data
public class DressDTO {

    private Long id;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @NotBlank(message = "名称不能为空")
    private String name;

    private String description;

    @NotNull(message = "购买价格不能为空")
    @DecimalMin(value = "0", message = "购买价格不能小于0")
    @DecimalMax(value = "99999", message = "购买价格不能超过99999")
    private BigDecimal price;

    @NotNull(message = "租赁价格不能为空")
    @DecimalMin(value = "0", message = "租赁价格不能小于0")
    @DecimalMax(value = "99999", message = "租赁价格不能超过99999")
    private BigDecimal rentalPrice;

    private String brand;

    private String color;

    private String material;

    @NotBlank(message = "主图不能为空")
    private String mainImage;

    private Integer stock;

    private Integer status;

    private List<String> images;

    private List<SizeDTO> sizes;

    @Data
    public static class SizeDTO {
        private String size;
        private Integer stock;
    }
}
