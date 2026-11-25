package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.SysRole;

import java.util.List;

/**
 * 系统角色Service接口
 * 定义角色相关的业务逻辑方法，包括角色的增删改查和全量查询
 *
 * @author hospital
 */
public interface SysRoleService {

    /**
     * 根据ID查询角色信息
     *
     * @param id 角色ID
     * @return 角色实体
     */
    SysRole getById(Long id);

    /**
     * 分页查询角色列表（支持按角色名称模糊查询）
     *
     * @param roleName 角色名称（模糊查询，可为空）
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<SysRole> getList(String roleName, int pageNum, int pageSize);

    /**
     * 查询所有角色（用于下拉选择等场景）
     *
     * @return 所有角色列表
     */
    List<SysRole> getAll();

    /**
     * 新增角色
     *
     * @param role 角色信息
     */
    void add(SysRole role);

    /**
     * 更新角色信息
     *
     * @param role 角色信息
     */
    void update(SysRole role);

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     */
    void delete(Long id);
}
