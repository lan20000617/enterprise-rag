package com.enterprise.rag.vo;

import com.enterprise.rag.entity.SysRole;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SysRoleVO {

    private Long id;

    private String roleCode;

    private String roleName;

    private LocalDateTime createdAt;

    public static SysRoleVO from(SysRole role) {
        if (role == null) {
            return null;
        }
        SysRoleVO vo = new SysRoleVO();
        vo.setId(role.getId());
        vo.setRoleCode(role.getRoleCode());
        vo.setRoleName(role.getRoleName());
        vo.setCreatedAt(role.getCreatedAt());
        return vo;
    }
}
