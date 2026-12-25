package com.enterprise.rag.mapper;

import com.enterprise.rag.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysUserMapper {

    /**
     * 新增用户
     */
    int insert(SysUser user);

    /**
     * 根据用户ID查询用户
     */
    SysUser selectById(Long id);

    /**
     * 根据ID修改用户
     */
    int updateById(SysUser user);

    /**
     * 根据ID删除用户
     */
    int deleteById(Long id);

    /**
     * 根据用户名查询用户
     */
    SysUser selectByUsername(String username);

    /**
     * 查询所有用户
     */
    List<SysUser> selectAll();
}
