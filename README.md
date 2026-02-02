# Anti-Argument Assistant (反驳我助手)

> **警告**: 本项目旨在对你的观点进行激烈的反驳和挑战，**绝不提供**任何情绪价值。

**反驳我助手 (Anti-Argument Assistant)** 是一个基于 Java/Spring Boot 的应用程序，利用大语言模型 (LLM) 对你的观点进行严密的逻辑拆解和压力测试。它扮演一个强制性的“魔鬼代言人”，旨在暴露你观点中隐藏的假设和逻辑谬误。

## 🚀 V2 版本特性

V2 更新引入了“质量优先”的理念：

*   **双阶段对抗逻辑**:
    1.  **正方自证 (红队)**: AI 首先会站在你的角度，为你找到支撑观点的最强逻辑路径（Steel-manning）。
    2.  **反方拆解 (蓝队)**: 随后，AI 会针对上述最强逻辑路径进行无情的拆解和反驳。
*   **5 维反驳质量评分量表**: 每一条反驳都会基于以下维度进行自评 (0-10分)：
    *   **立场明确度**: 是否坚定地站在反方？
    *   **隐含假设挖掘**: 是否击中了核心前提？
    *   **因果链清晰度**: 逻辑链条是否完整？
    *   **反直觉程度**: 是否打破了用户的原有直觉？
    *   **心理逃避识别**: 是否指出了用户持有该观点的心理动因？
*   **双模型支持**: 可配置使用 DeepSeek (默认) 或 OpenAI ChatGPT。

## 🛠 技术栈

*   **开发语言**: Java 17
*   **框架**: Spring Boot 3.2.2
*   **构建工具**: Maven
*   **AI 集成**: 针对 OpenAI 兼容接口 (DeepSeek, ChatGPT) 的 REST 客户端

## 🏁 快速开始

### 前置要求

*   JDK 17 或更高版本
*   Maven 3.6+
*   DeepSeek 或 OpenAI 的 API Key

### 安装步骤

1.  **克隆仓库**
    ```bash
    git clone https://github.com/hygge9/anti-argument-assistant.git
    cd anti-argument-assistant
    ```

2.  **配置 API 密钥**
    打开 `src/main/resources/application.yml` 并将占位符替换为你的实际 API Key：
    ```yaml
    llm:
      configs:
        - name: DeepSeek
          apiKey: YOUR_DEEPSEEK_API_KEY_HERE  # <--- 在此处替换你的 Key
          enabled: true
    ```
    *注：如果需要，你也可以在该文件中配置代理设置。*

3.  **构建并运行**
    ```bash
    mvn spring-boot:run
    ```
    或者在你的 IDE 中运行 `com.antiargument.assistant.Main` 类。

4.  **使用方法**
    打开浏览器访问：
    > http://localhost:8081

    在输入框中输入你的观点，准备好接受挑战。

## 📄 项目文档

*   [DEVELOPMENT_DOC.md](docs/DEVELOPMENT_DOC.md): 技术架构与实现细节。
*   [PRD_V2.md](docs/PRD_V2.md): 详细的产品需求文档与评分维度说明。

## ⚠️ 免责声明

本工具仅用于逻辑训练和批判性思维练习。输出内容可能具有攻击性、对抗性和直言不讳。如果你正在寻求认可、安慰或情绪支持，**请勿使用本工具**。
