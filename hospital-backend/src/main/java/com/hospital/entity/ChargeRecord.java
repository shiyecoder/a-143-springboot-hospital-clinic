package com.hospital.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class ChargeRecord {
    private Long id;                // 收费记录ID
    private String chargeNo;        // 收费编号
    private Long patientId;         // 患者ID
    private Long appointmentId;     // 预约ID
    private Integer chargeType;     // 收费类型 1=挂号费 2=药费 3=检查费
    private BigDecimal amount;      // 金额
    private Integer payMethod;      // 支付方式 1=现金 2=医保 3=微信 4=支付宝
    private Integer status;         // 状态 0=未支付 1=已支付 2=已退款
    private String remark;          // 备注
    private Date createTime;        // 创建时间
    private Date updateTime;        // 更新时间

    // 非数据库字段
    private String patientName;     // 患者姓名（关联查询）
}
