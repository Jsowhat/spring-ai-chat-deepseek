package com.glmapper.ai.chat.deepseek.prompts;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ai.chat.prompt.PromptTemplate;
import java.util.Map; // 添加缺失的导入语句
import org.springframework.ai.chat.messages.UserMessage;

/**
 * @Classname PromptTemplateService
 * @Description PromptTemplateService
 */
@Service
public class PromptTemplateService {

        @Autowired
        private ChatClient deepSeekChatClient;

        /**
         * 使用 Prompt 模板进行聊天
         *
         * @param userInput 用户输入
         */
        public String prompt01(String userInput) {
                Prompt prompt = new Prompt(userInput);
                // can instead of: this.deepSeekChatClient.prompt(userInput).call().content();
                // can instead of:
                // this.deepSeekChatClient.prompt().user(userInput).call().content();
                String answer = this.deepSeekChatClient.prompt(prompt).call().content();
                return answer;
        }

        /**
         * 使用 Prompt 模板进行聊天，使用占位符
         * 这里使用了默认的模版渲染器，能够识别 {} 格式的占位符
         *
         * 注释中的代码是使用 PromptTemplate 的方式来实现同样的功能：
         *
         * PromptTemplate promptTemplate = new PromptTemplate("使用 json 格式输出这段文字：
         * {content}");
         * Prompt prompt = promptTemplate.create(Map.of("content", userInput));
         * this.deepSeekChatClient.prompt(prompt).call().content();
         *
         * @param userInput 用户输入
         */
        public String prompt02(String userInput) {
                return this.deepSeekChatClient.prompt()
                                .user(promptUserSpec -> promptUserSpec.text("使用 json 格式输出这段文字： {content}")
                                                .param("content", userInput))
                                .call()
                                .content();
        }

        /**
         * 使用 Prompt 模板进行聊天，使用自定义占位符
         * 这里使用了自定义的模版渲染器，能够识别自定义 <> 格式的占位符
         *
         * @param userInput 用户输入
         */
        public String prompt03(String userInput) {

                /**
                 * 定义模板字符串:
                 * 默认的 PromptTemplate 使用 {variable} 作为占位符，但它会与 JSON 中的 {} 冲突，导致解析错误
                 * 为了避免这个问题，我们可以 使用自定义占位符语法（如 {{question}}、[[input]] 等）
                 */
                String template = """
                                你是一个专业的编程语言顾问，回答要简洁明了，适合初学者理解。

                                用户的问题是：
                                <question>

                                请从易学性、就业前景、学习资源等方面分析，并给出建议。

                                要求：
                                - 必须以 JSON 格式输出
                                - 字段包括：language, reason, difficulty, learningResources, jobProspects
                                - 不要包含其他说明文字

                                示例格式：
                                {
                                  "language": "Python",
                                  "reason": "语法简单",
                                  "difficulty": "低",
                                  "learningResources": ["教程1", "教程2"],
                                  "jobProspects": "岗位多，发展前景好"
                                }
                                """;
                // 仅Spring AI 0.8.0 ~ 0.8.1支持，1.0.0 版本中对 API 进行了简化和标准化，移除了注释方法
                // PromptTemplate promptTemplate = PromptTemplate.builder()
                // .renderer(StTemplateRenderer.builder().startDelimiterToken('<').endDelimiterToken('>')
                // .build())
                // .template(template)
                // .build();

                // 修复: 在1.0.0版本中，官方不再支持自定义分隔符，推荐使用 手动替换占位符
                String filledPrompt = template.replace("<question>", userInput);

                PromptTemplate promptTemplate = new PromptTemplate(filledPrompt);
                Prompt prompt = promptTemplate.create(Map.of("question", userInput));

                return this.deepSeekChatClient.prompt(prompt)
                                .call()
                                .content();
        }
}
