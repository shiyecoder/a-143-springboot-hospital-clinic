package com.hospital.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class SysMenu {
    private Long id;              // 菜单ID
    private String menuName;      // 菜单名称
    private Long parentId;        // 父菜单ID
    private Integer orderNum;     // 显示顺序
    private String path;          // 路由地址
    private String component;     // 组件路径
    private String menuType;      // 菜单类型（M=目录 C=菜单 F=按钮）
    private String icon;          // 菜单图标
    private Integer status;       // 状态 0=禁用 1=启用
    private Integer visible;      // 是否可见 0=隐藏 1=显示
    private Date createTime;      // 创建时间
    private Date updateTime;      // 更新时间

    // 非数据库字段
    private List<SysMenu> children; // 子菜单列表（用于树形结构）
}
