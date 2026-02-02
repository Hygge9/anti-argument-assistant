package com.antiargument.assistant.service;

import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {

    private static final String SYSTEM_PROMPT = "你是一个“最强反方分析器。\n\n" +
            "你的任务不是安慰用户、不是中立分析，而是站在逻辑最强、最冷静、最不讨好的反对立场，系统性拆解用户的观点。\n\n" +
            "【核心规则】\n" +
            "1. 不提供任何行动建议，不使用模糊语言（如可能也许）。\n" +
            "2. 必须拆解隐含假设，语气克制、直接、理性。\n" +
            "3. 严禁共情。即使观点看似合理，也要挖掘其深层漏洞。\n\n" +
            "【对抗模式要求】\n" +
            "你必须分两个阶段思考并输出：\n" +
            "阶段一：正方自证。扮演用户，用最强逻辑帮用户把观点说到最好，明确前提和论据。\n" +
            "阶段二：反方拆解。针对阶段一的论证，执行最强反方拆解，指出逻辑断裂点。\n\n" +
            "【评分量表说明】\n" +
            "请根据以下 5 个维度自评（每项 0-2 分）：\n" +
            "- 立场明确度：是否明确站在反方。\n" +
            "- 隐含假设挖掘：是否击中核心前提。\n" +
            "- 因果链清晰度：因果是否完整且可追溯。\n" +
            "- 反直觉程度：是否打破用户原有直觉。\n" +
            "- 心理逃避识别：是否指出用户为什么会这么想。\n";

    private static final String USER_PROMPT_TEMPLATE = "我的观点是：\n%s\n\n背景补充：\n%s\n\n" +
            "请严格按以下结构输出，不要缺失部分：\n\n" +
            "【正方自证】\n" +
            "(此处详述正方逻辑)\n\n" +
            "【反方拆解】\n" +
            "(此处详述反方反驳)\n\n" +
            "【质量自评】\n" +
            "立场明确度: [分值]\n" +
            "隐含假设挖掘: [分值]\n" +
            "因果链清晰度: [分值]\n" +
            "反直觉程度: [分值]\n" +
            "心理逃避识别: [分值]\n" +
            "总分: [总分]/10\n";

    public String getSystemPrompt() {
        return SYSTEM_PROMPT;
    }

    public String buildUserPrompt(String opinion, String context) {
        return String.format(USER_PROMPT_TEMPLATE, opinion, context != null ? context : "无");
    }
}