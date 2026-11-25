package com.hospital.mapper;

import com.hospital.entity.Prescription;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 处方Mapper接口
 * 提供处方的增删改查操作，支持按患者、医生和状态搜索
 *
 * @author hospital
 */
@Mapper
public interface PrescriptionMapper {

    /**
     * 根据ID查询处方信息（包含患者姓名、医生姓名及处方明细列表等关联信息）
     *
     * @param id 处方ID
     * @return 处方实体
     */
    Prescription selectById(Long id);

    /**
     * 查询处方列表（支持条件搜索）
     *
     * @param patientId 患者ID（精确匹配，可为空）
     * @param doctorId  医生ID（精确匹配，可为空）
     * @param status    处方状态 0=待发药 1=已发药（精确匹配，可为空）
     * @return 处方列表
     */
    List<Prescription> selectList(@Param("patientId") Long patientId,
                                  @Param("doctorId") Long doctorId,
                                  @Param("status") Integer status,
                                  @Param("patientName") String patientName,
                                  @Param("doctorName") String doctorName);

    /**
     * 新增处方
     *
     * @param prescription 处方实体
     * @return 影响行数
     */
    int insert(Prescription prescription);

    /**
     * 更新处方信息
     *
     * @param prescription 处方实体
     * @return 影响行数
     */
    int update(Prescription prescription);

    /**
     * 根据ID删除处方
     *
     * @param id 处方ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 更新处方状态（如：从待发药变为已发药）
     *
     * @param id     处方ID
     * @param status 新状态（0=待发药 1=已发药）
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
