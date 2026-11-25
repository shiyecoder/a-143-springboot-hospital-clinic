package com.hospital.mapper;

import com.hospital.entity.Doctor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 医生Mapper接口
 * 提供医生的增删改查操作，支持按姓名、科室、职称搜索
 *
 * @author hospital
 */
@Mapper
public interface DoctorMapper {

    /**
     * 根据ID查询医生信息（包含科室名称等关联信息）
     *
     * @param id 医生ID
     * @return 医生实体
     */
    Doctor selectById(Long id);

    /**
     * 查询医生列表（支持条件搜索）
     *
     * @param name   医生姓名（模糊查询，可为空）
     * @param deptId 科室ID（精确匹配，可为空）
     * @param title  职称（模糊查询，可为空）
     * @return 医生列表
     */
    List<Doctor> selectList(@Param("name") String name, @Param("deptId") Long deptId, @Param("title") String title);

    /**
     * 根据科室ID查询该科室下所有医生
     *
     * @param deptId 科室ID
     * @return 医生列表
     */
    List<Doctor> selectByDeptId(Long deptId);

    /**
     * 根据关联用户ID查询医生信息
     *
     * @param userId 系统用户ID
     * @return 医生实体
     */
    Doctor selectByUserId(Long userId);

    /**
     * 新增医生
     *
     * @param doctor 医生实体
     * @return 影响行数
     */
    int insert(Doctor doctor);

    /**
     * 更新医生信息
     *
     * @param doctor 医生实体
     * @return 影响行数
     */
    int update(Doctor doctor);

    /**
     * 根据ID删除医生
     *
     * @param id 医生ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 查询医生总数
     *
     * @return 医生总数
     */
    int count();
}
