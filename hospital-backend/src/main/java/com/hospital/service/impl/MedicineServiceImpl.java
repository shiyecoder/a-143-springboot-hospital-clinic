package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.Medicine;
import com.hospital.mapper.MedicineMapper;
import com.hospital.service.MedicineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 药品Service实现类
 * 实现药品相关的业务逻辑，包括药品的增删改查和全量查询
 *
 * @author hospital
 */
@Service
public class MedicineServiceImpl implements MedicineService {

    /** 注入药品Mapper，用于操作medicine表 */
    @Autowired
    private MedicineMapper medicineMapper;

    /**
     * 根据ID查询药品信息
     */
    @Override
    public Medicine getById(Long id) {
        return medicineMapper.selectById(id);
    }

    /**
     * 分页查询药品列表
     * 使用PageHelper插件实现分页，支持按药品名称模糊查询和分类筛选
     */
    @Override
    public PageResult<Medicine> getList(String medicineName, String category, int pageNum, int pageSize) {
        // 设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行查询
        List<Medicine> list = medicineMapper.selectList(medicineName, category);
        // 获取分页信息
        PageInfo<Medicine> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 查询所有药品（不分页，用于下拉选择等场景）
     */
    @Override
    public List<Medicine> getAll() {
        return medicineMapper.selectAll();
    }

    /**
     * 新增药品
     * 如果未设置状态，默认为上架（status=1）
     */
    @Override
    public void add(Medicine medicine) {
        if (medicine.getStatus() == null) {
            medicine.setStatus(1);
        }
        medicineMapper.insert(medicine);
    }

    /**
     * 更新药品信息
     */
    @Override
    public void update(Medicine medicine) {
        medicineMapper.update(medicine);
    }

    /**
     * 根据ID删除药品
     */
    @Override
    public void delete(Long id) {
        medicineMapper.deleteById(id);
    }
}
