package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.Doctor;

import java.util.List;

/**
 * 医生Service接口
 * 定义医生相关的业务逻辑方法，包括医生的增删改查、按科室查询和统计
 *
 * @author hospital
 */
public interface DoctorService {

    /**
     * 根据ID查询医生信息（包含科室名称等关联信息）
     *
     * @param id 医生ID
     * @return 医生实体
     */
    Doctor getById(Long id);

    /**
     * 分页查询医生列表（支持按姓名、科室ID、职称筛选）
     *
     * @param name     医生姓名（模糊查询，可为空）
     * @param deptId   科室ID（精确匹配，可为空）
     * @param title    职称（模糊查询，可为空）
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<Doctor> getList(String name, Long deptId, String title, int pageNum, int pageSize);

    /**
     * 根据科室ID查询该科室下所有医生
     *
     * @param deptId 科室ID
     * @return 医生列表
     */
    List<Doctor> getByDeptId(Long deptId);

    /**
     * 新增医生
     *
     * @param doctor 医生信息
     */
    void add(Doctor doctor);

    /**
     * 更新医生信息
     *
     * @param doctor 医生信息
     */
    void update(Doctor doctor);

    /**
     * 根据ID删除医生
     *
     * @param id 医生ID
     */
    void delete(Long id);

    /**
     * 查询医生总数
     *
     * @return 医生总数
     */
    int count();
}
