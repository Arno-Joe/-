<template>
  <div class="admin-container">
    <div class="admin-header">
      <h1>管理员控制台</h1>
      <el-button type="danger" @click="handleLogout">退出登录</el-button>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="admin-tabs">
      <!-- 用户管理标签页 -->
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
            <!-- 表格列保持不变 -->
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
            <!-- 修改后的分页组件，使用输入框手动输入页数大小 -->
            <div class="pagination-controls">
              <span class="pagination-total">共 {{ userList.total }} 条记录</span>
              
              <div class="page-size-input">
                <span>每页显示：</span>
                <el-input-number
                  v-model="pageSize"
                  :min="1"
                  :max="500"
                  :step="1"
                  @change="handlePageSizeInput"
                  controls-position="right"
                  size="small"
                  style="width: 120px; margin-right: 10px;"
                />
                <span>条</span>
              </div>
              
              <div class="page-jump">
                <span>前往第</span>
                <el-input-number
                  v-model="currentPage"
                  :min="1"
                  :max="userList.pages || 1"
                  :step="1"
                  @change="handleCurrentChange"
                  controls-position="right"
                  size="small"
                  style="width: 100px; margin: 0 8px;"
                />
                <span>页</span>
                <span class="total-pages">/ 共 {{ userList.pages || 1 }} 页</span>
              </div>
              
              <div class="page-buttons">
                <el-button
                  :disabled="currentPage <= 1"
                  @click="handlePageChange(currentPage - 1)"
                  size="small"
                >
                  上一页
                </el-button>
                <el-button
                  :disabled="currentPage >= userList.pages"
                  @click="handlePageChange(currentPage + 1)"
                  size="small"
                >
                  下一页
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <!-- 系统日志标签页 -->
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
            <!-- 日志表格列保持不变 -->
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
            <!-- 修改后的日志分页组件，同样使用输入框手动输入页数大小 -->
            <div class="pagination-controls">
              <span class="pagination-total">共 {{ logList.total }} 条记录</span>
              
              <div class="page-size-input">
                <span>每页显示：</span>
                <el-input-number
                  v-model="logPageSize"
                  :min="1"
                  :max="500"
                  :step="1"
                  @change="handleLogPageSizeInput"
                  controls-position="right"
                  size="small"
                  style="width: 120px; margin-right: 10px;"
                />
                <span>条</span>
              </div>
              
              <div class="page-jump">
                <span>前往第</span>
                <el-input-number
                  v-model="logCurrentPage"
                  :min="1"
                  :max="logList.pages || 1"
                  :step="1"
                  @change="handleLogCurrentChange"
                  controls-position="right"
                  size="small"
                  style="width: 100px; margin: 0 8px;"
                />
                <span>页</span>
                <span class="total-pages">/ 共 {{ logList.pages || 1 }} 页</span>
              </div>
              
              <div class="page-buttons">
                <el-button
                  :disabled="logCurrentPage <= 1"
                  @click="handleLogPageChange(logCurrentPage - 1)"
                  size="small"
                >
                  上一页
                </el-button>
                <el-button
                  :disabled="logCurrentPage >= logList.pages"
                  @click="handleLogPageChange(logCurrentPage + 1)"
                  size="small"
                >
                  下一页
                </el-button>
              </div>
            </div>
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
const pageSize = ref(10)  // 初始值保持10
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
const logPageSize = ref(10)  // 初始值保持10
const logList = reactive({
  records: [],
  total: 0,
  size: 0,
  current: 0,
  pages: 0
})
const logLoading = ref(false)

// ========== 用户管理函数 ==========
// 用户管理相关函数保持不变...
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

// 新增：处理页数大小输入变化
const handlePageSizeInput = () => {
  currentPage.value = 1
  loadUserList()
}

// 新增：处理页码变化（点击按钮）
const handlePageChange = (newPage) => {
  if (newPage < 1 || newPage > userList.pages) return
  currentPage.value = newPage
  loadUserList()
}

// 修改：保持原有的handleCurrentChange函数
const handleCurrentChange = () => {
  loadUserList()
}

// 其他用户管理函数保持不变...
const deleteUser = async (userId) => {
  // ... 保持不变
}

const toggleUserStatus = async (userId, newStatus) => {
  // ... 保持不变
}

const resetUserPassword = async (userId, userEmail) => {
  // ... 保持不变
}

const handleSearch = () => {
  currentPage.value = 1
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

// 新增：处理日志页数大小输入变化
const handleLogPageSizeInput = () => {
  logCurrentPage.value = 1
  loadLogList()
}

// 新增：处理日志页码变化（点击按钮）
const handleLogPageChange = (newPage) => {
  if (newPage < 1 || newPage > logList.pages) return
  logCurrentPage.value = newPage
  loadLogList()
}

// 修改：保持原有的handleLogCurrentChange函数
const handleLogCurrentChange = () => {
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
    // 清除本地存储的认证信息
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('userId')
    localStorage.removeItem('avatar')
    
    // 跳转到登录界面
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
  margin-top: 20px;
  padding: 10px 0;
}

.pagination-controls {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 6px;
  border: 1px solid #ebeef5;
}

.pagination-total {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.page-size-input {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #606266;
}

.page-jump {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #606266;
}

.total-pages {
  margin-left: 8px;
  color: #909399;
}

.page-buttons {
  display: flex;
  gap: 8px;
}

/* 按钮样式保持不变 */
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

/* 响应式调整 */
@media (max-width: 992px) {
  .pagination-controls {
    flex-direction: column;
    gap: 15px;
  }
  
  .search-section {
    flex-direction: column;
    align-items: flex-start;
    width: 100%;
  }
  
  .search-section .el-input {
    width: 100% !important;
  }
  
  .operation-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .action-buttons {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>