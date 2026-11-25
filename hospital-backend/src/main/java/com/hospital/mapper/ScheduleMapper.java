package com.hospital.mapper;

import com.hospital.entity.Schedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

/**
 * 医生排班Mapper接口
 * 提供排班的增删改查操作，支持按医生、日期、时段搜索
 *
 * @author hospital
 */
@Mapper
public interface ScheduleMapper {

    /**
     * 根据ID查询排班信息（包含医生姓名、科室名称等关联信息）
     *
     * @param id 排班ID
     * @return 排班实体
     */
    Schedule selectById(Long id);

    /**
     * 查询排班列表（支持条件搜索）
     *
     * @param doctorId     医生ID（精确匹配，可为空）
     * @param scheduleDate 排班日期（精确匹配，可为空）
     * @param timePeriod   时段 1=上午 2=下午（精确匹配，可为空）
     * @return 排班列表
     */
    List<Schedule> selectList(@Param("doctorId") Long doctorId,
                              @Param("scheduleDate") Date scheduleDate,
                              @Param("timePeriod") Integer timePeriod);

    /**
     * 根据医生ID和日期查询排班信息
     * 用于判断医生在某天是否已有排班
     *
     * @param doctorId     医生ID
     * @param scheduleDate 排班日期
     * @return 排班列表
     */
    List<Schedule> selectByDoctorAndDate(@Param("doctorId") Long doctorId,
                                         @Param("scheduleDate") Date scheduleDate);

    /**
     * 新增排班记录
     *
     * @param schedule 排班实体
     * @return 影响行数
     */
    int insert(Schedule schedule);

    /**
     * 更新排班信息
     *
     * @param schedule 排班实体
     * @return 影响行数
     */
    int update(Schedule schedule);

    /**
     * 根据ID删除排班记录
     *
     * @param id 排班ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 已预约人数加1（患者预约挂号时调用）
     *
     * @param id 排班ID
     * @return 影响行数
     */
    int incrementCurrentPatients(Long id);

    /**
     * 已预约人数减1（患者取消预约时调用）
     *
     * @param id 排班ID
     * @return 影响行数
     */
    int decrementCurrentPatients(Long id);
}
