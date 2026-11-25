package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.ChargeRecord;
import com.hospital.mapper.ChargeRecordMapper;
import com.hospital.service.ChargeRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 收费记录Service实现类
 * 实现收费记录相关的业务逻辑，包括收费记录的增删改查、编号生成、支付和退款操作
 *
 * @author hospital
 */
@Service
public class ChargeRecordServiceImpl implements ChargeRecordService {

    /** 注入收费记录Mapper，用于操作charge_record表 */
    @Autowired
    private ChargeRecordMapper chargeRecordMapper;

    /**
     * 根据ID查询收费记录（包含患者姓名等关联信息）
     */
    @Override
    public ChargeRecord getById(Long id) {
        return chargeRecordMapper.selectById(id);
    }

    /**
     * 分页查询收费记录列表
     * 使用PageHelper插件实现分页，支持按患者ID、收费类型、支付状态筛选
     * Mapper的selectList方法还支持日期范围参数，此处暂不使用
     */
    @Override
    public PageResult<ChargeRecord> getList(Long patientId, Integer chargeType, Integer status, String patientName,
                                             int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ChargeRecord> list = chargeRecordMapper.selectList(patientId, chargeType, status, null, null, patientName);
        PageInfo<ChargeRecord> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 新增收费记录
     * 自动生成收费编号：SF + 年月日时分秒 + 4位随机数
     * 默认支付状态为未支付（status=0）
     */
    @Override
    public void add(ChargeRecord record) {
        // 生成收费编号
        String chargeNo = "SF" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + String.format("%04d", (int) (Math.random() * 10000));
        record.setChargeNo(chargeNo);
        // 设置默认状态为未支付
        if (record.getStatus() == null) {
            record.setStatus(0);
        }
        chargeRecordMapper.insert(record);
    }

    /**
     * 更新收费记录
     */
    @Override
    public void update(ChargeRecord record) {
        chargeRecordMapper.update(record);
    }

    /**
     * 根据ID删除收费记录
     */
    @Override
    public void delete(Long id) {
        chargeRecordMapper.deleteById(id);
    }

    /**
     * 收费记录支付操作
     * 检查当前状态必须为未支付，然后更新支付方式和支付状态
     */
    @Override
    public void pay(Long id, Integer payMethod) {
        ChargeRecord record = chargeRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("收费记录不存在");
        }
        if (record.getStatus() != null && record.getStatus() != 0) {
            throw new RuntimeException("该收费记录状态不是未支付，无法进行支付操作");
        }
        // 更新支付方式
        ChargeRecord updateRecord = new ChargeRecord();
        updateRecord.setId(id);
        updateRecord.setPayMethod(payMethod);
        chargeRecordMapper.update(updateRecord);
        // 更新支付状态为已支付（status=1）
        chargeRecordMapper.updateStatus(id, 1);
    }

    /**
     * 收费记录退款操作
     * 检查当前状态必须为已支付，然后更新支付状态为已退款
     */
    @Override
    public void refund(Long id) {
        ChargeRecord record = chargeRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("收费记录不存在");
        }
        if (record.getStatus() == null || record.getStatus() != 1) {
            throw new RuntimeException("该收费记录状态不是已支付，无法进行退款操作");
        }
        // 更新支付状态为已退款（status=2）
        chargeRecordMapper.updateStatus(id, 2);
    }
}
