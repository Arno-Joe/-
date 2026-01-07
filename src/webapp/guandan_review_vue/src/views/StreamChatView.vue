<template>
  <el-container class="chat-container">
    <el-container class="chat-body">
      <!-- 左侧对话列表 -->
      <el-aside width="260px" class="chat-aside">
        <div class="new-chat-btn">
          <el-button
            type="primary"
            icon="el-icon-plus"
            @click="createNewChat"
            class="full-width-btn"
            :loading="loading"
          >
            新建对话
          </el-button>
        </div>

        <el-menu
          default-active="1"
          class="chat-menu"
          @select="switchChat"
        >
          <el-menu-item
            v-for="chat in chatList"
            :key="chat.id"
            :index="chat.id + ''"
            class="chat-menu-item"
            @dblclick="startRename(chat)"
          >
            <i class="el-icon-message" slot="icon"></i>
            <span
              v-if="renamingChatId !== chat.id"
              class="chat-title"
              @dblclick.stop="startRename(chat)"
            >
              {{ chat.title }}
            </span>
            <el-input
              v-else
              v-model="renamingTitle"
              class="rename-input"
              size="small"
              @blur="confirmRename(chat.id)"
              @keyup.enter="confirmRename(chat.id)"
              ref="renameInputRef"
            />
            <Delete
              class="delete-chat-icon"
              @click.stop="deleteChat(chat.id)"
            />
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主聊天区域 -->
      <el-main class="chat-main">
        <div v-if="!currentChat" class="empty-chat-tip">
          <i class="el-icon-message-box" style="font-size:48px;color:#ccc;"></i>
          <p>请选择或新建一个对话开始复盘咨询</p>
        </div>

        <div v-else class="chat-content-wrapper">
          <!-- 消息列表 -->
          <div class="message-list">
            <div
              v-for="(msg, index) in currentChat.messages"
              :key="index"
              :class="['message-item', msg.role]"
            >
              <el-avatar :src="msg.role === 'user' ? userAvatar : modelAvatar" class="msg-avatar"></el-avatar>
              <div class="msg-content">
                <div class="msg-text">
                      <div v-if="msg.isFileMessage" class="file-message">
                        <div class="file-icon">
                          <i class="el-icon-document" style="color: #409EFF; margin-right: 5px;"></i>
                          {{ msg.content }}
                        </div>
                        <div class="file-details">
                          <el-tag type="success" size="small">📄 {{ msg.fileName }}</el-tag>
                          <div class="file-actions">
                            <el-button
                              type="primary"
                              size="small"
                              link
                              @click="previewFile(msg.inputSourceId)"
                              v-if="msg.fileUrl"
                            >
                              预览
                            </el-button>
                            <el-button
                              type="primary"
                              size="small"
                              link
                              @click="downloadFile(msg.inputSourceId, msg.fileName)"
                              v-if="msg.fileUrl"
                            >
                              下载
                            </el-button>
                          </div>
                        </div>
                      </div>
                      <div v-else>
                        {{ msg.content }}
                      </div>
                </div>
                <div class="msg-time">{{ formatTime(msg.time) }}</div>
              </div>
            </div>

            <!-- 流式输出中的模型回复 -->
            <div v-if="isStreaming" class="message-item assistant">
              <el-avatar :src="modelAvatar" class="msg-avatar"></el-avatar>
              <div class="msg-content">
                <div class="msg-text">
                  {{ streamingReply }}<span class="streaming-loading">▌</span>
                </div>
                <div class="msg-time">{{ formatTime(new Date()) }}</div>
              </div>
            </div>
          </div>

          <!-- 输入区域 -->
          <div class="chat-input-area">
            <div v-if="selectedFile" class="file-preview-area">
               <div class="file-preview-item">
                 <i class="el-icon-document file-preview-icon"></i>
                 <div class="file-preview-info">
                    <div class="file-preview-name">{{ selectedFile.name }}</div>
                    <div class="file-preview-size">{{ formatFileSize(selectedFile.size) }}</div>
                    </div>
                    <i class="el-icon-close file-remove-icon" @click="removeSelectedFile"></i>
                    </div>
                 </div>
            <div class="button-group">
              <el-upload
                class="upload-demo"
                action="#"
                :auto-upload="false"
                :on-change="handleFileUpload"
                :show-file-list="false"
                accept=".txt,.json,text/plain,application/json"
              >
                <el-button
                  size="small"
                  type="primary"
                  icon="el-icon-upload"
                >
                  上传文件
                </el-button>
                <span v-if="fileSelectTip" class="file-tip">{{ fileSelectTip }}</span>
              </el-upload>

              <el-button
                size="small"
                type="warning"
                icon="el-icon-refresh"
                @click="handleManualReview"
              >
                手动复盘
              </el-button>
            </div>

            <div class="input-container">
              <el-input
                v-model="inputContent"
                type="textarea"
                :rows="4"
                placeholder="请输入您的问题（如：掼蛋复盘分析、规则咨询...）"
                @keyup.enter="handleSendMessage"
                class="msg-input"
              ></el-input>

              <el-button
                type="primary"
                icon="el-icon-send"
                @click="handleSendMessage"
                class="send-btn"
                :disabled="(!inputContent.trim() && !selectedFile) || loading"
                :loading="loading"
              >
                发送
              </el-button>
            </div>
          </div>
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import request from '../utils/request'
import { ChatDotRound, ArrowDown, Plus, Message, Delete } from '@element-plus/icons-vue'

const scrollToBottom = () => {
  nextTick(() => {
    const messageList = document.querySelector('.message-list')
    if (messageList) {
      messageList.scrollTo({ top: messageList.scrollHeight, behavior: 'smooth' })
    }
  })
}

const router = useRouter()

// 响应式数据
const userAvatar = ref('')
const userName = ref('')
const modelAvatar = ref('https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a5494058f5061ecbpng.png')
const chatList = ref([])
const currentChat = ref(null)
const inputContent = ref('')
const loading = ref(false)
const historyLoading = ref(false)
const selectedFile = ref(null)
const fileSelectTip = ref('')
const renamingChatId = ref(null)
const renamingTitle = ref('')
const renameInputRef = ref(null)

// 流式输出相关变量
const isStreaming = ref(false)       // 是否正在流式输出
const streamingReply = ref('')       // 流式输出的实时内容
const streamController = ref(null)   // 流式请求控制器（用于中断请求）

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 Bytes'
  const k = 1024
  const sizes = ['Bytes', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 移除选中文件
const removeSelectedFile = () => {
  selectedFile.value = null
  fileSelectTip.value = ''
}

// 文件预览
const previewFile = async (inputSourceId) => {
  try {
    const response = await request({
      method: 'GET',
      url: `/file/preview/${inputSourceId}`,
      responseType: 'blob'
    });

    const blob = new Blob([response.data], {
      type: response.headers['content-type'] || 'text/plain'
    });
    const previewUrl = window.URL.createObjectURL(blob);

    const previewWindow = window.open('', '_blank');
    previewWindow.document.write('<iframe src="' + previewUrl + '" width="100%" height="100%" frameborder="0"></iframe>');
    previewWindow.document.close();
    setTimeout(() => {
      window.URL.revokeObjectURL(previewUrl);
    }, 60000);
  } catch (error) {
    ElMessage.error('文件预览失败：' + (error.message || '网络错误'));
  }
};

// 文件下载
const downloadFile = async (inputSourceId, fileName) => {
  try {
    const response = await request({
      method: 'GET',
      url: `/file/download/${inputSourceId}`,
      responseType: 'blob'
    })
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', fileName)
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
  } catch (error) {
    ElMessage.error('文件下载失败：' + (error.message || '网络错误'))
  }
}

// 修改对话名称
const renameChat = async (chatId, newName) => {
  try {
    loading.value = true
    const response = await request.put(`/conver/${chatId}/name`, null, {
      params: {
        newName: newName
      }
    })
    if (response.code === 200) {
      const chat = chatList.value.find(chat => chat.id === chatId)
      if (chat) {
        chat.title = newName
        if (currentChat.value?.id === chatId) {
          currentChat.value.title = newName
        }
        ElMessage.success('对话名称修改成功')
      }
    } else {
      ElMessage.error(response.msg || '修改对话名称失败')
    }
  } catch (error) {
    ElMessage.error(`修改对话名称失败：${error.response?.data?.msg || error.message}`)
  } finally {
    loading.value = false
  }
}

// 开始重命名
const startRename = (chat) => {
  renamingChatId.value = chat.id
  renamingTitle.value = chat.title
  nextTick(() => {
    if (renameInputRef.value) {
      renameInputRef.value.focus()
    }
  })
}

// 确认重命名
const confirmRename = async (chatId) => {
  if (!renamingTitle.value.trim()) {
    ElMessage.warning('对话名称不能为空')
    renamingChatId.value = null
    renamingTitle.value = ''
    return
  }

  if (renamingTitle.value.trim() !== chatList.value.find(c => c.id === chatId)?.title) {
    await renameChat(chatId, renamingTitle.value.trim())
  }

  renamingChatId.value = null
  renamingTitle.value = ''
}

// 格式化时间
const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

// 加载对话列表
const loadChatList = async () => {
  try {
    loading.value = true
    const response = await request.get('/conver/list')
    if (response.code === 200 && response.data) {
      chatList.value = response.data.map(chat => ({
        id: chat.id,
        title: chat.conversationName,
        lastInteractTime: chat.lastInteractTime,
        createTime: chat.createTime,
        messages: []
      }))
    } else {
      ElMessage.warning('暂无对话数据')
      chatList.value = []
    }
  } catch (error) {
    ElMessage.error(`加载对话列表失败：${error.response?.data?.msg || error.message}`)
    chatList.value = []
  } finally {
    loading.value = false
  }
}

// 加载对话历史
const loadChatHistory = async (conversationId) => {
  if (!conversationId) return
  try {
    historyLoading.value = true
    const response = await request.get(`/conver/${conversationId}/messages`)
    if (response.code === 200 && response.data) {
      const targetChat = chatList.value.find(chat => chat.id === conversationId)
      if (targetChat) {
        targetChat.messages = response.data.map(msg => ({
          role: msg.senderType === 'USER' ? 'user' : 'assistant',
          content: msg.content,
          time: msg.sendTime,
          sequence: msg.sequence,
          isFileMessage: msg.isFileMessage || false,
          fileName: msg.fileName,
          fileUrl: msg.fileUrl,
          inputSourceId: msg.inputSourceId,
          fileType: msg.fileType
        }))
        currentChat.value = targetChat
      }
      scrollToBottom()
    }
  } catch (error) {
    ElMessage.error(`加载历史消息失败：${error.response?.data?.msg || error.message}`)
  } finally {
    historyLoading.value = false
  }
}

// 新建对话
const createNewChat = async () => {
  try {
    loading.value = true
    const response = await request.post('/conver', {
      conversationName: `新对话 (${dayjs().format('YYYY-MM-DD HH:mm:ss')})`
    })
    if (response.code === 200 && response.data) {
      const newChat = {
        id: response.data.id,
        title: response.data.conversationName,
        lastInteractTime: response.data.lastInteractTime,
        createTime: response.data.createTime,
        messages: []
      }
      chatList.value.push(newChat)
      currentChat.value = newChat
      nextTick(() => {
        document.querySelector('.msg-input').focus()
      })
      ElMessage.success('新建对话成功')
    }
  } catch (error) {
    ElMessage.error(`新建对话失败：${error.response?.data?.msg || error.message}`)
  } finally {
    loading.value = false
  }
}

//切换对话
const switchChat = async (chatId) => {
  // 切换对话时中断当前流式请求
  if (isStreaming.value && streamController.value) {
    streamController.value.abort()
    isStreaming.value = false
    streamingReply.value = ''
  }

  const targetId = Number(chatId)
  const targetChat = chatList.value.find(chat => chat.id === targetId)
  if (targetChat) {
    currentChat.value = targetChat
    await loadChatHistory(targetId)
    nextTick(() => {
      const messageList = document.querySelector('.message-list')
      if (messageList) messageList.scrollTop = messageList.scrollHeight
    })
  }
}

// 删除对话
const deleteChat = async (chatId) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该对话吗？删除后消息将无法恢复',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    loading.value = true
    const response = await request.delete(`/conver/${chatId}`)
    if (response.code === 200) {
      const index = chatList.value.findIndex(chat => chat.id === Number(chatId))
      if (index > -1) {
        const isCurrentChat = currentChat.value?.id === Number(chatId)
        chatList.value.splice(index, 1)
        if (chatList.value.length === 0) {
          currentChat.value = null
        } else if (isCurrentChat) {
          currentChat.value = chatList.value[0]
          await loadChatHistory(currentChat.value.id)
        }
        ElMessage.success('对话删除成功')
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`删除对话失败：${error.response?.data?.msg || error.message}`)
    } else {
      ElMessage.info('已取消删除')
    }
  } finally {
    loading.value = false
  }
}

// 解析SSE流式数据
const parseSSEData = (data) => {
  try {
    return JSON.parse(data)
  } catch (e) {
    return null
  }
}

// 发送消息（改为流式）
const handleSendMessage = async () => {
  const content = inputContent.value.trim()
  if ((!content && !selectedFile.value) || loading.value) return

  isStreaming.value = false
  streamingReply.value = ''
  streamController.value = new AbortController()

  let userMsg = {
    role: 'user',
    content: content,
    time: new Date()
  }
  if (selectedFile.value) {
    userMsg.isFileMessage = true
    userMsg.fileName = selectedFile.value.name
    userMsg.fileSize = selectedFile.value.size
  }
  currentChat.value.messages.push(userMsg)
  inputContent.value = ''
  loading.value = true
  scrollToBottom()

  try {
    // 处理文件上传
    if (selectedFile.value) {
      await handleFileUploadStream(userMsg)
    }
    // 处理普通文本消息
    else {
      await handleTextMessageStream(userMsg)
    }
  } catch (error) {
    if (error.name !== 'AbortError') {
      ElMessage.error(`消息发送失败：${error.msg || error.message || '网络错误'}`)
      await loadChatHistory(currentChat.value.id)
    }
  } finally {
    loading.value = false
    isStreaming.value = false
    streamController.value = null
    scrollToBottom()
  }
}

// 处理普通文本消息流式发送
const handleTextMessageStream = async (userMsg) => {
  const requestData = {
    conversationId: currentChat.value.id,
    content: userMsg.content,
    history: currentChat.value.messages
      .slice(0, -1)
      .map(msg => ({
        role: msg.role,
        content: msg.content
      }))
  }

  // 发送流式请求
  const response = await fetch(`${request.defaults.baseURL}/conver/message/send/stream`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${localStorage.getItem('token')}`
    },
    body: JSON.stringify(requestData),
    signal: streamController.value.signal
  })

  if (!response.ok) {
    throw new Error(`请求失败：${response.status} ${response.statusText}`)
  }

  isStreaming.value = true
  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')

  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    const chunk = decoder.decode(value, { stream: true })
    const messages = chunk.split('\n\n').filter(msg => msg.startsWith('data: '))

    for (const msg of messages) {
      const dataStr = msg.slice(6).trim()
      if (!dataStr) continue

      const streamData = parseSSEData(dataStr)
      if (!streamData) continue

      switch (streamData.status) {
        case 'streaming':
          streamingReply.value = streamData.fullResponse
          scrollToBottom()
          break
        case 'completed':
          const modelReply = {
            role: 'assistant',
            content: streamData.fullResponse,
            time: new Date(),
            sequence: streamData.sequence,
            id: streamData.messageId
          }
          currentChat.value.messages.push(modelReply)
          streamingReply.value = ''
          isStreaming.value = false
          break
        case 'error':
          throw new Error(streamData.error || '模型返回错误')
      }
    }
  }
  reader.releaseLock()
}

// 处理文件上传流式发送
const handleFileUploadStream = async (userMsg) => {
  const messageSendReq = {
    conversationId: currentChat.value.id,
    content: userMsg.content,
    history: currentChat.value.messages
      .slice(0, -1)
      .map(msg => ({
        role: msg.role,
        content: msg.content
      }))
  }

  const formData = new FormData()
  formData.append('file', selectedFile.value)
  formData.append('messageSendReq', JSON.stringify(messageSendReq))
  // 发送文件上传的流式请求
  const response = await fetch(`${request.defaults.baseURL}/file/upload/stream`, {
    method: 'POST',
    body: formData,
    signal: streamController.value.signal,
    headers: {
      'Authorization': `Bearer ${localStorage.getItem('token')}`
    }
  })

  if (!response.ok) {
    throw new Error(`文件上传失败：${response.status} ${response.statusText}`)
  }
  isStreaming.value = true
  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')

  while (true) {
    const { done, value } = await reader.read()
    if (done) break

    const chunk = decoder.decode(value, { stream: true })
    const messages = chunk.split('\n\n').filter(msg => msg.startsWith('data: '))

    for (const msg of messages) {
      const dataStr = msg.slice(6).trim()
      if (!dataStr) continue

      const streamData = parseSSEData(dataStr)
      if (!streamData) continue

      switch (streamData.status) {
        case 'streaming':
          streamingReply.value = streamData.fullResponse
          scrollToBottom()
          break
        case 'completed':
          const modelReply = {
            role: 'assistant',
            content: streamData.fullResponse,
            time: new Date(),
            sequence: streamData.sequence,
            id: streamData.messageId,
            isFileMessage: true,
            fileName: userMsg.fileName,
            inputSourceId: streamData.inputSourceId,
            fileUrl: streamData.fileUrl
          }
          currentChat.value.messages.push(modelReply)
          streamingReply.value = ''
          isStreaming.value = false
          selectedFile.value = null
          fileSelectTip.value = ''
          break
        case 'error':
          throw new Error(streamData.error || '文件处理失败')
      }
    }
  }

  reader.releaseLock()
}

// 处理用户下拉菜单命令
const handleUserCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm(
      '确定要退出登录吗？',
      '提示',
      {
        type: 'info'
      }
    ).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      localStorage.removeItem('avatar')
      router.push('/')
      ElMessage.success('退出登录成功')
    })
  }
}

// 文件上传
const handleFileUpload = (file) => {
  const rawFile = file.raw
  if (!rawFile) return false

  const maxSize = 20 * 1024 * 1024
  const allowedTypes = ['text/plain', 'application/json']

  if (rawFile.size > maxSize) {
    ElMessage.error(`文件 ${rawFile.name} 过大，最大支持20MB`)
    selectedFile.value = null
    fileSelectTip.value = ''
    return false
  }
  if (!allowedTypes.includes(rawFile.type)) {
    ElMessage.error(`文件 ${rawFile.name} 类型不支持，仅支持txt/json`)
    selectedFile.value = null
    fileSelectTip.value = ''
    return false
  }
  selectedFile.value = rawFile
  ElMessage.success(`文件 ${rawFile.name} 已选中`)
  return false
}

// 手动复盘跳转
const handleManualReview = () => {
  router.push('/home')
}

// 生命周期
onMounted(async () => {
  const token = localStorage.getItem('token')
  const username = localStorage.getItem('username')

  if (token && username) {
    userName.value = username
    userAvatar.value = localStorage.getItem('avatar')
  } else {
    router.push('/')
    return
  }
  await loadChatList()
  if (chatList.value.length > 0) {
    currentChat.value = chatList.value[0]
    await loadChatHistory(currentChat.value.id)
  }
})
</script>

<style scoped>
/* 全局容器 */
.chat-container {
  height: 100vh !important;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding-top:  60px;
}

/* 顶部导航 */
.chat-header {
  background-color: #fff;
  padding: 0 20px !important;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
  height: 60px !important;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  line-height: 60px;
}

/* 用户信息 */
.header-right .user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.2s;
  flex-shrink: 0
}
.header-right .user-info:hover {
  background-color: #f5f7fa;
}
:deep(.user-avatar) {
  width: 32px !important;
  height: 32px !important;
  object-fit: cover;
  flex-shrink: 0
}
.user-name {
  font-size: 14px;
  color: #303133;
  white-space: nowrap;
}
.dropdown-icon {
  font-size: 8px !important;
  color: #909399;
}

/* 主体区域 */
.chat-body {
  display: flex;
  flex: 1;
  height: calc(100vh - 60px) !important;
}

/* 左侧侧边栏 */
.chat-aside {
  background-color: #fff;
  border-right: 1px solid #e6e6e6;
  display: flex;
  flex-direction: column;
  width: 260px !important;
  flex-shrink: 0;
  height: 100% !important;
}
.new-chat-btn {
  padding: 16px;
  border-bottom: 1px solid #e6e6e6;
}
.full-width-btn {
  width: 100%;
}
.chat-menu {
  flex: 1 !important;
  border-right: none;
  overflow-y: auto;
  padding: 0 !important;
  height: calc(100% - 72px) !important;
}
.chat-menu-item {
  position: relative;
  padding: 16px 40px 16px 16px !important;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
}
.chat-menu-item:last-child {
  border-bottom: none;
}

.chat-title {
  font-size: 14px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  text-align: left;
  flex: 1;
  margin-right: 8px;
}
.delete-chat-icon {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #909399;
  cursor: pointer;
  display: none;
  font-size: 14px;
  width: 16px;
  height: 16px
}
.chat-menu-item:hover .delete-chat-icon {
  display: block;
}
.delete-chat-icon:hover {
  background-color: #f5f7fa;
}

/* 主聊天区域 */
.chat-main {
  padding: 0 !important;
  background-color: #fff;
  flex: 1;
  position: relative;
  overflow: hidden;
}
.empty-chat-tip {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  gap: 16px;
}
.chat-content-wrapper {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
}
.message-list {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f9f9f9;
}
.message-item {
  display: flex;
  margin-bottom: 24px;
  gap: 8px;
  align-items: flex-start;
}
.message-item.user {
  flex-direction: row-reverse;
}
:deep(.msg-avatar) {
  width: 40px !important;
  height: 40px !important;
  object-fit: cover;
}
.msg-content {
  max-width: 70%;
  width: auto;
}
.msg-text {
  padding: 12px 16px;
  border-radius: 8px;
  line-height: 1.5;
  font-size: 14px;
  word-wrap: break-word;
  width: fit-content;
  max-width: 100%;
}
.message-item.user .msg-text {
  background-color: #409EFF;
  color: #fff;
  border-top-right-radius: 0;
}
.message-item.assistant .msg-text {
  background-color: #fff;
  border: 1px solid #e6e6e6;
  border-top-left-radius: 0;
}
.msg-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
.message-item.user .msg-time {
  text-align: right;
}
.chat-input-area {
  padding: 20px;
  border-top: 1px solid #e6e6e6;
  background-color: #fff;
  display: flex;
  flex-direction: column;
  gap: 12px;
  flex-shrink: 0;
}
.button-group {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 4px 0;
}
.upload-demo {
  vertical-align: top;
}

.upload-demo :deep(.el-upload) {
  display: inline-block;
  vertical-align: top;
}

.button-group .el-button {
  vertical-align: top;
}

.input-container {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}
.msg-input {
  flex: 1;
}
.send-btn {
  width: 80px;
  height: 80px;
}

/* 滚动条美化 */
.message-list::-webkit-scrollbar {
  width: 6px;
}
.message-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}
.message-list::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 3px;
}
.message-list::-webkit-scrollbar-thumb:hover {
  background: #999;
}

/* 文件预览样式 */
.file-preview-area {
  padding: 10px 0;
  border-bottom: 1px solid #e6e6e6;
  max-width: 100%;
}

.file-preview-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  max-width: 100%;
  width: fit-content;
}

.file-preview-icon {
  color: #409EFF;
  font-size: 16px;
  margin-right: 8px;
  flex-shrink: 0;
}

.file-preview-info {
  flex: 1;
  min-width: 0;
  margin-right: 8px;
  overflow: hidden;
}

.file-preview-name {
  font-size: 14px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.file-preview-size {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
  white-space: nowrap;
}

.file-remove-icon {
  color: #909399;
  cursor: pointer;
  font-size: 14px;
  padding: 4px;
  flex-shrink: 0;
  margin-left: auto;
}

.file-remove-icon:hover {
  color: #ff4d4f;
  background-color: #fff;
  border-radius: 50%;
}

.file-actions {
  margin-top: 5px;
}

.file-actions .el-button {
  margin-right: 10px;
}

.rename-input {
  width: calc(100% - 40px);
}

.rename-input :deep(.el-input__wrapper) {
  padding: 4px 8px;
}

/* 流式加载动画 */
.streaming-loading {
  display: inline-block;
  margin-left: 4px;
  animation: blink 1s infinite;
  font-weight: bold;
}

@keyframes blink {
  0% { opacity: 1; }
  50% { opacity: 0; }
  100% { opacity: 1; }
}
</style>