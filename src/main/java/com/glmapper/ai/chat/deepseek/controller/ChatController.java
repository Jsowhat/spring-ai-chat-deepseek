package com.glmapper.ai.chat.deepseek.controller;

import com.glmapper.ai.chat.deepseek.advisors.SimpleMetricAdvisor;
import com.glmapper.ai.chat.deepseek.prompts.PromptTemplateService;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.metadata.Usage;
import java.util.HashMap;
import java.util.Map;
/**
 * @Classname ChatController
 * @Description deepseek ChatController
 * @Date 2025/5/28 13:51
 * 
 */
@RestController
@RequestMapping("/api/deepseek")
public class ChatController {

    @Autowired
    private ChatClient deepSeekChatClient;

    @Autowired
    private PromptTemplateService promptTemplateService;

    /**
     * 普通的聊天接口
     *
     * @param userInput 用户输入
     * @return 返回内容
     */
    @GetMapping("/chatWithPrompt")
    public String prompt(@RequestParam String userInput, @RequestParam(required = false, defaultValue = "01") String promptType) {
        if ("01".equals(promptType)) {
            return this.promptTemplateService.prompt01(userInput);
        } else if ("02".equals(promptType)) {
            return this.promptTemplateService.prompt02(userInput);
        } else if ("03".equals(promptType)) {
            return this.promptTemplateService.prompt03(userInput);
        }
        return "Unsupported prompt type: " + promptType;
    }

    /**
     * 会统计 token 使用情况的聊天接口
     *
     * @param userInput 用户输入
     * @return 返回内容
     */
    @GetMapping("/chatWithMetric")
    public Map<String, Object> chatWithMetric(@RequestParam String userInput) {
        SimpleMetricAdvisor metricAdvisor = new SimpleMetricAdvisor();
         
        // 正确的调用方式：使用CallResponseSpec获取chatResponse()
        var callResponseSpec = this.deepSeekChatClient.prompt().advisors(metricAdvisor).user(userInput).call();
        org.springframework.ai.chat.model.ChatResponse chatResponse = callResponseSpec.chatResponse();
        
        // 获取token使用信息
        Usage usage = chatResponse.getMetadata().getUsage();
        // 构建包含内容和token统计的响应
        Map<String, Object> result = new HashMap<>();
        // 修复: 使用新的API获取消息内容
        result.put("content", chatResponse.getResult().getOutput().getText());
        result.put("promptTokens", usage.getPromptTokens());
        result.put("completionTokens", usage.getNativeUsage());
        result.put("totalTokens", usage.getTotalTokens());
        return result;  }
}
