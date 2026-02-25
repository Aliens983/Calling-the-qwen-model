# 大模型API调用系统

本项目是一个基于Spring Boot后端和Vue前端的系统，用于调用阿里云通义千问（Qwen）大语言模型API。

## 项目结构

```
CallingTheLargeModel/
├── springboot/          # Spring Boot 后端项目
│   ├── src/main/java/com/laoliu/springboot/
│   │   ├── controller/  # 控制器层
│   │   ├── service/     # 服务层
│   │   ├── dto/         # 数据传输对象
│   │   └── config/      # 配置类
│   └── src/main/resources/
│       └── application.yml
└── vue/                 # Vue 前端项目
    └── src/
        └── App.vue
```

## 环境要求

- Java 17+
- Maven 3.6+
- Node.js 16+
- npm 或 yarn

## 配置步骤

### 1. 后端配置

1. 进入 `springboot` 目录
2. 获取阿里云通义千问API密钥（参考 [DashScope官网](https://dashscope.aliyun.com/)）
3. 在 `application.yml` 文件中配置API密钥，或设置环境变量 `QWEN_API_KEY`

```yaml
qwen:
  api-key: ${QWEN_API_KEY:YOUR_API_KEY_HERE}  # 将 YOUR_API_KEY_HERE 替换为实际API密钥
```

### 2. 启动后端服务

```bash
cd springboot
export QWEN_API_KEY="your_actual_api_key_here"  # Linux/Mac
# 或者
set QWEN_API_KEY="your_actual_api_key_here"    # Windows CMD
# 或者
$env:QWEN_API_KEY="your_actual_api_key_here"   # Windows PowerShell

mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

### 3. 启动前端服务

```bash
cd vue
npm install
npm run dev
```

前端服务将在 `http://localhost:5173` 启动（或类似端口，如果5173被占用会自动选择其他端口）。

## 使用方法

1. 打开浏览器访问前端页面（如 `http://localhost:5173`）
2. 在输入框中输入问题
3. 按 Ctrl+Enter 或点击"发送"按钮提交
4. 系统将调用后端API，后端再调用Qwen API获取结果并返回给前端

## API 接口

### POST /api/chat/qwen
调用Qwen大模型API

请求体：
```json
{
  "message": "用户输入的消息",
  "model": "使用的模型名，默认为qwen-plus"
}
```

响应体：
```json
{
  "response": "AI生成的内容",
  "success": "true/false",
  "errorMessage": "错误信息（如果有）",
  "model": "使用的模型名"
}
```

### GET /api/chat/health
健康检查接口

响应：
```
Service is running
```

## 主要技术栈

- **后端**: Spring Boot 3+, Maven, WebClient
- **前端**: Vue 3, Composition API
- **API协议**: RESTful API
- **通信协议**: HTTP

## 注意事项

1. 请妥善保管API密钥，不要将其提交到版本控制系统
2. 生产环境中应使用HTTPS协议
3. 应考虑增加API限流、认证等安全措施
4. 可根据需要调整超时时间等配置参数