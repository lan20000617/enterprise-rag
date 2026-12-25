package com.enterprise.rag.controller;

import com.enterprise.rag.dto.auth.LoginRequest;
import com.enterprise.rag.dto.auth.RegisterRequest;
import com.enterprise.rag.security.JwtAuthenticationFilter;
import com.enterprise.rag.service.AuthService;
import com.enterprise.rag.vo.AuthUserVO;
import com.enterprise.rag.vo.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody RegisterRequest request) {
        return success("注册成功", authService.register(request));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request) {
        return success("登录成功", authService.login(request));
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute(JwtAuthenticationFilter.ATTR_USER_ID);
        AuthUserVO user = authService.getCurrentUser(userId);
        return success("查询成功", user);
    }

    @PostMapping("/logout")
    public Map<String, Object> logout() {
        return success("退出登录成功，请清除本地 Token", null);
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}
