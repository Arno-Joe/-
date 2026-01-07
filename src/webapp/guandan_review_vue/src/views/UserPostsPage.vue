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

          <div @click="goToPostDetail(post.id)" class="post-clickable-area">
            <!-- 帖子头部 -->
            <div class="post-header">
              <div class="post-author">
                <img
                    :src="post.avatar || 'https://picsum.photos/200/200?random=' + post.id"
                    alt="作者头像"
                    class="author-avatar"
                >
                <div class="author-info">
                  <div
                      class="author-name"
                  >
                    {{ post.username }}
                  </div>
                  <p class="publish-time">{{ formatTime(post.createTime) }}</p>
                </div>
              </div>
            </div>

            <!-- 帖子标题 -->
            <div class="post-title-link" >
              <h2 class="post-title">{{ post.title }}</h2>
            </div>

            <!-- 帖子内容预览 -->
            <div class="post-content">
              {{ truncateContent(post.content) }}
            </div>

            <!-- 帖子图片预览 -->
            <div
                class="post-images-preview"
                v-if="post.postType === 'IMAGE' && forumPostsAttachments[post.id] && forumPostsAttachments[post.id].length > 0"
            >
              <div class="post-images-grid">
                <div
                    v-for="(attachment, index) in forumPostsAttachments[post.id].slice(0,3)"
                    :key="index"
                    class="post-image-item"
                    @click="previewPostImage(post.id, index)"
                    @click.stop
                >
                  <img
                      :src="getPostImagePreview(attachment)"
                      alt="帖子图片"
                      class="post-image-thumbnail"
                  />
                  <div class="post-image-count" v-if="index === 2 && forumPostsAttachments[post.id].length > 3">
                    +{{ forumPostsAttachments[post.id].length - 3 }}
                  </div>
                </div>
              </div>
            </div>

            <!-- 帖子标签 -->
            <div class="post-tags" v-if="postTags[post.id] && postTags[post.id].length > 0">
              <span
                  v-for="tag in postTags[post.id]"
                  :key="tag.tagName"
                  class="post-category"
                  @click="goToSearchPage(tag.tagName)"
                  @click.stop
              >
                {{ tag.tagName }}
              </span>
            </div>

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
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor" class="interact-icon">
                <path d="M10 12.5a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5Z" />
                <path fill-rule="evenodd" d="M.664 10.59a1.651 1.651 0 0 1 0-1.186A10.004 10.004 0 0 1 10 3c4.257 0 7.893 2.66 9.336 6.41.147.381.146.804 0 1.186A10.004 10.004 0 0 1 10 17c-4.257 0-7.893-2.66-9.336-6.41ZM14 10a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z" clip-rule="evenodd" />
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
import request from '../utils/request'

export default {
  name: 'UserPostsPage',

  data() {
    return {
      posts: [],
      userInfo: {},
      current: 1,
      size: 5,
      total: 0,
      pages: 0,
      loading: false,
      postTags: {},
      forumLiked: {},
      forumPostsAttachments: {}
    }
  },

  computed: {
    // 计算分页列表
    PageList() {
      const Pages = [];
      const current = this.current;

      if (this.pages >= 1) Pages.push(1);
      if (current > 2) Pages.push(current - 1);
      if (current > 1 && current < this.pages) Pages.push(current);
      if (current < this.pages - 1) Pages.push(current + 1);
      if (this.pages > 1) Pages.push(this.pages);

      return Pages;
    }
  },

  // 在组件的 beforeUnmount 钩子中清理预览URL
  beforeUnmount() {
    this.cleanupAllPostImagePreviews();
  },

  mounted() {
    const routeUserId = this.$route.params.userId;
    const currentUserId = localStorage.getItem('userId');
    if(routeUserId !== currentUserId){
      const savedCurrent = localStorage.getItem('userCurrent');
      const initialCurrent = savedCurrent ? parseInt(savedCurrent) : 1;
      this.fetchUserPosts(initialCurrent);
    }else{
      this.$router.push({ name: 'MyPosts' });
    }
  },

  watch: {
    '$route.params.userId'(newUserId) {
      if (newUserId) {
        this.current = 1;
        this.fetchUserPosts(this.current);
      }
    }
  },

  methods: {

    // 检查是否为当前用户，如果是则重定向
    checkCurrentUser() {
      const routeUserId = this.$route.params.userId;
      const currentUserId = localStorage.getItem('userId');

      if ( routeUserId === currentUserId) {
        // 如果访问的是自己的用户页面，重定向到 MyPosts

        console.log(" currentUID:"+ currentUserId)
        console .log("routeUID:"+ routeUserId)
        return true;
      }
      return false;
    },

    getAvatar(avatar) {
      if (!avatar) return '';
      return import.meta.env.VITE_API_BASE_URL + avatar;
    },

    // 清理所有帖子的图片预览URL
    cleanupAllPostImagePreviews() {
      for (const postId in this.forumPostsAttachments) {
        const attachments = this.forumPostsAttachments[postId];
        if (attachments && attachments.length > 0) {
          attachments.forEach(attachment => {
            if (attachment.previewUrl) {
              URL.revokeObjectURL(attachment.previewUrl);
            }
          });
        }
      }
    },

    // 格式化时间戳
    formatTime(timestamp) {
      if (!timestamp) return '未知时间';

      try {
        if (typeof timestamp === 'string' && !timestamp.includes('T')) {
          return timestamp;
        }

        const date = new Date(timestamp);
        if (isNaN(date.getTime())) {
          return '无效时间';
        }

        const year = date.getFullYear();
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        const hours = String(date.getHours()).padStart(2, '0');
        const minutes = String(date.getMinutes()).padStart(2, '0');

        return `${year}-${month}-${day} ${hours}:${minutes}`;
      } catch (error) {
        console.error('格式化时间失败:', error, timestamp);
        return '时间错误';
      }
    },


    goToPostDetail(postId) {
      localStorage.setItem('userCurrent', this.current)
      this.$router.push(`/post/${postId}`);
    },

    // 截断内容，添加省略号
    truncateContent(content) {
      if (!content) return '';
      const maxLength = 150;
      if (content.length <= maxLength) return content;
      return content.substring(0, maxLength) + '...';
    },

    goToSearchPage(tag){
      localStorage.setItem('userCurrent', this.current)
      const query = [tag]
      this.$router.push({

        name: 'SearchResult',
        path: '/search',
        query: {
          tags: query
        }
      })
    },

    // 获取帖子图片预览
    getPostImagePreview(attachment) {
      if (!attachment) return '';

      if (attachment instanceof Blob || attachment instanceof File) {
        return URL.createObjectURL(attachment);
      }

      if (attachment.previewUrl) {
        return attachment.previewUrl;
      }

      if (attachment.url) {
        return attachment.url;
      }

      return '';
    },

    // 预览帖子图片
    previewPostImage(postId, imageIndex) {
      const attachments = this.forumPostsAttachments[postId];
      if (!attachments || attachments.length === 0) return;

      const displayIndex = Math.min(imageIndex, 2);
      const attachment = attachments[displayIndex];
      const imageUrl = this.getPostImagePreview(attachment);

      if (!imageUrl) return;

      const previewModal = document.createElement('div');
      previewModal.className = 'image-preview-modal';
      previewModal.style.cssText = `
        position: fixed;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(0, 0, 0, 0.9);
        display: flex;
        align-items: center;
        justify-content: center;
        z-index: 2000;
        cursor: pointer;
      `;

      const img = document.createElement('img');
      img.src = imageUrl;
      img.style.cssText = `
        max-width: 90%;
        max-height: 90%;
        object-fit: contain;
        border-radius: 8px;
        cursor: default;
      `;

      const closeBtn = document.createElement('button');
      closeBtn.innerHTML = '×';
      closeBtn.style.cssText = `
        position: absolute;
        top: 20px;
        right: 20px;
        background: rgba(255, 255, 255, 0.2);
        color: white;
        border: none;
        font-size: 2rem;
        width: 50px;
        height: 50px;
        border-radius: 50%;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
      `;

      const infoDiv = document.createElement('div');
      infoDiv.style.cssText = `
        position: absolute;
        bottom: 20px;
        left: 0;
        right: 0;
        text-align: center;
        color: white;
        font-size: 14px;
        padding: 10px;
        background: rgba(0, 0, 0, 0.5);
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 20px;
      `;

      const prevBtn = document.createElement('button');
      prevBtn.innerHTML = '‹';
      prevBtn.style.cssText = `
        background: rgba(255, 255, 255, 0.2);
        color: white;
        border: none;
        font-size: 1.5rem;
        width: 40px;
        height: 40px;
        border-radius: 50%;
        cursor: pointer;
        display: ${attachments.length > 1 ? 'flex' : 'none'};
        align-items: center;
        justify-content: center;
      `;
      prevBtn.onclick = (e) => {
        e.stopPropagation();
        const prevIndex = (displayIndex - 1 + attachments.length) % attachments.length;
        img.src = this.getPostImagePreview(attachments[prevIndex]);
      };

      const nextBtn = document.createElement('button');
      nextBtn.innerHTML = '›';
      nextBtn.style.cssText = `
        background: rgba(255, 255, 255, 0.2);
        color: white;
        border: none;
        font-size: 1.5rem;
        width: 40px;
        height: 40px;
        border-radius: 50%;
        cursor: pointer;
        display: ${attachments.length > 1 ? 'flex' : 'none'};
        align-items: center;
        justify-content: center;
      `;
      nextBtn.onclick = (e) => {
        e.stopPropagation();
        const nextIndex = (displayIndex + 1) % attachments.length;
        img.src = this.getPostImagePreview(attachments[nextIndex]);
      };

      const countText = document.createElement('span');
      countText.textContent = `图片 ${displayIndex + 1} / ${attachments.length}`;

      const closeModal = () => {
        document.body.removeChild(previewModal);
      };

      previewModal.onclick = (e) => {
        if (e.target === previewModal) {
          closeModal();
        }
      };

      closeBtn.onclick = closeModal;

      infoDiv.appendChild(prevBtn);
      infoDiv.appendChild(countText);
      infoDiv.appendChild(nextBtn);

      previewModal.appendChild(img);
      previewModal.appendChild(closeBtn);
      previewModal.appendChild(infoDiv);
      document.body.appendChild(previewModal);
    },

    // 获取用户信息
    async fetchUserInfo(userId) {
      try {
        const params = { userId: userId };
        const response = await request.get('/user/info', { params });
        if (response.code === 200) {
          this.userInfo = response.data;
        }
      } catch (error) {
        console.error('获取用户信息失败:', error);
        this.userInfo = { username: '用户' };
      }
    },

    // 获取用户帖子
    async fetchUserPosts(initialCurrent) {
      const userId = this.$route.params.userId;
      if (!userId) {
        this.$router.push('/post-page');
        return;
      }
      console.log("userid:"+ userId)

      this.loading = true;

      try {
        await this.fetchUserInfo(userId);

        console .log("initialCurrent:"+ initialCurrent)

        const param = {
          current: initialCurrent,
          size: this.size,
          userId: userId,
          keyword: '',
          postType: '',
          sortField: '',
          sortOrder: '',
          tagNames: []
        };

        const response = await request.get("/api/forum/posts", { params:param });

        if (response.code === 200) {
          this.posts = response.data.records || [];
          this.total = response.data.total || 0;
          this.current = response.data.current || 1;
          this.pages = response.data.pages || 0;

          // 获取每个帖子的标签、点赞状态和附件
          for (const post of this.posts) {
            this.postTags[post.id] = await this.getPostTags(post.id);
            this.forumLiked[post.id] = await this.checkPostLike(post.id);
            this.forumPostsAttachments[post.id] = await this.getPostAttachments(post.id);
          }
        }
      } catch (error) {
        console.error('获取用户帖子失败:', error);
        this.posts = this.getMockPosts(userId);
        this.total = this.posts.length;
        this.pages = Math.ceil(this.total / this.size);
      } finally {
        this.loading = false;
      }
    },

    // 获取帖子标签
    async getPostTags(postId) {
      try {
        const response = await request.get(`/api/forum/tags/post/${postId}`);
        if (response.code === 200) {
          return response.data || [];
        }
      } catch (error) {
        console.error('获取帖子标签失败:', error);
      }
      return [];
    },

    // 检查帖子点赞状态
    async checkPostLike(postId) {
      try {
        const params = {
          targetId: postId,
          targetType: "POST",
        };
        const response = await request.get('/api/forum/like/check', { params });
        if (response.code === 200) {
          return response.data;
        }
      } catch (error) {
        console.error('获取帖子点赞信息失败:', error);
      }
      return false;
    },

    // 获取帖子附件
    async getPostAttachments(postId) {
      try {
        const response = await request.get(`/api/forum/attachments/post/${postId}`);
        if (response.code === 200 && response.data !== null) {
          const attachments = [];
          for (const attachment of response.data) {
            attachments.push(attachment.id);
          }

          const attachmentsFile = [];
          for (const attachmentId of attachments) {
            const getFile = await this.getPostAttachmentsById(attachmentId);
            if (getFile) {
              // 创建预览URL
              const previewUrl = URL.createObjectURL(getFile);
              attachmentsFile.push({
                id: attachmentId,
                file: getFile,
                previewUrl: previewUrl,
                name: `attachment_${attachmentId}`,
                size: getFile.size
              });
            }
          }

          if (attachmentsFile.length > 0) {
            return attachmentsFile;
          }
        }
        console.log(postId + ':帖子无附件');
        return null;
      } catch (error) {
        console.error('获取帖子附件失败:', error);
        return null;
      }
    },

    // 根据ID获取附件
    async getPostAttachmentsById(attachmentId) {
      try {
        const response = await request({
          method: 'GET',
          url: `/api/forum/attachment/download/${attachmentId}`,
          responseType: 'blob'
        });
        if (response.data !== null) {
          return response.data;
        }
      } catch (error) {
        console.error('获取附件失败:', error);
      }
      return null;
    },

    // 处理帖子点赞
    async handlePostLike(postId) {
      const UID = localStorage.getItem('userId');
      try {
        const like = {
          targetId: postId,
          userId: UID,
          targetType: "POST",
        };
        await request.post("/api/forum/like", like);
        await this.fetchUserPosts(this.current);
      } catch (error) {
        console.error('点赞失败:', error);
      }
    },

    // 分页处理
    handlePageChange(page) {
      if (page < 1 || page > this.pages) return;
      this.current = page;

      this.fetchUserPosts(this.current);
    },

    handlePagePrevious() {
      if (this.current > 1) {
        this.current = this.current - 1;

        this.fetchUserPosts(this.current);
      }
    },

    handlePageNext() {
      if (this.current < this.pages) {
        this.current = this.current + 1;

        this.fetchUserPosts(this.current);
      }
    },

    // 返回上一页
    goBack() {
      localStorage .removeItem('searchCurrent')
      this.$router.back();
    },

    // 模拟数据（备用）
    getMockPosts(userId) {
      return [
        {
          id: 1,
          userId: userId,
          title: '这是用户的帖子示例1',
          content: '这是帖子内容，这里可以显示用户的发表内容...',
          createTime: '2024-01-01T10:00:00',
          likeCount: 10,
          commentCount: 5,
          viewCount: 100,
          postType: 'TEXT'
        },
        {
          id: 2,
          userId: userId,
          title: '这是用户的帖子示例2',
          content: '这是另一个帖子内容...',
          createTime: '2024-01-02T14:30:00',
          likeCount: 5,
          commentCount: 2,
          viewCount: 50,
          postType: 'TEXT'
        }
      ];
    }
  }
}
</script>

<style scoped>
/* 保持原有的样式不变，这里不再重复 */
/* 页面整体样式 - 保持动画效果 */
.user-posts-page {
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
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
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
  background: linear-gradient(135deg, #fff 0%, #e0e7ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

/* 返回按钮 */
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

/* 悬停动画效果 */
.post-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(37, 99, 235, 0.15);
  border-color: #93c5fd;
}

.post-clickable-area {
  cursor: pointer;
  padding: 0 0 15px 0; /* 为互动区保留空间 */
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
}

.publish-time {
  font-size: 0.75rem;
  color: #6b7280;
  margin: 0;
}

.post-title-link {
  text-decoration: none;
  color: inherit;
  display: block;
}

.post-title-link:hover .post-title {
  color: #2563eb;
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
  max-height: 4.5em;
}

/* 帖子图片预览区域 */
.post-images-preview {
  margin: 1rem 0;
}

.post-images-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0.5rem;
  max-width: 100%;
}

.post-image-item {
  position: relative;
  cursor: pointer;
  border-radius: 0.5rem;
  overflow: hidden;
  aspect-ratio: 4/3;
  background-color: #f1f5f9;
}

.post-image-thumbnail {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.post-image-thumbnail:hover {
  transform: scale(1.05);
}

.post-image-count {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  font-weight: bold;
}

/* 帖子标签 */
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

.post-category:hover {
  background-color: #4f46e5 !important;
  color: white !important;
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

/* 分页控件 */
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

.pagination-btn.active:hover {
  background: linear-gradient(135deg, #60a5fa 0%, #3b82f6 100%);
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
  border-top-color: #2563eb;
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
    max-height: 3em;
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