package com.hospital.entity;

import lombok.Data;

@Data
public class SysRoleMenu {
    private Long id;       // 主键ID
    private Long roleId;   // 角色ID
    private Long menuId;   // 菜单ID
}
