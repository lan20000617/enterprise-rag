package com.enterprise.rag.mapper;

import com.enterprise.rag.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysRoleMapper {

    /**
     * 新增角色
     */
    int insert(SysRole role);

    /**
     * 根据角色ID查询角色
     */
    SysRole selectById(Long id);

    /**
     * 根据ID修改角色
     */
    int updateById(SysRole role);

    /**
     * 根据ID删除角色
     */
    int deleteById(Long id);

    /**
     * 查询所有角色
     */
    List<SysRole> selectAll();
}
