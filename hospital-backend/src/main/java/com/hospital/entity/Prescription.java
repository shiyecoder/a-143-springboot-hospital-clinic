package com.hospital.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class Prescription {
    private Long id;                          // 处方ID
    private String prescriptionNo;            // 处方编号
    private Long recordId;                    // 病历ID
    private Long patientId;                   // 患者ID
    private Long doctorId;                    // 医生ID
    private BigDecimal totalAmount;           // 总金额
    private Integer status;                   // 状态 0=待发药 1=已发药
    private String remark;                    // 备注
    private Date createTime;                  // 创建时间
    private Date updateTime;                  // 更新时间

    // 非数据库字段
    private String patientName;               // 患者姓名（关联查询）
    private String doctorName;                // 医生姓名（关联查询）
    private List<PrescriptionDetail> details; // 处方明细列表（关联查询）
}
