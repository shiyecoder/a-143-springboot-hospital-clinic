package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.Appointment;
import com.hospital.entity.Schedule;
import com.hospital.mapper.AppointmentMapper;
import com.hospital.mapper.ScheduleMapper;
import com.hospital.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 预约挂号Service实现类
 * 实现预约挂号相关的业务逻辑，包括预约创建、取消、状态更新等
 * 预约创建时会自动生成编号、设置排队号、更新排班已预约人数
 *
 * @author hospital
 */
@Service
public class AppointmentServiceImpl implements AppointmentService {

    /** 注入预约Mapper，用于操作appointment表 */
    @Autowired
    private AppointmentMapper appointmentMapper;

    /** 注入排班Mapper，用于查询排班信息和更新已预约人数 */
    @Autowired
    private ScheduleMapper scheduleMapper;

    /**
     * 根据ID查询预约信息（包含患者、医生、科室关联信息）
     */
    @Override
    public Appointment getById(Long id) {
        return appointmentMapper.selectById(id);
    }

    /**
     * 分页查询预约列表
     * 支持按患者ID、医生ID、科室ID、状态、预约日期等多条件筛选
     * appointmentDate为字符串格式（yyyy-MM-dd），需转换为Date类型
     */
    @Override
    public PageResult<Appointment> getList(Long patientId, Long doctorId, Long deptId, Integer status,
                                            String appointmentDate, String patientName, String doctorName,
                                            int pageNum, int pageSize) {
        Date date = null;
        if (appointmentDate != null && !appointmentDate.isEmpty()) {
            try {
                date = new SimpleDateFormat("yyyy-MM-dd").parse(appointmentDate);
            } catch (ParseException e) {
                throw new RuntimeException("日期格式错误，请使用yyyy-MM-dd格式");
            }
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Appointment> list = appointmentMapper.selectList(patientId, doctorId, deptId, status, date, patientName, doctorName);
        PageInfo<Appointment> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 新增预约记录
     * 1. 生成预约编号（YY + 年月日时分秒 + 4位随机数）
     * 2. 检查排班是否有余量，获取排队号（currentPatients + 1）
     * 3. 递增排班的已预约人数
     * 4. 设置默认状态为待就诊（status=1）
     */
    @Override
    @Transactional
    public void add(Appointment appointment) {
        // 生成预约编号：YY + 年月日时分秒 + 4位随机数
        String appointmentNo = "YY" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + String.format("%04d", (int) (Math.random() * 10000));
        appointment.setAppointmentNo(appointmentNo);

        // 如果关联了排班，检查余量并设置排队号
        if (appointment.getScheduleId() != null) {
            Schedule schedule = scheduleMapper.selectById(appointment.getScheduleId());
            if (schedule == null) {
                throw new RuntimeException("排班信息不存在");
            }
            if (schedule.getCurrentPatients() >= schedule.getMaxPatients()) {
                throw new RuntimeException("该时段预约已满，请选择其他时段");
            }
            // 设置排队号为当前已预约人数+1
            appointment.setQueueNumber(schedule.getCurrentPatients() + 1);
            // 递增排班的已预约人数
            scheduleMapper.incrementCurrentPatients(appointment.getScheduleId());
        }

        // 设置默认状态为待就诊
        if (appointment.getStatus() == null) {
            appointment.setStatus(1);
        }

        appointmentMapper.insert(appointment);
    }

    /**
     * 更新预约信息
     */
    @Override
    public void update(Appointment appointment) {
        appointmentMapper.update(appointment);
    }

    /**
     * 根据ID删除预约记录
     */
    @Override
    public void delete(Long id) {
        appointmentMapper.deleteById(id);
    }

    /**
     * 更新预约状态
     * 使用Mapper的updateStatus方法直接更新状态字段
     */
    @Override
    public void updateStatus(Long id, Integer status) {
        appointmentMapper.updateStatus(id, status);
    }

    /**
     * 取消预约
     * 将预约状态设置为已取消（status=0），并释放排班名额
     */
    @Override
    @Transactional
    public void cancel(Long id) {
        Appointment appointment = appointmentMapper.selectById(id);
        if (appointment != null && appointment.getScheduleId() != null) {
            scheduleMapper.decrementCurrentPatients(appointment.getScheduleId());
        }
        appointmentMapper.updateStatus(id, 0);
    }
}
