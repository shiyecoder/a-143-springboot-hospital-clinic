package com.hospital.mapper;

import com.hospital.entity.Medicine;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 药品Mapper接口
 * 提供药品的增删改查操作，支持按药品名称和分类搜索，以及库存更新
 *
 * @author hospital
 */
@Mapper
public interface MedicineMapper {

    /**
     * 根据ID查询药品信息
     *
     * @param id 药品ID
     * @return 药品实体
     */
    Medicine selectById(Long id);

    /**
     * 查询药品列表（支持条件搜索）
     *
     * @param medicineName 药品名称（模糊查询，可为空）
     * @param category     药品分类（精确匹配，可为空）
     * @return 药品列表
     */
    List<Medicine> selectList(@Param("medicineName") String medicineName, @Param("category") String category);

    /**
     * 查询所有药品（用于下拉选择等场景）
     *
     * @return 所有药品列表
     */
    List<Medicine> selectAll();

    /**
     * 新增药品
     *
     * @param medicine 药品实体
     * @return 影响行数
     */
    int insert(Medicine medicine);

    /**
     * 更新药品信息
     *
     * @param medicine 药品实体
     * @return 影响行数
     */
    int update(Medicine medicine);

    /**
     * 根据ID删除药品
     *
     * @param id 药品ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 更新药品库存（发药时扣减库存）
     * 使用负数的quantity表示扣减，正数表示增加
     *
     * @param id       药品ID
     * @param quantity 变动数量（正数为增加库存，负数为扣减库存）
     * @return 影响行数
     */
    int updateStock(@Param("id") Long id, @Param("quantity") int quantity);
}
