package com.enterprise.rag.vo;

import com.enterprise.rag.entity.SysUser;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class AuthUserVO {

    private Long id;

    private String username;

    private String nickname;

    private String email;

    private Integer status;

    private LocalDateTime createdAt;

    private List<String> roles = new ArrayList<>();

    public static AuthUserVO from(SysUser user, List<String> roles) {
        if (user == null) {
            return null;
        }
        AuthUserVO vo = new AuthUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreatedAt());
        vo.setRoles(roles == null ? new ArrayList<>() : new ArrayList<>(roles));
        return vo;
    }
}
