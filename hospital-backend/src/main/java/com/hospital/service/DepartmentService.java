package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.Department;

import java.util.List;

/**
 * 科室Service接口
 * 定义科室相关的业务逻辑方法，包括科室的增删改查和全量查询
 *
 * @author hospital
 */
public interface DepartmentService {

    /**
     * 根据ID查询科室信息
     *
     * @param id 科室ID
     * @return 科室实体
     */
    Department getById(Long id);

    /**
     * 分页查询科室列表（支持按科室名称和状态筛选）
     *
     * @param deptName 科室名称（模糊查询，可为空）
     * @param status   科室状态（精确匹配，可为空）
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<Department> getList(String deptName, Integer status, int pageNum, int pageSize);

    /**
     * 查询所有科室（用于下拉选择等场景）
     *
     * @return 所有科室列表
     */
    List<Department> getAll();

    /**
     * 新增科室
     *
     * @param dept 科室信息
     */
    void add(Department dept);

    /**
     * 更新科室信息
     *
     * @param dept 科室信息
     */
    void update(Department dept);

    /**
     * 根据ID删除科室
     *
     * @param id 科室ID
     */
    void delete(Long id);
}
