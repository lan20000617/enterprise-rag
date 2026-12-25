package com.enterprise.rag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    /**
     * JWT HMAC 签名密钥，建议通过环境变量 JWT_SECRET 注入
     */
    private String secret = "";

    /**
     * Token 有效期（分钟），默认 720 分钟（12 小时）
     */
    private long expirationMinutes = 720;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpirationMinutes() {
        return expirationMinutes;
    }

    public void setExpirationMinutes(long expirationMinutes) {
        this.expirationMinutes = expirationMinutes;
    }
}
