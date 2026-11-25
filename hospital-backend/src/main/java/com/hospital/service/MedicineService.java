package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.Medicine;

import java.util.List;

/**
 * 药品Service接口
 * 定义药品相关的业务逻辑方法，包括药品的增删改查和全量查询
 *
 * @author hospital
 */
public interface MedicineService {

    /**
     * 根据ID查询药品信息
     *
     * @param id 药品ID
     * @return 药品实体
     */
    Medicine getById(Long id);

    /**
     * 分页查询药品列表（支持按药品名称和分类筛选）
     *
     * @param medicineName 药品名称（模糊查询，可为空）
     * @param category     药品分类（精确匹配，可为空）
     * @param pageNum      当前页码
     * @param pageSize     每页数量
     * @return 分页结果
     */
    PageResult<Medicine> getList(String medicineName, String category, int pageNum, int pageSize);

    /**
     * 查询所有药品（用于下拉选择等场景）
     *
     * @return 所有药品列表
     */
    List<Medicine> getAll();

    /**
     * 新增药品
     *
     * @param medicine 药品信息
     */
    void add(Medicine medicine);

    /**
     * 更新药品信息
     *
     * @param medicine 药品信息
     */
    void update(Medicine medicine);

    /**
     * 根据ID删除药品
     *
     * @param id 药品ID
     */
    void delete(Long id);
}
