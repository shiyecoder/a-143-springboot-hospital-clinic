package com.hospital.controller;

import com.hospital.common.Result;
import com.hospital.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 统计数据控制器
 * <p>
 * 负责提供系统首页仪表盘所需的统计数据，包括：
 * - 今日预约数量
 * - 今日已就诊数量
 * - 今日收入金额
 * - 用户总数
 * - 最近7天预约趋势
 * - 科室预约分布（饼图数据）
 * - 最近7天收入趋势
 * - 预约状态统计
 * - 药品使用排行Top10
 * - 医生接诊排名
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    /** 注入统计分析Service */
    @Resource
    private StatisticsService statisticsService;

    /**
     * 获取仪表盘所有统计数据
     *
     * @return 仪表盘统计数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = statisticsService.getDashboardData();
        return Result.success(data);
    }
}
