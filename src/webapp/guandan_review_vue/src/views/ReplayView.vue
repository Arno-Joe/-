<template>
  <div class="replay-wrapper">
    <div v-if="!replayData" class="upload-container">
      <div class="upload-box">
        <h1 class="title">掼蛋对局回放器</h1>
        <p class="subtitle">请上传生成的对局 JSON 数据文件</p>

        <label class="upload-area">
          <input type="file" accept=".json" @change="handleFileUpload" class="hidden-input" />
          <div class="upload-btn">
            <i class="el-icon-upload"></i> 选择文件
          </div>
        </label>

        <el-button class="back-btn" type="text" @click="$router.push('/chat')">返回聊天</el-button>
      </div>
    </div>

    <ReplayBoard v-else :data="replayData" @back="replayData = null" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
// 假设 ReplayBoard.vue 放在 components 目录下，请根据实际路径调整
import ReplayBoard from '../components/ReplayBoard.vue'

const replayData = ref(null)

const handleFileUpload = (event) => {
  const file = event.target.files[0]
  if (!file) return

  const reader = new FileReader()
  reader.onload = (e) => {
    try {
      const json = JSON.parse(e.target.result)
      // 简单校验
      if (!json.initialState || !json.timeline) {
        ElMessage.error('文件格式错误：缺少必要的对局数据')
        return
      }
      replayData.value = json
    } catch (err) {
      ElMessage.error('JSON 解析失败')
    }
  }
  reader.readAsText(file)
}
</script>

<style scoped>
.replay-wrapper {
  width: 100vw;
  height: 100vh;
  background-color: #111827; /* bg-gray-900 */
}

.upload-container {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.upload-box {
  padding: 40px;
  border: 2px dashed #6b7280;
  border-radius: 12px;
  background-color: #1f2937;
  text-align: center;
  width: 400px;
}

.title {
  font-size: 24px;
  font-weight: bold;
  color: #facc15; /* yellow-400 */
  margin-bottom: 10px;
}

.subtitle {
  color: #9ca3af;
  margin-bottom: 30px;
}

.upload-area {
  cursor: pointer;
  display: block;
}

.hidden-input {
  display: none;
}

.upload-btn {
  background-color: #2563eb;
  color: white;
  padding: 10px 24px;
  border-radius: 6px;
  transition: background 0.3s;
  display: inline-block;
}

.upload-btn:hover {
  background-color: #1d4ed8;
}

.back-btn {
  margin-top: 20px;
  color: #9ca3af;
}
</style>