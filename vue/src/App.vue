<script setup>
import { ref } from 'vue'

// 定义响应式变量
const userMessage = ref('')
const chatHistory = ref([])
const isLoading = ref(false)
const errorMessage = ref('')

// 发送消息到后端
const sendMessage = async () => {
  if (!userMessage.value.trim()) return
  
  // 添加用户消息到历史记录
  const userMsg = { role: 'user', content: userMessage.value }
  chatHistory.value.push(userMsg)
  
  // 清空输入框
  const messageToSend = userMessage.value
  userMessage.value = ''
  isLoading.value = true
  errorMessage.value = ''
  
  try {
    // 调用后端API
    const response = await fetch('http://localhost:8080/api/chat/qwen', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        message: messageToSend,
        model: 'qwen-plus'
      })
    })
    
    const data = await response.json()
    
    if (data.success) {
      // 添加AI回复到历史记录
      const aiMsg = { role: 'assistant', content: data.response, model: data.model }
      chatHistory.value.push(aiMsg)
    } else {
      // 显示错误信息
      errorMessage.value = data.errorMessage || '未知错误'
      const errorMsg = { role: 'error', content: data.errorMessage || '调用AI服务失败' }
      chatHistory.value.push(errorMsg)
    }
  } catch (error) {
    console.error('Error:', error)
    errorMessage.value = '网络请求失败: ' + error.message
    const errorMsg = { role: 'error', content: '网络请求失败，请检查后端服务是否运行' }
    chatHistory.value.push(errorMsg)
  } finally {
    isLoading.value = false
  }
}

// 清空聊天历史
const clearChat = () => {
  chatHistory.value = []
  errorMessage.value = ''
}
</script>

<template>
  <div class="chat-container">
    <header class="chat-header">
      <h1>Qwen 大模型对话</h1>
      <button @click="clearChat" class="clear-btn">清空对话</button>
    </header>
    
    <div class="chat-history" rel="chatContainer">
      <div 
        v-for="(msg, index) in chatHistory" 
        :key="index" 
        :class="['message', msg.role]"
      >
        <div class="message-content">
          <strong v-if="msg.role === 'user'">你:</strong>
          <strong v-else-if="msg.role === 'assistant'">Qwen ({{ msg.model }}):</strong>
          <strong v-else-if="msg.role === 'error'">错误:</strong>
          <p>{{ msg.content }}</p>
        </div>
      </div>
      
      <div v-if="isLoading" class="message assistant">
        <div class="message-content">
          <strong>Qwen:</strong>
          <p>正在思考中...</p>
        </div>
      </div>
      
      <div v-if="errorMessage" class="message error">
        <div class="message-content">
          <strong>错误:</strong>
          <p>{{ errorMessage }}</p>
        </div>
      </div>
    </div>
    
    <div class="chat-input-area">
      <div class="input-group">
        <textarea 
          v-model="userMessage" 
          @keyup.enter.ctrl="sendMessage"
          placeholder="请输入您的问题，按 Ctrl+Enter 发送..."
          :disabled="isLoading"
          class="message-input"
        ></textarea>
        <button 
          @click="sendMessage" 
          :disabled="isLoading || !userMessage.trim()"
          class="send-btn"
        >
          {{ isLoading ? '发送中...' : '发送' }}
        </button>
      </div>
      <p class="hint">提示：按 Ctrl+Enter 快速发送消息</p>
    </div>
  </div>
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  background-color: #f5f7fa;
}

.chat-container {
  max-width: 800px;
  height: 100vh;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  background: white;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.1);
}

.chat-header {
  padding: 20px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chat-header h1 {
  margin: 0;
  font-size: 1.5rem;
}

.clear-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.3s;
}

.clear-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.chat-history {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #fafafa;
}

.message {
  margin-bottom: 15px;
  display: flex;
}

.message.user {
  justify-content: flex-end;
}

.message.assistant, .message.error {
  justify-content: flex-start;
}

.message-content {
  max-width: 80%;
  padding: 12px 16px;
  border-radius: 18px;
  line-height: 1.5;
}

.message.user .message-content {
  background: #667eea;
  color: white;
  border-bottom-right-radius: 4px;
}

.message.assistant .message-content {
  background: white;
  color: #333;
  border: 1px solid #e0e0e0;
  border-bottom-left-radius: 4px;
}

.message.error .message-content {
  background: #ffebee;
  color: #c62828;
  border: 1px solid #ffcdd2;
  border-bottom-left-radius: 4px;
}

.message-content strong {
  display: block;
  margin-bottom: 5px;
  font-size: 0.9rem;
}

.message-content p {
  margin: 0;
}

.chat-input-area {
  padding: 20px;
  border-top: 1px solid #e0e0e0;
  background: white;
}

.input-group {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.message-input {
  flex: 1;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  resize: none;
  min-height: 60px;
  max-height: 120px;
  font-family: inherit;
}

.message-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.send-btn {
  padding: 12px 24px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.3s;
  white-space: nowrap;
}

.send-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.send-btn:not(:disabled):hover {
  background: #5a6fd8;
}

.hint {
  color: #888;
  font-size: 0.8rem;
  text-align: center;
}

/* 滚动条样式 */
.chat-history::-webkit-scrollbar {
  width: 6px;
}

.chat-history::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.chat-history::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.chat-history::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
