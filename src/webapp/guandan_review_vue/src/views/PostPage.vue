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

          <label class="form-label">热门标签</label>

          <div class="radio-group">

            <label
                v-for="option in hotTagOptions"
                :key="option.id"
                class="radio-item tooltip-container"
            >
              <input
                  type="checkbox"
                  v-model="postTags"
                  :value="option.tagName"
              />
              <span>{{ option.tagName}}</span>
              <span class="tooltip-text" v-if="option.description">
               {{ option.description }}
              </span>
            </label>
          </div>

          <label class="form-label">选择tag</label>

          <div class="radio-group">

            <label
                v-for="option in myTagOptions"
                :key="option.id"
                class="radio-item tooltip-container"
            >
              <input
                  type="checkbox"
                  v-model="postTags"
                  :value="option.tagName"
              />
              <span>{{ option.tagName}}</span>
              <span class="tooltip-text" v-if="option.description">
               {{ option.description }}
              </span>
            </label>
            <button
                class="add-tag-btn"
                type="button"
                @click="openCreateTagModal"
            >
              + 添加标签
            </button>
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

          <div class="image-upload-section">
            <label class="form-label">添加图片</label>

            <!-- 图片上传按钮 -->
            <div class="image-upload-area" @click="triggerImageUpload">
              <div class="upload-placeholder" v-if="postImages.length === 0">
                <svg xmlns="http://www.w3.org/2000/svg" class="upload-icon" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M4 3a2 2 0 00-2 2v10a2 2 0 002 2h12a2 2 0 002-2V5a2 2 0 00-2-2H4zm12 12H4l4-8 3 6 2-4 3 6z" clip-rule="evenodd" />
                </svg>
                <span class="upload-text">点击上传图片</span>
                <span class="upload-hint">支持 JPG、PNG 格式，单张不超过 5MB</span>
              </div>
              <div class="upload-count" v-else>
                <span>已上传 {{ postImages.length }} 张图片</span>
                <button type="button" class="add-more-btn" @click.stop="triggerImageUpload">
                  继续添加
                </button>
              </div>

              <!-- 隐藏的文件输入框 -->
              <input
                  ref="imageInput"
                  type="file"
                  accept="image/*"
                  multiple
                  @change="handleImageUpload"
                  style="display: none;"
              />
            </div>

            <!-- 图片预览区 -->
            <div class="image-preview-grid" v-if="postImages.length > 0">
              <div
                  v-for="(image, index) in postImages"
                  :key="index"
                  class="image-preview-item"
              >
                <div class="image-preview">
                  <img
                      :src="getImagePreview(image)"
                      alt="图片预览"
                      class="preview-image"
                      @click="previewLargeImage(index)"
                  />
                  <button
                      type="button"
                      class="remove-image-btn"
                      @click="removeImage(index)"
                  >
                    <svg xmlns="http://www.w3.org/2000/svg" class="remove-icon" viewBox="0 0 20 20" fill="currentColor">
                      <path fill-rule="evenodd" d="M9 2a1 1 0 00-.894.553L7.382 4H4a1 1 0 000 2v10a2 2 0 002 2h8a2 2 0 002-2V6a1 1 0 100-2h-3.382l-.724-1.447A1 1 0 0011 2H9zM7 8a1 1 0 012 0v6a1 1 0 11-2 0V8zm5-1a1 1 0 00-1 1v6a1 1 0 102 0V8a1 1 0 00-1-1z" clip-rule="evenodd" />
                    </svg>
                  </button>
                </div>
                <div class="image-name" :title="image.name">
                  {{ truncateFileName(image.name) }}
                </div>
                <div class="image-size">
                  {{ formatFileSize(image.size) }}
                </div>
              </div>
            </div>

            <!-- 图片上传状态 -->
            <div class="upload-status" v-if="uploading">
              <div class="loading-spinner-small"></div>
              <span>上传中...</span>
            </div>

            <!-- 上传提示 -->
            <div class="upload-tips">
              <svg xmlns="http://www.w3.org/2000/svg" class="tip-icon" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clip-rule="evenodd" />
              </svg>
              <span>建议上传 3-5 张图片，总大小不超过 20MB</span>
            </div>
          </div>




          <!-- 按钮组 -->
          <div class="form-actions">
            <button type="button" class="btn-cancel" @click="closeMyModal">取消</button>
            <button type="button" class="btn-save" @click="saveAndClose">保存</button>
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

          <label class="form-label">热门标签</label>

          <div class="radio-group">

            <label
                v-for="option in hotTagOptions"
                :key="option.id"
                class="radio-item tooltip-container"
            >
              <input
                  type="checkbox"
                  v-model="selectedTags"
                  :value="option.tagName"
              />
              <span>{{ option.tagName}}</span>
              <span class="tooltip-text" v-if="option.description">
               {{ option.description }}
              </span>
            </label>
          </div>

          <label class="form-label">选择tag</label>

          <div class="radio-group">

            <label
                v-for="option in myTagOptions"
                :key="option.id"
                class="radio-item tooltip-container"
            >
              <input
                  type="checkbox"
                  v-model="selectedTags"
                  :value="option.tagName"
              />
              <span>{{ option.tagName}}</span>
              <span class="tooltip-text" v-if="option.description">
               {{ option.description }}
              </span>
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

  <!-- 1. 遮罩层：用于盖住背景，并监听点击关闭事件 -->
  <div
      class="modal-overlay"
      v-if="showCreateTagModal"
      @click="closeCreateTagModal"
  >
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <h3 class="modal-title">添加tag</h3>
        <button class="modal-close-btn" @click="closeCreateTagModal">×</button>
      </div>
      <div class="modal-body">
        <form class="edit-form" >
          <!-- 标题 -->
          <div class="form-group">
            <label class="form-label">tag名字</label>
            <input
                type="text"
                class="form-input"
                v-model="newTagName"
                placeholder="标题四个字"
            />
          </div>

          <div class="form-group">
            <label class="form-label">描述tag</label>
            <textarea
                class="form-textarea"
                v-model="tagDescription"
                placeholder="试试输入点什么"
                rows="3"
            ></textarea>
          </div>

          <!-- 按钮组 -->
          <div class="form-actions">
            <button type="button" class="btn-cancel" @click="closeCreateTagModal">取消</button>
            <button type="submit" class="btn-save" @click="saveAndClose_Tag">保存</button>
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
      <div class="posts-list" v-if="forumPosts.length > 0" >
        <div v-for="post in forumPosts" :key="post.id" class="post-card">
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
                      @click="goToUserPosts(post.userId)"
                      @click.stop
                  >
                    {{ post.username }}
                  </div>
                  <!-- 修改时间戳显示 -->
                  <p class="publish-time">{{ formatTime(post.createTime) }}</p>
                </div>
              </div>
            </div>

            <!-- 帖子标题 -->
            <div class="post-title-link" >
              <h2 class="post-title">{{ post.title }}</h2>
            </div>



            <!-- 帖子内容预览 - 添加文本截断 -->
            <div class="post-content">
              {{ truncateContent(post.content) }}
            </div>

            <!-- 帖子图片预览 - 在postType为IMAGE时显示 -->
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




            <!-- 帖子标签 - 移到内容和互动区之间 -->
            <div class="post-tags" v-if="forumPostsTags[post.id] && forumPostsTags[post.id].length > 0">
            <span
                v-for="tag in forumPostsTags[post.id]"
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
import {ElMessage} from "element-plus";

export default {
  name: 'ForumPage',

  data() {
    return {
      // 模拟论坛帖子数据
      forumPosts : [],
      current : 1,
      size  : 5,
      total : 1,
      pages:1,
      showSelectModal: false,
      showCreateModal: false,
      showCreateTagModal: false,
      keyword: '',
      selectedTags: [],
      newTagName:'',
      tagDescription: '',
      postTitle: '',
      postContent: '',
      postTags: [],
      postImages: [], // 存储上传的图片文件
      imagePreviews: [], // 存储图片预览的URL
      uploading: false,
      maxImageSize: 5 * 1024 * 1024, // 5MB
      maxTotalSize: 20 * 1024 * 1024, // 20MB
      maxImageCount: 9, // 最多9张图片
      postFiles: [], // 存储上传的文件
      filePreviews: [], // 存储文件预览的URL
      maxFileSize: 20 * 1024 * 1024, // 20MB
      maxFileCount: 10,
      forumPostsTags:{},
      forumLiked:{},
      forumPostsAttachments:{},
      forumPostsFiles: {},
      tagCount: 8,
      hotTagOptions: [],
      myTagOptions: [],
      token: localStorage.getItem('token')

    }
  },



  // 在组件的 beforeUnmount 钩子中调用
  beforeUnmount() {
    // 清理所有帖子的图片预览URL，避免内存泄漏
    this.cleanupAllPostImagePreviews();
  },

// 清理所有帖子的图片预览URL


  mounted() {

    // 检查 localStorage 中是否有 current 值，如果有则使用，否则默认为 1
    const savedCurrent = localStorage.getItem('current');
    const initialCurrent = savedCurrent ? parseInt(savedCurrent) : 1;
    this.fetchForumPosts(initialCurrent, this.size);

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

    async getPostFiles(postId){
      try{
        const response = await request.get(`/api/forum/attachments/post/${postId}`);
        if(response.code === 200 && response.data !== null){
          // 过滤出JSON文件
          const files = response.data.filter(attachment =>
              attachment.fileType === 'application/json' ||
              attachment.fileName?.endsWith('.json')
          );

          if(files.length > 0){
            return files.map(file => ({
              id: file.id,
              name: file.fileName,
              fileName: file.fileName,
              size: file.fileSize,
              fileSize: file.fileSize,
              url: import.meta.env.VITE_API_BASE_URL + file.fileUrl,
              type: file.fileType
            }));
          }
        }
        return [];
      }catch ( error){
        console.error('获取帖子文件失败:', error)
        return [];
      }
    },
    /*
        downloadFile(file) {
          if (!file.url) {
            console.error('文件URL不存在');
            return;
          }

          // 创建临时a标签下载
          const link = document.createElement('a');
          link.href = file.url;
          link.download = file.name || file.fileName || 'download.json';
          document.body.appendChild(link);
          link.click();
          document.body.removeChild(link);

          // 或者使用fetch方式下载（如果需要处理认证）
          // this.downloadFileWithFetch(file);
        },

        // 如果URL不是绝对路径，转换为绝对路径
        getFileUrl(url) {
          if (!url) return '';
          if (url.startsWith('http')) return url;
          return import.meta.env.VITE_API_BASE_URL + url;
        },*/
    async downloadFile  (attachmentId,fileName) {
      try {
        const response = await request({
          method: 'GET',
          url: `/api/forum/attachment/download/${attachmentId}`,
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
    },

    getAvatar(avatar){
      return import.meta.env.VITE_API_BASE_URL + avatar
    },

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

    goToUserPosts(userId) {
      if(localStorage.getItem('userCurrent')){
        localStorage.removeItem('userCurrent')
      }
      if(localStorage.getItem('myCurrent')){
        localStorage.removeItem('myCurrent')
      }
      localStorage.setItem('current', this.current)
      this.$router.push(`/user/${userId}/posts`);
    },

    goToPostDetail(postId) {
      localStorage.setItem('current', this.current)
      this.$router.push(`/post/${postId}`);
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

    // 获取帖子图片预览
    getPostImagePreview(attachment) {
      if (!attachment) return '';

      // 如果是Blob对象，创建预览URL
      if (attachment instanceof Blob || attachment instanceof File) {
        return URL.createObjectURL(attachment);
      }

      // 如果已经有预览URL，直接返回
      if (attachment.previewUrl) {
        return attachment.previewUrl;
      }

      // 如果有后端返回的URL，返回后端URL
      if (attachment.url) {
        return attachment.url;
      }

      return '';
    },

// 预览帖子图片
    previewPostImage(postId, imageIndex) {
      const attachments = this.forumPostsAttachments[postId];
      if (!attachments || attachments.length === 0) return;

      // 限制只显示前3张图片
      const displayIndex = Math.min(imageIndex, 2);
      const attachment = attachments[displayIndex];
      const imageUrl = this.getPostImagePreview(attachment);

      if (!imageUrl) return;

      // 创建全屏预览模态框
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

      // 关闭按钮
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

      // 图片信息和导航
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

      // 上一张按钮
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

      // 下一张按钮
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

      // 图片计数
      const countText = document.createElement('span');
      countText.textContent = `图片 ${displayIndex + 1} / ${attachments.length}`;

      // 点击背景关闭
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
          tagNames:[]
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
          this.forumPostsAttachments[post.id] = await this.getPostAttachments(post.id)
          this.forumPostsFiles[post.id] = await this.getPostFiles(post.id)
          //if(this.forumPostsAttachments[post.id])
        }
        this.myTagOptions = await this.getCreatedTags()
        this.hotTagOptions = await this.getHotTags(this.tagCount)
      } catch (error) {
        console.error('获取帖子列表失败:', error)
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

    async getCreatedTags(){
      try{

        const response = await request.get('/api/forum/tags');
        if(response.code === 200){
          return response.data;
        }
      }catch ( error){
        console.error('获取创建的tag失败:', error)
        return ["未知tag"];
      }
    },

    async getHotTags(count){
      try{

        const myParams = {
          limit:count
        }

        const response = await request.get('/api/forum/tags/hot',{params:myParams});
        if(response.code === 200){
          return response.data;
        }
      }catch ( error){
        console.error('获取创建的tag失败:', error)
        return ["未知tag"];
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

    async getPostAttachments(postId){
      try{
        const response = await request.get(`/api/forum/attachments/post/${postId}`);
        if(response.code === 200 && response.data !== null){

          const attachments = [];
          for(const attachment of response.data){
            attachments.push(attachment.id)
            //attachments.push(import.meta.env.VITE_API_BASE_URL+attachment.fileUrl)
          }

          const attachmentsFile = [];

          for(const attachmentId of attachments){

            const getFile = await this.getPostAttachmentsById(attachmentId)
            attachmentsFile.push(getFile)

          }


          if(attachments.length > 0){
            return attachmentsFile;
          }else{
            //console.log(postId+':附件获取失败')
            return null;
          }


        }else{
          // console.log(postId+':帖子无附件')
          return null;
        }

      }catch ( error){
        console.error('获取帖子附件失败:', error)
        return null;
      }
    },

    async getPostAttachmentsById(attachmentId){
      try{
        // console.log("开始获取附件")
        //`/api/forum/attachment/download/${attachmentId}`
        const response = await request({
          method: 'GET',
          url: `/api/forum/attachment/download/${attachmentId}`,
          responseType: 'blob'
        })
        // console.log("获取到响应")
        if(response.data!== null ){
          return response.data;//直接返回的是文件
        }else{
          return null;
        }
      }catch ( error){
        console.error('获取附件失败:', error)
      }
    },

    goToSearchPage(tag){
      const query = [tag]
      localStorage.setItem('current',this.current)
      this.$router.push({

        name: 'SearchResult',
        path: '/search',
        query: {
          tags: query
        }
      })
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

    addTag(label, value) {
      this.myTagOptions.push({ label: label, value: value });
    },

    openCreateTagModal(){
      this.showCreateTagModal = true;
    },

    closeCreateTagModal(){
      this.showCreateTagModal = false;
    },

    // 点击"确定"按钮后执行
    searchPosts() {
      console.log("keyword:"+this.keyword)
      console.log("tags:"+this.selectedTags)
      // 跳转到搜索结果页面，携带搜索参数
      this.$router.push({

        name: 'SearchResult',
        path: '/search',
        query: {
          keyword: this.keyword,
          tags: this.selectedTags.length > 0 ? this.selectedTags : []
        }
      })
      this.closeSelectModal()
    },

    async saveAndClose_Tag(){
      const myTag = {
        tagName: this.newTagName,
        description: this.tagDescription,
      }
      try{
        const response = await request.post('/api/forum/tag',myTag)
        if(response.code===200){
          alert('创建成功')
          this.addTag(this.newTagName,this.newTagName)
          this.closeMyModal()
        }
      }catch ( error){
        console.error('创建tag失败:', error)
      }
    },

    // 打开模态框的方法（比如绑定到一个按钮的 @click 事件上）
    openMyModal() {
      this.showCreateModal = true; // 打开开关
      // 打开时，可以在这里初始化一些数据
    },


    triggerImageUpload() {
      // 检查图片数量限制
      if (this.postImages.length >= this.maxImageCount) {
        alert(`最多只能上传 ${this.maxImageCount} 张图片`);
        return;
      }

      this.$refs.imageInput.click();
    },

    // 处理文件上传
    async handleFileUpload(event) {
      const files = Array.from(event.target.files);

      if (files.length === 0) return;

      // 检查总文件数量
      const totalCount = this.postFiles.length + files.length;
      if (totalCount > this.maxFileCount) {
        alert(`最多只能上传 ${this.maxFileCount} 个文件`);
        return;
      }

      // 检查文件大小和类型 - 只允许 JSON
      const validFiles = [];
      const errors = [];

      for (const file of files) {
        // 检查文件类型 - 只允许 JSON
        const allowedTypes = ['application/json'];
        const allowedExtensions = ['.json'];

        // 检查文件扩展名
        const fileExtension = file.name.toLowerCase().slice(file.name.lastIndexOf('.'));

        if (!allowedTypes.includes(file.type) && !allowedExtensions.includes(fileExtension)) {
          errors.push(`${file.name} 类型不支持，仅支持 JSON 文件`);
          continue;
        }

        // 检查文件大小
        if (file.size > this.maxFileSize) {
          errors.push(`${file.name} 超过 20MB 限制`);
          continue;
        }

        validFiles.push(file);
      }

      // 显示错误信息
      if (errors.length > 0) {
        alert(errors.join('\n'));
      }

      if (validFiles.length === 0) return;

      // 计算总大小
      const newTotalSize = this.postFiles.reduce((sum, file) => sum + file.size, 0) +
          validFiles.reduce((sum, file) => sum + file.size, 0);

      if (newTotalSize > this.maxTotalSize) {
        alert(`总大小不能超过 50MB`);
        return;
      }

      // 添加有效文件
      for (const file of validFiles) {
        const fileInfo = {
          file: file,
          //preview: URL.createObjectURL(file),
          name: file.name,
          size: file.size,
          type: file.type
        };

        this.postFiles.push(fileInfo);
      }

      console.log('已添加 JSON 文件:', validFiles.map(f => f.name));
      console.log("文件数量："+this.postFiles.length)

      // 清空 input 的值，以便可以再次选择相同的文件
      event.target.value = '';
      this.$forceUpdate();
    },

    // 处理图片上传
    async handleImageUpload(event) {
      const files = Array.from(event.target.files);

      if (files.length === 0) return;

      // 检查总图片数量
      const totalCount = this.postImages.length + files.length;
      if (totalCount > this.maxImageCount) {
        alert(`最多只能上传 ${this.maxImageCount} 张图片`);
        return;
      }

      // 检查文件大小和类型
      const validFiles = [];
      const errors = [];

      for (const file of files) {
        // 检查文件类型
        if (!file.type.startsWith('image/')) {
          errors.push(`${file.name} 不是图片文件`);
          continue;
        }

        // 检查文件大小
        if (file.size > this.maxImageSize) {
          errors.push(`${file.name} 超过 5MB 限制`);
          continue;
        }

        validFiles.push(file);
      }

      // 显示错误信息
      if (errors.length > 0) {
        alert(errors.join('\n'));
      }

      if (validFiles.length === 0) return;

      // 计算总大小
      const newTotalSize = this.postImages.reduce((sum, img) => sum + img.size, 0) +
          validFiles.reduce((sum, img) => sum + img.size, 0);

      if (newTotalSize > this.maxTotalSize) {
        alert(`总大小不能超过 20MB`);
        return;
      }

      // 开始上传
      this.uploading = true;

      try {
        for (const file of validFiles) {
          // 创建预览URL
          const previewUrl = URL.createObjectURL(file);

          // 将文件和预览信息存储起来
          const imageInfo = {
            file: file,
            previewUrl: previewUrl, // 本地预览URL
            name: file.name,
            size: file.size,
            type: file.type
          };

          this.postImages.push(imageInfo);
          this.imagePreviews.push(previewUrl);
        }

        console.log('已添加图片:', validFiles.map(f => f.name));
      } catch (error) {
        console.error('图片上传失败:', error);
        //alert('部分图片上传失败，请重试');
      } finally {
        this.uploading = false;

        // 清空input的值，以便可以再次选择相同的文件
        event.target.value = '';

      }
    },

    // 获取图片预览URL
    getImagePreview(image) {
      // 如果有预览URL，直接返回
      if (image.previewUrl) return image.previewUrl;

      // 如果是旧的数据格式（直接是File对象），创建预览URL
      if (image instanceof File) {
        return URL.createObjectURL(image);
      }

      // 如果有后端返回的URL，返回后端URL
      if (image.url) return image.url;

      return '';
    },

    // 添加一个方法：查看大图预览
    previewLargeImage(imageIndex) {
      const imageUrl = this.getImagePreview(this.postImages[imageIndex]);

      // 创建全屏预览模态框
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

      // 关闭按钮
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

      // 图片信息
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
  `;
      infoDiv.textContent = `${this.postImages[imageIndex].name} (${this.formatFileSize(this.postImages[imageIndex])})`;

      // 点击背景关闭
      const closeModal = () => {
        document.body.removeChild(previewModal);
      };

      previewModal.onclick = (e) => {
        if (e.target === previewModal) {
          closeModal();
        }
      };

      closeBtn.onclick = closeModal;

      previewModal.appendChild(img);
      previewModal.appendChild(closeBtn);
      previewModal.appendChild(infoDiv);
      document.body.appendChild(previewModal);
    },

    // 移除图片
    removeImage(index) {
      // 释放预览URL避免内存泄漏
      if (this.postImages[index]?.previewUrl) {
        URL.revokeObjectURL(this.postImages[index].previewUrl);
      }

      // 从预览数组中移除
      if (this.imagePreviews[index]) {
        this.imagePreviews.splice(index, 1);
      }

      // 从文件数组中移除
      this.postImages.splice(index, 1);
    },

    // 清理图片预览URL的方法
    cleanupImagePreviews() {
      // 释放所有预览URL
      this.postImages.forEach(image => {
        if (image.previewUrl) {
          URL.revokeObjectURL(image.previewUrl);
        }
      });

      // 清空数组
      this.imagePreviews = [];
    },

    // 截短文件名
    truncateFileName(filename) {
      if (filename.length <= 15) return filename;
      return filename.substring(0, 12) + '...';
    },

    // 格式化文件大小
    formatFileSize(bytes) {
      if (bytes === 0) return '0 B';
      const k = 1024;
      const sizes = ['B', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return parseFloat((bytes / Math.pow(k, i)).toFixed(1)) + ' ' + sizes[i];
    },

    // 在 data() 中添加
    postFiles: [], // 存储上传的文件
    filePreviews: [], // 存储文件预览的URL
    uploading: false, // 上传状态
    maxFileSize: 20 * 1024 * 1024, // 20MB
    maxTotalSize: 50 * 1024 * 1024, // 50MB
    maxFileCount: 10, // 最多10个文件

// 在 methods 中添加
// 触发文件上传
    triggerFileUpload() {
      if (this.postFiles.length >= this.maxFileCount) {
        alert(`最多只能上传 ${this.maxFileCount} 个文件`);
        return;
      }

      this.$refs.fileInput.click();
    },

    // 新增方法：上传文件到单独的接口
    async uploadFiles(postId) {
      if (this.postFiles.length === 0) return;

      console.log("开始上传 JSON 文件，数量:", this.postFiles.length);
      this.uploading = true;

      try {
        // 假设文件上传接口为: POST /api/forum/attachment/upload/{postId}
        // 或者根据实际接口调整
        const formData = new FormData();
        for (const fileInfo of this.postFiles) {
          formData.append('files', fileInfo.file);
        }
        const uploadUrl = `/api/forum/attachments/${postId}`;

        try{
          const response = await request.post(uploadUrl, formData, {
            headers: {
              'Content-Type': 'multipart/form-data'
            }
          });
        }catch ( error){
          console.error('文件上传过程中出错:', error);
        }

        console.log('所有文件上传完成');

      } catch (error) {
        console.error('文件上传过程中出错:', error);
        alert('帖子发布成功，但部分文件上传失败');
      } finally {
        this.uploading = false;
      }
    },



// 移除文件
    removeFile(index) {
      this.postFiles.splice(index, 1);
    },


// 清理文件预览URL的方法
    cleanupFilePreviews() {
      // 清空数组
      this.filePreviews = [];
    },


    // 关闭模态框的方法
    closeMyModal() {
      this.showCreateModal = false; // 关闭开关
      // 关闭时，可以在这里重置数据（可选）

    },

    // 点击"确定"按钮后执行的方法
    async saveAndClose() {
      const UID = localStorage.getItem('userId')

      const data = {
        userId: UID,
        title: this.postTitle,
        content: this.postContent,
        postType: this.postImages.length > 0 ? 'IMAGE' : 'TEXT',
        tags: this.postTags,
      }

      console.log("发布数据:", data)
      console.log("图片数量:", this.postImages.length)

      try {
        // 1. 先发布帖子
        console.log("正在发布帖子...")
        const response = await request.post('/api/forum/post', data)
        console.log("帖子发布响应:", response)
        if(response.code !== 200){
          console.error("发布帖子失败:", response.data)
        }

        // 检查响应格式，获取帖子ID
        let postId = null

        // 根据API实际响应格式调整
        if (response && response.code === 200) {
          // 假设响应格式为 { code: 200, data: { id: 123 } }
          if (response.data && response.data.id) {
            postId = response.data.id
          }
        }

        if (!postId) {
          console.error("无法获取帖子ID", response)
          // 尝试从响应结构中的其他位置获取ID
          if (response.data) {
            console.error("响应数据详情:", response.data)
          }
          throw new Error("发布帖子失败：未返回帖子ID")
        }

        console.log("帖子发布成功，ID:", postId)

        // 2. 如果有图片，上传图片
        if (this.postImages.length > 0) {
          console.log("开始上传图片，数量:", this.postImages.length)
          this.uploading = true

          try {
            // 创建FormData对象
            const formData = new FormData()

            // 方法1：使用相同的参数名（大多数API支持这种方式）
            this.postImages.forEach((image, index) => {
              const file = image.file || image
              if (file) {
                // 使用相同的参数名"files"添加多个文件
                // 后端会收到一个名为"files"的文件数组
                formData.append('files', file)

                // 或者如果后端需要特定格式，可以这样：
                // formData.append(`files[${index}]`, file)
              }
            })

            console.log("FormData创建完成，准备上传...")

            // 构建URL，postId作为路径参数
            const uploadUrl = `/api/forum/attachments/${postId}`
            console.log("上传URL:", uploadUrl)

            // 检查FormData内容（调试用）
            console.log("FormData中包含的字段:")
            for (let pair of formData.entries()) {
              console.log(pair[0] + ': ', pair[1])
            }

            // 发送请求
            const imageResponse = await request.post(uploadUrl, formData, {
              headers: {
                'Content-Type': 'multipart/form-data'
              }
            })

            if (imageResponse.code !== 200) {
              console.error("图片上传失败:", imageResponse.data)
            }

            if (imageResponse && imageResponse.code === 200) {
              console.log('所有图片上传成功')
            } else {
              console.warn('图片上传可能存在问题:', imageResponse)
            }

          } catch (uploadError) {
            console.error('图片上传失败:', uploadError)
            console.error('上传错误详情:', uploadError.response || uploadError.message)

            if (uploadError.response) {
              console.error('上传响应数据:', uploadError.response.data)
              console.error('上传响应状态:', uploadError.response.status)
            }

            // 图片上传失败，但帖子已发布，所以不阻止整个流程
            alert('帖子发布成功，但部分图片上传失败')
          } finally {
            this.uploading = false
          }
        }

        if(this.postFiles.length>0){
          await this.uploadFiles(postId)
        }

        this.current = 1

        // 3. 发布成功后重新加载帖子列表
        await this.fetchForumPosts(this.current, this.size)

        // 4. 显示成功提示
        //alert('发布成功！')

      } catch (error) {
        console.error('发布失败:', error)
        console.error('错误详情:', error.response || error.message)

        if (error.response) {
          console.error('响应数据:', error.response.data)
          console.error('响应状态:', error.response.status)
        }

        //alert('发布失败，请重试')
        return // 失败时提前返回
      } finally {
        // 5. 清理数据
        this.cleanupImagePreviews()

        // 重置表单数据
        this.postTitle = ''
        this.postContent = ''
        this.postTags = []
        this.postImages = []
        this.newTagName = ''
        this.tagDescription = ''
        this.imagePreviews = []

        // 关闭模态框
        this.closeMyModal()
      }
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

/* 响应式调整 */
@media (max-width: 768px) {
  .post-images-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 0.375rem;
  }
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
  max-height: 90vh; /* 限制最大高度为视口的90% */
  overflow: hidden; /* 外层容器保持隐藏溢出 */
  display: flex;
  flex-direction: column; /* 使用弹性布局便于控制 */
}

.modal-header {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.5rem;
  flex-shrink: 0; /* 防止头部被压缩 */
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
  overflow-y: auto; /* 内容区域可以滚动 */
  flex: 1; /* 占据剩余空间 */
  max-height: calc(90vh - 80px); /* 计算剩余高度（减去头部高度） */
}

/* 可以进一步优化滚动条样式 */
.modal-body::-webkit-scrollbar {
  width: 8px;
}

.modal-body::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 4px;
}

.modal-body::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 4px;
}

.modal-body::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  min-height: 0; /* 防止弹性盒子溢出 */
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

.add-tag-btn {
  padding: 0.5rem 0.75rem;
  border: 1px solid #93c5fd; /* 淡蓝色边框 */
  background: #dbeafe;        /* 淡蓝色背景 */
  color: #2563eb;             /* 蓝色文字 */
  border-radius: 0.5rem;
  cursor: pointer;
  font-size: 0.875rem;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.add-tag-btn:hover {
  background: #bfdbfe;        /* 悬停时稍微深一点的淡蓝色 */
  border-color: #60a5fa;
  transform: translateY(-1px);
}

/* 图片上传区域样式 */
.image-upload-section {
  margin: 1rem 0;
  max-height: none; /* 移除可能的高度限制 */
}

.image-upload-area {
  border: 2px dashed #cbd5e1;
  border-radius: 0.75rem;
  padding: 2rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 1rem;
  background-color: #f8fafc;
  min-height: 120px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.image-upload-area:hover {
  border-color: #2563eb;
  background-color: #f0f9ff;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.upload-icon {
  width: 2.5rem;
  height: 2.5rem;
  color: #94a3b8;
}

.upload-text {
  font-weight: 500;
  color: #475569;
  font-size: 1rem;
}

.upload-hint {
  font-size: 0.75rem;
  color: #94a3b8;
}

.upload-count {
  display: flex;
  align-items: center;
  gap: 1rem;
  color: #475569;
}

.add-more-btn {
  padding: 0.375rem 0.75rem;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 0.375rem;
  cursor: pointer;
  font-size: 0.75rem;
  transition: all 0.2s ease;
}

.add-more-btn:hover {
  background: #1d4ed8;
  transform: translateY(-1px);
}

/* 图片预览网格 */
.image-preview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 0.75rem;
  margin: 1rem 0;
  max-height: 200px; /* 限制图片预览区域高度 */
  overflow-y: auto;
}

.image-preview-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.image-preview {
  position: relative;
  width: 100%;
  aspect-ratio: 4/3;
  border-radius: 0.5rem;
  overflow: hidden;
  background-color: #f1f5f9;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.preview-image:hover {
  transform: scale(1.05);
}

.remove-image-btn {
  position: absolute;
  top: 0.25rem;
  right: 0.25rem;
  width: 1.5rem;
  height: 1.5rem;
  background: rgba(239, 68, 68, 0.9);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  opacity: 0;
}

.image-preview:hover .remove-image-btn {
  opacity: 1;
}

.remove-image-btn:hover {
  background: rgba(220, 38, 38, 1);
  transform: scale(1.1);
}

.remove-icon {
  width: 0.875rem;
  height: 0.875rem;
  color: white;
}

.image-name {
  font-size: 0.75rem;
  color: #475569;
  text-overflow: ellipsis;
  overflow: hidden;
  white-space: nowrap;
  text-align: center;
}

.image-size {
  font-size: 0.75rem;
  color: #94a3b8;
  text-align: center;
}

/* 文件上传区域样式 */
.file-upload-section {
  margin: 1rem 0;
  max-height: none;
}

.file-upload-area {
  border: 2px dashed #cbd5e1;
  border-radius: 0.75rem;
  padding: 2rem;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 1rem;
  background-color: #f8fafc;
  min-height: 120px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.file-upload-area:hover {
  border-color: #2563eb;
  background-color: #f0f9ff;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
}

.upload-icon {
  width: 2.5rem;
  height: 2.5rem;
  color: #94a3b8;
}

.upload-text {
  font-weight: 500;
  color: #475569;
  font-size: 1rem;
}

.upload-hint {
  font-size: 0.75rem;
  color: #94a3b8;
}

.upload-count {
  display: flex;
  align-items: center;
  gap: 1rem;
  color: #475569;
}

.add-more-btn {
  padding: 0.375rem 0.75rem;
  background: #2563eb;
  color: white;
  border: none;
  border-radius: 0.375rem;
  cursor: pointer;
  font-size: 0.75rem;
  transition: all 0.2s ease;
}

.add-more-btn:hover {
  background: #1d4ed8;
  transform: translateY(-1px);
}

/* 文件预览网格 */
.file-preview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 0.75rem;
  margin: 1rem 0;
  max-height: 200px;
  overflow-y: auto;
}

.file-preview-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.file-preview {
  position: relative;
  width: 100%;
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.75rem;
  background-color: #f1f5f9;
  border-radius: 0.5rem;
  transition: all 0.2s ease;
}

.file-preview:hover {
  background-color: #e2e8f0;
}

.file-icon {
  width: 2rem;
  height: 2rem;
  color: #4f46e5;
  flex-shrink: 0;
}

.file-type-icon {
  width: 100%;
  height: 100%;
}

.file-info {
  flex: 1;
  min-width: 0;
}

.file-name {
  font-size: 0.875rem;
  color: #475569;
  text-overflow: ellipsis;
  overflow: hidden;
  white-space: nowrap;
}

.file-size {
  font-size: 0.75rem;
  color: #94a3b8;
}

.remove-file-btn {
  width: 1.5rem;
  height: 1.5rem;
  background: none;
  border: none;
  color: #94a3b8;
  cursor: pointer;
  border-radius: 0.25rem;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.remove-file-btn:hover {
  background: #f87171;
  color: white;
  transform: scale(1.1);
}

.remove-icon {
  width: 1rem;
  height: 1rem;
}

/* 上传状态 */
.upload-status {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0.5rem 0;
  color: #2563eb;
}

.loading-spinner-small {
  width: 1rem;
  height: 1rem;
  border: 2px solid #e0e7ff;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 上传提示 */
.upload-tips {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 0.75rem;
  padding: 0.75rem;
  background-color: #f0f9ff;
  border-radius: 0.5rem;
  font-size: 0.75rem;
  color: #0369a1;
  border-left: 3px solid #0ea5e9;
}

.tip-icon {
  width: 1rem;
  height: 1rem;
  flex-shrink: 0;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .file-preview-grid {
    grid-template-columns: 1fr;
    max-height: 250px;
  }
}


/* 上传状态 */
.upload-status {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0.5rem 0;
  color: #2563eb;
}

.loading-spinner-small {
  width: 1rem;
  height: 1rem;
  border: 2px solid #e0e7ff;
  border-top-color: #2563eb;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 上传提示 */
.upload-tips {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 0.75rem;
  padding: 0.75rem;
  background-color: #f0f9ff;
  border-radius: 0.5rem;
  font-size: 0.75rem;
  color: #0369a1;
  border-left: 3px solid #0ea5e9;
}

.tip-icon {
  width: 1rem;
  height: 1rem;
  flex-shrink: 0;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .modal-content {
    max-height: 85vh; /* 移动端使用稍小的高度 */
  }

  .modal-body {
    max-height: calc(85vh - 80px);
  }

  .image-preview-grid {
    grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
    max-height: 180px;
  }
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

.tooltip-container {
  position: relative;
  display: inline-block;
}

.tooltip-text {
  visibility: hidden;
  width: 200px;
  background-color: rgba(51, 51, 51, 0.9);  /* 使用半透明背景 */
  color: #fff;
  text-align: center;
  border-radius: 6px;
  padding: 8px;
  position: absolute;
  z-index: 1;
  bottom: 125%;
  left: 50%;
  transform: translateX(-50%);
  opacity: 0;
  transition: opacity 0.3s, visibility 0.3s;
  font-size: 14px;
  white-space: normal;
  word-wrap: break-word;
}

.tooltip-container:hover .tooltip-text {
  visibility: visible;
  opacity: 1;
}

/* 修改箭头的透明度 */
.tooltip-text::after {
  content: "";
  position: absolute;
  top: 100%;
  left: 50%;
  margin-left: -5px;
  border-width: 5px;
  border-style: solid;
  border-color: rgba(51, 51, 51, 0.9) transparent transparent transparent;  /* 箭头也使用半透明 */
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

/* 帖子文件附件预览区域 */
.post-files-preview {
  margin: 1rem 0;
  padding: 0.75rem;
  background-color: #f8fafc;
  border-radius: 0.75rem;
  border: 1px solid #e2e8f0;
}

.post-files-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.post-file-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.5rem 0.75rem;
  background: white;
  border-radius: 0.5rem;
  border: 1px solid #e2e8f0;
  transition: all 0.2s ease;
  cursor: default;
}

.post-file-item:hover {
  background-color: #f1f5f9;
  border-color: #cbd5e1;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.file-icon-wrapper {
  flex-shrink: 0;
  width: 2rem;
  height: 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
  border-radius: 0.375rem;
}

.file-icon {
  width: 1.25rem;
  height: 1.25rem;
  color: #4f46e5;
}

.file-info {
  flex: 1;
  min-width: 0;
}

.file-name {
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
  margin-bottom: 0.125rem;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.file-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
}

.file-size {
  font-size: 0.75rem;
  color: #6b7280;
}

.download-btn {
  background: none;
  border: none;
  padding: 0.25rem;
  border-radius: 0.25rem;
  cursor: pointer;
  color: #6b7280;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.download-btn:hover {
  color: #2563eb;
  background-color: #e0e7ff;
}

.download-icon {
  width: 1rem;
  height: 1rem;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .post-files-preview {
    padding: 0.5rem;
  }

  .post-file-item {
    padding: 0.375rem 0.5rem;
  }

  .file-icon-wrapper {
    width: 1.75rem;
    height: 1.75rem;
  }

  .file-icon {
    width: 1rem;
    height: 1rem;
  }
}
</style>