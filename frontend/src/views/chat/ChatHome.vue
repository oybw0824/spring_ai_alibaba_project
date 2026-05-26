<template>
  <div class="chat-home">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="session-list">
          <template #header>
            <span>会话列表</span>
          </template>
          <el-scrollbar height="calc(100vh - 180px)">
            <div
              v-for="session in sessions"
              :key="session.id"
              :class="['session-item', { active: currentSession?.id === session.id }]"
              @click="selectSession(session)"
            >
              <div class="session-title">{{ session.title || '新会话' }}</div>
              <div class="session-time">{{ session.updatedAt }}</div>
            </div>
          </el-scrollbar>
        </el-card>
      </el-col>

      <el-col :span="18">
        <el-card class="chat-container">
          <template #header>
            <div class="chat-header">
              <span>{{ currentSession?.title || '对话' }}</span>
              <el-button link type="danger" @click="clearHistory" v-if="currentSession">
                <el-icon><Delete /></el-icon>
                清空历史
              </el-button>
            </div>
          </template>

          <el-scrollbar ref="scrollRef" height="calc(100vh - 280px)" class="message-list">
            <div v-if="!currentSession" class="empty-state">
              <el-icon size="60"><ChatDotRound /></el-icon>
              <p>请选择会话或创建新会话</p>
            </div>
            <div v-else>
              <div
                v-for="msg in messages"
                :key="msg.id"
                :class="['message-item', msg.role]"
              >
                <div class="message-avatar">
                  <el-icon v-if="msg.role === 'USER'"><User /></el-icon>
                  <el-icon v-else><Robot /></el-icon>
                </div>
                <div class="message-content">
                  <div class="message-text" v-html="formatContent(msg.content)"></div>
                  <div class="message-meta">{{ msg.createdAt }}</div>
                </div>
              </div>
            </div>
          </el-scrollbar>

          <div class="chat-input">
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="2"
              placeholder="输入消息..."
              @keydown.enter.ctrl="handleSend"
            />
            <el-button type="primary" @click="handleSend" :disabled="!currentSession || !inputMessage.trim()">
              发送 (Ctrl+Enter)
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { chatApi } from '@/api/chat'
import { ElMessage } from 'element-plus'

const sessions = ref([])
const currentSession = ref(null)
const messages = ref([])
const inputMessage = ref('')
const scrollRef = ref(null)

const selectSession = async (session) => {
  currentSession.value = session
  await loadMessages(session.id)
}

const loadMessages = async (dialogId) => {
  try {
    const res = await chatApi.getMessages(dialogId)
    messages.value = res || []
    nextTick(() => {
      if (scrollRef.value) {
        scrollRef.value.setScrollTop(999999)
      }
    })
  } catch (error) {
    ElMessage.error('加载消息失败')
  }
}

const handleSend = async () => {
  if (!inputMessage.value.trim()) return
  ElMessage.info('发送功能需对接后端流式接口')
}

const clearHistory = async () => {
  if (!currentSession.value) return
  try {
    await chatApi.clearHistory(currentSession.value.id)
    messages.value = []
    ElMessage.success('已清空')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const formatContent = (content) => {
  if (!content) return ''
  return content.replace(/\n/g, '<br>').replace(/```(\w+)?\n([\s\S]*?)```/g, '<pre><code>$2</code></pre>')
}

onMounted(async () => {
  try {
    const res = await chatApi.getUserSessions(1)
    sessions.value = res || []
  } catch (error) {
    console.error('Failed to load sessions', error)
  }
})
</script>

<style scoped>
.chat-home {
  padding: 20px;
  height: calc(100vh - 60px);
}

.session-list {
  height: calc(100vh - 100px);
}

.session-item {
  padding: 12px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
}

.session-item:hover {
  background-color: #f5f7fa;
}

.session-item.active {
  background-color: #ecf5ff;
}

.session-title {
  font-weight: 500;
  margin-bottom: 4px;
}

.session-time {
  font-size: 12px;
  color: #909399;
}

.chat-container {
  height: calc(100vh - 100px);
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.message-list {
  padding: 20px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.message-item {
  display: flex;
  margin-bottom: 20px;
}

.message-item.USER {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 10px;
}

.message-item.ASSISTANT .message-avatar {
  background-color: #67c23a;
}

.message-content {
  max-width: 70%;
}

.message-text {
  padding: 12px 16px;
  border-radius: 8px;
  background-color: #f5f7fa;
  line-height: 1.6;
}

.message-item.USER .message-text {
  background-color: #409eff;
  color: #fff;
}

.message-meta {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.chat-input {
  display: flex;
  gap: 10px;
  padding: 20px;
  border-top: 1px solid #eee;
}
</style>
