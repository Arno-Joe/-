<template>
  <!-- 保持原有模板结构完全不变 -->
  <div class="admin-container">
    <div class="admin-header">
      <h1>管理员控制台</h1>
      <el-button type="danger">退出登录</el-button>
    </div>

    <el-tabs v-model="activeTab" type="border-card" class="admin-tabs">
      <!-- 用户管理标签页（保持原样） -->
      <el-tab-pane label="用户管理" name="users">
        <div class="tab-content">
          <div class="operation-bar">
            <div class="search-section">
              <!-- 搜索框：用于传递keyword参数 -->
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
              
              <!-- 状态下拉栏：用于传递status参数 -->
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
              
              <!-- 角色下拉栏（如果有用的话） -->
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

          <!-- 用户数据表格 -->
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
            <el-table-column label="操作" fixed="right" width="100">
              <template #default="{ row }">
                <!-- 红色边框样式的删除按钮 -->
                <el-button 
                  type="danger" 
                  size="small" 
                  @click="deleteUser(row.id)"
                  plain
                  round
                  class="admin-delete-btn"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页组件：用于传递current和size参数 -->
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

      <!-- 系统日志标签页（保持不变） -->
      <el-tab-pane label="系统日志" name="logs">
        <!-- 原有内容 -->
      </el-tab-pane>
    </el-tabs>

    <!-- 重置密码对话框（保持不变） -->
    <el-dialog
      v-model="resetPasswordDialogVisible"
      title="重置密码"
      width="400px"
    >
      <!-- 原有内容 -->
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

// 标签页状态（保持不变）
const activeTab = ref('users')

// 搜索和筛选参数
const searchKeyword = ref('')      // 用于传递 keyword 参数
const statusFilter = ref('')       // 用于传递 status 参数
const roleFilter = ref('')         // 用于传递 role 参数（如果接口支持）

// 分页参数
const currentPage = ref(1)         // 用于传递 current 参数（当前页码）
const pageSize = ref(10)           // 用于传递 size 参数（页大小）

// 用户数据
const userList = reactive({
  records: [],    // 当前页的数据列表
  total: 0,       // 总数据条数
  size: 0,        // 每页大小
  current: 0,     // 当前页码
  pages: 0        // 总页数
})

// 加载状态
const loading = ref(false)

// 重置密码相关（保持不变）
const resetPasswordDialogVisible = ref(false)

// 加载用户列表函数
const loadUserList = async () => {
  try {
    loading.value = true
    
    // 构建查询参数
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value.trim(),
    }
    
    // 只有用户明确选择了状态时才传递 status 参数
    if (statusFilter.value && (statusFilter.value === 'ENABLED' || statusFilter.value === 'DISABLED')) {
      params.status = statusFilter.value
    }
    
    console.log('发送请求参数:', params)
    
    // 发送请求
    const response = await request.get('/admin/user/list', { params })
    console.log('接口返回完整响应:', response)
    
    if (response.code === 200 && response.data) {
      // 直接赋值给 userList
      userList.records = response.data.records || []
      userList.total = response.data.total || 0
      userList.size = response.data.size || pageSize.value
      userList.current = response.data.current || currentPage.value
      userList.pages = response.data.pages || 0
      
      console.log('加载成功，数据条数:', userList.records.length)
      
      // 如果没有数据，显示提示
      if (userList.records.length === 0) {
        console.log('用户列表为空')
      }
    } else {
      // 注意：这里使用 response.msg 而不是 response.data.msg
      ElMessage.warning(response.msg || '暂无用户数据')
      // 清空数据
      userList.records = []
      userList.total = 0
      userList.size = 0
      userList.current = 0
      userList.pages = 0
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
    // 按照 loadChatList 的错误处理方式
    ElMessage.error(`加载用户列表失败：${error.response?.data?.msg || error.message}`)
    // 清空数据
    userList.records = []
    userList.total = 0
    userList.size = 0
    userList.current = 0
    userList.pages = 0
  } finally {
    loading.value = false
  }
}

// 删除用户函数 - 完全仿照 deleteChat 的风格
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
      // 从当前列表中移除删除的用户
      const index = userList.records.findIndex(user => user.id === Number(userId))
      if (index > -1) {
        userList.records.splice(index, 1)
        // 更新总条数
        userList.total = userList.total - 1
      }
      
      ElMessage.success('用户删除成功')
      
      // 如果当前页没有数据了，且不是第一页，则加载前一页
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

// 搜索处理函数（搜索框和下拉框都会触发）
const handleSearch = () => {
  // 搜索或筛选时，重置到第一页
  currentPage.value = 1
  loadUserList()
}

// 页大小改变处理函数
const handleSizeChange = (newSize) => {
  // 更改页大小时，重置到第一页
  currentPage.value = 1
  pageSize.value = newSize
  loadUserList()
}

// 页码改变处理函数
const handleCurrentChange = (newPage) => {
  // 翻页时，只更新页码，保持其他条件不变
  currentPage.value = newPage
  loadUserList()
}

// 初始化加载
onMounted(() => {
  // 默认加载第一页，每页10条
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

/* 管理员操作按钮样式 */
.admin-delete-btn {
  border-color: #f56c6c;
  color: #f56c6c;
}

.admin-delete-btn:hover {
  background-color: #fef0f0;
  border-color: #f56c6c;
  color: #f56c6c;
}

/* 如果后续需要添加其他管理员操作按钮，可以使用类似的样式 */
.admin-action-btn {
  border-color: #e6a23c;
  color: #e6a23c;
}

.admin-action-btn:hover {
  background-color: #fdf6ec;
  border-color: #e6a23c;
  color: #e6a23c;
}
</style>