package com.enterprise.rag.controller;

import com.enterprise.rag.dto.SysRoleCreateDTO;
import com.enterprise.rag.dto.SysRoleUpdateDTO;
import com.enterprise.rag.entity.SysRole;
import com.enterprise.rag.service.SysRoleService;
import com.enterprise.rag.vo.SysRoleVO;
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
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @PostMapping
    public Map<String, Object> create(@Valid @RequestBody SysRoleCreateDTO dto) {
        SysRole role = new SysRole();
        role.setRoleCode(dto.getRoleCode());
        role.setRoleName(dto.getRoleName());
        return success("角色创建成功", SysRoleVO.from(sysRoleService.create(role)));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        return success("查询成功", SysRoleVO.from(sysRoleService.getById(id)));
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Long id, @Valid @RequestBody SysRoleUpdateDTO dto) {
        SysRole role = new SysRole();
        role.setId(id);
        role.setRoleCode(dto.getRoleCode());
        role.setRoleName(dto.getRoleName());
        return success("角色更新成功", SysRoleVO.from(sysRoleService.update(role)));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        sysRoleService.delete(id);
        return success("角色删除成功", null);
    }

    @GetMapping
    public Map<String, Object> list() {
        List<SysRoleVO> roles = sysRoleService.list().stream()
                .map(SysRoleVO::from)
                .toList();
        return success("查询成功", roles);
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}
