package com.enterprise.rag.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SysRoleUpdateDTO {

    @Pattern(regexp = ".*\\S.*", message = "角色编码不能为空白字符")
    @Size(max = 50, message = "角色编码长度不能超过50个字符")
    private String roleCode;

    @Pattern(regexp = ".*\\S.*", message = "角色名称不能为空白字符")
    @Size(max = 50, message = "角色名称长度不能超过50个字符")
    private String roleName;
}
