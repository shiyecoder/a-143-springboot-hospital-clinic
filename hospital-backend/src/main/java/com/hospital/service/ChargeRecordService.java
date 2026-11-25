package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.ChargeRecord;

/**
 * 收费记录Service接口
 * 定义收费记录相关的业务逻辑方法，包括收费记录的增删改查、支付和退款操作
 *
 * @author hospital
 */
public interface ChargeRecordService {

    /**
     * 根据ID查询收费记录（包含患者姓名等关联信息）
     *
     * @param id 收费记录ID
     * @return 收费记录实体
     */
    ChargeRecord getById(Long id);

    /**
     * 分页查询收费记录列表（支持按患者ID、收费类型、支付状态筛选）
     *
     * @param patientId  患者ID（精确匹配，可为空）
     * @param chargeType 收费类型 1=挂号费 2=药费 3=检查费（精确匹配，可为空）
     * @param status     支付状态 0=未支付 1=已支付 2=已退款（精确匹配，可为空）
     * @param pageNum    当前页码
     * @param pageSize   每页数量
     * @return 分页结果
     */
    PageResult<ChargeRecord> getList(Long patientId, Integer chargeType, Integer status, String patientName,
                                     int pageNum, int pageSize);

    /**
     * 新增收费记录
     * 自动生成收费编号chargeNo
     *
     * @param record 收费记录
     */
    void add(ChargeRecord record);

    /**
     * 更新收费记录
     *
     * @param record 收费记录
     */
    void update(ChargeRecord record);

    /**
     * 根据ID删除收费记录
     *
     * @param id 收费记录ID
     */
    void delete(Long id);

    /**
     * 收费记录支付操作
     * 更新支付方式和支付状态为已支付（status=1）
     *
     * @param id        收费记录ID
     * @param payMethod 支付方式（1=现金 2=医保 3=微信 4=支付宝）
     */
    void pay(Long id, Integer payMethod);

    /**
     * 收费记录退款操作
     * 更新支付状态为已退款（status=2）
     *
     * @param id 收费记录ID
     */
    void refund(Long id);
}
