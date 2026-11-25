package com.hospital.mapper;

import com.hospital.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统菜单Mapper接口
 * 提供菜单的增删改查操作，支持树形结构查询和角色菜单关联查询
 *
 * @author hospital
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 根据ID查询菜单信息
     *
     * @param id 菜单ID
     * @return 菜单实体
     */
    SysMenu selectById(Long id);

    /**
     * 查询所有菜单（用于构建菜单树）
     *
     * @return 所有菜单列表
     */
    List<SysMenu> selectAll();

    /**
     * 根据父菜单ID查询子菜单列表
     *
     * @param parentId 父菜单ID
     * @return 子菜单列表
     */
    List<SysMenu> selectByParentId(Long parentId);

    /**
     * 根据角色ID查询该角色拥有的菜单列表
     *
     * @param roleId 角色ID
     * @return 菜单列表（包含菜单完整信息）
     */
    List<SysMenu> selectMenusByRoleId(Long roleId);

    /**
     * 根据角色ID查询该角色关联的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> selectByRoleId(Long roleId);

    /**
     * 新增菜单
     *
     * @param menu 菜单实体
     * @return 影响行数
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单信息
     *
     * @param menu 菜单实体
     * @return 影响行数
     */
    int update(SysMenu menu);

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     * @return 影响行数
     */
    int deleteById(Long id);
}
