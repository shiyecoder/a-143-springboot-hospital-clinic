package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.Department;
import com.hospital.mapper.DepartmentMapper;
import com.hospital.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 科室Service实现类
 * 实现科室相关的业务逻辑，包括科室的增删改查和全量查询
 *
 * @author hospital
 */
@Service
public class DepartmentServiceImpl implements DepartmentService {

    /** 注入科室Mapper，用于操作department表 */
    @Autowired
    private DepartmentMapper departmentMapper;

    /**
     * 根据ID查询科室信息
     */
    @Override
    public Department getById(Long id) {
        return departmentMapper.selectById(id);
    }

    /**
     * 分页查询科室列表
     * 使用PageHelper插件实现分页，支持按科室名称模糊查询和状态筛选
     */
    @Override
    public PageResult<Department> getList(String deptName, Integer status, int pageNum, int pageSize) {
        // 设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行查询
        List<Department> list = departmentMapper.selectList(deptName, status);
        // 获取分页信息
        PageInfo<Department> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 查询所有科室（不分页，用于下拉选择等场景）
     */
    @Override
    public List<Department> getAll() {
        return departmentMapper.selectAll();
    }

    /**
     * 新增科室
     * 如果未设置状态，默认为启用（status=1）
     */
    @Override
    public void add(Department dept) {
        if (dept.getStatus() == null) {
            dept.setStatus(1);
        }
        departmentMapper.insert(dept);
    }

    /**
     * 更新科室信息
     */
    @Override
    public void update(Department dept) {
        departmentMapper.update(dept);
    }

    /**
     * 根据ID删除科室
     */
    @Override
    public void delete(Long id) {
        departmentMapper.deleteById(id);
    }
}
