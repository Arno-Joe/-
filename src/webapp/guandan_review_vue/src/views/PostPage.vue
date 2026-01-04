<!-- src/views/ForumPage.vue -->
<template>
  <!-- 1. 遮罩层：用于盖住背景，并监听点击关闭事件 -->
  <div
      class="modal-overlay"
      v-if="showCreateModal"
      @click="closeMyModal"
  >
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3 class="modal-title">编辑新的帖子</h3>
        <button class="modal-close-btn" @click="closeMyModal">×</button>
      </div>
      <div class="modal-body">
        <form class="edit-form" >
          <!-- 标题 -->
          <div class="form-group">
            <label class="form-label">你的标题</label>
            <input
                type="text"
                class="form-input"
                v-model="postTitle"
                placeholder="标题四个字"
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
                  v-model="postTags"
                  :value="option.value"
              />
              <span>{{ option.label }}</span>
            </label>
          </div>

          <!-- 内容 -->
          <div class="form-group">
            <label class="form-label">你的内容</label>
            <textarea
                class="form-textarea"
                v-model="postContent"
                placeholder="试试输入点什么"
                rows="3"
            ></textarea>
          </div>

          <!-- 按钮组 -->
          <div class="form-actions">
            <button type="button" class="btn-cancel" @click="closeMyModal">取消</button>
            <button type="submit" class="btn-save" @click="saveAndClose">保存</button>
          </div>
        </form>
      </div>
    </div>
  </div>
  <!-- 1. 遮罩层：用于盖住背景，并监听点击关闭事件 -->
  <div
      class="modal-overlay"
      v-if="showSelectModal"
      @click="closeSelectModal"
  >
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3 class="modal-title">搜索帖子</h3>
        <button class="modal-close-btn" @click="closeSelectModal">×</button>
      </div>
      <div class="modal-body">
        <form class="edit-form" >
          <!-- 关键字 -->
          <div class="form-group">
            <label class="form-label">关键字搜索</label>
            <input
                type="text"
                class="form-input"
                v-model="keyword"
                placeholder="标题四个字"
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
                  v-model="selectedTags"
                  :value="option.value"
              />
              <span>{{ option.label }}</span>
            </label>
          </div>

          <!-- 按钮组 -->
          <div class="form-actions">
            <button type="button" class="btn-cancel" @click="closeSelectModal">取消</button>
            <button type="submit" class="btn-save" @click="searchPosts">搜索</button>
          </div>
        </form>
      </div>
    </div>
  </div>

  <div class="forum-page">
    <div class="posts-container">
      <!-- 页面头部 -->
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">掼蛋交流论坛</h1>
          <div class="header-actions">
            <button class="btn-publish" @click="openMyModal">发布新帖</button>
            <button class="select-category" @click="openSelectModal">搜索帖子</button>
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
                  :src="post.avatar || 'https://picsum.photos/200/200?random=' + post.id"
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
                <!-- 修改时间戳显示 -->
                <p class="publish-time">{{ formatTime(post.createTime) }}</p>
              </div>
            </div>
          </div>

          <!-- 帖子标题 -->
          <h2 class="post-title">{{ post.title }}</h2>

          <!-- 帖子内容预览 - 添加文本截断 -->
          <div class="post-content">
            {{ truncateContent(post.content) }}
          </div>

          <!-- 帖子标签 - 移到内容和互动区之间 -->
          <div class="post-tags" v-if="forumPostsTags[post.id] && forumPostsTags[post.id].length > 0">
            <span
                v-for="tag in forumPostsTags[post.id]"
                :key="tag.tagName"
                class="post-category"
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

      <!-- 空状态 -->
      <div v-if="forumPosts.length === 0" class="empty-state">
        <div class="empty-icon">📝</div>
        <h3>暂无帖子</h3>
        <p>还没有人发布帖子</p>
      </div>
    </div>
  </div>
</template>

<script>
import request from '../utils/request'

export default {
  name: 'ForumPage',

  data() {
    return {
      // 模拟论坛帖子数据
      forumPosts : [],
      current : 1,
      size  : 5,
      total : 1,
      pages:2,
      showSelectModal: false,
      showCreateModal: false,
      keyword: '',
      selectedTags: [],
      postTitle: '',
      postContent: '',
      postTags: [],
      forumPostsTags:{},
      forumLiked:{},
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
    this.fetchForumPosts(1,this.size)
  },
  computed : {
    // 计算总页数
    totalpages(){
      return  Math.ceil(this.total / this.size);
    },
    // 分页后的数据（核心计算属性）
    paginationData() {
      // 截取数组返回分页数据
      return this.forumPosts;
    },
    PageList (){
      const Pages  = [];
      const current=  this.current;
      // 添加首页
      if (this.pages >= 1) Pages.push(1);

      // 添加当前页前1页（避免重复）
      if (current > 2) Pages.push(current - 1);

      // 添加当前页（非首页和末页时）
      if (current > 1 && current < this.pages) Pages.push(current);

      // 添加当前页后1页（避免重复）
      if (current < this.pages - 1) Pages.push(current + 1);

      // 添加末页（非首页时）
      if (this.pages > 1) Pages.push(this.pages);

      return Pages;
    }
  },

  methods: {

    getAvatar(avatar){
      return import.meta.env.VITE_API_BASE_URL + avatar
    },
    // 格式化时间戳
    formatTime(timestamp) {
      if (!timestamp) return '未知时间';

      try {
        // 如果已经是字符串格式，直接返回
        if (typeof timestamp === 'string' && !timestamp.includes('T')) {
          return timestamp;
        }

        const date = new Date(timestamp);

        // 检查日期是否有效
        if (isNaN(date.getTime())) {
          return '无效时间';
        }

        // 格式化：YYYY-MM-DD HH:MM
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

    // 截断内容，添加省略号
    truncateContent(content) {
      if (!content) return '';

      const maxLength = 150; // 最大显示字符数

      if (content.length <= maxLength) {
        return content;
      }

      // 截取字符串并添加省略号
      return content.substring(0, maxLength) + '...';
    },

    async fetchForumPostsByTags(selectedTags,keyword) {
      try {
        const reqs = {
          current: this.current,
          size: this.size,
          keyword: keyword,
          postType: "",
          userId: "",
          sortField: "",
          sortOrder: "",
          tagNames: selectedTags
        }
        console.log(reqs)
        const response = await request.get("/api/forum/posts", {
          params: reqs
        })
        this.forumPosts = response.data.records
        this.size = response.data.size
        this.total = response.data.total
        this.current = response.data.current
        this.pages = response.data.pages
        for (const post of this.forumPosts) {
          this.forumPostsTags[post.id] = await this.getPostTags(post.id)
          this.forumLiked[post.id] = await this.checkPostLike(post.id)
        }
      } catch (error){}
    },

    async fetchForumPosts(Current , Size) {
      try {
        const reqs={
          current:Current,
          size:Size,
          keyword:"",
          postType:"",
          userId:"",
          sortField:"",
          sortOrder:"",
          tagNames:[],
        }
        const response = await request.get("/api/forum/posts",{
          params: reqs
        })
        this.forumPosts = response.data.records
        this.size = response.data.size
        this.total = response.data.total
        this.current=response.data.current
        this.pages=response.data.pages
        for(const post of this.forumPosts){
          this.forumPostsTags[post.id] = await this.getPostTags(post.id)
          this.forumLiked[post.id] = await this.checkPostLike(post.id)
        }
        console.log("Current:"+Current)
        console.log("Size:"+Size)
      } catch (error) {
        console.log("Current:"+Current)
        console.log("Size:"+Size)
        console.error('获取帖子列表失败:', error)
        // 错误处理保持不变...
      }
    },

    async checkLike(postId){
      try{
        const response = await request.get('/api/forum/like/check');
        if(response.code === 200){
          return response.data;
        }
      }catch ( error){
        console.error('获取点赞信息失败:', error)
      }
    },

    async getPostTags(postId){
      try{
        const response = await request.get('/api/forum/tags/post/'+postId);
        if(response.code === 200){
          return response.data;
        }
      }catch ( error){
        console.error('获取帖子tag失败:', error)
        return ["未知tag"];
      }
    },

    async checkPostLike(postId){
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
    },

    async handlePostLike(postId){
      const UID=localStorage.getItem('userId')
      try{
        const like = {
          targetId: postId,
          userId: UID,
          targetType: "POST",
        }
        const response = await request.post("/api/forum/like", like);
        await this.fetchForumPosts(this.current, this.size)
      }catch ( error){
        console.error('点赞失败:', error)
      }finally {
        console.log('targetId:'+postId)
        console.log('userId:'+UID)
      }
    },

    handlePageChange(page){
      if (page < 1 || page > this.pages) return;
      this.current = page;
      this.fetchForumPosts(this.current, this.size)
    },

    handlePagePrevious(){
      if(this.current>1){
        this.current = this.current-1;
        this.fetchForumPosts(this.current, this.size)
      }else{
        return;
      }
    },

    handlePageNext(){
      if(this.current<this.pages){
        this.current = this.current+1;
        this.fetchForumPosts(this.current, this.size)
      }else{
        return;
      }
    },

    // 打开模态框的方法（比如绑定到一个按钮的 @click 事件上）
    openSelectModal() {
      this.showSelectModal = true; // 打开开关
      // 打开时，可以在这里初始化一些数据

    },

    // 关闭模态框的方法
    closeSelectModal() {
      this.showSelectModal = false; // 关闭开关
      // 关闭时，可以在这里重置数据（可选）
      this.keyword = ''; // 这里修正了变量名（原来是keyWord）
      this.selectedTags = []; // 清空选中的标签
    },

    // 点击"确定"按钮后执行
    searchPosts() {
      // 跳转到搜索结果页面，携带搜索参数
      this.$router.push({
        path: '/search',
        query: {
          keyword: this.keyword,
          tags: this.selectedTags.length > 0 ? this.selectedTags : undefined
        }
      })
      this.closeSelectModal()
    },

    // 打开模态框的方法（比如绑定到一个按钮的 @click 事件上）
    openMyModal() {
      this.showCreateModal = true; // 打开开关
      // 打开时，可以在这里初始化一些数据
    },

    // 关闭模态框的方法
    closeMyModal() {
      this.showCreateModal = false; // 关闭开关
      // 关闭时，可以在这里重置数据（可选）
      this.postTitle = '';
      this.postContent = '';
      this.postTags = []; // 清空选中的标签
    },

    // 点击"确定"按钮后执行的方法
    async saveAndClose() {
      const UID=localStorage.getItem('userId')
      console.log('用户ID：',UID)
      const data={
        userId:UID,
        title:this.postTitle,
        content:this.postContent,
        postType:"TEXT",
        tags:this.postTags,
      }
      try{
        const response = await request.post('/api/forum/post',data)
        if(response.code===200){
          alert('发布成功')
          // 发布成功后重新加载帖子列表
          this.fetchForumPosts(this.current, this.size)
        }else{
          alert('发布失败')
        }
      } catch(error){
        console.log('发布失败',error)
        alert('发布失败，请重试')
      }

      console.log('保存数据：', this.postTitle);
      // 这里可以添加保存数据的逻辑，比如调用API
      // ...
      // 保存完成后，关闭模态框
      this.closeMyModal();
    }
  }
}
</script>

<style scoped>
/* 页面整体样式 - 与UserPostsPage统一 */
.forum-page {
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

/* 页面头部 - 与UserPostsPage统一 */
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

/* 发布按钮 - 保持原功能样式但改进视觉效果 */
.btn-publish {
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

.btn-publish:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

/* 搜索按钮 */
.select-category {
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

.select-category:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

/* 帖子列表 - 与UserPostsPage统一 */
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

/* 帖子内容 - 改进省略号显示 */
.post-content {
  color: #374151;
  margin: 0 0 1rem 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.5;
  max-height: 4.5em; /* 3行 * 1.5行高，确保超出部分被隐藏 */
  /* 为了更好的浏览器兼容性 */
  display: -moz-box;
  -moz-box-orient: vertical;
 /* display: box;*/
  box-orient: vertical;
}

/* 对于不支持-webkit-box的浏览器提供备用样式 */
.post-content.fallback {
  display: block;
  max-height: 4.5em;
  overflow: hidden;
  position: relative;
}

.post-content.fallback::after {
  content: '...';
  position: absolute;
  right: 0;
  bottom: 0;
  background: linear-gradient(to right, transparent, #f8fafc 50%);
  padding-left: 20px;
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

.pagination-btn.active:hover {
  background:  linear-gradient(135deg, #60a5fa 0%, #3b82f6 100%);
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
    max-height: 3em; /* 2行 * 1.5行高 */
  }

  .post-interaction {
    gap: 1rem;
  }

  .post-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>