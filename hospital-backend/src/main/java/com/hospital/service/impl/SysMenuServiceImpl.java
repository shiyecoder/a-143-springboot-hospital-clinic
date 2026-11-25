package com.hospital.service.impl;

import com.hospital.entity.SysMenu;
import com.hospital.mapper.SysMenuMapper;
import com.hospital.mapper.SysRoleMenuMapper;
import com.hospital.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单Service实现类
 * 实现菜单相关的业务逻辑，包括菜单CRUD、树形结构构建、角色菜单分配等
 *
 * @author hospital
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    /** 注入菜单Mapper，用于操作sys_menu表 */
    @Autowired
    private SysMenuMapper sysMenuMapper;

    /** 注入角色菜单关联Mapper，用于操作sys_role_menu表 */
    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 根据ID查询菜单信息
     */
    @Override
    public SysMenu getById(Long id) {
        return sysMenuMapper.selectById(id);
    }

    /**
     * 查询所有菜单（平铺列表）
     */
    @Override
    public List<SysMenu> getAll() {
        return sysMenuMapper.selectAll();
    }

    /**
     * 获取菜单树形结构
     * 查询所有菜单后，过滤出可见菜单（visible=1），再构建树形结构
     */
    @Override
    public List<SysMenu> getMenuTree() {
        List<SysMenu> allMenus = sysMenuMapper.selectAll();
        // 过滤出可见的菜单（visible=1）
        List<SysMenu> visibleMenus = allMenus.stream()
                .filter(menu -> menu.getVisible() != null && menu.getVisible() == 1)
                .collect(Collectors.toList());
        return buildTree(visibleMenus);
    }

    /**
     * 根据角色ID获取菜单树形结构
     * 查询角色拥有的所有菜单权限，构建为树形结构
     */
    @Override
    public List<SysMenu> getMenuTreeByRoleId(Long roleId) {
        // 查询角色关联的菜单列表（包含完整菜单信息）
        List<SysMenu> menus = sysMenuMapper.selectMenusByRoleId(roleId);
        // 过滤出可见的菜单（visible=1），隐藏菜单管理等不可见项
        List<SysMenu> visibleMenus = menus.stream()
                .filter(menu -> menu.getVisible() != null && menu.getVisible() == 1)
                .collect(Collectors.toList());
        return buildTree(visibleMenus);
    }

    /**
     * 根据角色ID查询菜单ID列表
     */
    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return sysRoleMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 为角色分配菜单权限
     * 使用事务确保删除旧关联和插入新关联的原子性
     */
    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除该角色原有的所有菜单关联
        sysRoleMenuMapper.deleteByRoleId(roleId);
        // 如果有新的菜单ID，批量插入新的关联
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMenuMapper.insertBatch(roleId, menuIds);
        }
    }

    /**
     * 新增菜单
     * 如果未设置父菜单ID，默认为顶级菜单（parentId=0）
     */
    @Override
    public void add(SysMenu menu) {
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        if (menu.getVisible() == null) {
            menu.setVisible(1);
        }
        sysMenuMapper.insert(menu);
    }

    /**
     * 更新菜单信息
     */
    @Override
    public void update(SysMenu menu) {
        sysMenuMapper.update(menu);
    }

    /**
     * 根据ID删除菜单
     */
    @Override
    public void delete(Long id) {
        sysMenuMapper.deleteById(id);
    }

    /**
     * 将平铺的菜单列表构建为树形结构
     * 从顶级菜单（parentId=0）开始，递归构建子菜单
     *
     * @param menus 平铺的菜单列表
     * @return 树形结构的菜单列表
     */
    private List<SysMenu> buildTree(List<SysMenu> menus) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            // 找到顶级菜单（parentId为0或null）
            if (menu.getParentId() == null || menu.getParentId() == 0L) {
                // 递归设置子菜单
                menu.setChildren(getChildren(menu.getId(), menus));
                tree.add(menu);
            }
        }
        return tree;
    }

    /**
     * 递归获取指定父菜单ID下的所有子菜单
     *
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单列表
     * @return 子菜单列表（含嵌套子菜单）
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                // 递归查找子菜单的子菜单
                menu.setChildren(getChildren(menu.getId(), allMenus));
                children.add(menu);
            }
        }
        return children;
    }
}
