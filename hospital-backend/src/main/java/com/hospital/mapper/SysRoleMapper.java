package com.hospital.mapper;

import com.hospital.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统角色Mapper接口
 * 提供角色的增删改查操作，支持按角色名称搜索
 *
 * @author hospital
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 根据ID查询角色信息
     *
     * @param id 角色ID
     * @return 角色实体
     */
    SysRole selectById(Long id);

    /**
     * 查询角色列表（支持条件搜索）
     *
     * @param roleName 角色名称（模糊查询，可为空）
     * @return 角色列表
     */
    List<SysRole> selectList(@Param("roleName") String roleName);

    /**
     * 查询所有角色（用于下拉选择等场景）
     *
     * @return 所有角色列表
     */
    List<SysRole> selectAll();

    /**
     * 新增角色
     *
     * @param role 角色实体
     * @return 影响行数
     */
    int insert(SysRole role);

    /**
     * 更新角色信息
     *
     * @param role 角色实体
     * @return 影响行数
     */
    int update(SysRole role);

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
