package com.enterprise.rag.service;

import com.enterprise.rag.entity.SysUser;
import com.enterprise.rag.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public SysUser create(SysUser user) {
        if (user == null) {
            throw new IllegalArgumentException("用户信息不能为空");
        }
        validateUsername(user.getUsername());
        validatePassword(user.getPassword());
        if (sysUserMapper.selectByUsername(user.getUsername()) != null) {
            throw new IllegalStateException("用户名已存在: " + user.getUsername());
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getCreatedAt() == null) {
            user.setCreatedAt(LocalDateTime.now());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setId(null);
        sysUserMapper.insert(user);
        return user;
    }

    public SysUser getById(Long id) {
        return requireUser(id);
    }

    public SysUser getByUsername(String username) {
        validateUsername(username);
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new IllegalStateException("用户不存在: username=" + username);
        }
        return user;
    }

    @Transactional
    public SysUser update(SysUser user) {
        if (user == null) {
            throw new IllegalArgumentException("用户信息不能为空");
        }
        requireId(user.getId(), "用户ID");
        SysUser existing = requireUser(user.getId());
        if (user.getUsername() == null) {
            user.setUsername(existing.getUsername());
        }
        if (user.getPassword() == null) {
            user.setPassword(existing.getPassword());
        }
        if (user.getStatus() == null) {
            user.setStatus(existing.getStatus());
        }
        validateUsername(user.getUsername());
        validatePassword(user.getPassword());
        if (!isBcryptHash(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        SysUser sameUsername = sysUserMapper.selectByUsername(user.getUsername());
        if (sameUsername != null && !sameUsername.getId().equals(user.getId())) {
            throw new IllegalStateException("用户名已存在: " + user.getUsername());
        }
        int rows = sysUserMapper.updateById(user);
        if (rows == 0) {
            throw new IllegalStateException("用户修改失败，用户不存在: id=" + user.getId());
        }
        return user;
    }

    @Transactional
    public void delete(Long id) {
        requireUser(id);
        int rows = sysUserMapper.deleteById(id);
        if (rows == 0) {
            throw new IllegalStateException("用户删除失败，用户不存在: id=" + id);
        }
    }

    public List<SysUser> list() {
        return sysUserMapper.selectAll();
    }

    private SysUser requireUser(Long id) {
        requireId(id, "用户ID");
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new IllegalStateException("用户不存在: id=" + id);
        }
        return user;
    }

    private void validateUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("密码不能为空");
        }
    }

    private boolean isBcryptHash(String password) {
        return password != null
                && password.length() >= 60
                && (password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$"));
    }

    private void requireId(Long id, String name) {
        if (id == null) {
            throw new IllegalArgumentException(name + "不能为空");
        }
    }
}
