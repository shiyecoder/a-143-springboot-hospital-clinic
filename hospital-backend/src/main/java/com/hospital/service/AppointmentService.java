package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.Appointment;

/**
 * 预约挂号Service接口
 * 定义预约挂号相关的业务逻辑方法，包括预约创建、取消、状态更新等
 *
 * @author hospital
 */
public interface AppointmentService {

    /**
     * 根据ID查询预约信息（包含患者姓名、医生姓名、科室名称等关联信息）
     *
     * @param id 预约ID
     * @return 预约实体
     */
    Appointment getById(Long id);

    /**
     * 分页查询预约列表（支持多条件筛选）
     *
     * @param patientId       患者ID（精确匹配，可为空）
     * @param doctorId        医生ID（精确匹配，可为空）
     * @param deptId          科室ID（精确匹配，可为空）
     * @param status          预约状态（精确匹配，可为空）
     * @param appointmentDate 预约日期（精确匹配，可为空）
     * @param pageNum         当前页码
     * @param pageSize        每页数量
     * @return 分页结果
     */
    PageResult<Appointment> getList(Long patientId, Long doctorId, Long deptId, Integer status,
                                     String appointmentDate, String patientName, String doctorName,
                                     int pageNum, int pageSize);

    /**
     * 新增预约记录
     * 自动生成预约编号appointmentNo，设置排队号queueNumber，
     * 并递增排班表的currentPatients（当前已预约人数）
     *
     * @param appointment 预约信息
     */
    void add(Appointment appointment);

    /**
     * 更新预约信息
     *
     * @param appointment 预约信息
     */
    void update(Appointment appointment);

    /**
     * 根据ID删除预约记录
     *
     * @param id 预约ID
     */
    void delete(Long id);

    /**
     * 更新预约状态
     *
     * @param id     预约ID
     * @param status 新状态（0=已取消 1=待就诊 2=已完成）
     */
    void updateStatus(Long id, Integer status);

    /**
     * 取消预约
     * 将预约状态设置为已取消（status=0）
     *
     * @param id 预约ID
     */
    void cancel(Long id);
}
