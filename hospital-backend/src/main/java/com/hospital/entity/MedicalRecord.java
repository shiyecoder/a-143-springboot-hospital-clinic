package com.hospital.entity;

import lombok.Data;
import java.util.Date;

@Data
public class MedicalRecord {
    private Long id;                // 病历ID
    private String recordNo;        // 病历编号
    private Long appointmentId;     // 预约ID
    private Long patientId;         // 患者ID
    private Long doctorId;          // 医生ID
    private Long deptId;            // 科室ID
    private String chiefComplaint;  // 主诉
    private String diagnosis;       // 诊断结果
    private String treatmentPlan;   // 治疗方案
    private String doctorAdvice;    // 医嘱
    private Date visitDate;         // 就诊日期
    private Integer status;         // 状态 0=草稿 1=已完成
    private Date createTime;        // 创建时间
    private Date updateTime;        // 更新时间

    // 非数据库字段
    private String patientName;     // 患者姓名（关联查询）
    private String doctorName;      // 医生姓名（关联查询）
    private String deptName;        // 科室名称（关联查询）
}
