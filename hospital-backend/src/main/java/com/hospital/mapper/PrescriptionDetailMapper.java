package com.hospital.mapper;

import com.hospital.entity.PrescriptionDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 处方明细Mapper接口
 * 提供处方明细的批量插入、按处方查询和按处方删除操作
 *
 * @author hospital
 */
@Mapper
public interface PrescriptionDetailMapper {

    /**
     * 根据处方ID查询该处方下所有药品明细
     *
     * @param prescriptionId 处方ID
     * @return 处方明细列表
     */
    List<PrescriptionDetail> selectByPrescriptionId(Long prescriptionId);

    /**
     * 批量插入处方明细（创建处方时一次性插入所有药品明细）
     *
     * @param list 处方明细列表
     * @return 影响行数
     */
    int insertBatch(@Param("list") List<PrescriptionDetail> list);

    /**
     * 根据处方ID删除该处方下所有药品明细
     * 通常在更新处方时先删除旧明细再插入新明细
     *
     * @param prescriptionId 处方ID
     * @return 影响行数
     */
    int deleteByPrescriptionId(Long prescriptionId);
}
