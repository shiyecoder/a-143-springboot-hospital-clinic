package com.hospital.mapper;

import com.hospital.entity.Department;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 科室Mapper接口
 * 提供科室的增删改查操作，支持按科室名称和状态搜索
 *
 * @author hospital
 */
@Mapper
public interface DepartmentMapper {

    /**
     * 根据ID查询科室信息
     *
     * @param id 科室ID
     * @return 科室实体
     */
    Department selectById(Long id);

    /**
     * 查询科室列表（支持条件搜索）
     *
     * @param deptName 科室名称（模糊查询，可为空）
     * @param status   科室状态（精确匹配，可为空）
     * @return 科室列表
     */
    List<Department> selectList(@Param("deptName") String deptName, @Param("status") Integer status);

    /**
     * 查询所有科室（用于下拉选择等场景）
     *
     * @return 所有科室列表
     */
    List<Department> selectAll();

    /**
     * 新增科室
     *
     * @param department 科室实体
     * @return 影响行数
     */
    int insert(Department department);

    /**
     * 更新科室信息
     *
     * @param department 科室实体
     * @return 影响行数
     */
    int update(Department department);

    /**
     * 根据ID删除科室
     *
     * @param id 科室ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
