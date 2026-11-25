package com.hospital.controller;

import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.Schedule;
import com.hospital.service.ScheduleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 排班管理控制器
 * <p>
 * 负责处理医生排班的管理操作，包括：
 * - 排班列表分页查询（支持按医生ID、排班日期、时段筛选）
 * - 排班详情查询
 * - 新增排班
 * - 更新排班信息
 * - 删除排班
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    /** 注入排班Service */
    @Resource
    private ScheduleService scheduleService;

    /**
     * 分页查询排班列表
     *
     * @param doctorId     医生ID（精确匹配，可为空）
     * @param scheduleDate 排班日期（格式：yyyy-MM-dd，可为空）
     * @param timePeriod   时段（1=上午 2=下午，可为空）
     * @param pageNum      当前页码，默认值为 1
     * @param pageSize     每页数量，默认值为 10
     * @return 排班分页数据
     */
    @GetMapping("/list")
    public Result<PageResult<Schedule>> list(
            @RequestParam(required = false) Long doctorId,
            @RequestParam(required = false) String scheduleDate,
            @RequestParam(required = false) Integer timePeriod,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Schedule> pageResult = scheduleService.getList(doctorId, scheduleDate, timePeriod, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询排班详情
     *
     * @param id 排班ID
     * @return 排班详细信息
     */
    @GetMapping("/{id}")
    public Result<Schedule> getById(@PathVariable Long id) {
        Schedule schedule = scheduleService.getById(id);
        return Result.success(schedule);
    }

    /**
     * 新增排班
     *
     * @param schedule 排班信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Schedule schedule) {
        scheduleService.add(schedule);
        return Result.success();
    }

    /**
     * 更新排班信息
     *
     * @param schedule 排班信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody Schedule schedule) {
        scheduleService.update(schedule);
        return Result.success();
    }

    /**
     * 根据ID删除排班
     *
     * @param id 排班ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        scheduleService.delete(id);
        return Result.success();
    }
}
