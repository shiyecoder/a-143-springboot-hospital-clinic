package com.hospital.service.impl;

import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.mapper.*;
import com.hospital.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 统计分析Service实现类
 * 实现首页仪表盘的各项统计数据查询
 * 通过调用多个Mapper的统计方法，汇总组装仪表盘所需的全部数据
 *
 * @author hospital
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    /** 注入预约Mapper，用于查询预约相关统计 */
    @Autowired
    private AppointmentMapper appointmentMapper;

    /** 注入收费记录Mapper，用于查询收入相关统计 */
    @Autowired
    private ChargeRecordMapper chargeRecordMapper;

    /** 注入医生Mapper，用于查询医生总数 */
    @Autowired
    private DoctorMapper doctorMapper;

    /** 注入用户Mapper，用于查询用户总数 */
    @Autowired
    private SysUserMapper sysUserMapper;

    /** 注入科室Mapper，用于查询科室信息 */
    @Autowired
    private DepartmentMapper departmentMapper;

    /**
     * 获取首页仪表盘统计数据
     * 汇总所有统计指标并返回
     */
    @Override
    public Map<String, Object> getDashboardData() {
        Map<String, Object> data = new HashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // ========== 今日核心指标 ==========

        // 今日预约总数
        int todayAppointments = appointmentMapper.selectTodayCount();
        data.put("todayAppointments", todayAppointments);

        // 今日已完成就诊数（状态=2为已完成）
        int todayCompleted = appointmentMapper.selectCountByStatus(2);
        data.put("todayCompleted", todayCompleted);

        // 今日收入总额
        BigDecimal todayIncome = chargeRecordMapper.selectTodayIncome();
        data.put("todayIncome", todayIncome != null ? todayIncome : BigDecimal.ZERO);

        // 医生总数
        int totalDoctors = doctorMapper.count();
        data.put("totalDoctors", totalDoctors);

        // 用户总数
        int totalUsers = sysUserMapper.count();
        data.put("totalUsers", totalUsers);

        // ========== 近7天预约趋势 ==========
        List<Map<String, Object>> weekTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            Calendar dayCal = Calendar.getInstance();
            dayCal.add(Calendar.DAY_OF_MONTH, -i);
            Date dayStart = getStartOfDay(dayCal);
            Date dayEnd = getEndOfDay(dayCal);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", sdf.format(dayCal.getTime()));
            dayData.put("count", appointmentMapper.selectCountByDateRange(dayStart, dayEnd));
            weekTrend.add(dayData);
        }
        data.put("weekTrend", weekTrend);

        // ========== 科室预约分布 ==========
        List<Map<String, Object>> deptDistribution = new ArrayList<>();
        List<Department> deptList = departmentMapper.selectAll();
        if (deptList != null) {
            for (Department dept : deptList) {
                Map<String, Object> deptData = new HashMap<>();
                deptData.put("deptName", dept.getDeptName());
                deptData.put("count", appointmentMapper.selectCountByDeptId(dept.getId()));
                deptDistribution.add(deptData);
            }
        }
        data.put("deptDistribution", deptDistribution);

        // ========== 近7天收入趋势 ==========
        List<Map<String, Object>> incomeTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            Calendar dayCal = Calendar.getInstance();
            dayCal.add(Calendar.DAY_OF_MONTH, -i);
            Date dayStart = getStartOfDay(dayCal);
            Date dayEnd = getEndOfDay(dayCal);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", sdf.format(dayCal.getTime()));
            BigDecimal income = chargeRecordMapper.selectIncomeByDateRange(dayStart, dayEnd);
            dayData.put("income", income != null ? income : BigDecimal.ZERO);
            incomeTrend.add(dayData);
        }
        data.put("incomeTrend", incomeTrend);

        // ========== 预约状态统计 ==========
        List<Map<String, Object>> appointmentStatusCount = new ArrayList<>();
        String[] statusNames = {"已取消", "待就诊", "已完成"};
        for (int status = 0; status <= 2; status++) {
            Map<String, Object> statusData = new HashMap<>();
            statusData.put("status", status);
            statusData.put("statusName", statusNames[status]);
            statusData.put("count", appointmentMapper.selectCountByStatus(status));
            appointmentStatusCount.add(statusData);
        }
        data.put("appointmentStatusCount", appointmentStatusCount);

        // ========== 医生接诊排名 ==========
        List<Map<String, Object>> doctorRanking = new ArrayList<>();
        List<Doctor> allDoctors = doctorMapper.selectList(null, null, null);
        if (allDoctors != null) {
            for (Doctor doctor : allDoctors) {
                Map<String, Object> rankData = new HashMap<>();
                rankData.put("doctorName", doctor.getName());
                rankData.put("deptName", doctor.getDeptName());
                int count = appointmentMapper.selectCountByDoctorId(doctor.getId());
                rankData.put("count", count);
                doctorRanking.add(rankData);
            }
            doctorRanking.sort((a, b) -> ((int) b.get("count")) - ((int) a.get("count")));
            if (doctorRanking.size() > 10) {
                doctorRanking = new ArrayList<>(doctorRanking.subList(0, 10));
            }
        }
        data.put("doctorRanking", doctorRanking);

        // ========== 药品销量Top10 ==========
        // 药品销量统计需要通过处方明细表，此处预留空列表，可后续完善
        List<Map<String, Object>> medicineTop10 = new ArrayList<>();
        data.put("medicineTop10", medicineTop10);

        return data;
    }

    /**
     * 获取指定日期的开始时间（00:00:00）
     *
     * @param cal Calendar对象
     * @return 当天起始时间
     */
    private Date getStartOfDay(Calendar cal) {
        Calendar start = (Calendar) cal.clone();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        return start.getTime();
    }

    /**
     * 获取指定日期的结束时间（23:59:59）
     *
     * @param cal Calendar对象
     * @return 当天结束时间
     */
    private Date getEndOfDay(Calendar cal) {
        Calendar end = (Calendar) cal.clone();
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);
        return end.getTime();
    }
}
