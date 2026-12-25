package com.enterprise.rag.service;

import com.enterprise.rag.entity.SysRole;
import com.enterprise.rag.entity.SysUser;
import com.enterprise.rag.entity.UserRole;
import com.enterprise.rag.mapper.SysRoleMapper;
import com.enterprise.rag.mapper.SysUserMapper;
import com.enterprise.rag.mapper.UserRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserRoleService {

    private final UserRoleMapper userRoleMapper;
    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;

    @Transactional
    public UserRole assignRole(Long userId, Long roleId) {
        requireId(userId, "用户ID");
        requireId(roleId, "角色ID");
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new IllegalStateException("用户不存在: id=" + userId);
        }
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new IllegalStateException("角色不存在: id=" + roleId);
        }
        boolean exists = userRoleMapper.selectByUserId(userId).stream()
                .anyMatch(relation -> roleId.equals(relation.getRoleId()));
        if (exists) {
            throw new IllegalStateException("用户与角色关联已存在: userId=" + userId + ", roleId=" + roleId);
        }
        UserRole relation = new UserRole();
        relation.setUserId(userId);
        relation.setRoleId(roleId);
        userRoleMapper.insert(relation);
        return relation;
    }

    public List<UserRole> getByUserId(Long userId) {
        requireId(userId, "用户ID");
        if (sysUserMapper.selectById(userId) == null) {
            throw new IllegalStateException("用户不存在: id=" + userId);
        }
        return userRoleMapper.selectByUserId(userId);
    }

    public List<UserRole> getByRoleId(Long roleId) {
        requireId(roleId, "角色ID");
        if (sysRoleMapper.selectById(roleId) == null) {
            throw new IllegalStateException("角色不存在: id=" + roleId);
        }
        return userRoleMapper.selectByRoleId(roleId);
    }

    @Transactional
    public void removeRole(Long userId, Long roleId) {
        requireId(userId, "用户ID");
        requireId(roleId, "角色ID");
        int rows = userRoleMapper.deleteRelation(userId, roleId);
        if (rows == 0) {
            throw new IllegalStateException("用户与角色关联不存在: userId=" + userId + ", roleId=" + roleId);
        }
    }

    @Transactional
    public void removeAllByUserId(Long userId) {
        requireId(userId, "用户ID");
        if (sysUserMapper.selectById(userId) == null) {
            throw new IllegalStateException("用户不存在: id=" + userId);
        }
        userRoleMapper.deleteByUserId(userId);
    }

    @Transactional
    public void removeAllByRoleId(Long roleId) {
        requireId(roleId, "角色ID");
        if (sysRoleMapper.selectById(roleId) == null) {
            throw new IllegalStateException("角色不存在: id=" + roleId);
        }
        userRoleMapper.deleteByRoleId(roleId);
    }

    private void requireId(Long id, String name) {
        if (id == null) {
            throw new IllegalArgumentException(name + "不能为空");
        }
    }
}
