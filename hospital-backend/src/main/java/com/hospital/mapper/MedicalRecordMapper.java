package com.hospital.mapper;

import com.hospital.entity.MedicalRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

/**
 * 病历Mapper接口
 * 提供病历的增删改查操作，支持按患者、医生、科室和就诊日期范围搜索
 *
 * @author hospital
 */
@Mapper
public interface MedicalRecordMapper {

    /**
     * 根据ID查询病历信息（包含患者姓名、医生姓名、科室名称等关联信息）
     *
     * @param id 病历ID
     * @return 病历实体
     */
    MedicalRecord selectById(Long id);

    /**
     * 查询病历列表（支持多条件搜索）
     *
     * @param patientId      患者ID（精确匹配，可为空）
     * @param doctorId       医生ID（精确匹配，可为空）
     * @param deptId         科室ID（精确匹配，可为空）
     * @param visitDateStart 就诊日期起始（范围查询，可为空）
     * @param visitDateEnd   就诊日期结束（范围查询，可为空）
     * @return 病历列表
     */
    List<MedicalRecord> selectList(@Param("patientId") Long patientId,
                                   @Param("doctorId") Long doctorId,
                                   @Param("deptId") Long deptId,
                                   @Param("visitDateStart") Date visitDateStart,
                                   @Param("visitDateEnd") Date visitDateEnd,
                                   @Param("patientName") String patientName);

    /**
     * 新增病历记录
     *
     * @param medicalRecord 病历实体
     * @return 影响行数
     */
    int insert(MedicalRecord medicalRecord);

    /**
     * 更新病历信息
     *
     * @param medicalRecord 病历实体
     * @return 影响行数
     */
    int update(MedicalRecord medicalRecord);

    /**
     * 根据ID删除病历记录
     *
     * @param id 病历ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
