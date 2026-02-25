package com.laoliu.springboot.controller;

import com.laoliu.springboot.dto.ChatRequest;
import com.laoliu.springboot.dto.ChatResponse;
import com.laoliu.springboot.service.QwenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * @author 25516
 */
@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*") // 生产环境应指定具体域名
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    private final QwenService qwenService;

    public ChatController(QwenService qwenService) {
        this.qwenService = qwenService;
    }

    @PostMapping("/qwen")
    public ChatResponse chatWithQwen(@RequestBody ChatRequest request) {
        logger.info("收到聊天请求，消息: {}", request.getMessage());
        
        // 如果没有指定模型，默认使用qwen-plus
        if (request.getModel() == null || request.getModel().trim().isEmpty()) {
            request.setModel("qwen-plus");
        }
        
        ChatResponse response = qwenService.callQwenModel(request);
        logger.info("返回聊天响应，成功: {}, 模型: {}", response.isSuccess(), response.getModel());
        
        return response;
    }
    
    @GetMapping("/health")
    public String healthCheck() {
        return "Service is running";
    }
}