package com.enterprise.rag.mapper;

import com.enterprise.rag.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserRoleMapper {

    /**
     * 新增用户角色关联
     */
    int insert(UserRole userRole);

    /**
     * 根据主键ID查询用户角色关联
     */
    UserRole selectById(Long id);

    /**
     * 根据用户ID查询用户角色关联
     */
    List<UserRole> selectByUserId(Long userId);

    /**
     * 根据角色ID查询用户角色关联
     */
    List<UserRole> selectByRoleId(Long roleId);

    /**
     * 根据用户ID删除用户角色关联
     */
    int deleteByUserId(Long userId);

    /**
     * 根据角色ID删除用户角色关联
     */
    int deleteByRoleId(Long roleId);

    /**
     * 根据用户ID和角色ID删除关联关系
     */
    int deleteRelation(@Param("userId") Long userId, @Param("roleId") Long roleId);
}
