package com.hospital.controller;

import com.hospital.common.Constants;
import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.Doctor;
import com.hospital.entity.MedicalRecord;
import com.hospital.mapper.DoctorMapper;
import com.hospital.service.MedicalRecordService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 病历管理控制器
 * <p>
 * 负责处理病历记录的管理操作，包括：
 * - 病历列表分页查询（支持按患者ID、医生ID、科室ID筛选）
 * - 病历详情查询
 * - 新增病历
 * - 更新病历信息
 * - 删除病历
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/medicalRecord")
public class MedicalRecordController {

    @Resource
    private MedicalRecordService medicalRecordService;

    @Resource
    private DoctorMapper doctorMapper;

    /**
     * 分页查询病历列表（数据隔离：患者只看自己的，医生只看自己患者的，管理员看全部）
     */
    @GetMapping("/list")
    public Result<PageResult<MedicalRecord>> list(
            HttpServletRequest request,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String patientName,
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
        PageResult<MedicalRecord> pageResult = medicalRecordService.getList(
                patientId, doctorId, deptId, patientName, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询病历详情
     *
     * @param id 病历ID
     * @return 病历详细信息
     */
    @GetMapping("/{id}")
    public Result<MedicalRecord> getById(@PathVariable Long id) {
        MedicalRecord record = medicalRecordService.getById(id);
        return Result.success(record);
    }

    /**
     * 新增病历
     *
     * @param record 病历信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody MedicalRecord record) {
        medicalRecordService.add(record);
        return Result.success();
    }

    /**
     * 更新病历信息
     *
     * @param record 病历信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody MedicalRecord record) {
        medicalRecordService.update(record);
        return Result.success();
    }

    /**
     * 根据ID删除病历
     *
     * @param id 病历ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        medicalRecordService.delete(id);
        return Result.success();
    }
}
