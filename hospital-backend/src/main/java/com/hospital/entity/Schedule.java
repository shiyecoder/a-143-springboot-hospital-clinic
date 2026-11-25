package com.hospital.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Schedule {
    private Long id;                // 排班ID
    private Long doctorId;          // 医生ID
    private Date scheduleDate;      // 排班日期
    private Integer timePeriod;     // 时段 1=上午 2=下午
    private Integer maxPatients;    // 最大接诊人数
    private Integer currentPatients; // 当前已预约人数
    private Integer status;         // 状态 0=停诊 1=正常
    private Date createTime;        // 创建时间
    private Date updateTime;        // 更新时间

    // 非数据库字段
    private String doctorName;      // 医生姓名（关联查询）
    private String deptName;        // 科室名称（关联查询）
}
