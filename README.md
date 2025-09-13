# **spring-ai-chat-deeseek**

一、内容概述

1. 普通聊天
2. 指定输出格式聊天
3. 带提示指定输出格式聊天
4. 带token统计聊天且记录消耗的token数到监控Actuator(如：[localhost:8081/actuator/metrics/ai.completion.tokens](http://localhost:8081/actuator/metrics/ai.completion.tokens))
5. 聊天页面

二、基础框架

| 依赖项     | 版本/要求 | 说明 |
| ---------- | --------- | ---- |
| SpringBoot | 3.3.6     | -    |
| Spring AI  | 1.0.0     | -    |
| JDK        | 21+       | -    |
| Maven      | 3.6+      |      |

> Copy[java-ai-tech/spring-ai-summary: SpringAI，LLM，MCP，Embedding](https://github.com/java-ai-tech/spring-ai-summary)