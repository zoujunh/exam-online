package com.exam.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "exam.jwt")
public class JwtProperties {
    private String issuer;
    private String secret;
    private long expirationMinutes;
}
