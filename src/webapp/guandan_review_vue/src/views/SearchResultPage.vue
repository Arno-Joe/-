<!-- src/views/SearchResultPage.vue -->
<template>
  <div class="search-result-page">
    <div class="posts-container">
      <!-- 页面头部 -->
      <div class="page-header">
        <div class="header-content">
          <div class="header-left">
            <h1 class="page-title">搜索结果</h1>
            <div class="search-info">
              <span v-if="keyword" class="search-keyword">
                关键词: <strong>"{{ keyword }}"</strong>
              </span>
              <span v-if="selectedTags.length > 0" class="search-tags">
                标签:
                <span v-for="tag in selectedTags" :key="tag" class="tag-badge">
                  {{ tag }}
                </span>
              </span>
              <span class="search-count">共找到 {{ total }} 条结果</span>
            </div>
          </div>
          <div class="header-actions">
            <button class="btn-back" @click="goBack">
              <svg xmlns="http://www.w3.org/2000/svg" class="back-icon" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M9.707 16.707a1 1 0 01-1.414 0l-6-6a1 1 0 010-1.414l6-6a1 1 0 011.414 1.414L5.414 9H17a1 1 0 110 2H5.414l4.293 4.293a1 1 0 010 1.414z" clip-rule="evenodd" />
              </svg>
              返回论坛
            </button>
            <button class="btn-new-search" @click="openSearchModal">
              <svg xmlns="http://www.w3.org/2000/svg" class="search-icon" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M8 4a4 4 0 100 8 4 4 0 000-8zM2 8a6 6 0 1110.89 3.476l4.817 4.817a1 1 0 01-1.414 1.414l-4.816-4.816A6 6 0 012 8z" clip-rule="evenodd" />
              </svg>
              重新搜索
            </button>
          </div>
        </div>
      </div>

      <!-- 搜索模态框 -->
      <div
          class="modal-overlay"
          v-if="showSearchModal"
          @click="closeSearchModal"
      >
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">搜索帖子</h3>
            <button class="modal-close-btn" @click="closeSearchModal">×</button>
          </div>
          <div class="modal-body">
            <form class="edit-form">
              <!-- 关键字 -->
              <div class="form-group">
                <label class="form-label">关键字搜索</label>
                <input
                    type="text"
                    class="form-input"
                    v-model="searchKeyword"
                    placeholder="输入标题或内容关键词"
                    @keyup.enter="performSearch"
                />
              </div>

              <div class="radio-group">
                <label
                    v-for="option in tagOptions"
                    :key="option.value"
                    class="radio-item"
                >
                  <input
                      type="checkbox"
                      v-model="searchTags"
                      :value="option.value"
                  />
                  <span>{{ option.label }}</span>
                </label>
              </div>

              <!-- 按钮组 -->
              <div class="form-actions">
                <button type="button" class="btn-cancel" @click="closeSearchModal">取消</button>
                <button type="button" class="btn-save" @click="performSearch">搜索</button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <!-- 帖子列表 -->
      <div class="posts-list" v-if="forumPosts.length > 0">
        <div v-for="post in forumPosts" :key="post.id" class="post-card">
          <!-- 帖子头部 -->
          <div class="post-header">
            <div class="post-author">
              <img
                  :src="post.avatar  || 'https://picsum.photos/200/200?random=' + post.id"
                  alt="作者头像"
                  class="author-avatar"
              >
              <div class="author-info">
                <router-link
                    :to="`/user/${post.userId}/posts`"
                    class="author-name"
                >
                  {{ post.username }}
                </router-link>
                <p class="publish-time">{{ post.createTime }}</p>
              </div>
            </div>
          </div>

          <!-- 帖子标题 - 高亮关键词 -->
          <h2 class="post-title">
            <span v-if="keyword" v-html="highlightText(post.title, keyword)"></span>
            <span v-else>{{ post.title }}</span>
          </h2>

          <!-- 帖子内容预览 - 高亮关键词 -->
          <div class="post-content">
            <span v-if="keyword" v-html="highlightText(getContentPreview(post.content), keyword)"></span>
            <span v-else>{{ getContentPreview(post.content) }}</span>
          </div>

          <!-- 帖子标签 -->
          <div class="post-tags" v-if="forumPostsTags[post.id] && forumPostsTags[post.id].length > 0">
            <span
                v-for="tag in forumPostsTags[post.id]"
                :key="tag.tagName"
                class="post-category"
                :class="{ 'tag-highlight': selectedTags.includes(tag.tagName) }"
            >
              {{ tag.tagName }}
            </span>
          </div>

          <!-- 帖子互动区 -->
          <div class="post-interaction">
            <button
                :class="{ 'interact-btn-liked': forumLiked[post.id], 'interact-btn-unliked': !forumLiked[post.id] }"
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

      <!-- 分页控件 -->
      <div class="pagination-container" v-if="pages > 1">
        <div class="pagination">
          <button
              class="pagination-btn"
              :disabled="current <= 1"
              @click="handlePagePrevious"
          >
            上一页
          </button>

          <button
              v-for="page in PageList"
              :key="page"
              class="pagination-btn"
              :class="{ 'active': page === current }"
              @click="handlePageChange(page)"
          >
            {{ page }}
          </button>

          <button
              class="pagination-btn"
              :disabled="current >= pages"
              @click="handlePageNext"
          >
            下一页
          </button>
        </div>
      </div>

      <!-- 无搜索结果状态 -->
      <div v-if="forumPosts.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">🔍</div>
        <h3>未找到相关帖子</h3>
        <p>请尝试其他关键词或标签</p>
        <button class="btn-new-search-large" @click="openSearchModal">
          <svg xmlns="http://www.w3.org/2000/svg" class="search-icon" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M8 4a4 4 0 100 8 4 4 0 000-8zM2 8a6 6 0 1110.89 3.476l4.817 4.817a1 1 0 01-1.414 1.414l-4.816-4.816A6 6 0 012 8z" clip-rule="evenodd" />
          </svg>
          重新搜索
        </button>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>搜索中...</p>
      </div>
    </div>
  </div>
</template>

<script>
import request from '../utils/request'

export default {
  name: 'SearchResultPage',

  data() {
    return {
      forumPosts: [],
      forumPostsTags: {},
      forumLiked: {},
      current: 1,
      size: 10,
      total: 0,
      pages: 0,
      keyword: '',
      selectedTags: [],
      searchKeyword: '',
      searchTags: [],
      showSearchModal: false,
      loading: false,
      tagOptions: [
        { label: '技巧分享', value: '技巧分享' },
        { label: '搭档配合', value: '搭档配合' },
        { label: '问题求助', value: '问题求助' },
        { label: '实战经验', value: '实战经验' },
        { label: '好物分享', value: '好物分享' },
        { label: '赛事复盘', value: '赛事复盘' },
        { label: '规则科普', value: '规则科普' },
        { label: '经验感悟', value: '经验感悟' }
      ],
      token: localStorage.getItem('token')
    }
  },

  mounted() {
    this.loadSearchParams()
    this.fetchSearchResults()
  },

  computed: {
    PageList() {
      const Pages = []
      const current = this.current

      // 添加首页
      if (this.pages >= 1) Pages.push(1)

      // 添加当前页前1页（避免重复）
      if (current > 2) Pages.push(current - 1)

      // 添加当前页（非首页和末页时）
      if (current > 1 && current < this.pages) Pages.push(current)

      // 添加当前页后1页（避免重复）
      if (current < this.pages - 1) Pages.push(current + 1)

      // 添加末页（非首页时）
      if (this.pages > 1) Pages.push(this.pages)

      // 去重并排序
      return [...new Set(Pages)].sort((a, b) => a - b)
    }
  },

  methods: {
    getAvatar(avatar){
      return import.meta.env.VITE_API_BASE_URL + avatar
    },
    // 从路由参数加载搜索条件
    loadSearchParams() {
      const query = this.$route.query
      this.keyword = query.keyword || ''
      this.selectedTags = query.tags ? (Array.isArray(query.tags) ? query.tags : [query.tags]) : []
      this.searchKeyword = this.keyword
      this.searchTags = [...this.selectedTags]
    },

    // 获取搜索结果
    async fetchSearchResults() {
      this.loading = true
      try {
        const reqs = {
          current: this.current,
          size: this.size,
          keyword: this.keyword,
          postType: "",
          userId: "",
          sortField: "",
          sortOrder: "",
          tagNames: this.selectedTags
        }

        const response = await request.get("/api/forum/posts", {
          params: reqs
        })

        if (response.code === 200) {
          this.forumPosts = response.data.records || []
          this.size = response.data.size
          this.total = response.data.total
          this.current = response.data.current
          this.pages = response.data.pages

          // 获取每个帖子的标签和点赞状态
          for (const post of this.forumPosts) {
            this.forumPostsTags[post.id] = await this.getPostTags(post.id)
            this.forumLiked[post.id] = await this.checkPostLike(post.id)
          }
        }
      } catch (error) {
        console.error('搜索失败:', error)
        this.forumPosts = []
        this.total = 0
      } finally {
        this.loading = false
      }
    },

    // 获取帖子标签
    async getPostTags(postId) {
      try {
        const response = await request.get('/api/forum/tags/post/' + postId)
        if (response.code === 200) {
          return response.data
        }
      } catch (error) {
        console.error('获取帖子tag失败:', error)
        return []
      }
    },

    // 检查点赞状态
    async checkPostLike(postId) {
      try {
        const isLiked = {
          targetId: postId,
          targetType: "POST",
        }
        const response = await request.get('/api/forum/like/check', { params: isLiked })
        if (response.code === 200) {
          return response.data
        }
      } catch (error) {
        console.error('获取帖子点赞信息失败:', error)
        return false
      }
    },

    // 处理点赞
    async handlePostLike(postId) {
      const UID = localStorage.getItem('userId')
      try {
        const like = {
          targetId: postId,
          userId: UID,
          targetType: "POST",
        }
        await request.post("/api/forum/like", like)
        // 更新点赞状态和数量
        this.forumLiked[postId] = !this.forumLiked[postId]
        const post = this.forumPosts.find(p => p.id === postId)
        if (post) {
          post.likeCount += this.forumLiked[postId] ? 1 : -1
        }
      } catch (error) {
        console.error('点赞失败:', error)
      }
    },

    // 分页处理
    handlePageChange(page) {
      if (page < 1 || page > this.pages) return
      this.current = page
      this.fetchSearchResults()
    },

    handlePagePrevious() {
      if (this.current > 1) {
        this.current = this.current - 1
        this.fetchSearchResults()
      }
    },

    handlePageNext() {
      if (this.current < this.pages) {
        this.current = this.current + 1
        this.fetchSearchResults()
      }
    },

    // 返回论坛首页
    goBack() {
      this.$router.push('/post-page')
    },

    // 打开搜索模态框
    openSearchModal() {
      this.showSearchModal = true
    },

    // 关闭搜索模态框
    closeSearchModal() {
      this.showSearchModal = false
    },

    // 执行搜索
    performSearch() {
      this.keyword = this.searchKeyword
      this.selectedTags = [...this.searchTags]
      this.current = 1

      // 更新URL参数
      this.$router.push({
        path: '/search',
        query: {
          keyword: this.keyword,
          tags: this.selectedTags.length > 0 ? this.selectedTags : undefined
        }
      })

      this.closeSearchModal()
      this.fetchSearchResults()
    },

    // 获取内容预览（截取前150个字符）
    getContentPreview(content) {
      if (!content) return ''
      return content.length > 150 ? content.substring(0, 150) + '...' : content
    },

    // 高亮显示关键词
    highlightText(text, keyword) {
      if (!text || !keyword) return this.$options.filters.escapeHtml(text)

      const escapedKeyword = keyword.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
      const regex = new RegExp(`(${escapedKeyword})`, 'gi')
      return text.replace(regex, '<span class="highlight">$1</span>')
    }
  },

  filters: {
    escapeHtml(text) {
      if (!text) return ''
      const div = document.createElement('div')
      div.textContent = text
      return div.innerHTML
    }
  },

  watch: {
    // 监听路由变化，以便在用户直接修改URL时重新搜索
    '$route.query': {
      handler() {
        this.loadSearchParams()
        this.fetchSearchResults()
      },
      deep: true,
      immediate: false
    }
  }
}
</script>

<style scoped>
.search-result-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #e0e7ff 0%, #dbeafe 100%);
  padding: 20px;
  padding-top: 4rem;
}

.posts-container {
  max-width: 800px;
  margin: 0 auto;
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 40px rgba(37, 99, 235, 0.1);
  overflow: hidden;
}

/* 页面头部 */
.page-header {
  background:linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  color: white;
  padding: 30px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 20px;
}

.header-left {
  flex: 1;
}

.page-title {
  margin: 0 0 10px 0;
  font-size: 28px;
  font-weight: 700;
  color: white;
}

.search-info {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  align-items: center;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.search-keyword,
.search-tags,
.search-count {
  display: flex;
  align-items: center;
  gap: 5px;
}

.tag-badge {
  padding: 2px 8px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  font-size: 12px;
  margin: 0 2px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.btn-back,
.btn-new-search,
.btn-new-search-large {
  display: flex;
  align-items: center;
  gap: 8px;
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

.btn-back:hover,
.btn-new-search:hover,
.btn-new-search-large:hover {
  background:    linear-gradient(135deg, #60a5fa 0%, #3b82f6 100%);
  transform: translateY(-2px);
}

.back-icon,
.search-icon {
  width: 18px;
  height: 18px;
}

/* 帖子列表 */
.posts-list {
  padding: 30px;
}

/* 帖子卡片 */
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

/* 搜索结果高亮 */
.highlight {
  background-color: #fef3c7;
  color: #92400e;
  padding: 2px 4px;
  border-radius: 4px;
  font-weight: 600;
}

/* 高亮选中的标签 */
.tag-highlight {
  background-color: #4f46e5 !important;
  color: white !important;
  border: 2px solid #4338ca;
}

/* 空状态和加载状态 */
.empty-state,
.loading-state {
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
  margin: 0 0 20px 0;
  font-size: 16px;
}

.btn-new-search-large {
  margin: 0 auto;
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  border: none;
  padding: 12px 24px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #e0e7ff;
  border-top-color: #4f46e5;
  border-radius: 50%;
  margin: 0 auto 20px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  margin: 0;
  color: #4f46e5;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .search-result-page {
    padding: 10px;
  }

  .posts-container {
    border-radius: 15px;
  }

  .page-header {
    padding: 20px;
  }

  .header-content {
    flex-direction: column;
  }

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }

  .search-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .page-title {
    font-size: 24px;
  }

  .posts-list {
    padding: 20px;
  }

  .post-card {
    padding: 20px;
  }
}

/* 复用原有的模态框和帖子样式 */
.posts-list {
  padding: 30px;
}

/* 帖子卡片 - 与UserPostsPage统一 */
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

/* 蓝色左边框 */
.post-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 5px;
  height: 100%;
  background: linear-gradient(to bottom, #2563eb, #1d4ed8);
  border-radius: 5px 0 0 5px;
}

/* 保持悬停动画效果 */
.post-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(37, 99, 235, 0.15);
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

/* 作者信息 */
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
  text-decoration: none;
  transition: color 0.2s ease;
}

.author-name:hover {
  color: #2563eb;
}

.publish-time {
  font-size: 0.75rem;
  color: #6b7280;
  margin: 0;
}

/* 帖子标题 */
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

/* 帖子内容 */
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

/* 帖子标签 - 移到内容和互动区之间 */
.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 15px;
}

.post-category {
  padding: 0.25rem 0.5rem;
  background-color: #e0e7ff;
  font-size: 0.75rem;
  color: #4f46e5;
  border-radius: 9999px;
  font-weight: 500;
}

/* 帖子互动区 */
.post-interaction {
  display: flex;
  align-items: center;
  gap: 1.5rem;
  color: #6b7280;
  padding-top: 15px;
  border-top: 1px solid #e2e8f0;
}

.interact-btn,
.interact-btn-unliked,
.interact-btn-liked {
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

.interact-btn-unliked:hover {
  color: #2563eb;
  background-color: #f3f4f6;
}

.interact-btn-liked {
  color: #2563eb;
}

.interact-btn:hover {
  color: #2563eb;
  background-color: #f3f4f6;
}

.interact-icon {
  width: 1.25rem;
  height: 1.25rem;
}

.interact-count {
  font-size: 0.875rem;
}

/* 分页控件 - 改为卡片式分页 */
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
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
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

/* 模态框样式改进 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
}

.modal-content {
  background-color: white;
  border-radius: 20px;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 32rem;
  overflow: hidden;
}

.modal-header {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.5rem;
}

.modal-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: white;
  margin: 0;
}

.modal-close-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  font-size: 1.5rem;
  color: white;
  cursor: pointer;
  padding: 0.25rem;
  border-radius: 0.25rem;
  transition: background-color 0.2s ease;
  backdrop-filter: blur(10px);
}

.modal-close-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.modal-body {
  padding: 1.5rem;
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  font-weight: 500;
  color: #374151;
  font-size: 0.875rem;
}

.form-input,
.form-textarea {
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 0.5rem;
  font-size: 0.875rem;
  transition: all 0.2s ease;
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.form-textarea {
  resize: vertical;
}

.radio-group {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 0.5rem;
  transition: background-color 0.2s ease;
  background: #f3f4f6;
}

.radio-item:hover {
  background: #e5e7eb;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  margin-top: 1rem;
  padding-top: 1rem;
  border-top: 1px solid #e5e7eb;
}

.btn-cancel,
.btn-save {
  padding: 0.5rem 1rem;
  border-radius: 0.5rem;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-cancel {
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  color: #475569;
}

.btn-cancel:hover {
  background: #e2e8f0;
  transform: translateY(-2px);
}

.btn-save {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  border: 1px solid transparent;
  color: white;
}

.btn-save:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .forum-page {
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
}

/* 适配原有的CSS样式 */
:deep(.highlight) {
  background-color: #fef3c7;
  color: #92400e;
  padding: 2px 4px;
  border-radius: 4px;
  font-weight: 600;
}
</style>