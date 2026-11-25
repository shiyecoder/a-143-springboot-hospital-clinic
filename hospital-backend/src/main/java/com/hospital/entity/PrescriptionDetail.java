package com.hospital.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PrescriptionDetail {
    private Long id;                // 明细ID
    private Long prescriptionId;    // 处方ID
    private Long medicineId;        // 药品ID
    private String medicineName;    // 药品名称
    private Integer quantity;       // 数量
    private String dosage;          // 用法用量
    private BigDecimal unitPrice;   // 单价
    private BigDecimal subtotal;    // 小计金额
    private String remark;          // 备注
}
