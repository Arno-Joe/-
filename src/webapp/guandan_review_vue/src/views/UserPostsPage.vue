<!-- src/views/UserPostsPage.vue -->
<template>
  <div class="user-posts-page">
    <div class="posts-container">
      <!-- 页面头部 -->
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">
            <template v-if="loading">加载中...</template>
            <template v-else-if="userInfo.username">{{ userInfo.username }} 的帖子</template>
            <template v-else>用户的帖子</template>
          </h1>
          <div class="header-actions">
            <button class="btn-back" @click="goBack">← 返回</button>
            <div class="user-info" v-if="userInfo">
              <span>共 {{ total }} 篇帖子</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 帖子列表 -->
      <div class="posts-list" v-if="posts.length > 0">
        <div v-for="post in posts" :key="post.id" class="post-card">
          <!-- 帖子头部 -->
          <div class="post-header">
            <div class="post-author">
              <img
                  :src="post.avatar  || 'https://picsum.photos/200/200?random=' + post.id"
                  alt="作者头像"
                  class="author-avatar"
              >
              <div class="author-info">
                <p class="author-name">{{ userInfo.username || '用户' }}</p>
                <p class="publish-time">{{ formatTime(post.createTime) }}</p>
              </div>
            </div>


          </div>

          <!-- 帖子标题 -->
          <h2 class="post-title">{{ post.title }}</h2>

          <!-- 帖子内容预览 -->
          <div class="post-content">
            {{ post.content }}
          </div>

          <div class="post-tags" v-if="postTags[post.id] && postTags[post.id].length > 0">
              <span
                  v-for="tag in postTags[post.id]"
                  :key="tag.tagName"
                  class="post-category"
              >
                {{ tag.tagName }}
              </span>
          </div>

          <!-- 帖子互动区 -->
          <div class="post-interaction">
            <button
                :class="{ 'interact-btn-liked' :forumLiked[post.id] ,
                          'interact-btn-unliked'  :!forumLiked[post.id]}"
                @click="handlePostLike(post.id)"
            >
              <svg xmlns="http://www.w3.org/2000/svg" class="interact-icon" viewBox="0 0 20 20" fill="currentColor">
                <path d="M9.653 16.915l-.005-.003-.019-.01a20.759 20.759 0 01-1.162-.682 22.045 22.045 0 01-2.582-1.9C4.045 12.733 2 10.352 2 7.5a4.5 4.5 0 018-2.828A4.5 4.5 0 0118 7.5c0 2.852-2.044 5.233-3.885 6.82a22.049 22.049 0 01-3.744 2.582l-.019.01-.005.003h-.002a.739.739 0 01-.69.001l-.002-.001z" />
              </svg>
              <span class="interact-count">{{ post.likeCount }}</span>
            </button>
            <div class="interact-btn">
              <svg xmlns="http://www.w3.org/2000/svg" class="interact-icon" viewBox="0 0 20 20" fill="currentColor" width="1.25rem" height="1.25rem">
                <path fill-rule="evenodd" d="M18 10c0 3.866-3.582 7-8 7a8.841 8.841 0 01-4.083-.98L2 17l1.338-3.123C2.493 12.767 2 11.434 2 10c0-3.866 3.582-7 8-7s8 3.134 8 7zM7 9H5v2h2V9zm8 0h-2v2h2V9zM9 9h2v2H9V9z" clip-rule="evenodd" />
              </svg>
              <span class="interact-count">{{ post.commentCount }}</span>
            </div>
            <div class="interact-btn">
              <svg xmlns="http://www.w3.org/2000/svg" class="interact-icon" viewBox="0 0 20 20" fill="currentColor" width="1.25rem" height="1.25rem">
                <path d="M5 4a2 2 0 012-2h6a2 2 0 012 2v14l-5-2.5L5 18V4z" />
              </svg>
              <span class="interact-count">{{ post.viewCount }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-container" v-if="pages > 1">
        <div class="pagination">
          <button
              class="pagination-btn"
              :disabled="currentPage === 1"
              @click="goToPage(currentPage - 1)"
          >
            上一页
          </button>

          <button
              v-for="page in visiblePages"
              :key="page"
              class="pagination-btn"
              :class="{ 'active': page === currentPage }"
              @click="goToPage(page)"
          >
            {{ page }}
          </button>

          <button
              class="pagination-btn"
              :disabled="currentPage === pages"
              @click="goToPage(currentPage + 1)"
          >
            下一页
          </button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="posts.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">📝</div>
        <h3>暂无帖子</h3>
        <p>该用户还没有发布过帖子</p>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../utils/request'



export default {
  name: 'UserPostsPage',



  setup() {
    const route = useRoute()
    const router = useRouter()

    // 响应式数据
    const posts = ref([])
    const userInfo = ref({})
    const currentPage = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const pages = ref(0)
    const loading = ref(false)
    const postTags = ref({})
    const forumLiked = ref({})

    // 计算属性
    const visiblePages = computed(() => {
      const pagesArray = []
      const maxVisible = 5

      let start = Math.max(1, currentPage.value - Math.floor(maxVisible / 2))
      let end = Math.min(pages.value, start + maxVisible - 1)

      if (end - start + 1 < maxVisible) {
        start = Math.max(1, end - maxVisible + 1)
      }

      for (let i = start; i <= end; i++) {
        pagesArray.push(i)
      }

      return pagesArray
    })

    // 方法
    const fetchUserInfo = async (userId) => {
      try {
        const MyParams = {
          userId: userId
        }
        const response = await request.get('/user/info', { params: MyParams })
        if (response.code === 200) {
          userInfo.value = response.data
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
        userInfo.value = { username: '用户' }
      }
    }

    const fetchUserPosts = async () => {
      const userId = route.params.userId
      if (!userId) {
        router.push('/post-page')
        return
      }

      loading.value = true
      try {
        // 同时获取用户信息和帖子
        await fetchUserInfo(userId)

        const params = {
          current: currentPage.value,
          size: pageSize.value,
          userId: userId,
          keyword: '',
          postType: '',
          sortField: '',
          sortOrder: '',
          tagNames: []
        }

        const response = await request.get("/api/forum/posts", {
          params: params
        })

        if (response.code === 200) {
          posts.value = response.data.records || []
          total.value = response.data.total || 0
          currentPage.value = response.data.current || 1
          pages.value = response.data.pages || 0

          // 获取每个帖子的标签
          for (const post of posts.value) {
            postTags.value[post.id] = await getPostTags(post.id)
            forumLiked[post.id] = await checkPostLike(post.id)
          }
        } else {
          // 如果接口返回错误，使用模拟数据
          posts.value = getMockPosts(userId)
          total.value = posts.value.length
          pages.value = Math.ceil(total.value / pageSize.value)
        }
      } catch (error) {
        console.error('获取用户帖子失败:', error)
        // 使用模拟数据
        posts.value = getMockPosts(userId)
        total.value = posts.value.length
        pages.value = Math.ceil(total.value / pageSize.value)
      } finally {
        loading.value = false
      }
    }

    const getPostTags = async (postId) => {
      try {
        const response = await request.get(`/api/forum/tags/post/${postId}`)
        if (response.code === 200) {
          return response.data || []
        }
      } catch (error) {
        console.error('获取帖子标签失败:', error)
      }
      return []
    }


    const handlePostLike = async (postId) =>{
      const UID=localStorage.getItem('userId')
      try{
        const like = {
          targetId: postId,
          userId: UID,
          targetType: "POST",
        }
        const response = await request.post("/api/forum/like", like);
        await fetchUserPosts()
      }catch ( error){
        console.error('点赞失败:', error)
      }finally {
        console.log('targetId:'+postId)
        console.log('userId:'+UID)
      }
    }
    const checkPostLike = async (postId) =>{
      try{
        const isLiked = {
          targetId: postId,
          targetType: "POST",
        }
        const response = await request.get('/api/forum/like/check',{params:isLiked});
        if(response.code === 200){
          return response.data;
        }
      }catch ( error){
        console.error('获取帖子点赞信息失败:', error)
      }
    }

    const getMockPosts = (userId) => {
      return [
        {
          id: 1,
          userId: userId,
          title: '这是用户的帖子示例1',
          content: '这是帖子内容，这里可以显示用户的发表内容...',
          createTime: '2024-01-01T10:00:00',
          likeCount: 10,
          commentCount: 5,
          viewCount: 100
        },
        {
          id: 2,
          userId: userId,
          title: '这是用户的帖子示例2',
          content: '这是另一个帖子内容...',
          createTime: '2024-01-02T14:30:00',
          likeCount: 5,
          commentCount: 2,
          viewCount: 50
        }
      ]
    }


    const goToPage = (page) => {
      if (page < 1 || page > pages.value || page === currentPage.value) return
      currentPage.value = page
      fetchUserPosts()
    }

    const goBack = () => {
      router.back()
    }

    const formatTime = (time) => {
      if (!time) return ''
      try {
        const date = new Date(time)
        return date.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        })
      } catch (e) {
        return time
      }
    }

    // 监听路由参数变化
    watch(
        () => route.params.userId,
        (newUserId) => {
          if (newUserId) {
            currentPage.value = 1
            fetchUserPosts()
          }
        }
    )

    // 初始化
    onMounted(() => {
      fetchUserPosts()
    })

    return {
      // 响应式数据
      posts,
      userInfo,
      currentPage,
      pageSize,
      total,
      pages,
      loading,
      postTags,
      forumLiked,

      // 计算属性
      visiblePages,

      // 方法
      handlePostLike,
      goToPage,
      goBack,
      formatTime
    }
  }
}
</script>

<style scoped>
/* 页面整体样式 - 保持动画效果 */
.user-posts-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #e0e7ff 0%, #dbeafe 100%); /* 改为蓝白色渐变 */
  padding: 20px;
}

.posts-container {
  max-width: 800px;
  margin: 0 auto;
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 40px rgba(37, 99, 235, 0.1); /* 改为蓝色阴影 */
  overflow: hidden;
}

/* 页面头部 - 改为蓝白色 */
.page-header {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%); /* 蓝色渐变 */
  color: white;
  padding: 30px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
}

.page-title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #fff 0%, #e0e7ff 100%); /* 蓝白色渐变文字 */
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

/* 返回按钮 - 改为蓝色主题 */
.btn-back {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 10px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.btn-back:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateX(-3px);
}

.user-info {
  font-size: 14px;
  opacity: 0.9;
}

/* 帖子列表 - 保持卡片动画效果 */
.posts-list {
  padding: 30px;
}

/* 帖子卡片 - 改为蓝色边框和悬停效果 */
.post-card {
  background: #f8fafc;
  border-radius: 15px;
  padding: 25px;
  margin-bottom: 20px;
  border: 1px solid #dbeafe;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

/* 改为蓝色左边框 */
.post-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 5px;
  height: 100%;
  background: linear-gradient(to bottom, #2563eb, #1d4ed8); /* 蓝色渐变 */
  border-radius: 5px 0 0 5px;
}

/* 保持悬停动画效果 */
.post-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(37, 99, 235, 0.15); /* 蓝色阴影 */
  border-color: #93c5fd;
}

/* 帖子头部布局 */
.post-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
  flex-wrap: wrap;
  gap: 10px;
}

/* 作者信息 - 与PostPage.vue统一 */
.post-author {
  display: flex;
  align-items: center;
  gap: 10px;
}

.author-avatar {
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 50%;
  object-fit: cover;
}

.author-info {
  flex: 1;
}

.author-name {
  font-weight: 500;
  color: #1f2937;
  margin: 0;
  font-size: 1rem;
}

.publish-time {
  font-size: 0.75rem;
  color: #6b7280;
  margin: 0;
}

/* 帖子标签 - 与PostPage.vue统一 */
.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 15px;
}

.post-category {
  padding: 0.25rem 0.5rem;
  background-color: #e0e7ff; /* 浅蓝色背景 */
  font-size: 0.75rem;
  color: #4f46e5; /* 蓝色文字 */
  border-radius: 9999px;
  font-weight: 500;
}

/* 帖子标题 - 与PostPage.vue统一 */
.post-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #111827;
  margin: 0 0 0.5rem 0;
  cursor: pointer;
  transition: color 0.2s ease;
}

.post-title:hover {
  color: #2563eb;
}

/* 帖子内容 - 与PostPage.vue统一 */
.post-content {
  color: #374151;
  margin: 0 0 1rem 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5;
}

/* 帖子互动区 - 与PostPage.vue统一 */
.post-interaction {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  color: #6b7280;
  padding-top: 15px;
  border-top: 1px solid #e2e8f0;
}

.interact-btn {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  cursor: pointer;
  transition: color 0.2s ease;
  background: none;
  border: none;
  color: #6b7280;
  padding: 4px 8px;
  border-radius: 4px;
}

.interact-btn:hover {
  color: #2563eb;
  background-color: #f3f4f6;
}

.interact-icon {
  width: 1.25rem;
  height: 1.25rem;
}

.interact-btn-unliked {
  display: flex;
  align-items: center; /* 对应items-center */
  gap: 0.25rem; /* 对应gap-1 */
  cursor: pointer;
  transition: color 0.2s ease;
}
.interact-btn-unliked:hover {
  color: #2563eb; /* 对应hover:text-blue-600 */
}
.interact-btn-liked {
  color: #2563eb;
  display: flex;
  align-items: center; /* 对应items-center */
  gap: 0.25rem; /* 对应gap-1 */
  cursor: pointer;
  transition: color 0.2s ease;
}

.interact-count {
  font-size: 0.875rem;
}

/* 分页控件 - 改为蓝色主题 */
.pagination-container {
  padding: 0 30px 30px;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.pagination-btn {
  padding: 8px 16px;
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  color: #475569;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
  min-width: 40px;
}

.pagination-btn:hover:not(:disabled) {
  background: #e2e8f0;
  transform: translateY(-2px);
}

.pagination-btn.active {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%); /* 蓝色渐变 */
  color: white;
  border-color: transparent;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 30px;
  color: #64748b;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 20px;
}

.empty-state h3 {
  margin: 0 0 10px 0;
  color: #1e293b;
  font-size: 20px;
}

.empty-state p {
  margin: 0;
  font-size: 16px;
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 60px 30px;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #e2e8f0;
  border-top-color: #2563eb; /* 蓝色 */
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  color: #64748b;
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .user-posts-page {
    padding: 10px;
  }

  .posts-container {
    border-radius: 15px;
  }

  .page-header {
    padding: 20px;
  }

  .page-title {
    font-size: 24px;
  }

  .header-content {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }

  .posts-list {
    padding: 20px;
  }

  .post-card {
    padding: 20px;
  }

  .post-title {
    font-size: 18px;
  }

  .post-content {
    -webkit-line-clamp: 2;
  }

  .post-interaction {
    gap: 1rem;
  }

  .post-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .post-tags {
    width: 100%;
  }
}
</style>