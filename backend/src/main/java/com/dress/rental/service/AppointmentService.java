package com.dress.rental.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dress.rental.dto.AppointmentDTO;
import com.dress.rental.entity.Appointment;

/**
 * 预约服务接口
 */
public interface AppointmentService extends IService<Appointment> {

    /**
     * 分页查询预约
     */
    IPage<Appointment> pageAppointments(Integer pageNum, Integer pageSize, Long userId, Integer status);

    /**
     * 获取预约详情
     */
    Appointment getDetail(Long id);

    /**
     * 创建预约
     */
    void createAppointment(AppointmentDTO dto);

    /**
     * 更新预约状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 取消预约
     */
    void cancelAppointment(Long id);

    /**
     * 获取我的预约
     */
    IPage<Appointment> getMyAppointments(Integer pageNum, Integer pageSize, Integer status);
}
