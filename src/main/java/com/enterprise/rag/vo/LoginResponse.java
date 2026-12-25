package com.enterprise.rag.vo;

import lombok.Data;

@Data
public class LoginResponse {

    private String token;

    private String tokenType;

    private long expiresIn;

    private AuthUserVO user;
}
