package com.enterprise.rag.vo;

import com.enterprise.rag.entity.UserRole;
import lombok.Data;

@Data
public class UserRoleVO {

    private Long id;

    private Long userId;

    private Long roleId;

    public static UserRoleVO from(UserRole userRole) {
        if (userRole == null) {
            return null;
        }
        UserRoleVO vo = new UserRoleVO();
        vo.setId(userRole.getId());
        vo.setUserId(userRole.getUserId());
        vo.setRoleId(userRole.getRoleId());
        return vo;
    }
}
