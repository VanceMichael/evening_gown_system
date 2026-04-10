package com.dress.rental.controller;

import com.dress.rental.annotation.AdminOnly;
import com.dress.rental.annotation.OperationLog;
import com.dress.rental.common.PageResult;
import com.dress.rental.common.Result;
import com.dress.rental.dto.AppointmentDTO;
import com.dress.rental.entity.Appointment;
import com.dress.rental.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 预约控制器
 */
@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {

    @Resource
    private AppointmentService appointmentService;

    @AdminOnly
    @GetMapping("/list")
    public Result<PageResult<Appointment>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(PageResult.of(appointmentService.pageAppointments(pageNum, pageSize, userId, status)));
    }

    /**
     * 预约详情
     */
    @GetMapping("/{id}")
    public Result<Appointment> detail(@PathVariable Long id) {
        return Result.success(appointmentService.getDetail(id));
    }

    /**
     * 创建预约
     */
    @PostMapping
    @OperationLog(module = "预约管理", operation = "创建预约")
    public Result<Void> create(@Valid @RequestBody AppointmentDTO dto) {
        appointmentService.createAppointment(dto);
        return Result.success();
    }

    @AdminOnly
    @PutMapping("/{id}/status")
    @OperationLog(module = "预约管理", operation = "更新预约状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        appointmentService.updateStatus(id, params.get("status"));
        return Result.success();
    }

    /**
     * 取消预约
     */
    @DeleteMapping("/{id}")
    @OperationLog(module = "预约管理", operation = "取消预约")
    public Result<Void> cancel(@PathVariable Long id) {
        appointmentService.cancelAppointment(id);
        return Result.success();
    }

    /**
     * 我的预约
     */
    @GetMapping("/my")
    public Result<PageResult<Appointment>> myAppointments(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(PageResult.of(appointmentService.getMyAppointments(pageNum, pageSize, status)));
    }
}
