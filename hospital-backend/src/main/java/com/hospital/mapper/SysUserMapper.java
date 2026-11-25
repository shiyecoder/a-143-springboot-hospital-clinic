package com.hospital.mapper;

import com.hospital.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统用户Mapper接口
 * 提供用户的增删改查以及头像、密码更新等操作
 *
 * @author hospital
 */
@Mapper
public interface SysUserMapper {

    /**
     * 根据ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户实体（包含角色名称等关联信息）
     */
    SysUser selectById(Long id);

    /**
     * 根据用户名查询用户信息（用于登录验证）
     *
     * @param username 用户名
     * @return 用户实体
     */
    SysUser selectByUsername(String username);

    /**
     * 查询用户列表（支持条件搜索）
     *
     * @param username 用户名（模糊查询，可为空）
     * @param roleId   角色ID（精确匹配，可为空）
     * @return 用户列表
     */
    List<SysUser> selectList(@Param("username") String username, @Param("roleId") Long roleId);

    /**
     * 新增用户
     *
     * @param user 用户实体
     * @return 影响行数
     */
    int insert(SysUser user);

    /**
     * 更新用户信息
     *
     * @param user 用户实体
     * @return 影响行数
     */
    int update(SysUser user);

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 更新用户头像
     *
     * @param id     用户ID
     * @param avatar 头像路径
     * @return 影响行数
     */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /**
     * 更新用户密码
     *
     * @param id       用户ID
     * @param password 新密码（加密后）
     * @return 影响行数
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 查询用户总数
     *
     * @return 用户总数
     */
    int count();
}
