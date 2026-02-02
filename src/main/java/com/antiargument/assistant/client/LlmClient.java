package com.antiargument.assistant.client;

import com.antiargument.assistant.config.LlmConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class LlmClient {

    private final LlmConfig llmConfig;

    public String call(String systemPrompt, String userPrompt) {
        List<LlmConfig.ModelConfig> activeConfigs = llmConfig.getConfigs().stream()
                .filter(LlmConfig.ModelConfig::isEnabled)
                .toList();

        if (activeConfigs.isEmpty()) {
            return "Error: No LLM configurations found or enabled.";
        }

        StringBuilder errorLog = new StringBuilder();
        for (LlmConfig.ModelConfig config : activeConfigs) {
            try {
                log.info("Attempting to call LLM: {}", config.getName());
                String result = executeCall(config, systemPrompt, userPrompt);
                if (result != null && !result.startsWith("Error")) {
                    return result;
                }
                errorLog.append(config.getName()).append(": ").append(result).append("; ");
            } catch (Exception e) {
                log.error("Failed to call LLM {}: {}", config.getName(), e.getMessage());
                errorLog.append(config.getName()).append(": ").append(e.getMessage()).append("; ");
            }
        }

        return "All LLM providers failed. Details: " + errorLog.toString();
    }

    private String executeCall(LlmConfig.ModelConfig config, String systemPrompt, String userPrompt) {
        RestTemplate restTemplate = createRestTemplate(config);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(config.getApiKey());

        Map<String, Object> body = Map.of(
                "model", config.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "temperature", 0.7
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            Map response = restTemplate.postForObject(config.getApiUrl(), entity, Map.class);
            if (response != null && response.containsKey("choices")) {
                List choices = (List) response.get("choices");
                if (!choices.isEmpty()) {
                    Map choice = (Map) choices.get(0);
                    Map message = (Map) choice.get("message");
                    return (String) message.get("content");
                }
            }
            return "Error: Empty response from provider";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private RestTemplate createRestTemplate(LlmConfig.ModelConfig config) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(config.getTimeout());
        factory.setReadTimeout(config.getTimeout());

        if (llmConfig.getProxy() != null && llmConfig.getProxy().isEnabled()) {
            Proxy proxy = new Proxy(Proxy.Type.HTTP, 
                new InetSocketAddress(llmConfig.getProxy().getHost(), llmConfig.getProxy().getPort()));
            factory.setProxy(proxy);
            log.debug("Using proxy: {}:{}", llmConfig.getProxy().getHost(), llmConfig.getProxy().getPort());
        }

        return new RestTemplate(factory);
    }
}