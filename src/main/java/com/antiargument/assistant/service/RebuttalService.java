package com.antiargument.assistant.service;

import com.antiargument.assistant.client.LlmClient;
import com.antiargument.assistant.model.RebuttalRequest;
import com.antiargument.assistant.model.RebuttalResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class RebuttalService {

    private final LlmClient llmClient;
    private final PromptBuilder promptBuilder;

    public RebuttalResponse generateRebuttal(RebuttalRequest request) {
        String systemPrompt = promptBuilder.getSystemPrompt();
        String userPrompt = promptBuilder.buildUserPrompt(request.getOpinion(), request.getContext());

        String llmResult = llmClient.call(systemPrompt, userPrompt);
        log.debug("Raw LLM result: {}", llmResult);

        // 如果调用失败，直接返回错误信息
        if (llmResult.startsWith("Error") || llmResult.startsWith("All LLM providers failed")) {
            return RebuttalResponse.builder()
                    .result(llmResult)
                    .rebuttal("调用失败: " + llmResult)
                    .totalScore(0)
                    .metrics(new HashMap<>())
                    .build();
        }

        return parseResponse(llmResult);
    }

    private RebuttalResponse parseResponse(String text) {
        // 使用更强大的正则来匹配章节，忽略可能的 Markdown 加粗符号 **
        String selfJustification = extractSectionByRegex(text, "【?正方自证】?", "【?反方拆解】?");
        String rebuttal = extractSectionByRegex(text, "【?反方拆解】?", "【?质量自评】?");
        
        Map<String, Integer> metrics = new HashMap<>();
        metrics.put("立场明确度", extractMetric(text, "立场明确度"));
        metrics.put("隐含假设挖掘", extractMetric(text, "隐含假设挖掘"));
        metrics.put("因果链清晰度", extractMetric(text, "因果链清晰度"));
        metrics.put("反直觉程度", extractMetric(text, "反直觉程度"));
        metrics.put("心理逃避识别", extractMetric(text, "心理逃避识别"));

        Integer totalScore = extractMetric(text, "总分");

        return RebuttalResponse.builder()
                .selfJustification(selfJustification)
                .rebuttal(rebuttal)
                .result(text)
                .metrics(metrics)
                .totalScore(totalScore)
                .build();
    }

    private String extractSectionByRegex(String text, String startTagPattern, String endTagPattern) {
        // 匹配开始标签后的所有内容，直到遇到结束标签或字符串结尾
        // 使用 (?s) 开启 dotall 模式，使 . 匹配换行符
        // 使用 (?:\\*\\*)? 来匹配可能存在的 Markdown 加粗
        String regex = "(?s)(?:\\*\\*)?" + startTagPattern + "(?:\\*\\*)?[\\s:：]*(.*?)(?=(?:(?:\\*\\*)?" + endTagPattern + "(?:\\*\\*)?)|$)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "";
    }

    private Integer extractMetric(String text, String metricName) {
        // 匹配名称后跟随的数字，支持各种分隔符
        Pattern pattern = Pattern.compile(metricName + "[\\s:：*]*(\\d+)");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return 0;
    }
}