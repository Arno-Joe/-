<!-- src/views/MyPostsPage.vue -->
<template>
  <div class="my-posts-page">
    <div class="posts-container">
      <!-- 页面头部 -->
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">我的帖子</h1>
          <div class="header-actions">
            <button class="btn-back" @click="goBack">← 返回</button>
            <button class="btn-publish" @click="openCreateModal">发布新帖</button>

            <div class="user-info" v-if="!loading">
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
                  <p class="author-name">{{ userInfo.username || '我' }}</p>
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

            <!-- 删除帖子图标（静态） -->
            <div class="delete-icon-container"
                 @click="handleDeletePost(post.id)"
            >
              <svg xmlns="http://www.w3.org/2000/svg" class="delete-icon" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M9 2a1 1 0 00-.894.553L7.382 4H4a1 1 0 000 2v10a2 2 0 002 2h8a2 2 0 002-2V6a1 1 0 100-2h-3.382l-.724-1.447A1 1 0 0011 2H9zM7 8a1 1 0 012 0v6a1 1 0 11-2 0V8zm5-1a1 1 0 00-1 1v6a1 1 0 102 0V8a1 1 0 00-1-1z" clip-rule="evenodd" />
              </svg>
            </div>

            <!-- 更新帖子图标 -->
            <div class="update-icon-container"
                 @click="handleUpdatePost(post)"
            >
              <svg xmlns="http://www.w3.org/2000/svg" class="update-icon" viewBox="0 0 20 20" fill="currentColor">
                <path d="M5.433 13.917l1.262-3.155A4 4 0 017.58 9.42l6.92-6.918a2.121 2.121 0 013 3l-6.92 6.918c-.383.383-.84.685-1.343.886l-3.154 1.262a.5.5 0 01-.65-.65z" />
                <path d="M3.5 5.75a.75.75 0 01.75-.75h.5a.75.75 0 01.75.75v.5a.75.75 0 01-.75.75h-.5a.75.75 0 01-.75-.75v-.5z" />
              </svg>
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
        <p>你还没有发布过帖子</p>
        <button class="btn-publish-empty" @click="openCreateModal">发布第一篇帖子</button>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>加载中...</p>
      </div>
    </div>

    <!-- 发布新帖模态框（复用PostPage的模态框） -->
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
          <form class="edit-form">
            <!-- 标题 -->
            <div class="form-group">
              <label class="form-label">你的标题</label>
              <input
                  type="text"
                  class="form-input"
                  v-model="postTitle"
                  placeholder="请输入标题"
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

    <!-- 更新帖子 -->

    <div
        class="modal-overlay"
        v-if="showUpdateModal"
        @click="closeUpdateModal"
    >
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3 class="modal-title">编辑帖子</h3>
          <button class="modal-close-btn" @click="closeUpdateModal">×</button>
        </div>
        <div class="modal-body">
          <form class="edit-form">
            <!-- 标题 -->
            <div class="form-group">
              <label class="form-label">你的标题</label>
              <input
                  type="text"
                  class="form-input"
                  v-model="postedTitle"
                  placeholder="请输入标题"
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
                    v-model="postedTags"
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
                    v-model="postedTags"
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
                  v-model="postedContent"
                  placeholder="试试输入点什么"
                  rows="3"
              ></textarea>
            </div>

            <!-- 修改更新模态框中的图片上传部分 -->
            <div class="image-upload-section">
              <label class="form-label">帖子图片</label>

              <!-- 图片上传按钮 -->
              <div class="image-upload-area" @click="triggerImageUploadForUpdate">
                <div class="upload-placeholder" v-if="postedImages.length === 0">
                  <svg xmlns="http://www.w3.org/2000/svg" class="upload-icon" viewBox="0 0 20 20" fill="currentColor">
                    <path fill-rule="evenodd" d="M4 3a2 2 0 00-2 2v10a2 2 0 002 2h12a2 2 0 002-2V5a2 2 0 00-2-2H4zm12 12H4l4-8 3 6 2-4 3 6z" clip-rule="evenodd" />
                  </svg>
                  <span class="upload-text">点击上传图片</span>
                  <span class="upload-hint">支持 JPG、PNG 格式，单张不超过 5MB</span>
                </div>
                <div class="upload-count" v-else>
                  <span>已上传 {{ postedImages.length }} 张图片</span>
                  <button type="button" class="add-more-btn" @click.stop="triggerImageUploadForUpdate">
                    继续添加
                  </button>
                </div>
              </div>

              <!-- 图片预览区 -->
              <div class="image-preview-grid" v-if="postedImages.length > 0">
                <div
                    v-for="(image, index) in postedImages"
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
                        @click="removeImageForUpdate(index)"
                    >
                      <svg xmlns="http://www.w3.org/2000/svg" class="remove-icon" viewBox="0 0 20 20" fill="currentColor">
                        <path fill-rule="evenodd" d="M9 2a1 1 0 00-.894.553L7.382 4H4a1 1 0 000 2v10a2 2 0 002 2h8a2 2 0 002-2V6a1 1 0 100-2h-3.382l-.724-1.447A1 1 0 0011 2H9zM7 8a1 1 0 012 0v6a1 1 0 11-2 0V8zm5-1a1 1 0 00-1 1v6a1 1 0 102 0V8a1 1 0 00-1-1z" clip-rule="evenodd" />
                      </svg>
                    </button>
                    <span v-if="image.isExisting" class="existing-badge">已存在</span>
                  </div>
                  <div class="image-name" :title="image.name">
                    {{ truncateFileName(image.name) }}
                  </div>
                  <div class="image-size">
                    {{ formatFileSize(image.size) }}
                  </div>
                </div>
              </div>


              <!-- 按钮组 -->
              <div class="form-actions">
                <button type="button" class="btn-cancel" @click="closeUpdateModal">取消</button>
                <button type="button" class="btn-save" @click="handlePostedUpdate(updatingPost)">保存</button>
              </div>
            </div>
          </form>
        </div>
      </div>
    </div>



    <!-- 创建标签模态框 -->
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
          <form class="edit-form">
            <!-- 标题 -->
            <div class="form-group">
              <label class="form-label">tag名字</label>
              <input
                  type="text"
                  class="form-input"
                  v-model="newTagName"
                  placeholder="请输入标签名称"
              />
            </div>

            <div class="form-group">
              <label class="form-label">描述tag</label>
              <textarea
                  class="form-textarea"
                  v-model="tagDescription"
                  placeholder="请输入标签描述"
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
  </div>
</template>

<script>
import request from '../utils/request'
import {ElMessage} from "element-plus";

export default {
  name: 'MyPostsPage',

  data() {
    return {
      posts: [],
      userInfo: {},
      current: 1,
      size: 5,
      total: 0,
      pages: 0,
      loading: false,
      postTags: [],
      forumLiked: {},
      forumPostsAttachments: {},
      showCreateModal: false,
      showCreateTagModal: false,
      showUpdateModal: false,
      postTitle: '',
      postContent: '',
      postTagsForm: [], // 注意：这里重命名了，避免与上面的postTags冲突
      postImages: [], // 存储上传的图片文件
      updatingPost: null,
      postedTitle: '',
      postedContent: '',
      postedTags: [],
      postedImages: [],
      originalImageIds: [],
      imagePreviews: [], // 存储图片预览的URL
      uploading: false,
      maxImageSize: 5 * 1024 * 1024, // 5MB
      maxTotalSize: 20 * 1024 * 1024, // 20MB
      maxImageCount: 9, // 最多9张图片
      newTagName: '',
      tagDescription: '',
      hotTagOptions: [],
      myTagOptions: [],
      tagCount: 8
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
    const savedCurrent = localStorage.getItem('myCurrent');
    const initialCurrent = savedCurrent ? parseInt(savedCurrent) : 1;
    this.fetchMyPosts(initialCurrent);
  },

  methods: {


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
    getAvatar(avatar) {
      if (!avatar) return '';
      return import.meta.env.VITE_API_BASE_URL + avatar;
    },

    goBack() {
      localStorage.removeItem('myCurrent');
      this.$router.push({name:'postPage'});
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
      localStorage.setItem('myCurrent', this.current)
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
      localStorage.setItem('myCurrent', this.current)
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

    // 获取我的帖子
    async fetchMyPosts(initialCurrent) {
      const userId = localStorage.getItem('userId');
      if (!userId) {
        console.error('用户未登录');
        this.$router.push('/login');
        return;
      }

      this.loading = true;

      try {
        await this.fetchUserInfo(userId);



        const params = {
          current: initialCurrent,
          size: this.size,
          userId: userId,
          keyword: '',
          postType: '',
          sortField: '',
          sortOrder: '',
          tagNames: []
        };

        const response = await request.get("/api/forum/posts", { params: params });

        if (response.code === 200) {
          this.posts = response.data.records || [];
          this.total = response.data.total || 0;
          this.current = response.data.current || 1;
          this.pages = response.data.pages || 0;

          // 获取标签和热门标签
          this.myTagOptions = await this.getCreatedTags();
          this.hotTagOptions = await this.getHotTags(this.tagCount);

          // 获取每个帖子的标签、点赞状态和附件
          for (const post of this.posts) {
            this.postTags[post.id] = await this.getPostTags(post.id);
            this.forumLiked[post.id] = await this.checkPostLike(post.id);
            this.forumPostsAttachments[post.id] = await this.getPostAttachments(post.id);
            //this.forumPostsFiles[post.id] = await this.getPostFiles(post.id)
          }
        }
      } catch (error) {
        console.error('获取我的帖子失败:', error);
        this.posts = [];
        this.total = 0;
        this.pages = 0;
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
        await this.fetchMyPosts();
      } catch (error) {
        console.error('点赞失败:', error);
      }
    },

    // 分页处理
    handlePageChange(page) {
      if (page < 1 || page > this.pages) return;
      this.current = page;
      this.fetchMyPosts(this.current);
    },

    handlePagePrevious() {
      if (this.current > 1) {
        this.current = this.current - 1;
        this.fetchMyPosts(this.current);
      }
    },

    handlePageNext() {
      if (this.current < this.pages) {
        this.current = this.current + 1;
        this.fetchMyPosts(this.current);
      }
    },

    openUpdateModal() {
      this.showUpdateModal = true;
    },

    // 清理更新模态框中的预览URL
    cleanupUpdateImagePreviews() {
      this.postedImages.forEach(image => {
        if (image.previewUrl) {
          URL.revokeObjectURL(image.previewUrl);
        }
      });
    },

// 修改closeUpdateModal方法
    closeUpdateModal() {
      this.showUpdateModal = false;
      this.cleanupUpdateImagePreviews();
      this.updatingPost=null;
      this.postedImages = [];
      this.postedTitle = '';
      this.postedContent = '';
      this.postedTags = [];
      this.postIdToUpdate = null;
      this.originalImageIds = [];
      this.imagesToDelete = [];
    },

    async handlePostedUpdate(post) {

      try{

        const postId = post.id
        const update = {
          id: postId,
          title: this.postedTitle,
          content: this.postedContent,
          tags: this.postedTags
        };


        if (this.postedImages.length > 0) {
          try{
            console.log("forumPostsAttachments:"+this.forumPostsAttachments[postId])


            try{
              if(this.forumPostsAttachments[postId]){
                for (const attachment of this.forumPostsAttachments[postId]) {
                  const uploadUrl = `/api/forum/attachment/${attachment.id}`
                  const imageResponse = await request.delete(uploadUrl)
                }
              }
            }catch ( error){
              console.error("删除图片失败:", error)
            }



            console.log("开始上传图片，数量:", this.postedImages.length)
            this.uploading = true

            try {
              const formData = new FormData()
              this.postedImages.forEach((image, index) => {
                const file = image.file || image
                if (file) {
                  formData.append('files', file)
                }
              })

              console.log("FormData创建完成，准备上传...")
              const uploadUrl = `/api/forum/attachments/${postId}`
              console.log("上传URL:", uploadUrl)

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
              alert('帖子发布成功，但部分图片上传失败')
            } finally {
              this.uploading = false
            }

          }catch (error){
            console.error('图片删除失败:', error);
          }

        }

        const response = await request.put('/api/forum/post', update);
        if(response.code === 200){
          this.closeUpdateModal()
          await this.fetchMyPosts(this.current)
        }
      }catch ( error){
        console.error('帖子更新失败:', error);
      }
    },

    // 打开创建帖子模态框
    openCreateModal() {
      this.showCreateModal = true;
    },

    // 关闭创建帖子模态框
    closeMyModal() {
      this.showCreateModal = false;
      // 重置表单数据
      this.postTitle = '';
      this.postContent = '';
      this.postTagsForm = [];
      this.postImages = [];
      this.imagePreviews = [];
      this.cleanupImagePreviews();
    },

    // 打开创建标签模态框
    openCreateTagModal() {
      this.showCreateTagModal = true;
    },

    // 关闭创建标签模态框
    closeCreateTagModal() {
      this.showCreateTagModal = false;
      this.newTagName = '';
      this.tagDescription = '';
    },

    // 图片上传相关方法（复用PostPage的方法）
    triggerImageUpload() {
      if (this.postImages.length >= this.maxImageCount) {
        alert(`最多只能上传 ${this.maxImageCount} 张图片`);
        return;
      }
      this.$refs.imageInput.click();
    },

    async handleImageUpload(event) {
      const files = Array.from(event.target.files);
      if (files.length === 0) return;

      const totalCount = this.postImages.length + files.length;
      if (totalCount > this.maxImageCount) {
        alert(`最多只能上传 ${this.maxImageCount} 张图片`);
        return;
      }

      const validFiles = [];
      const errors = [];

      for (const file of files) {
        if (!file.type.startsWith('image/')) {
          errors.push(`${file.name} 不是图片文件`);
          continue;
        }

        if (file.size > this.maxImageSize) {
          errors.push(`${file.name} 超过 5MB 限制`);
          continue;
        }

        validFiles.push(file);
      }

      if (errors.length > 0) {
        alert(errors.join('\n'));
      }

      if (validFiles.length === 0) return;

      const newTotalSize = this.postImages.reduce((sum, img) => sum + img.size, 0) +
          validFiles.reduce((sum, img) => sum + img.size, 0);

      if (newTotalSize > this.maxTotalSize) {
        alert(`总大小不能超过 20MB`);
        return;
      }

      this.uploading = true;

      try {
        for (const file of validFiles) {
          const previewUrl = URL.createObjectURL(file);
          const imageInfo = {
            file: file,
            previewUrl: previewUrl,
            name: file.name,
            size: file.size,
            type: file.type
          };

          this.postImages.push(imageInfo);
          this.imagePreviews.push(previewUrl);
        }
      } catch (error) {
        console.error('图片上传失败:', error);
        alert('部分图片上传失败，请重试');
      } finally {
        this.uploading = false;
        event.target.value = '';
      }
    },

    // 获取图片预览URL
    getImagePreview(image) {
      if (image.previewUrl) return image.previewUrl;
      if (image instanceof File) return URL.createObjectURL(image);
      if (image.url) return image.url;
      return '';
    },

    // 查看大图预览
    previewLargeImage(imageIndex) {
      const imageUrl = this.getImagePreview(this.postImages[imageIndex]);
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
      `;
      infoDiv.textContent = `${this.postImages[imageIndex].name} (${this.formatFileSize(this.postImages[imageIndex])})`;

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
      if (this.postImages[index]?.previewUrl) {
        URL.revokeObjectURL(this.postImages[index].previewUrl);
      }

      if (this.imagePreviews[index]) {
        this.imagePreviews.splice(index, 1);
      }

      this.postImages.splice(index, 1);
    },

    // 清理图片预览URL的方法
    cleanupImagePreviews() {
      this.postImages.forEach(image => {
        if (image.previewUrl) {
          URL.revokeObjectURL(image.previewUrl);
        }
      });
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


    // 为更新模态框触发图片上传
    triggerImageUploadForUpdate() {
      if (this.postedImages.length >= this.maxImageCount) {
        alert(`最多只能上传 ${this.maxImageCount} 张图片`);
        return;
      }

      // 创建临时的文件输入元素
      const input = document.createElement('input');
      input.type = 'file';
      input.accept = 'image/*';
      input.multiple = true;
      input.style.display = 'none';

      input.onchange = (event) => {
        this.handleImageUploadForUpdate(event);
        document.body.removeChild(input);
      };

      document.body.appendChild(input);
      input.click();
    },

// 处理更新模态框的图片上传
    async handleImageUploadForUpdate(event) {
      const files = Array.from(event.target.files);
      if (files.length === 0) return;

      const totalCount = this.postedImages.length + files.length;
      if (totalCount > this.maxImageCount) {
        alert(`最多只能上传 ${this.maxImageCount} 张图片`);
        return;
      }

      const validFiles = [];
      const errors = [];

      for (const file of files) {
        if (!file.type.startsWith('image/')) {
          errors.push(`${file.name} 不是图片文件`);
          continue;
        }

        if (file.size > this.maxImageSize) {
          errors.push(`${file.name} 超过 5MB 限制`);
          continue;
        }

        validFiles.push(file);
      }

      if (errors.length > 0) {
        alert(errors.join('\n'));
      }

      if (validFiles.length === 0) return;

      const newTotalSize = this.postedImages.reduce((sum, img) => sum + img.size, 0) +
          validFiles.reduce((sum, img) => sum + img.size, 0);

      if (newTotalSize > this.maxTotalSize) {
        alert(`总大小不能超过 20MB`);
        return;
      }

      this.uploading = true;

      try {
        for (const file of validFiles) {
          const previewUrl = URL.createObjectURL(file);
          const imageInfo = {
            file: file,
            previewUrl: previewUrl,
            name: file.name,
            size: file.size,
            type: file.type,
            isExisting: false, // 标记为新上传的图片
            id: null // 新图片没有ID
          };

          this.postedImages.push(imageInfo);
        }
      } catch (error) {
        console.error('图片上传失败:', error);
        alert('部分图片上传失败，请重试');
      } finally {
        this.uploading = false;
      }
    },

// 移除更新模态框中的图片
    removeImageForUpdate(index) {
      const image = this.postedImages[index];

      // 清理预览URL
      if (image.previewUrl) {
        URL.revokeObjectURL(image.previewUrl);
      }

      // 如果是已有图片，需要记录要删除的图片ID
      if (image.isExisting && image.id) {
        if (!this.imagesToDelete) {
          this.imagesToDelete = [];
        }
        this.imagesToDelete.push(image.id);
      }

      this.postedImages.splice(index, 1);
    },

    // 获取创建的标签
    async getCreatedTags() {
      try {
        const response = await request.get('/api/forum/tags');
        if (response.code === 200) {
          return response.data;
        }
      } catch (error) {
        console.error('获取创建的tag失败:', error);
      }
      return [];
    },

    // 获取热门标签
    async getHotTags(count) {
      try {
        const myParams = { limit: count }
        const response = await request.get('/api/forum/tags/hot', { params: myParams });
        if (response.code === 200) {
          return response.data;
        }
      } catch (error) {
        console.error('获取热门tag失败:', error);
      }
      return [];
    },

    // 保存标签
    async saveAndClose_Tag() {
      const myTag = {
        tagName: this.newTagName,
        description: this.tagDescription,
      }
      try {
        const response = await request.post('/api/forum/tag', myTag)
        if (response.code === 200) {
          alert('创建成功')
          // 刷新标签列表
          this.myTagOptions = await this.getCreatedTags()
          this.closeCreateTagModal()
        }
      } catch (error) {
        console.error('创建tag失败:', error)
      }
    },

    // 保存帖子
    async saveAndClose() {
      const UID = localStorage.getItem('userId')
      const data = {
        userId: UID,
        title: this.postTitle,
        content: this.postContent,
        postType: this.postImages.length > 0 ? 'IMAGE' : 'TEXT',
        tags: this.postTagsForm,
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

        let postId = null
        if (response && response.code === 200) {
          if (response.data && response.data.id) {
            postId = response.data.id
          }
        }

        if (!postId) {
          console.error("无法获取帖子ID", response)
          throw new Error("发布帖子失败：未返回帖子ID")
        }

        console.log("帖子发布成功，ID:", postId)

        // 2. 如果有图片，上传图片
        if (this.postImages.length > 0) {
          console.log("开始上传图片，数量:", this.postImages.length)
          this.uploading = true

          try {
            const formData = new FormData()
            this.postImages.forEach((image, index) => {
              const file = image.file || image
              if (file) {
                formData.append('files', file)
              }
            })

            console.log("FormData创建完成，准备上传...")
            const uploadUrl = `/api/forum/attachments/${postId}`
            console.log("上传URL:", uploadUrl)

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
            alert('帖子发布成功，但部分图片上传失败')
          } finally {
            this.uploading = false
          }
        }

        // 3. 发布成功后重新加载帖子列表
        await this.fetchMyPosts(this.current)

        // 4. 显示成功提示
        alert('发布成功！')

      } catch (error) {
        console.error('发布失败:', error)
        alert('发布失败，请重试')
        return
      } finally {
        // 5. 清理数据
        this.cleanupImagePreviews()

        // 重置表单数据
        this.postTitle = ''
        this.postContent = ''
        this.postTagsForm = []
        this.postImages = []
        this.newTagName = ''
        this.tagDescription = ''
        this.imagePreviews = []

        // 关闭模态框
        this.closeMyModal()
      }


    },

    async handlePostUpdate() {
      if (!this.postIdToUpdate) return;

      const updateData = {
        id: this.postIdToUpdate,
        title: this.postedTitle,
        content: this.postedContent,
        tags: this.postedTags
      };

      try {
        // 1. 先删除标记要删除的已有图片
        if (this.imagesToDelete && this.imagesToDelete.length > 0) {
          for (const imageId of this.imagesToDelete) {
            try {
              await request.delete(`/api/forum/attachment/${imageId}`);
            } catch (error) {
              console.error(`删除图片 ${imageId} 失败:`, error);
            }
          }
        }

        // 2. 更新帖子信息
        const response = await request.put('/api/forum/post', updateData);

        if (response.code !== 200) {
          throw new Error('更新帖子失败');
        }

        // 3. 上传新图片
        const newImages = this.postedImages.filter(img => !img.isExisting);
        if (newImages.length > 0) {
          const formData = new FormData();
          newImages.forEach((image, index) => {
            const file = image.file;
            if (file) {
              formData.append('files', file);
            }
          });

          const uploadUrl = `/api/forum/attachments/${this.postIdToUpdate}`;
          await request.post(uploadUrl, formData, {
            headers: {
              'Content-Type': 'multipart/form-data'
            }
          });
        }

        alert('更新成功');
        this.closeUpdateModal();
        await this.fetchMyPosts(this.current);

      } catch (error) {
        console.error('更新帖子失败:', error);
        alert('更新失败，请重试');
      }
    },

    async handleDeletePost(postId){
      try{
        const response = await request.delete(`/api/forum/post/${postId}`)
        if (response.code === 200) {
          alert('删除成功')
          await this.fetchMyPosts(this.current)
        }
      }catch (error){
        console.error('删除帖子失败:', error)
      }
    },

    // 获取帖子附件
    async getPostedAttachments(postId) {
      try {
        const response = await request.get(`/api/forum/attachments/post/${postId}`);
        if (response.code === 200 && response.data !== null) {
          const attachments = [];

          for (const attachment of response.data) {
            // 获取文件的二进制数据
            const fileBlob = await this.getPostAttachmentsById(attachment.id);
            if (fileBlob) {
              // 创建预览URL
              const previewUrl = URL.createObjectURL(fileBlob);

              // 创建一个File对象，保持与上传时一致的数据结构
              const file = new File(
                  [fileBlob],
                  `existing_image_${attachment.id}.${this.getFileExtension(attachment.fileName)}`,
                  { type: fileBlob.type }
              );

              attachments.push({
                id: attachment.id,
                file: file,  // File对象，与上传时的结构一致
                previewUrl: previewUrl,
                name: attachment.fileName || `attachment_${attachment.id}`,
                size: fileBlob.size,
                type: fileBlob.type,
                isExisting: true  // 标记为已有图片
              });
            }
          }

          if (attachments.length > 0) {
            return attachments;
          }
        }
        console.log(postId + ': 帖子无附件');
        return [];
      } catch (error) {
        console.error('获取帖子附件失败:', error);
        return [];
      }
    },

// 辅助方法：根据文件名获取文件扩展名
    getFileExtension(filename) {
      if (!filename) return 'jpg';
      const parts = filename.split('.');
      return parts.length > 1 ? parts.pop() : 'jpg';
    },



    async handleUpdatePost(post) {
      const postId =post.id
      if (post) {
        // 重置更新相关的数据
        this.updatingPost= post;
        this.postedTitle = post.title;
        this.postedContent = post.content;
        this.postedImages = []; // 清空已有图片
        this.originalImageIds = []; // 存储原始图片ID，用于后续更新时删除

        try {
          // 获取帖子标签
          const tags = await this.getPostTags(postId);
          this.postedTags = tags.map(tag => tag.tagName);

          // 获取帖子图片
          const attachments = await this.getPostedAttachments(postId);

          if (attachments.length > 0) {
            // 记录原始图片ID
            this.originalImageIds = attachments.map(att => att.id);

            // 转换为与新建时相同的结构
            attachments.forEach(attachment => {
              // 创建与新建帖子时一致的图片对象
              const imageInfo = {
                file: attachment.file, // 使用获取到的File对象
                previewUrl: attachment.previewUrl,
                name: attachment.name,
                size: attachment.size,
                type: attachment.type,
                isExisting: true, // 标记为已有图片
                id: attachment.id // 保存原始ID，用于后续识别
              };

              this.postedImages.push(imageInfo);
            });
          }

          this.postIdToUpdate = postId; // 保存要更新的帖子ID
          this.openUpdateModal();
        } catch (error) {
          console.error('获取帖子详情失败:', error);
          alert('获取帖子信息失败');
        }
      }
    },

  }
}
</script>

<style scoped>
/* 页面整体样式 - 保持动画效果 */
.my-posts-page {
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

/* 发布按钮 */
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

.user-info {
  font-size: 14px;
  opacity: 0.9;
}

/* 空状态发布按钮 */
.btn-publish-empty {
  margin-top: 20px;
  padding: 12px 24px;
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  color: white;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s ease;
}

.btn-publish-empty:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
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
  position: relative;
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

/* 更新图标容器 */
.update-icon-container {
  margin-left: 10px; /* 与前面元素的间距 */
  display: flex;
  align-items: center;
  padding: 4px 8px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.update-icon {
  width: 1.25rem;
  height: 1.25rem;
  color: #9ca3af;
  transition: color 0.2s ease;
}

.update-icon-container:hover .update-icon {
  color: #f59e0b; /* 橙色，表示编辑/更新 */
}

/* 删除图标容器 */
.delete-icon-container {
  margin-left: auto;
  display: flex;
  align-items: center;
  padding: 4px 8px;
  border-radius: 4px;
  cursor: default;
}

.delete-icon {
  width: 1.25rem;
  height: 1.25rem;
  color: #9ca3af;
  transition: color 0.2s ease;
}

.delete-icon:hover {
  color: #dc2626;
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

/* 模态框样式（复用PostPage的样式） */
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
  max-height: 90vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.modal-header {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.5rem;
  flex-shrink: 0;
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
  overflow-y: auto;
  flex: 1;
  max-height: calc(90vh - 80px);
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  min-height: 0;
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
  border: 1px solid #93c5fd;
  background: #dbeafe;
  color: #2563eb;
  border-radius: 0.5rem;
  cursor: pointer;
  font-size: 0.875rem;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.add-tag-btn:hover {
  background: #bfdbfe;
  border-color: #60a5fa;
  transform: translateY(-1px);
}

/* 图片上传区域样式 */
.image-upload-section {
  margin: 1rem 0;
  max-height: none;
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
  max-height: 200px;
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

.existing-badge {
  position: absolute;
  top: 0.25rem;
  left: 0.25rem;
  background: rgba(37, 99, 235, 0.9);
  color: white;
  font-size: 0.6rem;
  padding: 0.1rem 0.3rem;
  border-radius: 0.2rem;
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
  background-color: rgba(51, 51, 51, 0.9);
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

.tooltip-text::after {
  content: "";
  position: absolute;
  top: 100%;
  left: 50%;
  margin-left: -5px;
  border-width: 5px;
  border-style: solid;
  border-color: rgba(51, 51, 51, 0.9) transparent transparent transparent;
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
  .my-posts-page {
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
    flex-wrap: wrap;
  }

  .delete-icon-container {
    margin-left: 0;
    margin-top: 10px;
    width: 100%;
    justify-content: flex-end;
  }

  .post-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .post-tags {
    width: 100%;
  }

  .modal-content {
    max-height: 85vh;
  }

  .modal-body {
    max-height: calc(85vh - 80px);
  }

  .image-preview-grid {
    grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
    max-height: 180px;
  }
}
</style>