package com.enterprise.rag.controller;

import com.enterprise.rag.dto.UserRoleAssignDTO;
import com.enterprise.rag.service.UserRoleService;
import com.enterprise.rag.vo.UserRoleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserRoleController {

    private final UserRoleService userRoleService;

    @PostMapping("/user-roles")
    public Map<String, Object> assignRole(@Valid @RequestBody UserRoleAssignDTO dto) {
        return success("角色分配成功",
                UserRoleVO.from(userRoleService.assignRole(dto.getUserId(), dto.getRoleId())));
    }

    @GetMapping("/users/{userId}/roles")
    public Map<String, Object> getByUserId(@PathVariable Long userId) {
        List<UserRoleVO> relations = userRoleService.getByUserId(userId).stream()
                .map(UserRoleVO::from)
                .toList();
        return success("查询成功", relations);
    }

    @GetMapping("/roles/{roleId}/users")
    public Map<String, Object> getByRoleId(@PathVariable Long roleId) {
        List<UserRoleVO> relations = userRoleService.getByRoleId(roleId).stream()
                .map(UserRoleVO::from)
                .toList();
        return success("查询成功", relations);
    }

    @DeleteMapping("/users/{userId}/roles/{roleId}")
    public Map<String, Object> removeRole(@PathVariable Long userId, @PathVariable Long roleId) {
        userRoleService.removeRole(userId, roleId);
        return success("角色关联移除成功", null);
    }

    private Map<String, Object> success(String message, Object data) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}
