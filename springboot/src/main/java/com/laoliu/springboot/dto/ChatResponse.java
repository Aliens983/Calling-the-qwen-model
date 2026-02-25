package com.laoliu.springboot.dto;

/**
 * @author 25516
 */
public class ChatResponse {
    private String response;
    private boolean success;
    private String errorMessage;
    private String model;

    // 默认构造函数
    public ChatResponse() {}

    // 成功响应的构造函数
    public ChatResponse(String response, String model) {
        this.response = response;
        this.success = true;
        this.model = model;
    }

    // 错误响应的构造函数
    public ChatResponse(boolean success, String errorMessage) {
        this.success = success;
        this.errorMessage = errorMessage;
    }

    // Getter 和 Setter
    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}