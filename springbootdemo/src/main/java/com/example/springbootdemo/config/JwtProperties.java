package com.example.springbootdemo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    /** HMAC signing secret; must be at least 256 bits for HS256. */
    private String secret;
    private long expirationMinutes;
}
