<script setup>

import { ref,  onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, ArrowDown} from '@element-plus/icons-vue'
import router from "@/router/index.js";

const userAvatar = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')
const userName = ref('')

// 生命周期
onMounted( () => {
  const token = localStorage.getItem('token')
  const username = localStorage.getItem('username')

  if (token && username) {
    userName.value = username
  } else {
    // 如果没有token，重定向到登录页
    router.push('/')
  }
})
// 处理用户下拉菜单命令
const handleUserCommand = (command) => {
  if (command === 'profile') {
    router.push('/MyInfoView')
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
      router.push('/')
      ElMessage.success('退出登录成功')
    })
  }
}
</script>

<template>
  <el-header class="chat-header">
    <div class="header-left">
      <ChatDotRound style="font-size:24px;color:#409EFF;" />
      <span class="header-title" >掼蛋智能复盘平台</span>
    </div>
    <div class="header-right">
      <el-dropdown trigger="click" @command="handleUserCommand">
        <div class="user-info">
          <el-avatar :src="userAvatar" class="user-avatar"></el-avatar>
          <span class="user-name">{{ userName }}</span>
          <ArrowDown class="dropdown-icon" />
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人信息</el-dropdown-item>
            <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </el-header>
</template>

<style scoped>
/* 顶部导航 */
.chat-header {
  background-color: #fff;
  padding: 0 20px 0 8rem !important;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
  height: 60px !important;
  position: fixed; /* 改为固定定位 */
  top: 0;
  left: 0;
  width: 100%;
  z-index: 999; /* 设置较高的 z-index */
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1); /* 可选：添加阴影增强层次感 */
}
.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
  margin-left: -60px;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  line-height: 60px;
  margin-left: 0px; /* 负值向左移动 */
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
</style>