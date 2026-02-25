package com.laoliu.springboot.service;

import com.laoliu.springboot.config.QwenConfig;
import com.laoliu.springboot.dto.ChatRequest;
import com.laoliu.springboot.dto.ChatResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

/**
 * @author 25516
 */
@Service
public class QwenService {

    private static final Logger logger = LoggerFactory.getLogger(QwenService.class);

    private final QwenConfig qwenConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public QwenService(QwenConfig qwenConfig) {
        this.qwenConfig = qwenConfig;
    }

    /**
     * 调用Qwen大模型API
     */
    public ChatResponse callQwenModel(ChatRequest chatRequest) {
        try {
            logger.info("开始调用Qwen API，请求消息: {}", chatRequest.getMessage());

            // 构建WebClient
            WebClient webClient = WebClient.builder()
                    .baseUrl(qwenConfig.getApiUrl())
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .defaultHeader("Authorization", "Bearer " + qwenConfig.getApiKey())
                    .build();

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            
            // 设置模型参数
            requestBody.put("model", chatRequest.getModel());
            
            // 设置输入参数
            Map<String, Object> input = new HashMap<>();
            Map<String, Object> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", "你是一个有帮助的AI助手，专注于回答技术问题、编程相关问题以及其他用户可能提出的问题。请保持友好、专业和简洁的回答风格，所有回答都使用英语回答。");
            
            Map<String, Object> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", chatRequest.getMessage());
            
            input.put("messages", new Object[]{systemMessage, userMessage});
            requestBody.put("input", input);
            
            // 设置参数
            Map<String, Object> parameters = new HashMap<>();
            // 返回格式为message
            parameters.put("result_format", "message");
            requestBody.put("parameters", parameters);

            // 发送请求并获取响应
            String jsonResponse = webClient.post()
                    .uri("")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    // 在实际生产环境中，建议使用异步方式
                    .block();

            logger.info("Qwen API响应: {}", jsonResponse);

            // 解析响应
            JsonNode responseNode = objectMapper.readTree(jsonResponse);
            JsonNode choicesNode = responseNode.path("output").path("choices");
            
            if (choicesNode.isArray() && !choicesNode.isEmpty()) {
                JsonNode messageNode = choicesNode.get(0).path("message");
                String content = messageNode.path("content").asText();
                
                logger.info("成功解析Qwen响应，内容长度: {}", content.length());
                return new ChatResponse(content, chatRequest.getModel());
            } else {
                logger.error("无法从响应中提取内容，响应格式可能不正确");
                return new ChatResponse(false, "无法从API响应中提取内容");
            }
        } catch (Exception e) {
            logger.error("调用Qwen API时发生错误: ", e);
            return new ChatResponse(false, "调用Qwen API失败: " + e.getMessage());
        }
    }
}