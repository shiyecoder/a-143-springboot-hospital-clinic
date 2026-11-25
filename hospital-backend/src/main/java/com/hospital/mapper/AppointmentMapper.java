package com.hospital.mapper;

import com.hospital.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

/**
 * 预约挂号Mapper接口
 * 提供预约的增删改查操作，支持多条件搜索和统计分析
 *
 * @author hospital
 */
@Mapper
public interface AppointmentMapper {

    /**
     * 根据ID查询预约信息（包含患者姓名、医生姓名、科室名称等关联信息）
     *
     * @param id 预约ID
     * @return 预约实体
     */
    Appointment selectById(Long id);

    /**
     * 查询预约列表（支持多条件搜索）
     *
     * @param patientId       患者ID（精确匹配，可为空）
     * @param doctorId        医生ID（精确匹配，可为空）
     * @param deptId          科室ID（精确匹配，可为空）
     * @param status          预约状态（精确匹配，可为空）
     * @param appointmentDate 预约日期（精确匹配，可为空）
     * @return 预约列表
     */
    List<Appointment> selectList(@Param("patientId") Long patientId,
                                 @Param("doctorId") Long doctorId,
                                 @Param("deptId") Long deptId,
                                 @Param("status") Integer status,
                                 @Param("appointmentDate") Date appointmentDate,
                                 @Param("patientName") String patientName,
                                 @Param("doctorName") String doctorName);

    /**
     * 新增预约记录
     *
     * @param appointment 预约实体
     * @return 影响行数
     */
    int insert(Appointment appointment);

    /**
     * 更新预约信息
     *
     * @param appointment 预约实体
     * @return 影响行数
     */
    int update(Appointment appointment);

    /**
     * 根据ID删除预约记录
     *
     * @param id 预约ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 更新预约状态
     *
     * @param id     预约ID
     * @param status 新状态（0=已取消 1=待就诊 2=已完成）
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 查询今日预约总数（用于首页统计面板）
     *
     * @return 今日预约总数
     */
    int selectTodayCount();

    /**
     * 查询指定日期范围内的预约总数（用于统计分析）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 预约总数
     */
    int selectCountByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    /**
     * 按科室ID统计预约数量（用于科室预约排行）
     *
     * @param deptId 科室ID
     * @return 该科室的预约总数
     */
    int selectCountByDeptId(Long deptId);

    /**
     * 按状态统计预约数量（用于预约状态分布统计）
     *
     * @param status 预约状态
     * @return 该状态的预约总数
     */
    int selectCountByStatus(Integer status);

    /**
     * 按医生ID统计预约数量
     *
     * @param doctorId 医生ID
     * @return 该医生的预约总数
     */
    int selectCountByDoctorId(Long doctorId);
}
