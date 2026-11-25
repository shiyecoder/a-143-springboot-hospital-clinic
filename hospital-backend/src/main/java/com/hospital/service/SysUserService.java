package com.hospital.service;

import com.hospital.common.PageResult;
import com.hospital.entity.SysUser;

/**
 * 系统用户Service接口
 * 定义用户相关的业务逻辑方法，包括登录、注册、CRUD、密码管理、头像更新等
 *
 * @author hospital
 */
public interface SysUserService {

    /**
     * 用户登录
     * 根据用户名查询用户，使用Md5Utils验证密码是否正确
     *
     * @param username 用户名
     * @param password 密码（明文）
     * @return 登录成功返回用户信息，失败抛出异常
     */
    SysUser login(String username, String password);

    /**
     * 用户注册
     * 默认角色为患者（roleId=3），密码使用Md5Utils加密存储
     *
     * @param user 用户注册信息
     * @return 注册成功后的用户实体
     */
    SysUser register(SysUser user);

    /**
     * 根据ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户实体
     */
    SysUser getById(Long id);

    /**
     * 分页查询用户列表（支持按用户名、角色ID筛选）
     *
     * @param username 用户名（模糊查询，可为空）
     * @param roleId   角色ID（精确匹配，可为空）
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<SysUser> getList(String username, Long roleId, int pageNum, int pageSize);

    /**
     * 新增用户（管理员操作）
     * 密码使用Md5Utils加密存储
     *
     * @param user 用户信息
     */
    void add(SysUser user);

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     */
    void update(SysUser user);

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     */
    void delete(Long id);

    /**
     * 重置用户密码为默认密码"123456"
     *
     * @param id 用户ID
     */
    void resetPassword(Long id);

    /**
     * 更新用户头像
     *
     * @param id     用户ID
     * @param avatar 头像路径
     */
    void updateAvatar(Long id, String avatar);

    /**
     * 修改用户密码
     * 需要验证旧密码正确后才能修改
     *
     * @param id          用户ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     */
    void changePassword(Long id, String oldPassword, String newPassword);

    /**
     * 查询用户总数
     *
     * @return 用户总数
     */
    int count();
}
