package com.hospital.controller;

import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.Doctor;
import com.hospital.service.DoctorService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 医生管理控制器
 * <p>
 * 负责处理医生信息的管理操作，包括：
 * - 医生列表分页查询（支持按姓名、科室ID、职称筛选）
 * - 查询所有医生（用于下拉选择等场景）
 * - 医生详情查询
 * - 根据科室ID查询医生列表
 * - 新增医生
 * - 更新医生信息
 * - 删除医生
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    /** 注入医生Service */
    @Resource
    private DoctorService doctorService;

    /**
     * 分页查询医生列表
     *
     * @param name     医生姓名（模糊查询，可为空）
     * @param deptId   科室ID（精确匹配，可为空）
     * @param title    职称（筛选条件，可为空）
     * @param pageNum  当前页码，默认值为 1
     * @param pageSize 每页数量，默认值为 10
     * @return 医生分页数据
     */
    @GetMapping("/list")
    public Result<PageResult<Doctor>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Doctor> pageResult = doctorService.getList(name, deptId, title, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有医生（用于下拉选择等场景）
     *
     * @return 所有医生列表
     */
    @GetMapping("/all")
    public Result<PageResult<Doctor>> getAll() {
        PageResult<Doctor> pageResult = doctorService.getList(null, null, null, 1, 1000);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询医生详情
     *
     * @param id 医生ID
     * @return 医生详细信息
     */
    @GetMapping("/{id}")
    public Result<Doctor> getById(@PathVariable Long id) {
        Doctor doctor = doctorService.getById(id);
        return Result.success(doctor);
    }

    /**
     * 根据科室ID查询医生列表
     *
     * @param deptId 科室ID
     * @return 该科室下的医生列表
     */
    @GetMapping("/byDept/{deptId}")
    public Result<List<Doctor>> getByDeptId(@PathVariable Long deptId) {
        List<Doctor> list = doctorService.getByDeptId(deptId);
        return Result.success(list);
    }

    /**
     * 新增医生
     *
     * @param doctor 医生信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Doctor doctor) {
        doctorService.add(doctor);
        return Result.success();
    }

    /**
     * 更新医生信息
     *
     * @param doctor 医生信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Doctor doctor) {
        doctorService.update(doctor);
        return Result.success();
    }

    /**
     * 根据ID删除医生
     *
     * @param id 医生ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return Result.success();
    }
}
