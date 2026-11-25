package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.Schedule;

/**
 * 医生排班Service接口
 * 定义排班相关的业务逻辑方法，包括排班的增删改查
 *
 * @author hospital
 */
public interface ScheduleService {

    /**
     * 根据ID查询排班信息（包含医生姓名、科室名称等关联信息）
     *
     * @param id 排班ID
     * @return 排班实体
     */
    Schedule getById(Long id);

    /**
     * 分页查询排班列表（支持按医生ID、日期、时段筛选）
     *
     * @param doctorId     医生ID（精确匹配，可为空）
     * @param scheduleDate 排班日期（精确匹配，可为空）
     * @param timePeriod   时段 1=上午 2=下午（精确匹配，可为空）
     * @param pageNum      当前页码
     * @param pageSize     每页数量
     * @return 分页结果
     */
    PageResult<Schedule> getList(Long doctorId, String scheduleDate, Integer timePeriod, int pageNum, int pageSize);

    /**
     * 新增排班记录
     *
     * @param schedule 排班信息
     */
    void add(Schedule schedule);

    /**
     * 更新排班信息
     *
     * @param schedule 排班信息
     */
    void update(Schedule schedule);

    /**
     * 根据ID删除排班记录
     *
     * @param id 排班ID
     */
    void delete(Long id);
}
