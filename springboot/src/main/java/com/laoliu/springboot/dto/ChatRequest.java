package com.laoliu.springboot.dto;

/**
 * @author 25516
 */
public class ChatRequest {
    private String message;
    private String model;

    // 默认构造函数
    public ChatRequest() {}

    // 带参构造函数
    public ChatRequest(String message) {
        this.message = message;
        // 默认使用qwen-plus模型
        this.model = "qwen-plus";
    }
    public ChatRequest(String message, String model) {
        this.message = message;
        this.model = model;
    }

    // Getter 和 Setter
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}