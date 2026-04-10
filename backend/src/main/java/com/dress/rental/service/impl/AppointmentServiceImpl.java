package com.dress.rental.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dress.rental.common.Constants;
import com.dress.rental.dto.AppointmentDTO;
import com.dress.rental.entity.Appointment;
import com.dress.rental.entity.Dress;
import com.dress.rental.exception.BusinessException;
import com.dress.rental.mapper.AppointmentMapper;
import com.dress.rental.mapper.DressMapper;
import com.dress.rental.service.AppointmentService;
import com.dress.rental.util.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 预约服务实现
 */
@Slf4j
@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements AppointmentService {

    @Resource
    private AppointmentMapper appointmentMapper;

    @Resource
    private DressMapper dressMapper;

    @Override
    public IPage<Appointment> pageAppointments(Integer pageNum, Integer pageSize, Long userId, Integer status) {
        return appointmentMapper.selectAppointmentPage(new Page<>(pageNum, pageSize), userId, status);
    }

    @Override
    public Appointment getDetail(Long id) {
        Appointment appointment = appointmentMapper.selectAppointmentDetail(id);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        Long currentUserId = UserContext.getUserId();
        Integer role = UserContext.getRole();
        if (role == null || role < Constants.UserRole.ADMIN) {
            if (!appointment.getUserId().equals(currentUserId)) {
                throw new BusinessException(403, "无权查看此预约");
            }
        }

        return appointment;
    }

    @Override
    public void createAppointment(AppointmentDTO dto) {
        Long userId = UserContext.getUserId();

        // 验证礼服
        Dress dress = dressMapper.selectById(dto.getDressId());
        if (dress == null) {
            throw new BusinessException("礼服不存在");
        }
        if (dress.getStatus() != Constants.Status.ENABLED) {
            throw new BusinessException("礼服已下架");
        }

        // 验证预约时间
        if (dto.getAppointmentTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("预约时间不能早于当前时间");
        }

        Appointment appointment = new Appointment();
        appointment.setUserId(userId);
        appointment.setDressId(dto.getDressId());
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setContactName(dto.getContactName());
        appointment.setContactPhone(dto.getContactPhone());
        appointment.setRemark(dto.getRemark());
        appointment.setStatus(Constants.AppointmentStatus.PENDING);

        save(appointment);
        log.info("创建预约成功: appointmentId={}, userId={}", appointment.getId(), userId);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Appointment appointment = getById(id);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        appointment.setStatus(status);
        updateById(appointment);
        log.info("更新预约状态: appointmentId={}, status={}", id, status);
    }

    @Override
    public void cancelAppointment(Long id) {
        Long userId = UserContext.getUserId();
        Appointment appointment = getById(id);
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }

        // 检查权限
        Integer role = UserContext.getRole();
        if (role < Constants.UserRole.ADMIN && !appointment.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此预约");
        }

        if (appointment.getStatus() != Constants.AppointmentStatus.PENDING &&
            appointment.getStatus() != Constants.AppointmentStatus.CONFIRMED) {
            throw new BusinessException("当前状态不可取消");
        }

        appointment.setStatus(Constants.AppointmentStatus.CANCELLED);
        updateById(appointment);
        log.info("取消预约: appointmentId={}", id);
    }

    @Override
    public IPage<Appointment> getMyAppointments(Integer pageNum, Integer pageSize, Integer status) {
        Long userId = UserContext.getUserId();
        return pageAppointments(pageNum, pageSize, userId, status);
    }
}
