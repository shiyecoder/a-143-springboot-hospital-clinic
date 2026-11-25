package com.hospital.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.common.PageResult;
import com.hospital.entity.SysRole;
import com.hospital.mapper.SysRoleMapper;
import com.hospital.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统角色Service实现类
 * 实现角色相关的业务逻辑，包括角色的增删改查和全量查询
 *
 * @author hospital
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    /** 注入角色Mapper，用于操作sys_role表 */
    @Autowired
    private SysRoleMapper sysRoleMapper;

    /**
     * 根据ID查询角色信息
     */
    @Override
    public SysRole getById(Long id) {
        return sysRoleMapper.selectById(id);
    }

    /**
     * 分页查询角色列表
     * 使用PageHelper插件实现分页，支持按角色名称模糊查询
     */
    @Override
    public PageResult<SysRole> getList(String roleName, int pageNum, int pageSize) {
        // 设置分页参数
        PageHelper.startPage(pageNum, pageSize);
        // 执行查询
        List<SysRole> list = sysRoleMapper.selectList(roleName);
        // 获取分页信息
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), pageInfo.getList(), pageNum, pageSize, pageInfo.getPages());
    }

    /**
     * 查询所有角色（不分页，用于下拉选择等场景）
     */
    @Override
    public List<SysRole> getAll() {
        return sysRoleMapper.selectAll();
    }

    /**
     * 新增角色
     * 如果未设置状态，默认为启用（status=1）
     */
    @Override
    public void add(SysRole role) {
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        sysRoleMapper.insert(role);
    }

    /**
     * 更新角色信息
     */
    @Override
    public void update(SysRole role) {
        sysRoleMapper.update(role);
    }

    /**
     * 根据ID删除角色
     */
    @Override
    public void delete(Long id) {
        sysRoleMapper.deleteById(id);
    }
}
