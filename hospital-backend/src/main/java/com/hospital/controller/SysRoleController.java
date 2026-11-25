package com.hospital.controller;

import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.SysRole;
import com.hospital.service.SysMenuService;
import com.hospital.service.SysRoleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 系统角色管理控制器
 * <p>
 * 负责处理系统角色的管理操作，包括：
 * - 角色列表分页查询（支持按角色名称模糊查询）
 * - 查询所有角色（用于下拉选择等场景）
 * - 角色详情查询
 * - 新增角色
 * - 更新角色信息
 * - 删除角色
 * - 为角色分配菜单权限
 * - 查询角色已分配的菜单ID列表
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    /** 注入系统角色Service */
    @Resource
    private SysRoleService sysRoleService;

    /** 注入系统菜单Service（用于角色菜单分配操作） */
    @Resource
    private SysMenuService sysMenuService;

    /**
     * 分页查询角色列表
     * <p>
     * 支持按角色名称进行模糊查询。
     * 分页参数 pageNum 默认为 1，pageSize 默认为 10。
     * </p>
     *
     * @param roleName 角色名称（模糊查询，可为空）
     * @param pageNum  当前页码，默认值为 1
     * @param pageSize 每页数量，默认值为 10
     * @return 角色分页数据
     */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(required = false) String roleName,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SysRole> pageResult = sysRoleService.getList(roleName, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 查询所有角色
     * <p>
     * 返回系统中所有角色，通常用于下拉选择框等场景，不进行分页。
     * </p>
     *
     * @return 所有角色列表
     */
    @GetMapping("/all")
    public Result<List<SysRole>> getAll() {
        List<SysRole> roles = sysRoleService.getAll();
        return Result.success(roles);
    }

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色详细信息
     */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        SysRole role = sysRoleService.getById(id);
        return Result.success(role);
    }

    /**
     * 新增角色
     *
     * @param role 角色信息（包含 roleName、roleKey、description 等）
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysRole role) {
        sysRoleService.add(role);
        return Result.success();
    }

    /**
     * 更新角色信息
     *
     * @param role 角色信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysRole role) {
        sysRoleService.update(role);
        return Result.success();
    }

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        return Result.success();
    }

    /**
     * 为角色分配菜单权限
     * <p>
     * 接收角色ID和菜单ID列表，先删除该角色原有的菜单关联，
     * 再批量插入新的菜单关联关系。
     * </p>
     *
     * @param params 包含 roleId（角色ID）和 menuIds（菜单ID列表）的参数
     * @return 操作结果
     */
    @PostMapping("/assignMenus")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        // 从请求体中获取角色ID
        Long roleId = Long.valueOf(params.get("roleId").toString());
        // 从请求体中获取菜单ID列表
        @SuppressWarnings("unchecked")
        List<Integer> menuIdInts = (List<Integer>) params.get("menuIds");
        // 将 Integer 列表转换为 Long 列表，以匹配 Service 接口
        List<Long> menuIds = new java.util.ArrayList<>();
        if (menuIdInts != null) {
            for (Integer menuId : menuIdInts) {
                menuIds.add(menuId.longValue());
            }
        }
        sysMenuService.assignMenus(roleId, menuIds);
        return Result.success("菜单分配成功");
    }

    /**
     * 查询角色已分配的菜单ID列表
     * <p>
     * 根据角色ID查询该角色已拥有的菜单权限ID列表，
     * 通常用于角色编辑时回显已勾选的菜单。
     * </p>
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @GetMapping("/menus/{roleId}")
    public Result<List<Long>> getMenuIdsByRoleId(@PathVariable Long roleId) {
        List<Long> menuIds = sysMenuService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }
}
