package com.hospital.controller;

import com.hospital.common.Result;
import com.hospital.entity.SysMenu;
import com.hospital.entity.SysUser;
import com.hospital.service.SysMenuService;
import com.hospital.service.SysUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 系统菜单管理控制器
 * <p>
 * 负责处理系统菜单的管理操作，包括：
 * - 查询所有菜单（平铺列表）
 * - 获取菜单树形结构
 * - 根据当前登录用户的角色获取菜单树（用于动态路由/侧边栏渲染）
 * - 菜单详情查询
 * - 新增菜单
 * - 更新菜单信息
 * - 删除菜单
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    /** 注入系统菜单Service */
    @Resource
    private SysMenuService sysMenuService;

    /** 注入系统用户Service（用于查询当前用户角色） */
    @Resource
    private SysUserService sysUserService;

    /**
     * 查询所有菜单（平铺列表）
     *
     * @return 所有菜单的平铺列表
     */
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        List<SysMenu> menus = sysMenuService.getAll();
        return Result.success(menus);
    }

    /**
     * 获取菜单树形结构
     *
     * @return 树形菜单列表
     */
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        List<SysMenu> menuTree = sysMenuService.getMenuTree();
        return Result.success(menuTree);
    }

    /**
     * 根据当前登录用户的角色获取菜单树
     * <p>
     * 从 JWT 拦截器设置的请求属性中获取当前用户的ID，
     * 查询用户的角色ID，然后查询该角色拥有的菜单权限，构建为树形结构。
     * </p>
     *
     * @param request HTTP 请求对象，包含拦截器设置的 userId 属性
     * @return 当前用户角色对应的菜单树
     */
    @GetMapping("/treeByRole")
    public Result<List<SysMenu>> treeByRole(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = sysUserService.getById(userId);
        List<SysMenu> menuTree = sysMenuService.getMenuTreeByRoleId(user.getRoleId());
        return Result.success(menuTree);
    }

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单详细信息
     */
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        SysMenu menu = sysMenuService.getById(id);
        return Result.success(menu);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysMenu menu) {
        sysMenuService.add(menu);
        return Result.success();
    }

    /**
     * 更新菜单信息
     *
     * @param menu 菜单信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysMenu menu) {
        sysMenuService.update(menu);
        return Result.success();
    }

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysMenuService.delete(id);
        return Result.success();
    }
}
