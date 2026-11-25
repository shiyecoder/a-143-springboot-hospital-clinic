package com.hospital.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SysUser {
    private Long id;           // 用户ID
    private String username;   // 用户名
    private String password;   // 密码
    private String realName;   // 真实姓名
    private String phone;      // 手机号
    private String email;      // 邮箱
    private String avatar;     // 头像路径
    private Integer gender;    // 性别 0=女 1=男
    private Long roleId;       // 角色ID
    private Integer status;    // 状态 0=禁用 1=启用
    private Date createTime;   // 创建时间
    private Date updateTime;   // 更新时间

    // 非数据库字段
    private String roleName;   // 角色名称（关联查询）
    private String roleKey;    // 角色标识（关联查询）
}
