package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.MedicalRecord;
import com.hospital.mapper.AppointmentMapper;
import com.hospital.mapper.MedicalRecordMapper;
import com.hospital.service.MedicalRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 病历Service实现类
 * 实现病历相关的业务逻辑，包括病历的增删改查和编号生成
 *
 * @author hospital
 */
@Service
public class MedicalRecordServiceImpl implements MedicalRecordService {

    /** 注入病历Mapper，用于操作medical_record表 */
    @Autowired
    private MedicalRecordMapper medicalRecordMapper;

    /** 注入预约Mapper，用于创建病历后自动更新预约状态 */
    @Autowired
    private AppointmentMapper appointmentMapper;

    /**
     * 根据ID查询病历信息（包含患者、医生、科室关联信息）
     */
    @Override
    public MedicalRecord getById(Long id) {
        return medicalRecordMapper.selectById(id);
    }

    /**
     * 分页查询病历列表
     * 使用PageHelper插件实现分页，支持按患者ID、医生ID、科室ID筛选
     * Mapper的selectList方法还支持就诊日期范围参数，此处暂不使用
     */
    @Override
    public PageResult<MedicalRecord> getList(Long patientId, Long doctorId, Long deptId, String patientName,
                                              int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<MedicalRecord> list = medicalRecordMapper.selectList(patientId, doctorId, deptId, null, null, patientName);
        PageInfo<MedicalRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 新增病历记录
     * 自动生成病历编号：BL + 年月日时分秒 + 4位随机数
     * 如果关联了预约，自动更新预约状态为已完成（status=3）
     */
    @Override
    @Transactional
    public void add(MedicalRecord record) {
        String recordNo = "BL" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + String.format("%04d", (int) (Math.random() * 10000));
        record.setRecordNo(recordNo);
        medicalRecordMapper.insert(record);
        if (record.getAppointmentId() != null) {
            appointmentMapper.updateStatus(record.getAppointmentId(), 3);
        }
    }

    /**
     * 更新病历信息
     */
    @Override
    public void update(MedicalRecord record) {
        medicalRecordMapper.update(record);
    }

    /**
     * 根据ID删除病历记录
     */
    @Override
    public void delete(Long id) {
        medicalRecordMapper.deleteById(id);
    }
}
