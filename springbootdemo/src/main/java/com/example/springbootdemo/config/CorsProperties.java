package com.example.springbootdemo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "cors")
public class CorsProperties {
    /** Comma-separated list of allowed origins for the React SPA. */
    private String allowedOrigins;
}
