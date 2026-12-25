package com.enterprise.rag.service;

import com.enterprise.rag.dto.auth.LoginRequest;
import com.enterprise.rag.dto.auth.RegisterRequest;
import com.enterprise.rag.entity.SysRole;
import com.enterprise.rag.entity.SysUser;
import com.enterprise.rag.entity.UserRole;
import com.enterprise.rag.exception.ApiException;
import com.enterprise.rag.mapper.SysRoleMapper;
import com.enterprise.rag.mapper.SysUserMapper;
import com.enterprise.rag.security.JwtTokenProvider;
import com.enterprise.rag.vo.AuthUserVO;
import com.enterprise.rag.vo.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String DEFAULT_ROLE_CODE = "USER";
    private static final int ENABLED_STATUS = 1;

    private final SysUserMapper sysUserMapper;
    private final SysUserService sysUserService;
    private final SysRoleMapper sysRoleMapper;
    private final UserRoleService userRoleService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthUserVO register(RegisterRequest request) {
        String username = request.getUsername().trim();
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        if (sysUserMapper.selectByUsername(username) != null) {
            throw new IllegalStateException("用户名已存在");
        }
        //默认使用user用户
        SysRole defaultRole = findDefaultRole();

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(request.getPassword());
        user.setNickname(username);
        user.setStatus(ENABLED_STATUS);
        SysUser created = sysUserService.create(user);
        userRoleService.assignRole(created.getId(), defaultRole.getId());

        return AuthUserVO.from(created, List.of(defaultRole.getRoleCode()));
    }

    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername().trim();
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null || !matchesPassword(request.getPassword(), user)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        if (!Objects.equals(user.getStatus(), ENABLED_STATUS)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "账号已被禁用，请联系管理员");
        }
        if (!isBcryptHash(user.getPassword())) {
            String encoded = passwordEncoder.encode(request.getPassword());
            user.setPassword(encoded);
            sysUserMapper.updateById(user);
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtTokenProvider.getExpirationSeconds());
        response.setUser(toAuthUser(user));
        return response;
    }

    public AuthUserVO getCurrentUser(Long userId) {
        if (userId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "未登录或登录已过期，请先登录");
        }
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "登录状态已失效，请重新登录");
        }
        if (!Objects.equals(user.getStatus(), ENABLED_STATUS)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "账号已被禁用，请联系管理员");
        }
        return toAuthUser(user);
    }

    private boolean matchesPassword(String rawPassword, SysUser user) {
        String storedPassword = user.getPassword();
        if (storedPassword == null || storedPassword.isBlank()) {
            return false;
        }
        //哈希
        if (isBcryptHash(storedPassword)) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        return storedPassword.equals(rawPassword);
    }

    private boolean isBcryptHash(String password) {
        return password != null
                && password.length() >= 60
                && (password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$"));
    }

    private SysRole findDefaultRole() {
        return sysRoleMapper.selectAll().stream()
                .filter(role -> DEFAULT_ROLE_CODE.equals(role.getRoleCode()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("系统未配置普通用户角色: " + DEFAULT_ROLE_CODE));
    }

    private AuthUserVO toAuthUser(SysUser user) {
        List<String> roleCodes = new ArrayList<>();
        for (UserRole relation : userRoleService.getByUserId(user.getId())) {
            SysRole role = sysRoleMapper.selectById(relation.getRoleId());
            if (role != null && role.getRoleCode() != null && !roleCodes.contains(role.getRoleCode())) {
                roleCodes.add(role.getRoleCode());
            }
        }
        return AuthUserVO.from(user, roleCodes);
    }
}
