package com.hospital.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Department {
    private Long id;              // 科室ID
    private String deptName;      // 科室名称
    private String deptCode;      // 科室编码
    private String description;   // 科室描述
    private String location;      // 科室位置
    private String leader;        // 科室负责人
    private String phone;         // 联系电话
    private String image;         // 科室图片
    private Integer status;       // 状态 0=禁用 1=启用
    private Date createTime;      // 创建时间
    private Date updateTime;      // 更新时间
}
