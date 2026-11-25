package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.MedicalRecord;

/**
 * 病历Service接口
 * 定义病历相关的业务逻辑方法，包括病历的增删改查
 *
 * @author hospital
 */
public interface MedicalRecordService {

    /**
     * 根据ID查询病历信息（包含患者姓名、医生姓名、科室名称等关联信息）
     *
     * @param id 病历ID
     * @return 病历实体
     */
    MedicalRecord getById(Long id);

    /**
     * 分页查询病历列表（支持按患者ID、医生ID、科室ID筛选）
     *
     * @param patientId 患者ID（精确匹配，可为空）
     * @param doctorId  医生ID（精确匹配，可为空）
     * @param deptId    科室ID（精确匹配，可为空）
     * @param pageNum   当前页码
     * @param pageSize  每页数量
     * @return 分页结果
     */
    PageResult<MedicalRecord> getList(Long patientId, Long doctorId, Long deptId, String patientName,
                                     int pageNum, int pageSize);

    /**
     * 新增病历记录
     * 自动生成病历编号recordNo
     *
     * @param record 病历信息
     */
    void add(MedicalRecord record);

    /**
     * 更新病历信息
     *
     * @param record 病历信息
     */
    void update(MedicalRecord record);

    /**
     * 根据ID删除病历记录
     *
     * @param id 病历ID
     */
    void delete(Long id);
}
