package com.hospital.service;

import com.hospital.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单Service接口
 * 定义菜单相关的业务逻辑方法，包括菜单CRUD、树形结构构建、角色菜单分配等
 *
 * @author hospital
 */
public interface SysMenuService {

    /**
     * 根据ID查询菜单信息
     *
     * @param id 菜单ID
     * @return 菜单实体
     */
    SysMenu getById(Long id);

    /**
     * 查询所有菜单（平铺列表，不构建树形结构）
     *
     * @return 所有菜单列表
     */
    List<SysMenu> getAll();

    /**
     * 获取菜单树形结构
     * 查询所有可见菜单（visible=1），构建为树形结构
     *
     * @return 树形菜单列表
     */
    List<SysMenu> getMenuTree();

    /**
     * 根据角色ID获取菜单树形结构
     * 查询指定角色拥有的菜单权限，构建为树形结构
     *
     * @param roleId 角色ID
     * @return 树形菜单列表
     */
    List<SysMenu> getMenuTreeByRoleId(Long roleId);

    /**
     * 根据角色ID查询菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);

    /**
     * 为角色分配菜单权限
     * 先删除该角色原有的菜单关联，再批量插入新的菜单关联
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     */
    void add(SysMenu menu);

    /**
     * 更新菜单信息
     *
     * @param menu 菜单信息
     */
    void update(SysMenu menu);

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     */
    void delete(Long id);
}
