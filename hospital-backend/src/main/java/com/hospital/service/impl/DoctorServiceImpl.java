package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.Doctor;
import com.hospital.mapper.DoctorMapper;
import com.hospital.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 医生Service实现类
 * 实现医生相关的业务逻辑，包括医生的增删改查、按科室查询和统计
 *
 * @author hospital
 */
@Service
public class DoctorServiceImpl implements DoctorService {

    /** 注入医生Mapper，用于操作doctor表 */
    @Autowired
    private DoctorMapper doctorMapper;

    /**
     * 根据ID查询医生信息（包含科室名称等关联信息）
     */
    @Override
    public Doctor getById(Long id) {
        return doctorMapper.selectById(id);
    }

    /**
     * 分页查询医生列表
     * 使用PageHelper插件实现分页，支持按姓名、科室、职称筛选
     */
    @Override
    public PageResult<Doctor> getList(String name, Long deptId, String title, int pageNum, int pageSize) {
        // 设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行查询
        List<Doctor> list = doctorMapper.selectList(name, deptId, title);
        // 获取分页信息
        PageInfo<Doctor> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 根据科室ID查询该科室下所有医生
     */
    @Override
    public List<Doctor> getByDeptId(Long deptId) {
        return doctorMapper.selectByDeptId(deptId);
    }

    /**
     * 新增医生
     * 如果未设置状态，默认为启用（status=1）
     */
    @Override
    public void add(Doctor doctor) {
        if (doctor.getStatus() == null) {
            doctor.setStatus(1);
        }
        doctorMapper.insert(doctor);
    }

    /**
     * 更新医生信息
     */
    @Override
    public void update(Doctor doctor) {
        doctorMapper.update(doctor);
    }

    /**
     * 根据ID删除医生
     */
    @Override
    public void delete(Long id) {
        doctorMapper.deleteById(id);
    }

    /**
     * 查询医生总数
     */
    @Override
    public int count() {
        return doctorMapper.count();
    }
}
