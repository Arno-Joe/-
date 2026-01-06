<!-- src/views/PostDetailPage.vue -->
<template>
  <div class="post-detail-page">
    <div class="detail-container">
      <!-- 返回按钮 -->
      <div class="back-nav">
        <button class="btn-back" @click="goBackToForum">
          <svg xmlns="http://www.w3.org/2000/svg" class="back-icon" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M9.707 16.707a1 1 0 01-1.414 0l-6-6a1 1 0 010-1.414l6-6a1 1 0 011.414 1.414L5.414 9H17a1 1 0 110 2H5.414l4.293 4.293a1 1 0 010 1.414z" clip-rule="evenodd" />
          </svg>
          返回论坛
        </button>
        <button class="btn-back" @click="goBackToLastPage">
          返回上页
        </button>
      </div>

      <!-- 帖子详情卡片 -->
      <div class="post-detail-card" v-if="post">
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
              <p class="publish-time">{{ formatTime(post.createTime) }}</p>
            </div>
          </div>
        </div>

        <!-- 帖子标题 -->
        <h1 class="post-detail-title">{{ post.title }}</h1>

        <!-- 帖子内容（完整） -->
        <div class="post-detail-content">
          {{ post.content }}
        </div>

        <div class="post-images-section" v-if="postAttachments && postAttachments.length > 0">
          <h3 class="images-title">图片 ({{ postAttachments.length }})</h3>
          <div class="post-images-grid-detail">
            <div
                v-for="(attachment, index) in postAttachments"
                :key="index"
                class="post-image-item-detail"
                @click="previewPostImage(index)"
            >
              <img
                  :src="getImagePreview(attachment)"
                  alt="帖子图片"
                  class="post-image-thumbnail-detail"
              />
            </div>
          </div>
        </div>

        <!-- 帖子标签 -->
        <div class="post-tags" v-if="postTags && postTags.length > 0">
          <span
              v-for="tag in postTags"
              :key="tag"
              class="post-category"
          >
            {{ tag }}
          </span>
        </div>

        <!-- 帖子互动区 -->
        <div class="post-interaction-detail">
          <button
              :class="{ 'interact-btn-liked': isLiked, 'interact-btn-unliked': !isLiked }"
              @click="handlePostLike"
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

      <!-- 评论区域 -->
      <div class="comments-section" v-if="post">
        <!-- 评论标题 -->
        <div class="comments-header">
          <h3 class="comments-title">
            评论
            <span class="comments-count">({{ comments.length }})</span>
          </h3>
        </div>

        <!-- 发布评论框 -->
        <div class="comment-form">
          <div class="form-group">
            <textarea
                class="comment-textarea"
                v-model="newComment"
                placeholder="写下你的评论..."
                rows="3"
            ></textarea>
          </div>
          <div class="form-actions">
            <button
                type="button"
                class="btn-cancel"
                @click="cancelComment"
                :disabled="!newComment.trim()"
            >
              取消
            </button>
            <button
                type="submit"
                class="btn-save"
                @click="submitComment"
                :disabled="!newComment.trim()"
            >
              发布评论
            </button>
          </div>
        </div>

        <!-- 评论列表 -->
        <div class="comments-list" v-if="comments.length > 0">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <div class="comment-header">
              <img
                  :src="comment.avatar || 'https://picsum.photos/200/200?random=' + comment.id"
                  alt="评论者头像"
                  class="comment-avatar"
              >
              <div class="comment-author-info">
                <span class="comment-author">{{ comment.username }}</span>
                <span class="comment-time">{{ formatTime(comment.updateTime) }}</span>
              </div>
            </div>
            <div class="comment-content">
              {{ comment.content }}
            </div>
            <div class="comment-actions">
              <button class="comment-action-btn" @click="replyToComment(comment)">
                <svg xmlns="http://www.w3.org/2000/svg" class="action-icon" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M18 5v8a2 2 0 01-2 2h-5l-5 4v-4H4a2 2 0 01-2-2V5a2 2 0 012-2h12a2 2 0 012 2zM7 8H5v2h2V8zm2 0h2v2H9V8zm6 0h-2v2h2V8z" clip-rule="evenodd" />
                </svg>
                回复
              </button>
              <button
                  class="comment-action-btn"
                  :class="{ 'liked': comment.isLiked }"
                  @click="likeComment(comment)"
              >
                <svg xmlns="http://www.w3.org/2000/svg" class="action-icon" viewBox="0 0 20 20" fill="currentColor">
                  <path d="M9.653 16.915l-.005-.003-.019-.01a20.759 20.759 0 01-1.162-.682 22.045 22.045 0 01-2.582-1.9C4.045 12.733 2 10.352 2 7.5a4.5 4.5 0 018-2.828A4.5 4.5 0 0118 7.5c0 2.852-2.044 5.233-3.885 6.82a22.049 22.049 0 01-3.744 2.582l-.019.01-.005.003h-.002a.739.739 0 01-.69.001l-.002-.001z" />
                </svg>
                {{ comment.likeCount }}
              </button>
            </div>

            <!-- 回复列表 -->
            <div class="replies-list" v-if="comment.replies && comment.replies.length > 0">
              <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                <div class="reply-header">
                  <img
                      :src="reply.avatar || 'https://picsum.photos/200/200?random=' + reply.id"
                      alt="回复者头像"
                      class="reply-avatar"
                  >
                  <div class="reply-author-info">
                    <span class="reply-author">{{ reply.username }}</span>
                    <span class="reply-time">{{ formatTime(reply.createTime) }}</span>
                  </div>
                </div>
                <div class="reply-content">
                  <span class="reply-to">{{ reply.replyTo }}</span> {{ reply.content }}
                </div>
                <div class="reply-actions">
                  <button
                      class="comment-action-btn"
                      :class="{ 'liked': reply.isLiked }"
                      @click="likeReply(reply)"
                  >
                    <svg xmlns="http://www.w3.org/2000/svg" class="action-icon" viewBox="0 0 20 20" fill="currentColor">
                      <path d="M9.653 16.915l-.005-.003-.019-.01a20.759 20.759 0 01-1.162-.682 22.045 22.045 0 01-2.582-1.9C4.045 12.733 2 10.352 2 7.5a4.5 4.5 0 018-2.828A4.5 4.5 0 0118 7.5c0 2.852-2.044 5.233-3.885 6.82a22.049 22.049 0 01-3.744 2.582l-.019.01-.005.003h-.002a.739.739 0 01-.69.001l-.002-.001z" />
                    </svg>
                    {{ reply.likeCount }}
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 无评论状态 -->
        <div v-else class="empty-comments">
          <div class="empty-icon">💬</div>
          <h3>暂无评论</h3>
          <p>快来发表第一条评论吧</p>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <p>加载中...</p>
      </div>

      <!-- 错误状态 -->
      <div v-if="error" class="error-state">
        <div class="error-icon">❌</div>
        <h3>加载失败</h3>
        <p>{{ error }}</p>
        <button class="btn-retry" @click="fetchPostDetail">重试</button>
      </div>
    </div>
  </div>
</template>

<script>
import request from '../utils/request'

export default {
  name: 'PostDetailPage',

  data() {
    return {
      post: null,
      postTags: [],
      postAttachments: [],
      comments: [],
      isLiked: false,
      newComment: '',
      loading: true,
      error: null,
      replyTo: null, // 正在回复的评论
      replyContent: '',
      parentId:0,
      replyToUserId: 0
    }
  },

  beforeUnmount() {
    this.cleanupAttachments();
  },

  mounted() {
    this.fetchPostDetail()
    // 模拟增加浏览量
   // this.incrementViewCount()
  },

  methods: {
    // 获取帖子详情
    async fetchPostDetail() {
      this.loading = true
      this.error = null

      const postId = this.$route.params.id

      if (!postId) {
        this.error = '帖子ID不存在'
        this.loading = false
        return
      }

      try {

        const response = await request.get(`/api/forum/post/${postId}`)
        this.post = response.data


        await this.fetchPostAttachments(postId)


        this.postTags = response.data.tags
        this.commentCount = response.data.commentCount

        const isLiked = {
            targetId: postId,
            targetType: "POST"
        }

         const likeResponse = await request.get('/api/forum/like/check', {params:
           isLiked
         })
         this.isLiked = likeResponse.data


        await this.fetchComments()


        this.loading = false
      } catch (error) {
        console.error('获取帖子详情失败:', error)
        this.error = '加载帖子详情失败，请稍后重试'
        this.loading = false
      }
    },

    // 获取帖子附件
    async fetchPostAttachments(postId) {
      try {
        const response = await request.get(`/api/forum/attachments/post/${postId}`);
        if (response.code === 200 && response.data !== null) {
          const attachments = [];
          for (const attachment of response.data) {
            attachments.push(attachment.id);
          }

          const attachmentsWithPreview = [];
          for (const attachmentId of attachments) {
            const fileBlob = await this.getAttachmentById(attachmentId);

            if (fileBlob instanceof Blob) {
              // 创建预览URL
              const previewUrl = URL.createObjectURL(fileBlob);

              attachmentsWithPreview.push({
                id: attachmentId,
                file: fileBlob,
                previewUrl: previewUrl,
                name: `attachment_${attachmentId}`,
                size: fileBlob.size
              });
            }
          }

          this.postAttachments = attachmentsWithPreview;
        } else {
          console.log(postId + ':帖子无附件');
          this.postAttachments = [];
        }
      } catch (error) {
        console.error('获取帖子附件失败:', error);
        this.postAttachments = [];
      }
    },

// 根据ID获取附件
    async getAttachmentById(attachmentId) {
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


    // 获取图片预览
    getImagePreview(attachment) {
      if (!attachment) return '';

      if (attachment.previewUrl) {
        return attachment.previewUrl;
      }

      if (attachment instanceof Blob || attachment instanceof File) {
        return URL.createObjectURL(attachment);
      }

      if (attachment.url) {
        return attachment.url;
      }

      return '';
    },

// 预览帖子图片
    previewPostImage(imageIndex) {
      const attachments = this.postAttachments;
      if (!attachments || attachments.length === 0) return;

      const attachment = attachments[imageIndex];
      const imageUrl = this.getImagePreview(attachment);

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
        const prevIndex = (imageIndex - 1 + attachments.length) % attachments.length;
        img.src = this.getImagePreview(attachments[prevIndex]);
        imageIndex = prevIndex; // 更新当前索引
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
        const nextIndex = (imageIndex + 1) % attachments.length;
        img.src = this.getImagePreview(attachments[nextIndex]);
        imageIndex = nextIndex; // 更新当前索引
      };

      // 图片计数
      const countText = document.createElement('span');
      countText.textContent = `图片 ${imageIndex + 1} / ${attachments.length}`;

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

// 清理预览URL
    cleanupAttachments() {
      this.postAttachments.forEach(attachment => {
        if (attachment.previewUrl) {
          URL.revokeObjectURL(attachment.previewUrl);
        }
      });
      this.postAttachments = [];
    },

    // 增加浏览量（模拟）
    /*
    async incrementViewCount() {
      try {

        // await request.post(`/api/forum/posts/${this.post.id}/view`)
        console.log('浏览量增加')
      } catch (error) {
        console.error('增加浏览量失败:', error)
      }
    },*/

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

    // 返回论坛
    goBackToForum() {
      this.$router.push('/post-page')
    },

    goBackToLastPage(){
      this.$router.go(-1);
    },

    // 点赞帖子
    async handlePostLike() {
      if (!this.post) return

      const UID=localStorage.getItem('userId')
      try{


        const like = {
          targetId: this.post.id,
          userId: UID,
          targetType: "POST",
        }


        const response = await request.post("/api/forum/like", like);
       // await this.fetchPostDetail()
       const  postId = this.post.id
        const isLiked = {
          targetId: postId,
          targetType: "POST"
        }
        const likeResponse = await request.get('/api/forum/like/check', {params:
          isLiked
        })
        this.isLiked = likeResponse.data
        this.post.likeCount += this.isLiked ? 1 : -1


      }catch ( error){

        console.error('点赞失败:', error)

      }
    },

    // 提交评论
    async submitComment() {
      if (!this.newComment.trim()) return

      try {
        const UID = localStorage.getItem('userId')
        const USRname = localStorage.getItem('username')
        const commentData = {
          postId: this.post.id,
          userId: UID,
          content: this.newComment,
          parentId: this.parentId ? this.parentId : null,
          replyToUserId: this.replyToUserId ? this.replyToUserId : null
        }

        const response = await request.post('/api/forum/comment', commentData);

        // 模拟添加评论
        /*
        const newComment = {
          id: response.data.id,
          userId: UID || 'current-user',
          username: USRname,
          content: this.newComment,
          createTime: response.data.updateTime,
          likeCount: response.data.likeCount,
          isLiked: false,
          replies: []
        }

        if (this.replyTo) {
          // 如果是回复评论
          const comment = this.comments.find(c => c.id === this.replyTo.id)
          if (comment) {
            if (!comment.replies) comment.replies = []
            comment.replies.push({
              ...newComment,
              id: response.data.id,
              replyTo: comment.username
            })
          }
          this.replyTo = null
        } else {
          // 如果是新评论
          this.comments.unshift(newComment)
          this.post.commentCount += 1
        }*/

        console.log('发布评论:', commentData)
        this.newComment = ''

        await  this.fetchComments()
        // }
      } catch (error) {
        console.error('发布评论失败:', error)
        alert('发布评论失败，请重试')
      }
    },

    // 取消评论
    cancelComment() {
      this.newComment = ''
      this.replyTo = null
    },

    // 回复评论
    replyToComment(comment) {
      this.parentId = comment.id
      this.replyToUserId = comment.userId
      this.replyTo = comment
      this.newComment = `@${comment.username} `
      // 滚动到评论框
      this.$nextTick(() => {
        const textarea = document.querySelector('.comment-textarea')
        if (textarea) {
          textarea.focus()
          textarea.scrollIntoView({ behavior: 'smooth', block: 'center' })
        }
      })
    },

    async checkLiked(targetId){
      try{
        const isLiked = {
          targetId: targetId,
          targetType: "COMMENT"
        }

        const likeResponse = await request.get('/api/forum/like/check', {params:
          isLiked
        })
        return likeResponse.data
      }catch( error){
        console.error('获取点赞信息失败:', error)
      }
    },

    // 点赞评论
    async likeComment(comment) {
      const UID = localStorage.getItem('userId')
      try {
        const like = {
          targetId: comment.id,
          userId: UID,
          targetType: "COMMENT",
        }
        const response = await request.post("/api/forum/like", like);
        const responseLiked = await this.checkLiked(comment.id)
        comment.isLiked = responseLiked

        console.log(`${comment.isLiked ? '点赞' : '取消点赞'}评论:`, comment.id)
        await this.fetchComments()
      } catch (error) {
        console.error('点赞评论失败:', error)
        comment.isLiked = !comment.isLiked
        comment.likeCount += comment.isLiked ? -1 : 1
      }
    },

    // 点赞回复
    async  likeReply(reply) {
      const UID = localStorage.getItem('userId')
      try {
        const like = {
          targetId: reply.id,
          userId: UID,
          targetType: "COMMENT",
        }
        const response = await request.post("/api/forum/like", like);
        const responseLiked = await this.checkLiked(reply.id)
        reply.isLiked = responseLiked

        await this.fetchComments()
      } catch (error) {
        console.error('点赞评论失败:', error)
        reply.isLiked = !reply.isLiked
        reply.likeCount += reply.isLiked ? -1 : 1
      }
    },

    // 获取评论列表（独立函数，方便刷新）
    async fetchComments() {
      const postId = this.$route.params.id
      try{
        const response = await request.get(`/api/forum/comments/post/${postId}`)
        this.comments = response.data
        for (const comment of this.comments) {
          comment.isLiked = await this.checkLiked(comment.id)
          for (const reply of comment.replies) {
            reply.isLiked = await this.checkLiked(reply.id)
          }
        }
      }catch ( error){
        console.error('获取评论列表失败:', error)
      }

      console.log('获取评论列表')
    }
  },

  watch: {
    // 监听路由变化，当帖子ID变化时重新加载
    '$route.params.id': {
      handler() {
        this.cleanupAttachments();
        this.fetchPostDetail()
      }
    }
  }
}
</script>

<style scoped>
.post-detail-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #e0e7ff 0%, #dbeafe 100%);
  padding: 20px;
  padding-top: 4rem;
}

.detail-container {
  max-width: 800px;
  margin: 0 auto;
}

/* 返回导航 */
.back-nav {
  margin-bottom: 20px;
  display: flex;
  gap: 10px; /* 添加按钮之间的间距 */
  align-items: center; /* 垂直居中对齐 */
}

.btn-back {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.9);
  color: #2563eb;
  border: 1px solid #dbeafe;
  border-radius: 10px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
  font-weight: 500;
  width: 140px; /* 固定宽度 */
  justify-content: center; /* 按钮内部内容居中 */
}

.btn-back:hover {
  background: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.15);
}

.back-icon {
  width: 18px;
  height: 18px;
}

/* 帖子详情卡片 */
.post-detail-card {
  background: white;
  border-radius: 20px;
  padding: 30px;
  margin-bottom: 20px;
  border: 1px solid #dbeafe;
  box-shadow: 0 20px 40px rgba(37, 99, 235, 0.1);
}

/* 帖子头部（复用原有样式） */
.post-header {
  margin-bottom: 20px;
}

.post-author {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-avatar {
  width: 3rem;
  height: 3rem;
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
  font-size: 1.125rem;
  text-decoration: none;
  transition: color 0.2s ease;
}

.author-name:hover {
  color: #2563eb;
}

.publish-time {
  font-size: 0.875rem;
  color: #6b7280;
  margin: 4px 0 0 0;
}

/* 帖子标题 */
.post-detail-title {
  font-size: 1.75rem;
  font-weight: 700;
  color: #111827;
  margin: 0 0 1.5rem 0;
  line-height: 1.3;
}

/* 帖子内容 */
.post-detail-content {
  color: #374151;
  margin: 0 0 1.5rem 0;
  line-height: 1.8;
  font-size: 1.125rem;
  white-space: pre-wrap; /* 保留换行 */
}


/* 帖子图片展示区域 */
.post-images-section {
  margin: 1.5rem 0;
  padding-top: 1.5rem;
  border-top: 1px solid #e2e8f0;
}

.images-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #111827;
  margin: 0 0 1rem 0;
}

.post-images-grid-detail {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 1rem;
  max-width: 100%;
}

.post-image-item-detail {
  position: relative;
  cursor: pointer;
  border-radius: 0.75rem;
  overflow: hidden;
  aspect-ratio: 4/3;
  background-color: #f1f5f9;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.post-image-item-detail:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
}

.post-image-thumbnail-detail {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.post-image-item-detail:hover .post-image-thumbnail-detail {
  transform: scale(1.05);
}

/* 响应式调整 */
@media (max-width: 768px) {
  .post-images-grid-detail {
    grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
    gap: 0.75rem;
  }

  .images-title {
    font-size: 1.125rem;
  }
}

@media (max-width: 480px) {
  .post-images-grid-detail {
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
    gap: 0.5rem;
  }
}

/* 帖子标签 */
.post-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 20px;
}

.post-category {
  padding: 0.5rem 1rem;
  background-color: #e0e7ff;
  font-size: 0.875rem;
  color: #4f46e5;
  border-radius: 9999px;
  font-weight: 500;
}

/* 帖子互动区（详情页样式） */
.post-interaction-detail {
  display: flex;
  align-items: center;
  gap: 2rem;
  color: #6b7280;
  padding-top: 20px;
  border-top: 1px solid #e2e8f0;
}

.interact-btn,
.interact-btn-unliked,
.interact-btn-liked {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  cursor: pointer;
  transition: all 0.2s ease;
  background: none;
  border: none;
  color: #6b7280;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 1rem;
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
  width: 1.5rem;
  height: 1.5rem;
}

.interact-count {
  font-size: 1rem;
  font-weight: 500;
}

/* 评论区域 */
.comments-section {
  background: white;
  border-radius: 20px;
  padding: 30px;
  border: 1px solid #dbeafe;
  box-shadow: 0 20px 40px rgba(37, 99, 235, 0.1);
}

.comments-header {
  margin-bottom: 25px;
}

.comments-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #111827;
  margin: 0;
}

.comments-count {
  color: #6b7280;
  font-weight: 400;
}

/* 评论表单 */
.comment-form {
  background: #f8fafc;
  border-radius: 15px;
  padding: 20px;
  margin-bottom: 30px;
}

.comment-textarea {
  width: 100%;
  padding: 15px;
  border: 1px solid #d1d5db;
  border-radius: 10px;
  font-size: 1rem;
  transition: all 0.2s ease;
  resize: vertical;
  min-height: 100px;
  font-family: inherit;
}

.comment-textarea:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 15px;
}

.btn-cancel,
.btn-save {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.btn-cancel {
  background: #f1f5f9;
  border: 1px solid #cbd5e1;
  color: #475569;
}

.btn-cancel:hover:not(:disabled) {
  background: #e2e8f0;
  transform: translateY(-2px);
}

.btn-cancel:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-save {
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  border: 1px solid transparent;
  color: white;
}

.btn-save:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
}

.btn-save:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 评论列表 */
.comments-list {
  margin-top: 20px;
}

.comment-item {
  background: #f8fafc;
  border-radius: 15px;
  padding: 20px;
  margin-bottom: 20px;
  border: 1px solid #e2e8f0;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 15px;
}

.comment-avatar {
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 50%;
  object-fit: cover;
}

.comment-author-info {
  display: flex;
  flex-direction: column;
}

.comment-author {
  font-weight: 500;
  color: #1f2937;
  font-size: 1rem;
}

.comment-time {
  font-size: 0.75rem;
  color: #6b7280;
  margin-top: 2px;
}

.comment-content {
  color: #374151;
  line-height: 1.6;
  margin-bottom: 15px;
}

.comment-actions {
  display: flex;
  gap: 20px;
}

.comment-action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  background: none;
  border: none;
  color: #6b7280;
  cursor: pointer;
  font-size: 0.875rem;
  transition: all 0.2s ease;
  padding: 6px 12px;
  border-radius: 6px;
}

.comment-action-btn:hover {
  color: #2563eb;
  background-color: #f3f4f6;
}

.comment-action-btn.liked {
  color: #2563eb;
}

.action-icon {
  width: 1.125rem;
  height: 1.125rem;
}

/* 回复列表 */
.replies-list {
  margin-top: 20px;
  margin-left: 20px;
  border-left: 2px solid #e2e8f0;
  padding-left: 20px;
}

.reply-item {
  background: #ffffff;
  border-radius: 10px;
  padding: 15px;
  margin-bottom: 15px;
  border: 1px solid #e2e8f0;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.reply-avatar {
  width: 2rem;
  height: 2rem;
  border-radius: 50%;
  object-fit: cover;
}

.reply-author-info {
  display: flex;
  flex-direction: column;
}

.reply-author {
  font-weight: 500;
  color: #1f2937;
  font-size: 0.875rem;
}

.reply-time {
  font-size: 0.75rem;
  color: #6b7280;
  margin-top: 2px;
}

.reply-content {
  color: #374151;
  line-height: 1.5;
  font-size: 0.9375rem;
}

.reply-to {
  color: #2563eb;
  font-weight: 500;
}

.reply-actions {
  margin-top: 10px;
}

/* 空评论状态 */
.empty-comments {
  text-align: center;
  padding: 40px 20px;
  color: #64748b;
}

.empty-comments .empty-icon {
  font-size: 48px;
  margin-bottom: 20px;
}

.empty-comments h3 {
  margin: 0 0 10px 0;
  color: #1e293b;
  font-size: 20px;
}

.empty-comments p {
  margin: 0;
  font-size: 16px;
}

/* 加载状态 */
.loading-state {
  text-align: center;
  padding: 60px 20px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #e0e7ff;
  border-top-color: #2563eb;
  border-radius: 50%;
  margin: 0 auto 20px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  margin: 0;
  color: #2563eb;
  font-weight: 500;
}

/* 错误状态 */
.error-state {
  text-align: center;
  padding: 60px 20px;
  color: #dc2626;
}

.error-icon {
  font-size: 48px;
  margin-bottom: 20px;
}

.error-state h3 {
  margin: 0 0 10px 0;
  color: #dc2626;
  font-size: 20px;
}

.error-state p {
  margin: 0 0 20px 0;
  font-size: 16px;
  color: #374151;
}

.btn-retry {
  padding: 10px 20px;
  background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.btn-retry:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .post-detail-page {
    padding: 10px;
    padding-top: 4rem;
  }

  .post-detail-card,
  .comments-section {
    padding: 20px;
    border-radius: 15px;
  }

  .post-detail-title {
    font-size: 1.5rem;
  }

  .post-detail-content {
    font-size: 1rem;
  }

  .post-interaction-detail {
    gap: 1rem;
  }

  .comment-form {
    padding: 15px;
  }

  .replies-list {
    margin-left: 10px;
    padding-left: 10px;
  }

  .btn-back {
    padding: 8px 16px;
    font-size: 13px;
  }
}
</style>