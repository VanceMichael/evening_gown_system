package com.dress.rental.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dress.rental.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 预约 Mapper
 */
@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

    /**
     * 分页查询预约
     */
    IPage<Appointment> selectAppointmentPage(Page<Appointment> page, @Param("userId") Long userId,
                                              @Param("status") Integer status);

    /**
     * 查询预约详情
     */
    Appointment selectAppointmentDetail(@Param("id") Long id);
}
