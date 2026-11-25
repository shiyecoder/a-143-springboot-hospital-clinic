package com.hospital.service;

import java.util.Map;

/**
 * 统计分析Service接口
 * 定义首页仪表盘相关的统计数据查询方法
 * 包括今日预约数、今日完成数、今日收入、医生总数、用户总数、
 * 近7天预约趋势、科室预约分布、收入趋势、预约状态统计、
 * 医生接诊排名、药品销量Top10等
 *
 * @author hospital
 */
public interface StatisticsService {

    /**
     * 获取首页仪表盘统计数据
     * 返回一个包含所有统计指标的Map，具体包括：
     * - todayAppointments (int): 今日预约总数
     * - todayCompleted (int): 今日已完成就诊数
     * - todayIncome (BigDecimal): 今日收入总额
     * - totalDoctors (int): 医生总数
     * - totalUsers (int): 用户总数
     * - weekTrend (List<Map>): 近7天每日预约数量趋势
     * - deptDistribution (List<Map>): 各科室预约数量分布
     * - incomeTrend (List<Map>): 近7天每日收入趋势
     * - appointmentStatusCount (List<Map>): 各状态预约数量统计
     * - doctorRanking (List<Map>): 医生接诊排名（按预约数量排序）
     * - medicineTop10 (List<Map>): 药品销量Top10
     *
     * @return 仪表盘统计数据
     */
    Map<String, Object> getDashboardData();
}
