package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.SysUser;
import com.hospital.mapper.SysUserMapper;
import com.hospital.service.SysUserService;
import com.hospital.utils.Md5Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统用户Service实现类
 * 实现用户相关的业务逻辑，包括登录验证、注册、CRUD操作、密码管理、头像更新等
 *
 * @author hospital
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    /** 注入用户Mapper，用于操作sys_user表 */
    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 用户登录
     * 根据用户名查询用户，使用Md5Utils验证密码是否匹配
     */
    @Override
    public SysUser login(String username, String password) {
        // 根据用户名查询用户信息
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        // 使用MD5工具类验证密码
        if (!Md5Utils.verify(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 检查用户状态是否被禁用（0=禁用）
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("该账号已被禁用，请联系管理员");
        }
        return user;
    }

    /**
     * 用户注册
     * 默认角色为患者（roleId=3），密码使用Md5Utils加密后存储
     */
    @Override
    public SysUser register(SysUser user) {
        // 检查用户名是否已存在
        SysUser existUser = sysUserMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 设置默认角色为患者（roleId=3）
        if (user.getRoleId() == null) {
            user.setRoleId(3L);
        }
        // 对密码进行MD5加密
        user.setPassword(Md5Utils.md5(user.getPassword()));
        // 设置默认状态为启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        sysUserMapper.insert(user);
        return user;
    }

    /**
     * 根据ID查询用户信息（包含角色名称等关联信息）
     */
    @Override
    public SysUser getById(Long id) {
        return sysUserMapper.selectById(id);
    }

    /**
     * 分页查询用户列表
     * 使用PageHelper插件实现分页，支持按用户名模糊查询和角色ID筛选
     */
    @Override
    public PageResult<SysUser> getList(String username, Long roleId, int pageNum, int pageSize) {
        // 设置分页参数（必须在查询之前调用）
        PageHelper.startPage(pageNum, pageSize);
        // 执行带条件的列表查询
        List<SysUser> list = sysUserMapper.selectList(username, roleId);
        // 使用PageInfo获取分页信息
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 新增用户（管理员操作）
     * 密码使用Md5Utils加密，若未提供密码则使用默认密码"123456"
     */
    @Override
    public void add(SysUser user) {
        // 检查用户名是否已存在
        SysUser existUser = sysUserMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 如果未设置密码，使用默认密码"123456"
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword(Md5Utils.md5("123456"));
        } else {
            user.setPassword(Md5Utils.md5(user.getPassword()));
        }
        // 设置默认状态为启用
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        sysUserMapper.insert(user);
    }

    /**
     * 更新用户信息（不更新密码字段）
     */
    @Override
    public void update(SysUser user) {
        sysUserMapper.update(user);
    }

    /**
     * 根据ID删除用户
     */
    @Override
    public void delete(Long id) {
        sysUserMapper.deleteById(id);
    }

    /**
     * 重置用户密码为默认密码"123456"
     * 使用Md5Utils加密后更新到数据库
     */
    @Override
    public void resetPassword(Long id) {
        String defaultPwd = Md5Utils.md5("123456");
        sysUserMapper.updatePassword(id, defaultPwd);
    }

    /**
     * 更新用户头像路径
     */
    @Override
    public void updateAvatar(Long id, String avatar) {
        sysUserMapper.updateAvatar(id, avatar);
    }

    /**
     * 修改用户密码
     * 先验证旧密码是否正确，再将新密码MD5加密后更新
     */
    @Override
    public void changePassword(Long id, String oldPassword, String newPassword) {
        // 查询用户信息
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 验证旧密码是否正确
        if (!Md5Utils.verify(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        // 将新密码MD5加密后更新
        sysUserMapper.updatePassword(id, Md5Utils.md5(newPassword));
    }

    /**
     * 查询系统用户总数
     */
    @Override
    public int count() {
        return sysUserMapper.count();
    }
}
