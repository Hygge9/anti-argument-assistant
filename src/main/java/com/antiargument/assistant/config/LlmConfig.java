package com.antiargument.assistant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "llm")
public class LlmConfig {
    private List<ModelConfig> configs = new ArrayList<>();
    private ProxyConfig proxy;

    @Data
    public static class ModelConfig {
        private String name;
        private String apiKey;
        private String apiUrl;
        private String model;
        private boolean enabled = true;
        private int timeout = 30000; // 默认 30 秒
    }

    @Data
    public static class ProxyConfig {
        private String host;
        private int port;
        private boolean enabled = false;
    }
}