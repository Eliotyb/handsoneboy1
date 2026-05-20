<template>
  <div class="ai-assistant">
    <div class="tech-bg">
      <div class="grid-lines"></div>
      <div class="particles">
        <div v-for="i in 20" :key="i" class="particle" :style="getParticleStyle(i)"></div>
      </div>
    </div>

    <header class="assistant-header">
      <div class="header-content">
        <el-icon class="back-icon" @click="$router.back()"><ArrowLeft /></el-icon>
        <div class="logo-section">
          <div class="ai-logo">
            <div class="logo-ring"></div>
            <div class="logo-core">⚡</div>
          </div>
          <div class="title-group">
            <h1 class="main-title">PULSE-AI</h1>
            <p class="sub-title">脉动社区秒杀 · 智能助手</p>
          </div>
        </div>
        <div class="status-indicator" :class="{ active: isConnected }">
          <span class="status-dot"></span>
          <span class="status-text">{{ isConnected ? '在线' : '离线' }}</span>
        </div>
      </div>
    </header>

    <main class="chat-container">
      <div class="messages-wrapper" ref="messagesWrapper">
        <div 
          v-for="(msg, index) in messages" 
          :key="index"
          class="message"
          :class="[msg.role]"
        >
          <div class="message-avatar">
            <div v-if="msg.role === 'ai'" class="avatar-ai">
              <span>AI</span>
            </div>
            <div v-else class="avatar-user">
              <span>你</span>
            </div>
          </div>
          <div class="message-bubble">
            <div class="bubble-content" v-html="formatMessage(msg.content)"></div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </div>

        <div v-if="isLoading" class="message ai">
          <div class="message-avatar">
            <div class="avatar-ai"><span>AI</span></div>
          </div>
          <div class="message-bubble loading">
            <div class="typing-indicator">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>

      <div class="quick-actions">
        <button 
          v-for="(action, idx) in quickActions" 
          :key="idx"
          class="action-btn"
          @click="sendQuickAction(action.text)"
        >
          <el-icon><component :is="action.icon" /></el-icon>
          <span>{{ action.label }}</span>
        </button>
      </div>

      <div class="input-area">
        <div class="input-wrapper">
          <textarea
            v-model="userInput"
            @keydown.enter.exact="sendMessage"
            placeholder="输入您的问题，PULSE-AI为您解答..."
            rows="1"
            ref="inputRef"
          ></textarea>
          <button 
            class="send-btn" 
            @click="sendMessage"
            :disabled="!userInput.trim() || isLoading"
          >
            <el-icon v-if="!isLoading"><Promotion /></el-icon>
            <el-icon v-else class="loading-icon"><Loading /></el-icon>
          </button>
        </div>
      </div>
    </main>
  </div>
</template>

<script>
import axios from 'axios'
import {
  ArrowLeft, Promotion, Loading,
  QuestionFilled, DataLine, SetUp, Warning
} from '@element-plus/icons-vue'

export default {
  name: 'AiAssistant',
  components: {
    ArrowLeft, Promotion, Loading,
    QuestionFilled, DataLine, SetUp, Warning
  },
  data() {
    return {
      userInput: '',
      isLoading: false,
      isConnected: true,
      messages: [
        {
          role: 'ai',
          content: '你好！我是 **PULSE-AI** ⚡，你的专属智能助手。\n\n我可以帮你：\n- 📊 **数据分析**：解读秒杀活动数据\n- 🔧 **技术支持**：解决系统问题\n- 💡 **运营建议**：优化秒杀策略\n- 📝 **操作指引**：指导功能使用\n\n有什么可以帮你的吗？',
          time: this.getCurrentTime()
        }
      ],
      quickActions: [
        { icon: 'DataLine', label: '查看数据统计', text: '请帮我分析一下今天的销售数据' },
        { icon: 'SetUp', label: '创建秒杀活动', text: '如何创建一个新的秒杀活动？' },
        { icon: 'Warning', label: '常见问题', text: '用户登录失败怎么处理？' },
        { icon: 'QuestionFilled', label: '系统介绍', text: '请介绍一下这个系统的功能' }
      ]
    }
  },
  mounted() {
    this.$nextTick(() => {
      this.scrollToBottom()
    })
  },
  methods: {
    async sendMessage() {
      const message = this.userInput.trim()
      if (!message || this.isLoading) return

      this.messages.push({
        role: 'user',
        content: message,
        time: this.getCurrentTime()
      })

      this.userInput = ''
      this.isLoading = true
      this.scrollToBottom()

      try {
        const response = await axios.post('/api/ai/chat', {
          message: message
        })

        const aiResponse = response.data.data || '抱歉，服务暂时不可用'
        
        this.messages.push({
          role: 'ai',
          content: aiResponse,
          time: this.getCurrentTime()
        })
      } catch (error) {
        console.error('AI请求失败:', error)
        this.messages.push({
          role: 'ai',
          content: '❌ 网络错误，请检查后端服务是否启动。',
          time: this.getCurrentTime()
        })
      } finally {
        this.isLoading = false
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      }
    },

    sendQuickAction(text) {
      this.userInput = text
      this.sendMessage()
    },

    formatMessage(content) {
      return content
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/`(.*?)`/g, '<code>$1</code>')
        .replace(/\n/g, '<br>')
        .replace(/🔧|💡|📊|⚡|✅|❌/g, (match) => `<span class="emoji">${match}</span>`)
    },

    scrollToBottom() {
      const wrapper = this.$refs.messagesWrapper
      if (wrapper) {
        wrapper.scrollTop = wrapper.scrollHeight
      }
    },

    getCurrentTime() {
      const now = new Date()
      return `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
    },

    getParticleStyle(i) {
      const random = (min, max) => Math.random() * (max - min) + min
      return {
        left: `${random(0, 100)}%`,
        top: `${random(0, 100)}%`,
        animationDelay: `${random(0, 5)}s`,
        animationDuration: `${random(3, 8)}s`
      }
    }
  }
}
</script>

<style scoped>
.ai-assistant {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #0a0e27 0%, #1a1f3a 50%, #0d1117 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.tech-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  z-index: 0;
}

.grid-lines {
  position: absolute;
  width: 200%;
  height: 200%;
  top: -50%;
  left: -50%;
  background-image: 
    linear-gradient(rgba(59, 130, 246, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(59, 130, 246, 0.03) 1px, transparent 1px);
  background-size: 50px 50px;
  animation: gridMove 20s linear infinite;
}

@keyframes gridMove {
  0% { transform: translate(0, 0); }
  100% { transform: translate(50px, 50px); }
}

.particles {
  position: absolute;
  width: 100%;
  height: 100%;
}

.particle {
  position: absolute;
  width: 2px;
  height: 2px;
  background: rgba(99, 102, 241, 0.6);
  border-radius: 50%;
  box-shadow: 0 0 10px rgba(99, 102, 241, 0.8);
  animation: particleFloat linear infinite;
}

@keyframes particleFloat {
  0%, 100% {
    opacity: 0;
    transform: translateY(0) scale(1);
  }
  50% {
    opacity: 1;
    transform: translateY(-100px) scale(1.5);
  }
}

.assistant-header {
  position: relative;
  z-index: 10;
  background: rgba(15, 23, 42, 0.85);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(99, 102, 241, 0.2);
  padding: 16px 24px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 1200px;
  margin: 0 auto;
}

.back-icon {
  font-size: 24px;
  color: #818cf8;
  cursor: pointer;
  transition: all 0.3s;
}

.back-icon:hover {
  color: #a5b4fc;
  transform: scale(1.1);
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.ai-logo {
  position: relative;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border: 2px solid transparent;
  border-top-color: #818cf8;
  border-right-color: #c084fc;
  border-radius: 50%;
  animation: logoSpin 3s linear infinite;
}

@keyframes logoSpin {
  to { transform: rotate(360deg); }
}

.logo-core {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  box-shadow: 0 0 30px rgba(99, 102, 241, 0.5);
}

.title-group {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.main-title {
  font-size: 22px;
  font-weight: 800;
  background: linear-gradient(135deg, #818cf8 0%, #c084fc 50%, #f472b6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0;
  letter-spacing: 2px;
  text-shadow: 0 0 40px rgba(129, 140, 248, 0.5);
}

.sub-title {
  font-size: 12px;
  color: #94a3b8;
  margin: 0;
  letter-spacing: 1px;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: rgba(34, 197, 94, 0.1);
  border: 1px solid rgba(34, 197, 94, 0.3);
  border-radius: 20px;
}

.status-indicator.active {
  background: rgba(34, 197, 94, 0.1);
  border-color: rgba(34, 197, 94, 0.3);
}

.status-dot {
  width: 8px;
  height: 8px;
  background: #22c55e;
  border-radius: 50%;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; box-shadow: 0 0 0 0 rgba(34, 197, 94, 0.7); }
  50% { opacity: 0.5; box-shadow: 0 0 0 8px rgba(34, 197, 94, 0); }
}

.status-text {
  font-size: 13px;
  font-weight: 600;
  color: #22c55e;
  letter-spacing: 1px;
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 10;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  padding: 0 24px;
}

.messages-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 24px 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message {
  display: flex;
  gap: 12px;
  max-width: 85%;
  animation: messageSlide 0.3s ease-out;
}

@keyframes messageSlide {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.avatar-ai, .avatar-user {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
}

.avatar-ai {
  background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
  color: white;
  box-shadow: 0 0 20px rgba(99, 102, 241, 0.4);
}

.avatar-user {
  background: linear-gradient(135deg, #3b82f6 0%, #06b6d4 100%);
  color: white;
  box-shadow: 0 0 20px rgba(59, 130, 246, 0.4);
}

.message-bubble {
  background: rgba(30, 41, 59, 0.9);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(99, 102, 241, 0.2);
  border-radius: 18px;
  padding: 14px 18px;
  position: relative;
}

.message.user .message-bubble {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border: none;
  box-shadow: 0 4px 20px rgba(99, 102, 241, 0.3);
}

.bubble-content {
  font-size: 14px;
  line-height: 1.6;
  color: #e2e8f0;
  word-break: break-word;
}

.message.user .bubble-content {
  color: white;
}

.bubble-content :deep(strong) {
  color: #a5b4fc;
  font-weight: 700;
}

.message.user .bubble-content :deep(strong) {
  color: #fff;
  font-weight: 700;
}

.bubble-content :deep(code) {
  background: rgba(99, 102, 241, 0.15);
  color: #c084fc;
  padding: 2px 8px;
  border-radius: 6px;
  font-family: 'Monaco', monospace;
  font-size: 13px;
}

.bubble-content :deep(.emoji) {
  font-size: 16px;
}

.message-time {
  font-size: 11px;
  color: #64748b;
  margin-top: 6px;
}

.message.user .message-time {
  color: rgba(255, 255, 255, 0.7);
}

.loading {
  padding: 16px 24px;
}

.typing-indicator {
  display: flex;
  gap: 6px;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background: #818cf8;
  border-radius: 50%;
  animation: typingBounce 1.4s ease-in-out infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typingBounce {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.4;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

.quick-actions {
  display: flex;
  gap: 10px;
  padding: 16px 0;
  overflow-x: auto;
  scrollbar-width: none;
}

.quick-actions::-webkit-scrollbar {
  display: none;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 16px;
  background: rgba(99, 102, 241, 0.1);
  border: 1px solid rgba(99, 102, 241, 0.3);
  border-radius: 20px;
  color: #a5b4fc;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  white-space: nowrap;
}

.action-btn:hover {
  background: rgba(99, 102, 241, 0.2);
  border-color: rgba(99, 102, 241, 0.5);
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(99, 102, 241, 0.3);
}

.input-area {
  padding: 16px 0 24px;
  background: linear-gradient(to top, rgba(15, 23, 42, 0.95), transparent);
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  background: rgba(30, 41, 59, 0.9);
  border: 1px solid rgba(99, 102, 241, 0.3);
  border-radius: 24px;
  padding: 12px 16px;
  transition: all 0.3s;
}

.input-wrapper:focus-within {
  border-color: #818cf8;
  box-shadow: 0 0 30px rgba(99, 102, 241, 0.2);
}

.input-wrapper textarea {
  flex: 1;
  border: none;
  background: transparent;
  color: #e2e8f0;
  font-size: 14px;
  line-height: 1.5;
  resize: none;
  outline: none;
  max-height: 120px;
  font-family: inherit;
}

.input-wrapper textarea::placeholder {
  color: #64748b;
}

.send-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border: none;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  font-size: 20px;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.1);
  box-shadow: 0 0 25px rgba(99, 102, 241, 0.5);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.loading-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 768px) {
  .assistant-header {
    padding: 12px 16px;
  }

  .main-title {
    font-size: 18px;
  }

  .sub-title {
    display: none;
  }

  .chat-container {
    padding: 0 12px;
  }

  .message {
    max-width: 95%;
  }

  .quick-actions {
    padding: 12px 0;
  }

  .action-btn {
    padding: 8px 12px;
    font-size: 12px;
  }
}
</style>