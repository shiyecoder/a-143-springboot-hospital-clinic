package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.Prescription;

/**
 * 处方Service接口
 * 定义处方相关的业务逻辑方法，包括处方的增删改查、状态更新等
 * 处方包含处方明细（药品列表），创建和删除时需同步处理明细数据
 *
 * @author hospital
 */
public interface PrescriptionService {

    /**
     * 根据ID查询处方信息（包含处方明细列表）
     *
     * @param id 处方ID
     * @return 处方实体（含明细列表）
     */
    Prescription getById(Long id);

    /**
     * 分页查询处方列表（支持按患者ID、医生ID、状态筛选）
     *
     * @param patientId 患者ID（精确匹配，可为空）
     * @param doctorId  医生ID（精确匹配，可为空）
     * @param status    处方状态 0=待发药 1=已发药（精确匹配，可为空）
     * @param pageNum   当前页码
     * @param pageSize  每页数量
     * @return 分页结果
     */
    PageResult<Prescription> getList(Long patientId, Long doctorId, Integer status,
                                     String patientName, String doctorName, int pageNum, int pageSize);

    /**
     * 新增处方（含处方明细）
     * 自动生成处方编号prescriptionNo，保存明细数据，计算总金额totalAmount
     *
     * @param prescription 处方信息（含明细列表）
     */
    void add(Prescription prescription);

    /**
     * 更新处方信息
     *
     * @param prescription 处方信息
     */
    void update(Prescription prescription);

    /**
     * 根据ID删除处方（同时删除处方明细）
     *
     * @param id 处方ID
     */
    void delete(Long id);

    /**
     * 更新处方状态（如：从待发药变为已发药）
     *
     * @param id     处方ID
     * @param status 新状态（0=待发药 1=已发药）
     */
    void updateStatus(Long id, Integer status);
}
