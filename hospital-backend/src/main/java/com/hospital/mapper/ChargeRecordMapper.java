package com.hospital.mapper;

import com.hospital.entity.ChargeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 收费记录Mapper接口
 * 提供收费记录的增删改查操作，支持多条件搜索和收入统计
 *
 * @author hospital
 */
@Mapper
public interface ChargeRecordMapper {

    /**
     * 根据ID查询收费记录（包含患者姓名等关联信息）
     *
     * @param id 收费记录ID
     * @return 收费记录实体
     */
    ChargeRecord selectById(Long id);

    /**
     * 查询收费记录列表（支持多条件搜索）
     *
     * @param patientId  患者ID（精确匹配，可为空）
     * @param chargeType 收费类型 1=挂号费 2=药费 3=检查费（精确匹配，可为空）
     * @param status     支付状态 0=未支付 1=已支付 2=已退款（精确匹配，可为空）
     * @param startDate  创建日期起始（范围查询，可为空）
     * @param endDate    创建日期结束（范围查询，可为空）
     * @return 收费记录列表
     */
    List<ChargeRecord> selectList(@Param("patientId") Long patientId,
                                  @Param("chargeType") Integer chargeType,
                                  @Param("status") Integer status,
                                  @Param("startDate") Date startDate,
                                  @Param("endDate") Date endDate,
                                  @Param("patientName") String patientName);

    /**
     * 新增收费记录
     *
     * @param chargeRecord 收费记录实体
     * @return 影响行数
     */
    int insert(ChargeRecord chargeRecord);

    /**
     * 更新收费记录信息
     *
     * @param chargeRecord 收费记录实体
     * @return 影响行数
     */
    int update(ChargeRecord chargeRecord);

    /**
     * 根据ID删除收费记录
     *
     * @param id 收费记录ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 更新收费记录支付状态
     *
     * @param id     收费记录ID
     * @param status 新状态（0=未支付 1=已支付 2=已退款）
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 查询今日收入总额（仅统计已支付的记录，用于首页统计面板）
     *
     * @return 今日收入总额
     */
    BigDecimal selectTodayIncome();

    /**
     * 查询指定日期范围内的收入总额（仅统计已支付的记录，用于统计分析）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 收入总额
     */
    BigDecimal selectIncomeByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
}
