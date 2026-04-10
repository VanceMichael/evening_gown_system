package com.dress.rental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dress.rental.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单 Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 分页查询订单（含用户名）
     */
    IPage<Order> selectOrderPage(Page<Order> page, @Param("userId") Long userId,
                                  @Param("orderNo") String orderNo, @Param("status") Integer status);

    /**
     * 查询订单详情
     */
    Order selectOrderDetail(@Param("id") Long id);

    /**
     * 统计订单数量
     */
    Long countOrders(@Param("status") Integer status, @Param("startTime") LocalDateTime startTime,
                     @Param("endTime") LocalDateTime endTime);

    /**
     * 统计销售额
     */
    BigDecimal sumSalesAmount(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 按日期统计订单
     */
    List<Map<String, Object>> countOrdersByDate(@Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime);

    /**
     * 按日期统计销售额
     */
    List<Map<String, Object>> sumSalesByDate(@Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime);
}
