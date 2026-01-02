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
    <!-- 保留侧边栏 -->
    <!-- 论坛主内容容器 -->
    <div class="forum-container">
      <!-- 论坛标题与简单筛选栏 -->
      <div class="forum-header">
        <h1 class="forum-title">掼蛋交流论坛</h1>
        <div class="header-actions">
          <button class="btn-publish" @click="openMyModal">发布新帖</button>
          <button class="select-category" @click="openSelectModal">搜索帖子</button>
        </div>
      </div>

      <!-- 帖子列表 -->
      <div class="post-list" v-if="paginationData.length>0 ">
        <!-- 单个帖子项（循环渲染） -->
        <div
            v-for="post in paginationData"
            :key="post.id"
            class="post-item"
        >
          <!-- 帖子头部：作者信息 + 发布时间 -->
          <div class="post-author">
            <img
                :src="post.avatar"
                alt="作者头像"
                class="author-avatar"
            >
            <div class="author-info">
              <p class="author-name">{{ post.username }}</p>
              <p class="publish-time">{{ post.createTime }}</p>
            </div>
            <span class="post-category" v-for="tag in forumPostsTags[post.id]" :key="tag.id">{{ tag.tagName }}</span>
          </div>

          <!-- 帖子标题 -->
          <h2 class="post-title">{{ post.title }}</h2>

          <!-- 帖子内容预览 -->
          <p class="post-content">{{ post.content }}</p>

          <!-- 帖子互动区：点赞、评论、收藏 -->
          <div class="post-interaction">
            <button
                :class="{ 'interact-btn-liked' :forumLiked[post.id] ,
                          'interact-btn-unliked'  :!forumLiked[post.id]}"
                @click="handlePostLike(post.id)"
            >
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor" class="size-5">
                <path d="M1 8.25a1.25 1.25 0 1 1 2.5 0v7.5a1.25 1.25 0 1 1-2.5 0v-7.5ZM11 3V1.7c0-.268.14-.526.395-.607A2 2 0 0 1 14 3c0 .995-.182 1.948-.514 2.826-.204.54.166 1.174.744 1.174h2.52c1.243 0 2.261 1.01 2.146 2.247a23.864 23.864 0 0 1-1.341 5.974C17.153 16.323 16.072 17 14.9 17h-3.192a3 3 0 0 1-1.341-.317l-2.734-1.366A3 3 0 0 0 6.292 15H5V8h.963c.685 0 1.258-.483 1.612-1.068a4.011 4.011 0 0 1 2.166-1.73c.432-.143.853-.386 1.011-.814.16-.432.248-.9.248-1.388Z" />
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
      <div class="pagination-wrap">
        <nav class="pagination-list">
          <button :class="{
                   'page-btn page-btn-disabled': current  <= 1,
                   'page-btn page-btn-active': current > 1
                    }"
                   :disabled="current === 1"
                   @click ="handlePagePrevious"
        >上一页
        </button>

          <button
              v-for="page in PageList"
              :key="page"
              @click="handlePageChange(page)"
              :class="{
              'page-btn': true,
              'page-btn-isCurrent': page === current
              }"
          >
            {{page}}
          </button>
          <button :class="{
                   'page-btn page-btn-disabled': current >=pages,
                   'page-btn page-btn-active': current < pages
                    }"
                  :disabled="current === pages"
                  @click ="handlePageNext"
          >下一页
          </button>
        </nav>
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
    async fetchForumPosts(Current , Size) {
      try {
        const reqs={
          current:Current,
          size:Size,
          keyword:"",
          postType:"",
          userId:"",
          sortField:"",
          sortOrder:""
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
            this.current=1
            this.size=4
            this.forumPosts=[
              {
                "id": 1,
                "userId": 1005,
                "username": "掼蛋老炮儿",
                "avatar": "https://picsum.photos/200/200?random=1", // 原 avatar 为 null，补充真实头像地址保证页面渲染
                "title": "掼蛋进阶技巧：记牌规律与出牌节奏把控（纯干货）",
                "content": "玩掼蛋想从新手变高手，记牌是核心！分享我总结的3套记牌口诀（重点记王、2、主牌），以及领先、落后、均势三种局势下的出牌节奏把控技巧，尤其适合搭档配合不默契的玩家，附3局实战案例分析...",
                "postType": "TEXT",
                "gameRecordId": null,
                "conversationId": null,
                "viewCount": 356, // 新增浏览量字段
                "likeCount": 128,
                "commentCount": 36,
                "collectCount": 89, // 保留收藏数（页面渲染需要，原结构无但不影响接口适配）
                "isTop": 0,
                "isEssence": 1, // 1代表精华帖，0代表普通帖
                "status": "NORMAL",
                "createTime": "2025-12-20T15:30:00", // 调整为 ISO 时间格式，与给定结构一致
                "updateTime": "2025-12-20T15:30:00",
                "category": "技巧分享" // 保留分类（页面渲染需要，后续可通过接口返回或映射获取）
              },
              {
                "id": 2,
                "userId": 1006,
                "username": "掼蛋搭档王",
                "avatar": "https://picsum.photos/200/200?random=2",
                "title": "掼蛋搭档配合黄金法则：这5种信号一定要懂",
                "content": "掼蛋不是单人游戏，搭档配合直接决定输赢！整理了一套搭档间的暗语信号（无需口头交流），包括送牌、挡牌、逼炸、报牌、让上游的核心配合技巧，亲测和固定搭档使用后，胜率提升30%以上...",
                "postType": "TEXT",
                "gameRecordId": null,
                "conversationId": null,
                "viewCount": 489,
                "likeCount": 205,
                "commentCount": 52,
                "collectCount": 146,
                "isTop": 1, // 1代表置顶帖
                "isEssence": 1,
                "status": "NORMAL",
                "createTime": "2025-12-19T10:15:00",
                "updateTime": "2025-12-19T10:15:00",
                "category": "搭档配合"
              },
              {
                "id": 3,
                "userId": 1007,
                "username": "掼蛋小白求带",
                "avatar": "https://picsum.photos/200/200?random=3",
                "title": "求助：遇到“专炸上游”的对手，该怎么破解？",
                "content": "最近打牌总遇到一种对手，自己不抢上游，专门盯着我方上游炸，把我们的好牌全炸废了，好几次明明能稳赢的局都被翻盘，有没有大佬有应对这种“阴人”打法的技巧？",
                "postType": "TEXT",
                "gameRecordId": null,
                "conversationId": null,
                "viewCount": 278,
                "likeCount": 45,
                "commentCount": 18,
                "collectCount": 22,
                "isTop": 0,
                "isEssence": 0,
                "status": "NORMAL",
                "createTime": "2025-12-18T19:40:00",
                "updateTime": "2025-12-18T19:40:00",
                "category": "问题求助"
              },
              {
                "id": 4,
                "userId": 1008,
                "username": "掼蛋残局大师",
                "avatar": "https://picsum.photos/200/200?random=4",
                "title": "掼蛋实战：残局单张多怎么出牌？这3种解法胜率最高",
                "content": "很多玩家都头疼残局单张多的情况，要么被对手压着打，要么乱出牌浪费好牌，本文从残局的牌型分析入手，分享“拆对送牌”“逼炸换牌”“留尾控场”3种核心解法，亲测应对各种单张残局有效...",
                "postType": "TEXT",
                "gameRecordId": null,
                "conversationId": null,
                "viewCount": 412,
                "likeCount": 167,
                "commentCount": 43,
                "collectCount": 112,
                "isTop": 0,
                "isEssence": 1,
                "status": "NORMAL",
                "createTime": "2025-12-17T14:20:00",
                "updateTime": "2025-12-17T14:20:00",
                "category": "实战经验"
              },
              {
                "id": 5,
                "userId": 1009,
                "username": "掼蛋开局王",
                "avatar": "https://picsum.photos/200/200?random=5",
                "title": "掼蛋选主牌技巧：什么时候选红桃？什么时候选对子多的花色？",
                "content": "选主牌是掼蛋的第一步，也是决定开局走势的关键！很多新手随便选主，后期处处被动，分享我总结的选主3大原则，以及红桃、对子多、单张少三种花色的选择场景，新手必看...",
                "postType": "TEXT",
                "gameRecordId": null,
                "conversationId": null,
                "viewCount": 329,
                "likeCount": 142,
                "commentCount": 29,
                "collectCount": 98,
                "isTop": 0,
                "isEssence": 0,
                "status": "NORMAL",
                "createTime": "2025-12-16T09:50:00",
                "updateTime": "2025-12-16T09:50:00",
                "category": "技巧分享"
              },
              {
                "id": 6,
                "userId": 1010,
                "username": "苦逼搭档求拯救",
                "avatar": "https://picsum.photos/200/200?random=6",
                "title": "求助：搭档总爱乱炸，沟通了好几次都没用，该怎么磨合？",
                "content": "我和朋友固定搭档打掼蛋，他最大的问题就是爱乱炸，不管是小牌还是无关紧要的牌，只要有炸就想扔，好几次把关键炸浪费在前期，后期被对手拿捏，沟通了好几次都改不了，有没有大佬给点磨合建议？",
                "postType": "TEXT",
                "gameRecordId": null,
                "conversationId": null,
                "viewCount": 296,
                "likeCount": 78,
                "commentCount": 31,
                "collectCount": 15,
                "isTop": 0,
                "isEssence": 0,
                "status": "NORMAL",
                "createTime": "2025-12-15T21:30:00",
                "updateTime": "2025-12-15T21:30:00",
                "category": "问题求助"
              },
              {
                "id": 7,
                "userId": 1011,
                "username": "掼蛋装备控",
                "avatar": "https://picsum.photos/200/200?random=7",
                "title": "掼蛋必备装备：这款防滑牌垫+磨砂扑克牌，打一下午手不酸",
                "content": "经常打线下掼蛋的朋友应该懂，滑牌、牌面反光真的很影响发挥！给大家安利我一直在用的防滑牌垫和磨砂扑克牌，手感细腻，防滑效果好，打一下午手都不酸，附真实开箱图...",
                "postType": "TEXT",
                "gameRecordId": null,
                "conversationId": null,
                "viewCount": 368,
                "likeCount": 96,
                "commentCount": 24,
                "collectCount": 67,
                "isTop": 0,
                "isEssence": 0,
                "status": "NORMAL",
                "createTime": "2025-12-14T16:20:00",
                "updateTime": "2025-12-14T16:20:00",
                "category": "好物分享"
              },
              {
                "id": 8,
                "userId": 1012,
                "username": "掼蛋赛事迷",
                "avatar": "https://picsum.photos/200/200?random=8",
                "title": "市赛复盘：冠亚军决赛那局，最后3张牌的神级反转太精彩了",
                "content": "昨天去看了本地掼蛋市赛，冠亚军决赛的最后一局太精彩了！落后的一方靠着一张单2和两个小炸，硬生生实现反转，给大家复盘一下这局的关键出牌节点，看懂了你也能涨棋...",
                "postType": "TEXT",
                "gameRecordId": 1001, // 赛事帖关联游戏记录ID
                "conversationId": null,
                "viewCount": 523,
                "likeCount": 189,
                "commentCount": 47,
                "collectCount": 123,
                "isTop": 1,
                "isEssence": 1,
                "status": "NORMAL",
                "createTime": "2025-12-13T11:10:00",
                "updateTime": "2025-12-13T11:10:00",
                "category": "赛事复盘"
              },
              {
                "id": 9,
                "userId": 1013,
                "username": "掼蛋规则解读员",
                "avatar": "https://picsum.photos/200/200?random=9",
                "title": "新手必看：掼蛋常见违规行为汇总，避免线下打牌尴尬",
                "content": "很多掼蛋新手刚接触线下赛事，容易不小心违规，不仅影响比赛成绩，还容易陷入尴尬境地！汇总了“越序出牌”“藏牌”“口头报牌”等8种常见违规行为，以及规避方法，新手入门必看...",
                "postType": "TEXT",
                "gameRecordId": null,
                "conversationId": null,
                "viewCount": 317,
                "likeCount": 115,
                "commentCount": 16,
                "collectCount": 82,
                "isTop": 0,
                "isEssence": 0,
                "status": "NORMAL",
                "createTime": "2025-12-12T17:40:00",
                "updateTime": "2025-12-12T17:40:00",
                "category": "规则科普"
              },
              {
                "id": 10,
                "userId": 1014,
                "username": "掼蛋心态导师",
                "avatar": "https://picsum.photos/200/200?random=10",
                "title": "掼蛋心态很重要：这3种心态最容易输牌，看看你中招了没",
                "content": "掼蛋不仅是牌技的比拼，更是心态的较量！很多玩家牌技不错，但一遇到逆风局就心态崩了，要么乱出牌，要么跟搭档发脾气，分享最容易输牌的3种心态，以及调整方法，心态稳了才能赢更多...",
                "postType": "TEXT",
                "gameRecordId": null,
                "conversationId": null,
                "viewCount": 389,
                "likeCount": 136,
                "commentCount": 28,
                "collectCount": 79,
                "isTop": 0,
                "isEssence": 0,
                "status": "NORMAL",
                "createTime": "2025-12-11T13:20:00",
                "updateTime": "2025-12-11T13:20:00",
                "category": "经验感悟"
              }
        ]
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
        this.current =  this.current-1;
        this.fetchForumPosts(this.current, this.size)
      }else{
         return;
      }
     },

     handlePageNext(){
       if(this.current<this.pages){
        this.current =  this.current+1;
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
       this.keyWord = '';
     },
     // 点击“确定”按钮后执行
     searchPosts() {
       this.fetchForumPosts(this.current, this.size)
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
     },
     // 点击“确定”按钮后执行的方法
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
          confirm('发布成功')
        }else{
          confirm('发布失败')
        }
      } catch(error){
        console.log('发布失败',error)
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
/* 页面整体样式 */
.forum-page {

  min-height: 100vh;
  background-color: #f9fafb;
  padding: 2rem;
  padding-top: 4rem;
  padding-left: 4rem; /* 为侧边栏预留空间 */
}

/* 论坛主容器 */
.forum-container {

  max-width: 56rem; /* 对应max-w-4xl */
  margin: 0 auto;
  background-color: #ffffff;
  border-radius: 0.75rem; /* 对应rounded-xl */
  box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1); /* 对应shadow-md */
  padding: 1.5rem;
  margin-left: 128px;
}

/* 论坛标题栏 */
.forum-header {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 2rem;
}

/* 模态框覆盖层 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
}

/* 模态框内容 */
.modal-content {
  background-color: white;
  border-radius: 0.75rem;
  box-shadow: 0 25px 50px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 32rem;
  overflow: hidden;
}
/* 模态框头部 */
.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.5rem;
  border-bottom: 1px solid #e5e7eb;
}

.modal-title {
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
}

.modal-close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  color: #6b7280;
  cursor: pointer;
  padding: 0.25rem;
  border-radius: 0.25rem;
  transition: background-color 0.2s ease;
}

.modal-close-btn:hover {
  background-color: #f3f4f6;
}

/* 模态框主体 */
.modal-body {
  padding: 1.5rem;
}

/* 表单样式 */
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

.form-input {
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  transition: border-color 0.2s ease;
}

.form-input:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.form-textarea {
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 0.375rem;
  font-size: 0.875rem;
  resize: vertical;
  transition: border-color 0.2s ease;
}

.form-textarea:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

/* 按钮组 */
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
  border-radius: 0.375rem;
  transition: background-color 0.2s ease;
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
  border-radius: 0.375rem;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-cancel {
  background-color: #f3f4f6;
  border: 1px solid #d1d5db;
  color: #4b5563;
}

.btn-cancel:hover {
  background-color: #e5e7eb;
}

.btn-save {
  background-color: #2563eb;
  border: 1px solid #2563eb;
  color: white;
}

.btn-save:hover {
  background-color: #1d4ed8;
}


@media (min-width: 768px) {
  .forum-header {
    flex-direction: row;
    align-items: center;
  }
}

.forum-title {
  font-size: 1.875rem; /* 对应text-3xl */
  font-weight: 700;
  color: #111827; /* 对应text-gray-900 */
  margin-bottom: 1rem;
}
@media (min-width: 768px) {
  .forum-title {
    margin-bottom: 0;
  }
}

.header-actions {
  display: flex;
  gap: 0.75rem; /* 对应gap-3 */
}

/* 发布按钮 */
.btn-publish {
  padding: 0.5rem 1rem; /* 对应px-4 py-2 */
  background-color: #2563eb; /* 对应bg-blue-600 */
  color: #ffffff;
  border-radius: 0.5rem; /* 对应rounded-lg */
  border: none;
  cursor: pointer;
  transition: background-color 0.2s ease;
}
.btn-publish:hover {
  background-color: #1d4ed8; /* 对应hover:bg-blue-700 */
}

/* 分类下拉框 */
.select-category {
  padding: 0.5rem 0.75rem; /* 对应px-3 py-2 */
  border: 1px solid #d1d5db; /* 对应border-gray-300 */
  border-radius: 0.5rem; /* 对应rounded-lg */
  outline: none;
  transition: all 0.2s ease;
  color: #111827;
  background-color: #ffffff;
}
.select-category:focus {
  ring: 2px solid #3b82f6; /* 对应focus:ring-2 focus:ring-blue-500 */
  ring-offset: 2px;
  border-color: #3b82f6;
}

/* 帖子列表 */
.post-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem; /* 对应space-y-6 */
}

/* 单个帖子 */
.post-item {
  border-bottom: 1px solid #e5e7eb; /* 对应border-b border-gray-200 */
  padding-bottom: 1.5rem; /* 对应pb-6 */
}
.post-item:last-child {
  border-bottom: none; /* 对应last:border-0 */
  padding-bottom: 0; /* 对应last:pb-0 */
}

/* 作者信息 */
.post-author {
  display: flex;
  align-items: center; /* 对应items-center */
  margin-bottom: 0.75rem; /* 对应mb-3 */
}

.author-avatar {
  width: 2.5rem; /* 对应w-10 */
  height: 2.5rem; /* 对应h-10 */
  border-radius: 50%; /* 对应rounded-full */
  object-fit: cover;
  margin-right: 0.75rem; /* 对应mr-3 */
}

.author-info {
  flex: 1;
}

.author-name {
  font-weight: 500; /* 对应font-medium */
  color: #1f2937; /* 对应text-gray-800 */
  margin: 0;
}

.publish-time {
  font-size: 0.75rem; /* 对应text-xs */
  color: #6b7280; /* 对应text-gray-500 */
  margin: 0;
}

.post-category {
  padding: 0.25rem 0.5rem; /* 对应px-2 py-1 */
  background-color: #f3f4f6; /* 对应bg-gray-100 */
  font-size: 0.75rem; /* 对应text-xs */
  color: #4b5563; /* 对应text-gray-600 */
  border-radius: 9999px; /* 对应rounded-full */
}

/* 帖子标题 */
.post-title {
  font-size: 1.25rem; /* 对应text-xl */
  font-weight: 600; /* 对应font-semibold */
  color: #111827; /* 对应text-gray-900 */
  margin: 0 0 0.5rem 0; /* 对应mb-2 */
  cursor: pointer;
  transition: color 0.2s ease;
}
.post-title:hover {
  color: #2563eb; /* 对应hover:text-blue-600 */
}

/* 帖子内容 */
.post-content {
  color: #374151; /* 对应text-gray-700 */
  margin: 0 0 1rem 0; /* 对应mb-4 */
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
}

/* 帖子互动区 */
.post-interaction {
  display: flex;
  align-items: center; /* 对应items-center */
  gap: 1.5rem; /* 对应gap-6 */
  color: #6b7280; /* 对应text-gray-500 */
}

.interact-btn {
  display: flex;
  align-items: center; /* 对应items-center */
  gap: 0.25rem; /* 对应gap-1 */
  cursor: pointer;
  transition: color 0.2s ease;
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

.interact-icon {
  width: 1.25rem; /* 对应h-5 w-5 */
  height: 1.25rem;
}

.interact-count {
  font-size: 0.875rem;
}

/* 分页控件 */
.pagination-wrap {
  display: flex;
  justify-content: center; /* 对应justify-center */
  margin-top: 2rem; /* 对应mt-8 */
}

.pagination-list {
  display: flex;
  align-items: center; /* 对应items-center */
  gap: 0.25rem; /* 对应gap-1 */
}

.page-btn {
  padding: 0.25rem 0.75rem; /* 对应px-3 py-1 */
  border: 1px solid #d1d5db; /* 对应border border-gray-300 */
  border-radius: 0.25rem; /* 对应rounded */
  background-color: #ffffff;
  color: #111827;
  cursor: pointer;
  transition: background-color 0.2s ease;
}
.page-btn:hover {
  background-color: #f9fafb; /* 对应hover:bg-gray-50 */
}

.page-btn-active {
  padding: 0.25rem 0.75rem; /* 对应px-3 py-1 */
  border: 1px solid #d1d5db; /* 对应border border-gray-300 */
  border-radius: 0.25rem; /* 对应rounded */
  background-color: #ffffff;
  color: #111827;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.page-btn-isCurrent{
  padding: 0.25rem 0.75rem; /* 对应px-3 py-1 */
  border-radius: 0.25rem; /* 对应rounded */
  background-color: #2563eb; /* 对应bg-blue-600 */
  color: #ffffff;
  border-color: #2563eb; /* 对应border-blue-600 */
}

.page-btn-isCurrent:hover {
  background-color: #1d4ed8; /* 更深的蓝色 */
}


.page-btn-disabled {
  opacity: 0.5; /* 对应disabled:opacity-50 */
  cursor: not-allowed; /* 对应disabled:cursor-not-allowed */
}
.page-btn-active:hover {
  background-color: #2563eb; /* 对应bg-blue-600 */
  color: #ffffff;
  border-color: #2563eb; /* 对应border-blue-600 */
}
</style>