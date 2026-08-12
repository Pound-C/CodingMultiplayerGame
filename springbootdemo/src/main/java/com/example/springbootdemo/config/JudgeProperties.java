package com.example.springbootdemo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "judge")
public class JudgeProperties {
    private String dockerImageJava;
    private String dockerImagePython;
    private String dockerImageNode;
    private int timeoutSeconds;
    private String memoryLimit;
    private String cpus;
    private int pidsLimit;
}
