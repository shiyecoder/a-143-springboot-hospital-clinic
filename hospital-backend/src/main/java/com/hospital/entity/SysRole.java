package com.hospital.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class SysRole {
    private Long id;              // 角色ID
    private String roleName;      // 角色名称
    private String roleKey;       // 角色标识
    private String description;   // 角色描述
    private Integer status;       // 状态 0=禁用 1=启用
    private Date createTime;      // 创建时间
    private Date updateTime;      // 更新时间

    // 非数据库字段
    private List<Long> menuIds;   // 菜单ID列表（用于菜单分配）
}
