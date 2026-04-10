package com.dress.rental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dress.rental.entity.Payment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付 Mapper
 */
@Mapper
public interface PaymentMapper extends BaseMapper<Payment> {
}
