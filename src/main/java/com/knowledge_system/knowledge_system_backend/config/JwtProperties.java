package com.knowledge_system.knowledge_system_backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secretKey = "knowledge-system-jwt-secret-2024-change-in-production";
    private long accessTokenExpiration = 86400000; // 24小时
    private long refreshTokenExpiration = 604800000; // 7天
    private String tokenPrefix = "Bearer ";
    private String headerKey = "Authorization";
}