package com.enterprise.rag.service;

import com.enterprise.rag.entity.SysRole;
import com.enterprise.rag.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleService {

    private final SysRoleMapper sysRoleMapper;

    @Transactional
    public SysRole create(SysRole role) {
        if (role == null) {
            throw new IllegalArgumentException("角色信息不能为空");
        }
        validateRoleCode(role.getRoleCode());
        validateRoleName(role.getRoleName());
        if (role.getCreatedAt() == null) {
            role.setCreatedAt(LocalDateTime.now());
        }
        role.setId(null);
        sysRoleMapper.insert(role);
        return role;
    }

    public SysRole getById(Long id) {
        return requireRole(id);
    }

    @Transactional
    public SysRole update(SysRole role) {
        if (role == null) {
            throw new IllegalArgumentException("角色信息不能为空");
        }
        requireId(role.getId());
        SysRole existing = requireRole(role.getId());
        if (role.getRoleCode() == null) {
            role.setRoleCode(existing.getRoleCode());
        }
        if (role.getRoleName() == null) {
            role.setRoleName(existing.getRoleName());
        }
        validateRoleCode(role.getRoleCode());
        validateRoleName(role.getRoleName());
        int rows = sysRoleMapper.updateById(role);
        if (rows == 0) {
            throw new IllegalStateException("角色修改失败，角色不存在: id=" + role.getId());
        }
        return role;
    }

    @Transactional
    public void delete(Long id) {
        requireRole(id);
        int rows = sysRoleMapper.deleteById(id);
        if (rows == 0) {
            throw new IllegalStateException("角色删除失败，角色不存在: id=" + id);
        }
    }

    public List<SysRole> list() {
        return sysRoleMapper.selectAll();
    }

    private SysRole requireRole(Long id) {
        requireId(id);
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new IllegalStateException("角色不存在: id=" + id);
        }
        return role;
    }

    private void validateRoleCode(String roleCode) {
        if (roleCode == null || roleCode.isBlank()) {
            throw new IllegalArgumentException("角色编码不能为空");
        }
    }

    private void validateRoleName(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            throw new IllegalArgumentException("角色名称不能为空");
        }
    }

    private void requireId(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("角色ID不能为空");
        }
    }
}
