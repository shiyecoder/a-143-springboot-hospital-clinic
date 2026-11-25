package com.hospital.controller;

import com.hospital.common.Constants;
import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.mapper.DoctorMapper;
import com.hospital.service.AppointmentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 预约挂号管理控制器
 * <p>
 * 负责处理预约挂号的管理操作，包括：
 * - 预约列表分页查询（支持按患者ID、医生ID、科室ID、状态、日期筛选）
 * - 预约详情查询
 * - 新增预约
 * - 更新预约信息
 * - 删除预约
 * - 更新预约状态（如：待就诊 -> 已完成）
 * - 取消预约
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {

    @Resource
    private AppointmentService appointmentService;

    @Resource
    private DoctorMapper doctorMapper;

    /**
     * 分页查询预约列表（数据隔离：患者只看自己的，医生只看自己患者的，管理员看全部）
     */
    @GetMapping("/list")
    public Result<PageResult<Appointment>> list(
            HttpServletRequest request,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String appointmentDate,
            @RequestParam(required = false) String patientName,
            @RequestParam(required = false) String doctorName,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        String roleKey = (String) request.getAttribute(Constants.REQUEST_ROLE_KEY);
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        if (Constants.ROLE_PATIENT.equals(roleKey)) {
            patientId = userId;
        } else if (Constants.ROLE_DOCTOR.equals(roleKey)) {
            Doctor doctor = doctorMapper.selectByUserId(userId);
            if (doctor != null) doctorId = doctor.getId();
        }
        PageResult<Appointment> pageResult = appointmentService.getList(
                patientId, doctorId, deptId, status, appointmentDate, patientName, doctorName, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询预约详情
     *
     * @param id 预约ID
     * @return 预约详细信息
     */
    @GetMapping("/{id}")
    public Result<Appointment> getById(@PathVariable Long id) {
        Appointment appointment = appointmentService.getById(id);
        return Result.success(appointment);
    }

    /**
     * 新增预约（患者角色自动绑定自己的ID）
     */
    @PostMapping("/add")
    public Result<?> add(HttpServletRequest request, @RequestBody Appointment appointment) {
        String roleKey = (String) request.getAttribute(Constants.REQUEST_ROLE_KEY);
        Long userId = (Long) request.getAttribute(Constants.REQUEST_USER_ID);
        if (Constants.ROLE_PATIENT.equals(roleKey)) {
            appointment.setPatientId(userId);
        }
        appointmentService.add(appointment);
        return Result.success();
    }

    /**
     * 更新预约信息
     *
     * @param appointment 预约信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Appointment appointment) {
        appointmentService.update(appointment);
        return Result.success();
    }

    /**
     * 根据ID删除预约
     *
     * @param id 预约ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        appointmentService.delete(id);
        return Result.success();
    }

    /**
     * 更新预约状态
     *
     * @param params 包含 id（预约ID）和 status（目标状态）的参数
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        appointmentService.updateStatus(id, status);
        return Result.success();
    }

    /**
     * 取消预约
     *
     * @param id 预约ID
     * @return 操作结果
     */
    @PutMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id) {
        appointmentService.cancel(id);
        return Result.success("预约已取消");
    }
}
