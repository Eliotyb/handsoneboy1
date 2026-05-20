<template>
  <div class="ai-float-container">
    <transition name="chat-window">
      <div v-if="isOpen" class="chat-panel" :class="{ 'mobile-mode': isMobile }">
        <div class="panel-header">
          <div class="header-left">
            <div class="ai-icon-small">⚡</div>
            <div class="header-text">
              <span class="ai-name">PULSE-AI</span>
              <span class="ai-status" :class="{ online: isConnected }">
                {{ isConnected ? '● 在线' : '○ 离线' }}
              </span>
            </div>
          </div>
          <el-icon class="close-btn" @click="toggleChat"><Close /></el-icon>
        </div>

        <div class="panel-body" ref="chatBody">
          <div 
            v-for="(msg, idx) in messages" 
            :key="idx"
            class="chat-msg"
            :class="[msg.role]"
          >
            <div class="msg-avatar">
              <span v-if="msg.role === 'ai'">AI</span>
              <span v-else>你</span>
            </div>
            <div class="msg-bubble" v-html="formatText(msg.content)"></div>
          </div>

          <div v-if="isLoading" class="chat-msg ai">
            <div class="msg-avatar"><span>AI</span></div>
            <div class="msg-bubble typing">
              <div class="dots"><span></span><span></span><span></span></div>
            </div>
          </div>
        </div>

        <div class="quick-tags" v-if="!isLoading && messages.length <= 1">
          <button 
            v-for="(tag, i) in quickTags" 
            :key="i"
            class="tag-btn"
            @click="sendMsg(tag)"
          >{{ tag }}</button>
        </div>

        <div class="panel-footer">
          <textarea
            v-model="inputText"
            @keydown.enter.exact.prevent="sendCurrentMsg"
            placeholder="输入问题..."
            rows="2"
          ></textarea>
          <button 
            class="send-btn" 
            @click="sendCurrentMsg"
            :disabled="!inputText.trim() || isLoading"
          >
            <el-icon><Promotion /></el-icon>
          </button>
        </div>
      </div>
    </transition>

    <transition name="float-btn">
      <div 
        v-if="!isOpen" 
        class="float-button" 
        @click="toggleChat"
        :class="{ pulse: !isOpen }"
      >
        <div class="btn-ring"></div>
        <span class="btn-text">⚡ AI</span>
        <span class="btn-hint" v-if="showHint">点击咨询</span>
      </div>
    </transition>
  </div>
</template>

<script>
import axios from 'axios'
import { Close, Promotion } from '@element-plus/icons-vue'

export default {
  name: 'AiFloatButton',
  components: { Close, Promotion },
  data() {
    return {
      isOpen: false,
      inputText: '',
      isLoading: false,
      isConnected: true,
      showHint: true,
      messages: [
        {
          role: 'ai',
          content: '你好！我是 **PULSE-AI** ⚡\n有什么可以帮你的吗？'
        }
      ],
      quickTags: [
        '如何使用系统？',
        '秒杀活动怎么创建？',
        '查看数据统计',
        '常见问题解答'
      ]
    }
  },
  computed: {
    isMobile() {
      return window.innerWidth < 768
    }
  },
  mounted() {
    setTimeout(() => { this.showHint = false }, 5000)
  },
  methods: {
    toggleChat() {
      this.isOpen = !this.isOpen
      if (this.isOpen) {
        this.$nextTick(() => this.scrollToBottom())
      }
    },

    async sendCurrentMsg() {
      const text = this.inputText.trim()
      if (!text || this.isLoading) return
      this.sendMsg(text)
      this.inputText = ''
    },

    async sendMsg(text) {
      this.messages.push({ role: 'user', content: text })
      this.isLoading = true
      this.scrollToBottom()

      try {
        const res = await axios.post('/api/ai/chat', { message: text })
        const reply = res.data?.data || '抱歉，暂时无法回复。'
        this.messages.push({ role: 'ai', content: reply })
      } catch (e) {
        console.error('AI error:', e)
        this.messages.push({ role: 'ai', content: '❌ 网络错误，请稍后重试。' })
      } finally {
        this.isLoading = false
        this.$nextTick(() => this.scrollToBottom())
      }
    },

    formatText(text) {
      return text
        .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
        .replace(/`(.*?)`/g, '<code>$1</code>')
        .replace(/\n/g, '<br>')
    },

    scrollToBottom() {
      const el = this.$refs.chatBody
      if (el) el.scrollTop = el.scrollHeight
    }
  }
}
</script>

<style scoped>
.ai-float-container {
  position: fixed;
  z-index: 9999;
}

.float-button {
  position: fixed;
  bottom: 30px;
  right: 30px;
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 24px rgba(99, 102, 241, 0.5);
  transition: all 0.3s;
  font-size: 18px;
  font-weight: 700;
}

.float-button:hover {
  transform: scale(1.1);
  box-shadow: 0 8px 32px rgba(99, 102, 241, 0.6);
}

.float-button.pulse .btn-ring {
  animation: ringPulse 2s ease-out infinite;
}

@keyframes ringPulse {
  0% { transform: scale(1); opacity: 0.8; }
  100% { transform: scale(1.8); opacity: 0; }
}

.btn-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 2px solid #a855f7;
}

.btn-text {
  position: relative;
  z-index: 1;
}

.btn-hint {
  position: absolute;
  right: 70px;
  background: rgba(15, 23, 42, 0.9);
  color: #e2e8f0;
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 12px;
  white-space: nowrap;
  animation: hintFade 5s forwards;
}

@keyframes hintFade {
  0%, 80% { opacity: 1; }
  100% { opacity: 0; pointer-events: none; }
}

.chat-panel {
  position: fixed;
  bottom: 20px;
  right: 20px;
  width: 380px;
  height: 560px;
  background: linear-gradient(180deg, #0f172a 0%, #1e293b 100%);
  border: 1px solid rgba(99, 102, 241, 0.3);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5), 0 0 40px rgba(99, 102, 241, 0.2);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-panel.mobile-mode {
  width: calc(100vw - 40px);
  height: 70vh;
  bottom: 10px;
  right: 20px;
  left: 20px;
  width: auto;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 18px;
  background: rgba(30, 41, 59, 0.9);
  border-bottom: 1px solid rgba(99, 102, 241, 0.2);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ai-icon-small {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #6366f1, #a855f7);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.header-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.ai-name {
  font-size: 15px;
  font-weight: 700;
  color: #e2e8f0;
}

.ai-status {
  font-size: 11px;
  color: #94a3b8;
}

.ai-status.online {
  color: #22c55e;
}

.close-btn {
  font-size: 20px;
  color: #94a3b8;
  cursor: pointer;
  transition: color 0.2s;
}

.close-btn:hover { color: #ef4444; }

.panel-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.chat-msg {
  display: flex;
  gap: 10px;
  max-width: 85%;
  animation: msgIn 0.25s ease-out;
}

@keyframes msgIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.chat-msg.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 30px;
  height: 30px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  flex-shrink: 0;
}

.chat-msg .msg-avatar {
  background: linear-gradient(135deg, #6366f1, #a855f7);
  color: white;
}

.chat-msg.user .msg-avatar {
  background: linear-gradient(135deg, #3b82f6, #06b6d4);
  color: white;
}

.msg-bubble {
  background: rgba(51, 65, 85, 0.8);
  border: 1px solid rgba(99, 102, 241, 0.15);
  border-radius: 16px;
  padding: 10px 14px;
  font-size: 13px;
  line-height: 1.55;
  color: #cbd5e1;
  word-break: break-word;
}

.chat-msg.user .msg-bubble {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
  color: white;
}

.msg-bubble :deep(strong) { color: #a5b4fc; font-weight: 600; }
.chat-msg.user .msg-bubble :deep(strong) { color: #fff; }
.msg-bubble :deep(code) {
  background: rgba(99, 102, 241, 0.15);
  color: #c084fc;
  padding: 1px 6px;
  border-radius: 4px;
  font-size: 12px;
}

.typing {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 60px;
}

.dots {
  display: flex;
  gap: 5px;
}

.dots span {
  width: 7px;
  height: 7px;
  background: #818cf8;
  border-radius: 50%;
  animation: dotBounce 1.2s ease-in-out infinite;
}
.dots span:nth-child(2) { animation-delay: 0.15s; }
.dots span:nth-child(3) { animation-delay: 0.3s; }

@keyframes dotBounce {
  0%, 80%, 100% { transform: translateY(0); opacity: 0.4; }
  40% { transform: translateY(-8px); opacity: 1; }
}

.quick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 0 16px 10px;
}

.tag-btn {
  padding: 6px 14px;
  background: rgba(99, 102, 241, 0.1);
  border: 1px solid rgba(99, 102, 241, 0.25);
  border-radius: 16px;
  color: #a5b4fc;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.tag-btn:hover {
  background: rgba(99, 102, 241, 0.2);
  border-color: rgba(129, 140, 248, 0.5);
}

.panel-footer {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  border-top: 1px solid rgba(99, 102, 241, 0.15);
  background: rgba(15, 23, 42, 0.95);
}

.panel-footer textarea {
  flex: 1;
  border: 1px solid rgba(99, 102, 241, 0.25);
  border-radius: 12px;
  background: rgba(30, 41, 59, 0.8);
  color: #e2e8f0;
  font-size: 13px;
  resize: none;
  outline: none;
  padding: 10px 12px;
  font-family: inherit;
}

.panel-footer textarea::placeholder { color: #64748b; }

.panel-footer textarea:focus {
  border-color: #818cf8;
  box-shadow: 0 0 0 2px rgba(129, 140, 248, 0.15);
}

.send-btn {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  transition: all 0.2s;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 4px 16px rgba(99, 102, 241, 0.4);
}

.send-btn:disabled { opacity: 0.5; cursor: not-allowed; }

/* Transitions */
.chat-window-enter-active,
.chat-window-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.chat-window-enter-from,
.chat-window-leave-to {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

.float-btn-enter-active,
.float-btn-leave-active {
  transition: all 0.25s ease;
}
.float-btn-enter-from,
.float-btn-leave-to {
  opacity: 0;
  transform: scale(0.5);
}

@media (max-width: 768px) {
  .float-button {
    bottom: 80px;
    right: 20px;
    width: 52px;
    height: 52px;
    font-size: 16px;
  }
  .btn-hint { display: none; }
}
</style>