<template>
  <div class="admin-container">
    <div class="admin-header">
      <h1>管理员控制台</h1>
      <el-button type="danger" @click="handleLogout">退出登录</el-button>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="admin-tabs">
      <!-- 用户管理标签页（保持原样） -->
      <el-tab-pane label="用户管理" name="users">
        <div class="tab-content">
          <div class="operation-bar">
            <div class="search-section">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索用户名/手机号/邮箱"
                style="width: 300px"
                @keyup.enter="handleSearch"
                clearable
                @clear="handleSearch"
              >
                <template #append>
                  <el-button @click="handleSearch">
                    <el-icon><Search /></el-icon>
                  </el-button>
                </template>
              </el-input>
              
              <el-select 
                v-model="statusFilter" 
                placeholder="状态筛选"
                @change="handleSearch"
                clearable
              >
                <el-option label="全部" value="" />
                <el-option label="启用" value="ENABLED" />
                <el-option label="禁用" value="DISABLED" />
              </el-select>
              
              <el-select 
                v-model="roleFilter" 
                placeholder="角色筛选"
                @change="handleSearch"
                clearable
              >
                <el-option label="全部" value="" />
                <el-option label="普通用户" value="USER" />
                <el-option label="管理员" value="ADMIN" />
              </el-select>
            </div>
            <div class="action-buttons">
              <el-button @click="loadUserList">刷新</el-button>
            </div>
          </div>

          <el-table
            :data="userList.records"
            style="width: 100%"
            stripe
            border
            v-loading="loading"
          >
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" width="150" />
            <el-table-column prop="phone" label="手机号" width="150" />
            <el-table-column prop="email" label="邮箱" width="200" />
            <el-table-column prop="role" label="角色" width="100">
              <template #default="{ row }">
                <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'success'">
                  {{ row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'ENABLED' ? 'success' : 'danger'">
                  {{ row.status === 'ENABLED' ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="lastLoginTime" label="最后登录" width="180" />
            <el-table-column prop="createTime" label="注册时间" width="180" />
            <el-table-column label="操作" fixed="right" width="340">
              <template #default="{ row }">
                <el-button 
                  v-if="row.status === 'ENABLED'"
                  type="danger" 
                  size="small" 
                  @click="toggleUserStatus(row.id, 'DISABLED')"
                  plain
                  round
                  class="admin-action-btn"
                >
                  封禁
                </el-button>
                <el-button 
                  v-else
                  type="success" 
                  size="small" 
                  @click="toggleUserStatus(row.id, 'ENABLED')"
                  plain
                  round
                  class="admin-action-btn"
                >
                  解禁
                </el-button>
                
                <el-button 
                  type="warning" 
                  size="small" 
                  @click="resetUserPassword(row.id, row.email)"
                  plain
                  round
                  class="admin-reset-btn"
                  style="margin-left: 8px;"
                >
                  重置密码
                </el-button>
                
                <el-button 
                  type="danger" 
                  size="small" 
                  @click="deleteUser(row.id)"
                  plain
                  round
                  class="admin-delete-btn"
                  style="margin-left: 8px;"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="userList.total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </el-tab-pane>

      <!-- 系统日志标签页（简化版） -->
      <el-tab-pane label="系统日志" name="logs">
        <div class="tab-content">
          <div class="operation-bar">
            <div class="action-buttons">
              <el-button @click="loadLogList">刷新日志</el-button>
            </div>
          </div>

          <el-table
            :data="logList.records"
            style="width: 100%"
            stripe
            border
            v-loading="logLoading"
          >
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="userId" label="用户ID" width="100" />
            <el-table-column prop="conversationId" label="对话ID" width="100" />
            <el-table-column prop="operationType" label="操作类型" width="150" />
            <el-table-column prop="operationDetail" label="操作详情" min-width="250" />
            <el-table-column prop="operationIp" label="操作IP" width="150" />
            <el-table-column prop="operationResult" label="操作结果" width="100">
              <template #default="{ row }">
                <el-tag :type="row.operationResult === 'SUCCESS' ? 'success' : 'danger'">
                  {{ row.operationResult === 'SUCCESS' ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operationTime" label="操作时间" width="180" />
          </el-table>

          <div class="pagination">
            <el-pagination
              v-model:current-page="logCurrentPage"
              v-model:page-size="logPageSize"
              :total="logList.total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleLogSizeChange"
              @current-change="handleLogCurrentChange"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const activeTab = ref('users')

// ========== 用户管理相关变量 ==========
const searchKeyword = ref('')
const statusFilter = ref('')
const roleFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const userList = reactive({
  records: [],
  total: 0,
  size: 0,
  current: 0,
  pages: 0
})
const loading = ref(false)

// ========== 系统日志相关变量 ==========
const logCurrentPage = ref(1)
const logPageSize = ref(10)
const logList = reactive({
  records: [],
  total: 0,
  size: 0,
  current: 0,
  pages: 0
})
const logLoading = ref(false)

// ========== 用户管理函数 ==========
const loadUserList = async () => {
  try {
    loading.value = true
    
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value.trim(),
    }
    
    if (statusFilter.value && (statusFilter.value === 'ENABLED' || statusFilter.value === 'DISABLED')) {
      params.status = statusFilter.value
    }
    
    const response = await request.get('/admin/user/list', { params })
    
    if (response.code === 200 && response.data) {
      userList.records = response.data.records || []
      userList.total = response.data.total || 0
      userList.size = response.data.size || pageSize.value
      userList.current = response.data.current || currentPage.value
      userList.pages = response.data.pages || 0
    } else {
      ElMessage.warning(response.msg || '暂无用户数据')
      userList.records = []
      userList.total = 0
      userList.size = 0
      userList.current = 0
      userList.pages = 0
    }
  } catch (error) {
    ElMessage.error(`加载用户列表失败：${error.response?.data?.msg || error.message}`)
    userList.records = []
    userList.total = 0
    userList.size = 0
    userList.current = 0
    userList.pages = 0
  } finally {
    loading.value = false
  }
}

const deleteUser = async (userId) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该用户吗？删除后数据将无法恢复',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    loading.value = true
    const response = await request.delete(`/admin/user/${userId}`)
    
    if (response.code === 200) {
      const index = userList.records.findIndex(user => user.id === Number(userId))
      if (index > -1) {
        userList.records.splice(index, 1)
        userList.total = userList.total - 1
      }
      
      ElMessage.success('用户删除成功')
      
      if (userList.records.length === 0 && currentPage.value > 1) {
        currentPage.value = currentPage.value - 1
        loadUserList()
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`删除用户失败：${error.response?.data?.msg || error.message}`)
    } else {
      ElMessage.info('已取消删除')
    }
  } finally {
    loading.value = false
  }
}

const toggleUserStatus = async (userId, newStatus) => {
  try {
    const actionText = newStatus === 'DISABLED' ? '封禁' : '解禁'
    const confirmText = newStatus === 'DISABLED' 
      ? '确定要封禁该用户吗？封禁后用户将无法登录系统' 
      : '确定要解禁该用户吗？解禁后用户可以正常登录系统'
    
    await ElMessageBox.confirm(
      confirmText,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    loading.value = true
    const response = await request.put(`/admin/user/${userId}/status?status=${newStatus}`)
    
    if (response.code === 200) {
      const userIndex = userList.records.findIndex(user => user.id === Number(userId))
      if (userIndex > -1) {
        userList.records[userIndex].status = newStatus
      }
      
      ElMessage.success(`用户${actionText}成功`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`${actionText}用户失败：${error.response?.data?.msg || error.message}`)
    } else {
      ElMessage.info(`已取消${actionText}`)
    }
  } finally {
    loading.value = false
  }
}

// 重置密码函数 - 更新为包含发送通知功能
const resetUserPassword = async (userId, userEmail) => {
  try {
    const newPassword = 'Guandan123'
    
    await ElMessageBox.confirm(
      `确定要将用户密码重置为：${newPassword} 吗？密码重置后将会向用户发送通知邮件。`,
      '重置密码确认',
      {
        confirmButtonText: '确定重置',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    loading.value = true
    
    // 先调用重置密码接口
    const passwordResponse = await request.put(`/admin/user/${userId}/reset-password?newPassword=${newPassword}`)
    
    if (passwordResponse.code === 200) {
      // 密码重置成功，现在发送通知
      try {
        if (userEmail) {
          const noticeRequestDTO = {
            email: userEmail,
            newPassword: newPassword
          }
          
          const noticeResponse = await request.post('/admin/send-notice', noticeRequestDTO)
          
          if (noticeResponse.code === 200) {
            ElMessage.success(`密码重置成功！新密码为：${newPassword}，已向用户邮箱 ${userEmail} 发送通知`)
          } else {
            ElMessage.success(`密码重置成功！新密码为：${newPassword}，但通知发送失败：${noticeResponse.msg}`)
          }
        } else {
          ElMessage.success(`密码重置成功！新密码为：${newPassword}，但用户邮箱为空，无法发送通知`)
        }
      } catch (noticeError) {
        // 通知发送失败，但密码重置成功
        ElMessage.success(`密码重置成功！新密码为：${newPassword}，但通知发送失败：${noticeError.response?.data?.msg || noticeError.message}`)
      }
    } else {
      // 密码重置失败
      ElMessage.error(passwordResponse.msg || '密码重置失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`重置密码失败：${error.response?.data?.msg || error.message}`)
    } else {
      ElMessage.info('已取消重置密码')
    }
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadUserList()
}

const handleSizeChange = (newSize) => {
  currentPage.value = 1
  pageSize.value = newSize
  loadUserList()
}

const handleCurrentChange = (newPage) => {
  currentPage.value = newPage
  loadUserList()
}

// ========== 系统日志函数 ==========
const loadLogList = async () => {
  try {
    logLoading.value = true
    
    const params = {
      current: logCurrentPage.value,
      size: logPageSize.value
    }
    
    const logListDTO = {}
    params.logListDTO = JSON.stringify(logListDTO)
    
    const response = await request.get('/admin', { params })
    
    if (response.code === 200 && response.data) {
      logList.records = response.data.records || []
      logList.total = response.data.total || 0
      logList.size = response.data.size || logPageSize.value
      logList.current = response.data.current || logCurrentPage.value
      logList.pages = response.data.pages || 0
    } else {
      ElMessage.warning(response.msg || '暂无日志数据')
      logList.records = []
      logList.total = 0
      logList.size = 0
      logList.current = 0
      logList.pages = 0
    }
  } catch (error) {
    ElMessage.error(`加载日志列表失败：${error.response?.data?.msg || error.message}`)
    logList.records = []
    logList.total = 0
    logList.size = 0
    logList.current = 0
    logList.pages = 0
  } finally {
    logLoading.value = false
  }
}

const handleLogSizeChange = (newSize) => {
  logCurrentPage.value = 1
  logPageSize.value = newSize
  loadLogList()
}

const handleLogCurrentChange = (newPage) => {
  logCurrentPage.value = newPage
  loadLogList()
}

// ========== 退出登录函数 ==========
const handleLogout = () => {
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
  }).catch(() => {
    ElMessage.info('已取消退出登录')
  })
}

// ========== 初始化加载 ==========
onMounted(() => {
  loadUserList()
})
</script>

<style scoped>
.admin-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 10px;
}

.operation-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 10px;
}

.search-section {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding: 10px 0;
}

.admin-delete-btn {
  border-color: #f56c6c;
  color: #f56c6c;
}

.admin-delete-btn:hover {
  background-color: #fef0f0;
  border-color: #f56c6c;
  color: #f56c6c;
}

.admin-action-btn {
  border-color: #e6a23c;
  color: #e6a23c;
}

.admin-action-btn:hover {
  background-color: #fdf6ec;
  border-color: #e6a23c;
  color: #e6a23c;
}

.admin-reset-btn {
  border-color: #e6a23c;
  color: #e6a23c;
}

.admin-reset-btn:hover {
  background-color: #fdf6ec;
  border-color: #e6a23c;
  color: #e6a23c;
}

.el-button--warning.is-plain {
  border-color: #e6a23c;
  color: #e6a23c;
}

.el-button--warning.is-plain:hover {
  background-color: #fdf6ec;
  border-color: #e6a23c;
  color: #e6a23c;
}

.el-button--success.is-plain {
  border-color: #67c23a;
  color: #67c23a;
}

.el-button--success.is-plain:hover {
  background-color: #f0f9eb;
  border-color: #67c23a;
  color: #67c23a;
}

.el-button--danger.is-plain {
  border-color: #f56c6c;
  color: #f56c6c;
}

.el-button--danger.is-plain:hover {
  background-color: #fef0f0;
  border-color: #f56c6c;
  color: #f56c6c;
}
</style>