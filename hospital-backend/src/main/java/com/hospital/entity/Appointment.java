package com.hospital.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Appointment {
    private Long id;                     // 预约ID
    private String appointmentNo;        // 预约编号
    private Long patientId;              // 患者ID
    private Long doctorId;               // 医生ID
    private Long deptId;                 // 科室ID
    private Long scheduleId;             // 排班ID
    private Date appointmentDate;        // 预约日期
    private Integer timePeriod;          // 时段 1=上午 2=下午
    private Integer status;              // 状态 0=已取消 1=待就诊 2=已完成
    private Integer queueNumber;         // 排队号
    private BigDecimal registrationFee;  // 挂号费
    private String remark;               // 备注
    private Date createTime;             // 创建时间
    private Date updateTime;             // 更新时间

    // 非数据库字段
    private String patientName;          // 患者姓名（关联查询）
    private String doctorName;           // 医生姓名（关联查询）
    private String deptName;             // 科室名称（关联查询）
}
