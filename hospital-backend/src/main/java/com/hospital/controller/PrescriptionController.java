package com.hospital.controller;

import com.hospital.common.Constants;
import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.Doctor;
import com.hospital.entity.Prescription;
import com.hospital.mapper.DoctorMapper;
import com.hospital.service.PrescriptionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 处方管理控制器
 * <p>
 * 负责处理处方的管理操作，包括：
 * - 处方列表分页查询（支持按患者ID、医生ID、状态筛选）
 * - 处方详情查询（包含处方明细列表）
 * - 新增处方（含处方明细）
 * - 更新处方信息
 * - 删除处方
 * - 更新处方状态（如：待发药 -> 已发药）
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/prescription")
public class PrescriptionController {

    @Resource
    private PrescriptionService prescriptionService;

    @Resource
    private DoctorMapper doctorMapper;

    /**
     * 分页查询处方列表（数据隔离：患者只看自己的，医生只看自己患者的，管理员看全部）
     */
    @GetMapping("/list")
    public Result<PageResult<Prescription>> list(
            HttpServletRequest request,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Integer status,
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
        PageResult<Prescription> pageResult = prescriptionService.getList(
                patientId, doctorId, status, patientName, doctorName, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询处方详情（包含处方明细列表）
     *
     * @param id 处方ID
     * @return 处方详细信息（含明细列表）
     */
    @GetMapping("/{id}")
    public Result<Prescription> getById(@PathVariable Long id) {
        Prescription prescription = prescriptionService.getById(id);
        return Result.success(prescription);
    }

    /**
     * 新增处方（含处方明细）
     *
     * @param prescription 处方信息（含 details 明细列表）
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Prescription prescription) {
        prescriptionService.add(prescription);
        return Result.success();
    }

    /**
     * 更新处方信息
     *
     * @param prescription 处方信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Prescription prescription) {
        prescriptionService.update(prescription);
        return Result.success();
    }

    /**
     * 根据ID删除处方
     *
     * @param id 处方ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        prescriptionService.delete(id);
        return Result.success();
    }

    /**
     * 更新处方状态
     *
     * @param params 包含 id（处方ID）和 status（目标状态）的参数
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = Integer.valueOf(params.get("status").toString());
        prescriptionService.updateStatus(id, status);
        return Result.success();
    }
}
