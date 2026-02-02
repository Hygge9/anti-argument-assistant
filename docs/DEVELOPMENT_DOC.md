# 反驳我助手 (Anti-Argument Assistant) - 开发者文档 (v1.0)

## 1. 项目定位
本产品是一个强制性反方 AI 分析工具。与追求共情和中立的主流 AI 不同，它的核心使命是**站在逻辑最强、最冷静的对立面**，拆解用户的隐含假设并指出逻辑漏洞。

## 2. 技术架构
项目基于 Java 17 和 Spring Boot 3.2.2 构建，采用标准的 RESTful 架构。

### 模块说明
- **controller**: [RebuttalController](file:///D:/code/java/anti-argument-assistant/src/main/java/com/antiargument/assistant/controller/RebuttalController.java) - 暴露 API 接口。
- **service**: 
    - [RebuttalService](file:///D:/code/java/anti-argument-assistant/src/main/java/com/antiargument/assistant/service/RebuttalService.java): 核心业务逻辑，协调 LLM 调用并解析评分。
    - [PromptBuilder](file:///D:/code/java/anti-argument-assistant/src/main/java/com/antiargument/assistant/service/PromptBuilder.java): 封装了反方人格”的 System Prompt 和 User Prompt 模板。
- **client**: [LlmClient](file:///D:/code/java/anti-argument-assistant/src/main/java/com/antiargument/assistant/client/LlmClient.java) - 负责 HTTP 交互，具备代理支持和故障转移能力。
- **config**: [LlmConfig](file:///D:/code/java/anti-argument-assistant/src/main/java/com/antiargument/assistant/config/LlmConfig.java) - 动态配置多个 LLM 渠道。
- **static**: [index.html](file:///D:/code/java/anti-argument-assistant/src/main/resources/static/index.html) - 基于原生 JS 的深色系交互前端。

## 3. 核心逻辑设计

### 3.1 故障转移 (Failover)
系统支持配置多个模型渠道（如 DeepSeek, ChatGPT）。调用逻辑如下：
1. 遍历 llm.configs 中所有已启用的模型。
2. 捕获超时或 API 错误。
3. 自动尝试下一个渠道，直到成功或所有渠道耗尽。

### 3.2 防御性编程
- **超时控制**: 每个模型可独立配置 	imeout，防止单一渠道卡死导致整体响应缓慢。
- **代理支持**: 针对部分地区访问 OpenAI 的网络限制，提供了全局 proxy 开关。
- **正则解析**: [RebuttalService](file:///D:/code/java/anti-argument-assistant/src/main/java/com/antiargument/assistant/service/RebuttalService.java) 使用正则表达式 (\\d+)\\s*/\\s*10 从 AI 的纯文本回复中提取结构化的杀伤力评分。

## 4. Prompt 设计原则 (灵魂)
这是本项目的核心资产，位于 [PromptBuilder](file:///D:/code/java/anti-argument-assistant/src/main/java/com/antiargument/assistant/service/PromptBuilder.java)：
- **System Prompt**: 强制定义 AI 为最强反方分析器，严禁共情、严禁建议、严禁模糊表述。
- **结构化约束**: 强制输出包含五个部分：核心结论、隐含假设、逐条反驳、最可能犯的错误、评分。

## 5. 配置指南 (application.yml)
- 修改端口: server.port。
- 配置代理: llm.proxy。
- 添加模型: 在 llm.configs 列表中追加新的模型项。

## 6. 未来扩展建议
- 增加观点对抗模式（用户自证 vs AI 反驳）。
- 引入 JSON 模式 (JSON Mode) 强制 LLM 返回结构化数据。
- 增加本地谬误库，对比 AI 反驳内容进行自动标注。