package com.hospital.controller;

import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.Department;
import com.hospital.service.DepartmentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 科室管理控制器
 * <p>
 * 负责处理科室的管理操作，包括：
 * - 科室列表分页查询（支持按科室名称、状态筛选）
 * - 查询所有科室（用于下拉选择等场景）
 * - 科室详情查询
 * - 新增科室
 * - 更新科室信息
 * - 删除科室
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    /** 注入科室Service */
    @Resource
    private DepartmentService departmentService;

    /**
     * 分页查询科室列表
     *
     * @param deptName 科室名称（模糊查询，可为空）
     * @param status   科室状态（0=禁用 1=启用，可为空）
     * @param pageNum  当前页码，默认值为 1
     * @param pageSize 每页数量，默认值为 10
     * @return 科室分页数据
     */
    @GetMapping("/list")
    public Result<PageResult<Department>> list(
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Department> pageResult = departmentService.getList(deptName, status, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有科室（用于下拉选择等场景）
     *
     * @return 所有科室列表
     */
    @GetMapping("/all")
    public Result<List<Department>> getAll() {
        List<Department> list = departmentService.getAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询科室详情
     *
     * @param id 科室ID
     * @return 科室详细信息
     */
    @GetMapping("/{id}")
    public Result<Department> getById(@PathVariable Long id) {
        Department department = departmentService.getById(id);
        return Result.success(department);
    }

    /**
     * 新增科室
     *
     * @param department 科室信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Department department) {
        departmentService.add(department);
        return Result.success();
    }

    /**
     * 更新科室信息
     *
     * @param department 科室信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Department department) {
        departmentService.update(department);
        return Result.success();
    }

    /**
     * 根据ID删除科室
     *
     * @param id 科室ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return Result.success();
    }
}
