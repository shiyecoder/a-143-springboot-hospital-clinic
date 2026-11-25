package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.Prescription;
import com.hospital.entity.PrescriptionDetail;
import com.hospital.mapper.MedicineMapper;
import com.hospital.mapper.PrescriptionDetailMapper;
import com.hospital.mapper.PrescriptionMapper;
import com.hospital.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 处方Service实现类
 * 实现处方相关的业务逻辑，包括处方及明细的增删改查、编号生成、金额计算等
 *
 * @author hospital
 */
@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    /** 注入处方Mapper，用于操作prescription表 */
    @Autowired
    private PrescriptionMapper prescriptionMapper;

    /** 注入处方明细Mapper，用于操作prescription_detail表 */
    @Autowired
    private PrescriptionDetailMapper prescriptionDetailMapper;

    /** 注入药品Mapper，用于创建处方时扣减药品库存 */
    @Autowired
    private MedicineMapper medicineMapper;

    /**
     * 根据ID查询处方信息
     * Mapper的selectById已通过关联查询包含了明细列表，
     * 如果明细为空则额外查询一次
     */
    @Override
    public Prescription getById(Long id) {
        Prescription prescription = prescriptionMapper.selectById(id);
        if (prescription != null && (prescription.getDetails() == null || prescription.getDetails().isEmpty())) {
            // 如果关联查询未带出明细，则单独查询明细
            List<PrescriptionDetail> details = prescriptionDetailMapper.selectByPrescriptionId(id);
            prescription.setDetails(details);
        }
        return prescription;
    }

    /**
     * 分页查询处方列表
     * 使用PageHelper插件实现分页，支持按患者ID、医生ID、状态筛选
     */
    @Override
    public PageResult<Prescription> getList(Long patientId, Long doctorId, Integer status,
                                             String patientName, String doctorName, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Prescription> list = prescriptionMapper.selectList(patientId, doctorId, status, patientName, doctorName);
        PageInfo<Prescription> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 新增处方（含处方明细）
     * 1. 生成处方编号（CF + 年月日时分秒 + 4位随机数）
     * 2. 计算每条明细的小计金额（subtotal = unitPrice * quantity）
     * 3. 汇总计算处方总金额（totalAmount）
     * 4. 保存处方主记录
     * 5. 批量保存处方明细
     */
    @Override
    @Transactional
    public void add(Prescription prescription) {
        // 生成处方编号
        String prescriptionNo = "CF" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + String.format("%04d", (int) (Math.random() * 10000));
        prescription.setPrescriptionNo(prescriptionNo);

        // 设置默认状态为待发药
        if (prescription.getStatus() == null) {
            prescription.setStatus(0);
        }

        // 计算明细小计和总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PrescriptionDetail> details = prescription.getDetails();
        if (details != null && !details.isEmpty()) {
            for (PrescriptionDetail detail : details) {
                // 计算每条明细的小计金额
                if (detail.getUnitPrice() != null && detail.getQuantity() != null) {
                    BigDecimal subtotal = detail.getUnitPrice().multiply(new BigDecimal(detail.getQuantity()));
                    detail.setSubtotal(subtotal);
                    totalAmount = totalAmount.add(subtotal);
                }
            }
        }
        prescription.setTotalAmount(totalAmount);

        // 保存处方主记录
        prescriptionMapper.insert(prescription);

        // 批量保存处方明细（设置处方ID关联）并扣减药品库存
        if (details != null && !details.isEmpty()) {
            for (PrescriptionDetail detail : details) {
                detail.setPrescriptionId(prescription.getId());
                if (detail.getMedicineId() != null && detail.getQuantity() != null) {
                    medicineMapper.updateStock(detail.getMedicineId(), -detail.getQuantity());
                }
            }
            prescriptionDetailMapper.insertBatch(details);
        }
    }

    /**
     * 更新处方信息
     */
    @Override
    public void update(Prescription prescription) {
        prescriptionMapper.update(prescription);
    }

    /**
     * 根据ID删除处方
     * 使用事务同时删除处方明细和处方主记录
     */
    @Override
    @Transactional
    public void delete(Long id) {
        // 先删除处方明细
        prescriptionDetailMapper.deleteByPrescriptionId(id);
        // 再删除处方主记录
        prescriptionMapper.deleteById(id);
    }

    /**
     * 更新处方状态
     * 使用Mapper的updateStatus方法直接更新状态字段
     */
    @Override
    public void updateStatus(Long id, Integer status) {
        prescriptionMapper.updateStatus(id, status);
    }
}
