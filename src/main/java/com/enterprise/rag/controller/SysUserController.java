package com.enterprise.rag.controller;

import com.enterprise.rag.dto.SysUserCreateDTO;
import com.enterprise.rag.dto.SysUserUpdateDTO;
import com.enterprise.rag.entity.SysUser;
import com.enterprise.rag.service.SysUserService;
import com.enterprise.rag.vo.SysUserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @PostMapping
    public Map<String, Object> create(@Valid @RequestBody SysUserCreateDTO dto) {
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus());
        return success("用户创建成功", SysUserVO.from(sysUserService.create(user)));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        return success("查询成功", SysUserVO.from(sysUserService.getById(id)));
    }

    @GetMapping("/username/{username}")
    public Map<String, Object> getByUsername(@PathVariable String username) {
        return success("查询成功", SysUserVO.from(sysUserService.getByUsername(username)));
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @Valid @RequestBody SysUserUpdateDTO dto) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus());
        return success("用户更新成功", SysUserVO.from(sysUserService.update(user)));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        sysUserService.delete(id);
        return success("用户删除成功", null);
    }

    @GetMapping
    public Map<String, Object> list() {
        List<SysUserVO> users = sysUserService.list().stream()
                .map(SysUserVO::from)
                .toList();
        return success("查询成功", users);
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}
