package com.hospital.controller;

import com.hospital.common.PageResult;
import com.hospital.common.Result;
import com.hospital.entity.SysUser;
import com.hospital.service.SysUserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 系统用户管理控制器
 * <p>
 * 负责处理系统用户的管理操作，包括：
 * - 用户列表分页查询（支持按用户名、角色筛选）
 * - 用户详情查询
 * - 新增用户（管理员操作）
 * - 更新用户信息
 * - 删除用户
 * - 重置用户密码（恢复为默认密码 123456）
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    /** 注入系统用户Service */
    @Resource
    private SysUserService sysUserService;

    /**
     * 分页查询用户列表
     * <p>
     * 支持按用户名（模糊查询）和角色ID进行筛选。
     * 分页参数 pageNum 默认为 1，pageSize 默认为 10。
     * </p>
     *
     * @param username 用户名（模糊查询，可为空）
     * @param roleId   角色ID（精确匹配，可为空）
     * @param pageNum  当前页码，默认值为 1
     * @param pageSize 每页数量，默认值为 10
     * @return 用户分页数据
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long roleId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<SysUser> pageResult = sysUserService.getList(username, roleId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户详细信息
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        return Result.success(user);
    }

    /**
     * 新增用户
     * <p>
     * 管理员新增用户，密码会在 Service 层使用 MD5 加密存储。
     * 如果未指定密码，则使用默认密码。
     * </p>
     *
     * @param user 用户信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<?> add(@RequestBody SysUser user) {
        sysUserService.add(user);
        return Result.success();
    }

    /**
     * 更新用户信息
     *
     * @param user 用户信息（必须包含 id 字段）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysUser user) {
        sysUserService.update(user);
        return Result.success();
    }

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return Result.success();
    }

    /**
     * 重置用户密码
     * <p>
     * 将指定用户的密码重置为系统默认密码（123456）。
     * 通常由管理员操作。
     * </p>
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @PutMapping("/resetPassword/{id}")
    public Result<?> resetPassword(@PathVariable Long id) {
        sysUserService.resetPassword(id);
        return Result.success("密码重置成功");
    }
}
