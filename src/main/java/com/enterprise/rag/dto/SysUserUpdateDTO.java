package com.enterprise.rag.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SysUserUpdateDTO {

    @Pattern(regexp = ".*\\S.*", message = "用户名不能为空白字符")
    @Size(max = 50, message = "用户名长度不能超过50个字符")
    private String username;

    @Pattern(regexp = ".*\\S.*", message = "密码不能为空白字符")
    @Size(max = 100, message = "密码长度不能超过100个字符")
    private String password;

    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    @Min(value = 0, message = "用户状态只能为0或1")
    @Max(value = 1, message = "用户状态只能为0或1")
    private Integer status;
}
