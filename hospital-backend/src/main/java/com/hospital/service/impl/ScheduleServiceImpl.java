package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.Schedule;
import com.hospital.mapper.ScheduleMapper;
import com.hospital.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 医生排班Service实现类
 * 实现排班相关的业务逻辑，包括排班的增删改查
 *
 * @author hospital
 */
@Service
public class ScheduleServiceImpl implements ScheduleService {

    /** 注入排班Mapper，用于操作schedule表 */
    @Autowired
    private ScheduleMapper scheduleMapper;

    /**
     * 根据ID查询排班信息（包含医生姓名、科室名称等关联信息）
     */
    @Override
    public Schedule getById(Long id) {
        return scheduleMapper.selectById(id);
    }

    /**
     * 分页查询排班列表
     * 使用PageHelper插件实现分页，支持按医生、日期、时段筛选
     * scheduleDate为字符串格式（yyyy-MM-dd），需转换为Date类型传入Mapper
     */
    @Override
    public PageResult<Schedule> getList(Long doctorId, String scheduleDate, Integer timePeriod, int pageNum, int pageSize) {
        // 将日期字符串转换为Date类型
        Date date = null;
        if (scheduleDate != null && !scheduleDate.isEmpty()) {
            try {
                date = new SimpleDateFormat("yyyy-MM-dd").parse(scheduleDate);
            } catch (ParseException e) {
                throw new RuntimeException("日期格式错误，请使用yyyy-MM-dd格式");
            }
        }
        // 设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行查询
        List<Schedule> list = scheduleMapper.selectList(doctorId, date, timePeriod);
        // 获取分页信息
        PageInfo<Schedule> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 新增排班记录
     * 如果未设置状态，默认为正常（status=1）
     * 如果未设置当前已预约人数，默认为0
     */
    @Override
    public void add(Schedule schedule) {
        if (schedule.getStatus() == null) {
            schedule.setStatus(1);
        }
        if (schedule.getCurrentPatients() == null) {
            schedule.setCurrentPatients(0);
        }
        scheduleMapper.insert(schedule);
    }

    /**
     * 更新排班信息
     */
    @Override
    public void update(Schedule schedule) {
        scheduleMapper.update(schedule);
    }

    /**
     * 根据ID删除排班记录
     */
    @Override
    public void delete(Long id) {
        scheduleMapper.deleteById(id);
    }
}
