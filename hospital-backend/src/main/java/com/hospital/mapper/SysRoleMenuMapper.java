package com.hospital.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色菜单关联Mapper接口
 * 提供角色与菜单的批量绑定、解绑和查询操作
 *
 * @author hospital
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 批量插入角色菜单关联记录
     * 用于给角色分配菜单权限时，一次性插入多条关联数据
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     * @return 影响行数
     */
    int insertBatch(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    /**
     * 根据角色ID删除所有关联的菜单记录
     * 通常在重新分配菜单权限前先清除旧数据
     *
     * @param roleId 角色ID
     * @return 影响行数
     */
    int deleteByRoleId(Long roleId);

    /**
     * 根据角色ID查询该角色关联的所有菜单ID
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(Long roleId);
}
