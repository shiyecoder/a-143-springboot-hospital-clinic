package com.hospital.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Doctor {
    private Long id;                     // 医生ID
    private Long userId;                 // 关联用户ID
    private Long deptId;                 // 所属科室ID
    private String name;                 // 医生姓名
    private Integer gender;              // 性别 0=女 1=男
    private String title;                // 职称
    private String specialty;            // 专长
    private String introduction;         // 个人简介
    private String photo;                // 照片路径
    private String phone;                // 联系电话
    private BigDecimal consultationFee;  // 诊费
    private Integer status;              // 状态 0=禁用 1=启用
    private Date createTime;             // 创建时间
    private Date updateTime;             // 更新时间

    // 非数据库字段
    private String deptName;             // 科室名称（关联查询）
    private String username;             // 用户名（关联查询）
}
