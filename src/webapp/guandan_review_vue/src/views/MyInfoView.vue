<template>
  <div class="my-info-page">
    <div class="info-container">
      <h1 class="page-title">我的个人信息</h1>

      <div class="info-card base-info-card">
        <h2 class="card-title">基础信息</h2>
        <div class="base-info-content">
          <div class="avatar-wrap">
            <img
                :src="userInfo.avatar || defaultAvatar"
                alt="个人头像"
                class="user-avatar"
                @error="handleImageError"
            >
            <button class="change-avatar-btn" @click="changeAvatar">更换头像</button>

            <input
                type="file"
                ref="fileInput"
                style="display:none"
                accept="image/*"
                @change="onFileChange"
            >
            <div class="completion-box">
              <div class="completion-text">
                <span>资料完整度</span>
                <span class="completion-num">{{ profileCompletion }}%</span>
              </div>
              <div class="progress-bg">
                <div class="progress-bar" :style="{ width: profileCompletion + '%' }"></div>
              </div>
              <p class="completion-tip" v-if="profileCompletion < 100">完善信息不仅能获得更多关注，还能提升账号安全性哦！</p>
            </div>
          </div>
          <div class="info-list">
            <div class="info-item">
              <span class="info-label">昵称：</span>
              <span class="info-value">{{ userInfo.nickname }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">性别：</span>
              <span class="info-value">{{ userInfo.gender }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">手机号：</span>
              <span class="info-value">{{ userInfo.phone }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">邮箱：</span>
              <span class="info-value">{{ userInfo.email }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">生日：</span>
              <span class="info-value">
                {{ userInfo.birthday }}
                <span v-if="userAge" class="age-tag">({{ userAge }})</span>
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">注册时间：</span>
              <span class="info-value">{{ userInfo.registerTime }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">个性签名：</span>
              <span class="info-value">{{ userInfo.signature }}</span>
            </div>
          </div>
        </div>
        <button class="edit-base-info-btn" @click="openEditModal">编辑基础信息</button>
      </div>

      <div class="info-card stats-card">
        <h2 class="card-title">社交数据</h2>
        <div class="stats-content">
          <div class="stats-group social-stats">
            <div class="stats-item-list">
              <div class="stats-item">
                <span class="stats-value">{{ userStats.social.postCount }}</span>
                <span class="stats-name">发帖量</span>
              </div>
              <div class="stats-item">
                <span class="stats-value">{{ userStats.social.likeCount }}</span>
                <span class="stats-name">获赞量</span>
              </div>
              <div class="stats-item">
                <span class="stats-value">{{ userStats.social.friendCount }}</span>
                <span class="stats-name">好友数</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="info-card stats-card">
        <h2 class="card-title">游戏数据</h2>
        <div class="stats-content">
          <div class="stats-group game-stats">
            <div class="stats-item-list">
              <div class="stats-item">
                <span class="stats-value">{{ userStats.game.gameCount }}</span>
                <span class="stats-name">对局次数</span>
              </div>
              <div class="stats-item">
                <span class="stats-value">{{ userStats.game.winRate }}</span>
                <span class="stats-name">胜率</span>
              </div>
              <div class="stats-item">
                <span class="stats-value">{{ userStats.game.winCount }}</span>
                <span class="stats-name">获胜次数</span>
              </div>
              <div class="stats-item">
                <span class="stats-value">{{ userStats.game.maxStreak }}</span>
                <span class="stats-name">最长连胜</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="info-card manage-card">
        <h2 class="card-title">个人管理</h2>
        <div class="manage-btn-list">
          <button class="manage-btn" v-for="item in manageItems" :key="item.id" :class="{ 'stroke-icon-btn': item.isStroke }" @click="handleManageItemClick(item.id)">
            <svg xmlns="http://www.w3.org/2000/svg" class="manage-btn-icon" viewBox="0 0 20 20" fill="currentColor">
              <path :d="item.iconPath" />
            </svg>
            <span class="manage-btn-text">{{ item.name }}</span>
          </button>
        </div>
      </div>
    </div>

    <Transition name="scale">
      <div class="modal-overlay" v-if="showEditModal" @click="closeEditModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">编辑基础信息</h3>
            <button class="modal-close-btn" @click="closeEditModal">×</button>
          </div>
          <div class="modal-body">
            <form class="edit-form" @submit.prevent="saveUserInfo">
              <div class="form-group">
                <label class="form-label">用户名</label>
                <input type="text" class="form-input" v-model="editForm.username" />
              </div>
              <div class="form-group">
                <label class="form-label">手机号</label>
                <input type="tel" class="form-input" v-model="editForm.phone" />
              </div>
              <div class="form-group">
                <label class="form-label">邮箱</label>
                <input type="email" class="form-input" v-model="editForm.email" />
              </div>
              <div class="form-group">
                <label class="form-label">性别</label>
                <div class="radio-group">
                  <label
                      class="radio-item"
                      v-for="option in genderOptions"
                      :key="option.value"
                  >
                    <input
                        type="radio"
                        name="gender"
                        :value="option.value"
                        v-model="editForm.gender"
                    >
                    <span>{{ option.label }}</span>
                  </label>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">生日</label>
                <input type="date" class="form-input" v-model="editForm.birthday" />
              </div>
              <div class="form-group">
                <label class="form-label">个人签名</label>
                <textarea class="form-textarea" v-model="editForm.signature" rows="2"></textarea>
              </div>

              <div class="form-actions">
                <button type="button" class="btn btn-cancel" @click="showEditModal = false">取消</button>
                <button type="submit" class="btn btn-save">保存</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </Transition>

    <Transition name="scale">
      <div class="modal-overlay" v-if="showAccountModal" @click="closeAccountModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">账号管理</h3>
            <button class="modal-close-btn" @click="closeAccountModal">×</button>
          </div>
          <div class="modal-body">
            <div class="account-info-section">
              <p class="account-text">当前账号：<strong>{{ currentAccount }}</strong></p>
            </div>
            <div class="account-actions">
              <button class="account-action-btn" @click="switchAccount">切换账号</button>
              <button class="account-action-btn primary" @click="openChangePasswordModal">更改密码</button>
            </div>
          </div>
        </div>
      </div>
    </Transition>

    <Transition name="scale">
      <div class="modal-overlay" v-if="showChangePasswordModal" @click="closeChangePasswordModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">修改登录密码</h3>
            <button class="modal-close-btn" @click="closeChangePasswordModal">×</button>
          </div>

          <div class="modal-body">
            <form class="edit-form" @submit.prevent="confirmChangePassword">
              <p class="verify-tip">
                验证码将发送至邮箱：<strong>{{ userInfo.email }}</strong>
              </p>

              <div class="form-group">
                <label class="form-label">验证码</label>
                <div class="verify-code-row">
                  <input
                      type="text"
                      class="form-input code-input"
                      v-model="verificationCode"
                      placeholder="6位验证码"
                      maxlength="6"
                  />
                  <button
                      type="button"
                      class="send-code-btn"
                      :class="{ 'disabled': countdown > 0 || isLoading }"
                      @click="handleSendVerifyCode"
                      :disabled="countdown > 0 || isLoading"
                  >
                    {{ countdown > 0 ? `${countdown}s后重发` : (isLoading ? '发送中...' : '发送验证码') }}
                  </button>
                </div>
              </div>

              <div class="form-group">
                <label class="form-label">旧密码</label>
                <input
                    type="password"
                    class="form-input"
                    v-model="passwordForm.oldPassword"
                    placeholder="请输入当前密码"
                />
              </div>

              <div class="form-group">
                <label class="form-label">新密码</label>
                <input
                    type="password"
                    class="form-input"
                    v-model="passwordForm.newPassword"
                    placeholder="请输入新密码"
                />
              </div>

              <div class="form-group">
                <label class="form-label">确认新密码</label>
                <input
                    type="password"
                    class="form-input"
                    v-model="passwordForm.confirmPassword"
                    placeholder="请再次输入新密码"
                />
              </div>

              <div class="form-actions">
                <button type="button" class="btn-cancel" @click="closeChangePasswordModal">取消</button>
                <button type="submit" class="btn-save">确认修改</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </Transition>

    <Transition name="scale">
      <div class="modal-overlay" v-if="showFollowModal" @click="closeFollowModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">我的关注</h3>
            <div class="header-actions">
              <button
                  class="icon-btn"
                  @click="showFollowSearch = !showFollowSearch"
                  title="搜索关注的人"
              >
                <svg xmlns="http://www.w3.org/2000/svg" class="w-5 h-5" viewBox="0 0 20 20" fill="currentColor" style="width: 1.25rem; height: 1.25rem;">
                  <path fill-rule="evenodd" d="M8 4a4 4 0 100 8 4 4 0 000-8zM2 8a6 6 0 1110.89 3.476l4.817 4.817a1 1 0 01-1.414 1.414l-4.816-4.816A6 6 0 012 8z" clip-rule="evenodd" />
                </svg>
              </button>
              <button class="modal-close-btn" @click="closeFollowModal">×</button>
            </div>
          </div>

          <div class="modal-body">
            <div class="search-bar-box" v-if="showFollowSearch">
              <input
                  type="text"
                  v-model="followSearchKeyword"
                  class="form-input search-input"
                  placeholder="搜索昵称..."
                  autofocus
              >
            </div>

            <div class="follow-list">
              <div v-if="filteredFollowList.length === 0" class="empty-tip">
                没有找到匹配的用户
              </div>

              <div
                  class="follow-item"
                  v-for="follow in filteredFollowList"
                  :key="follow.id"
              >
                <div class="follow-avatar">
                  <img :src="follow.avatar" :alt="follow.nickname" class="user-avatar-sm">
                </div>
                <div class="follow-info">
                  <div class="follow-username">{{ follow.nickname }}</div>
                </div>
                <button
                    class="unfollow-btn"
                    @click="confirmUnfollow(follow)"
                >
                  取消关注
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>

    <Transition name="scale">
      <div class="modal-overlay" v-if="showCollectionModal" @click="closeCollectionModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">我的收藏</h3>
            <div class="header-actions">
              <button
                  class="icon-btn"
                  @click="showCollectionSearch = !showCollectionSearch"
                  title="搜索收藏"
              >
                <svg xmlns="http://www.w3.org/2000/svg" class="w-5 h-5" viewBox="0 0 20 20" fill="currentColor" style="width: 1.25rem; height: 1.25rem;">
                  <path fill-rule="evenodd" d="M8 4a4 4 0 100 8 4 4 0 000-8zM2 8a6 6 0 1110.89 3.476l4.817 4.817a1 1 0 01-1.414 1.414l-4.816-4.816A6 6 0 012 8z" clip-rule="evenodd" />
                </svg>
              </button>
              <button class="modal-close-btn" @click="closeCollectionModal">×</button>
            </div>
          </div>

          <div class="modal-body">
            <div class="search-bar-box" v-if="showCollectionSearch">
              <input
                  type="text"
                  v-model="collectionSearchKeyword"
                  class="form-input search-input"
                  placeholder="搜索标题、作者或标签..."
                  autofocus
              >
            </div>

            <div class="collection-list">
              <div v-if="filteredCollectionList.length === 0" class="empty-tip">
                没有找到相关收藏
              </div>

              <div
                  class="collection-item"
                  v-for="collection in filteredCollectionList"
                  :key="collection.id"
                  @click="confirmNavigateToCollection(collection)"
              >
                <div class="collection-user-info">
                  <img :src="collection.avatar" :alt="collection.username" class="user-avatar-xs">
                  <div class="collection-post-info">
                    <div class="collection-username">{{ collection.username }}</div>
                    <div class="collection-title">{{ collection.title }}</div>
                    <div class="collection-tags">
                      <span
                          class="collection-tag"
                          v-for="tag in collection.tags"
                          :key="tag"
                      >{{ tag }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>

    <Transition name="scale">
      <div class="modal-overlay" v-if="showSwitchAccountModal" @click="closeSwitchAccountModal">
        <div class="modal-content" @click.stop style="max-width: 24rem;">
          <div class="modal-header">
            <h3 class="modal-title">提示</h3>
            <button class="modal-close-btn" @click="closeSwitchAccountModal">×</button>
          </div>
          <div class="modal-body">
            <div style="padding: 1rem 0; text-align: center; color: #4b5563; font-size: 1rem;">
              <p>确定要退出当前账号吗？</p>
              <p style="font-size: 0.875rem; color: #9ca3af; margin-top: 0.5rem;">退出后需要重新登录才能访问。</p>
            </div>

            <div class="form-actions" style="justify-content: center; margin-top: 1.5rem;">
              <button type="button" class="btn-cancel" @click="closeSwitchAccountModal">取消</button>
              <button
                  type="button"
                  class="btn-save"
                  style="background-color: #dc2626; border-color: #dc2626;"
                  @click="handleLogout"
              >
                确认退出
              </button>
            </div>
          </div>
        </div>
      </div>
    </Transition>

  </div>
</template>

<script>
import request from '../utils/request';

const DEFAULT_AVATAR_URL = "https://picsum.photos/200/200?random=10";

export default {
  name: 'MyInfoPage',
  data() {
    return {
      // 基础个人信息
      userInfo: {
        id: "1",
        avatar: "",
        nickname: "加载中...",
        phone: "暂未绑定",
        email: "暂未绑定",
        gender: "暂未选择",
        birthday: "暂未设置",
        registerTime: "2023-05-20 09:30",
        signature: "快来发表自己的宣言吧！"
      },
      // 社交&游戏统计数据
      userStats: {
        social: {
          postCount: 28, // 发帖量
          likeCount: 568, // 获赞量
          friendCount: 126, // 好友数
          // fansCount 已移除
        },
        game: {
          gameCount: 156, // 掼蛋对局次数
          winRate: "62.8%", // 胜率
          winCount: 98, // 获胜次数
          maxStreak: "8连胜" // 最长连胜
        }
      },
      // 编辑信息弹窗相关
      showEditModal: false,
      // 编辑表单数据
      editForm: {
        username: '',
        phone: '',
        email: '',
        gender: '',
        birthday: '',
        signature: ''
      },
      // 性别选项
      genderOptions: [
        { label: '男', value: '男' },
        { label: '女', value: '女' },
        { label: '保密', value: '保密' }
      ],
      // 个人管理功能列表 - 仅保留收藏、关注、账号
      manageItems: [
        {
          id: 1,
          name: "我的收藏",
          iconPath: "M5 4a2 2 0 012-2h6a2 2 0 012 2v14l-5-2.5L5 18V4z"
        },
        // ID 2(历史), 3(黑名单), 4(粉丝) 已移除
        {
          id: 5,
          name: "我的关注",
          iconPath:"m9.653 16.915-.005-.003-.019-.01a20.759 20.759 0 0 1-1.162-.682 22.045 22.045 0 0 1-2.582-1.9C4.045 12.733 2 10.352 2 7.5a4.5 4.5 0 0 1 8-2.828A4.5 4.5 0 0 1 18 7.5c0 2.852-2.044 5.233-3.885 6.82a22.049 22.049 0 0 1-3.744 2.582l-.019.01-.005.003h-.002a.739.739 0 0 1-.69.001l-.002-.001Z"
        },
        {
          id: 6,
          name: "账号管理",
          iconPath: "M7.84 1.804A1 1 0 0 1 8.82 1h2.36a1 1 0 0 1 .98.804l.331 1.652a6.993 6.993 0 0 1 1.929 1.115l1.598-.54a1 1 0 0 1 1.186.447l1.18 2.044a1 1 0 0 1-.205 1.251l-1.267 1.113a7.047 7.047 0 0 1 0 2.228l1.267 1.113a1 1 0 0 1 .206 1.25l-1.18 2.045a1 1 0 0 1-1.187.447l-1.598-.54a6.993 6.993 0 0 1-1.929 1.115l-.33 1.652a1 1 0 0 1-.98.804H8.82a1 1 0 0 1-.98-.804l-.331-1.652a6.993 6.993 0 0 1-1.929-1.115l-1.598.54a1 1 0 0 1-1.186-.447l-1.18-2.044a1 1 0 0 1 .205-1.251l1.267-1.114a7.05 7.05 0 0 1 0-2.227L1.821 7.773a1 1 0 0 1-.206-1.25l1.18-2.045a1 1 0 0 1 1.187-.447l1.598.54A6.992 6.992 0 0 1 7.51 3.456l.33-1.652ZM10 13a3 3 0 1 0 0-6 3 3 0 0 0 0 6Z"
        }
      ],

      // 账号管理相关
      showAccountModal: false,
      showChangePasswordModal: false,
      currentAccount: 'user@example.com',
      passwordStep: 1,
      isCodeSent: false,
      isLoading: false,
      verificationCode: '',
      countdown: 0,
      timer: null,
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },

      //我的关注
      showFollowModal: false,
      showFollowSearch: false, // 控制搜索栏显示/隐藏
      followSearchKeyword: '', // 搜索关键词
      followList: [
        {
          id: 1,
          nickname: "篮球飞人",
          avatar: "https://picsum.photos/100/100?random=1"
        },
        {
          id: 2,
          nickname: "AI科技",
          avatar: "https://picsum.photos/100/100?random=2"
        },
        {
          id: 3,
          nickname: "旅行者",
          avatar: "https://picsum.photos/100/100?random=3"
        },
        {
          id: 4,
          nickname: "美食家",
          avatar: "https://picsum.photos/100/100?random=4"
        }
      ],

      // 我的收藏
      showCollectionModal: false,
      showCollectionSearch: false,
      collectionSearchKeyword: '',
      collectionList: [
        {
          id: 1,
          username: "篮球飞人",
          avatar: "https://picsum.photos/50/50?random=1",
          title: "分享我的篮球技巧",
          tags: ["篮球", "运动", "技巧"]
        },
        {
          id: 2,
          username: "AI科技",
          avatar: "https://picsum.photos/50/50?random=2",
          title: "最新人工智能发展趋势",
          tags: ["科技", "AI", "趋势"]
        },
        {
          id: 3,
          username: "旅行者",
          avatar: "https://picsum.photos/50/50?random=3",
          title: "最美的风景在路上",
          tags: ["旅行", "摄影", "风景"]
        },
        {
          id: 4,
          username: "美食家",
          avatar: "https://picsum.photos/50/50?random=4",
          title: "家常菜的创新做法",
          tags: ["美食", "烹饪", "家常菜"]
        },
        {
          id: 5,
          username: "摄影大师",
          avatar: "https://picsum.photos/50/50?random=5",
          title: "夜景拍摄技巧全解析",
          tags: ["摄影", "技巧", "夜景"]
        }
      ],

      // 切换账号确认
      showSwitchAccountModal: false

    }
  },

  computed: {
    // 根据生日自动计算年龄
    userAge() {
      if (!this.userInfo.birthday || this.userInfo.birthday === '暂未设置') return '';
      const birthDate = new Date(this.userInfo.birthday);
      const today = new Date();
      let age = today.getFullYear() - birthDate.getFullYear();
      const m = today.getMonth() - birthDate.getMonth();
      if (m < 0 || (m === 0 && today.getDate() < birthDate.getDate())) {
        age--;
      }
      // 如果算出是负数或NaN（例如生日格式不对），返回空
      if (isNaN(age) || age < 0) return '';
      return `${age}岁`;
    },

    // 计算资料完整度
    profileCompletion() {
      const fields = ['nickname', 'phone', 'email', 'birthday', 'signature', 'avatar'];
      let filled = 0;
      fields.forEach(f => {
        const val = this.userInfo[f];
        if (val && val !== '暂未绑定' && val !== '暂未设置' && val !== '暂未选择' && val !== '') {
          filled++;
        }
      });
      return Math.round((filled / fields.length) * 100);
    },

    filteredFollowList() {
      if (!this.followSearchKeyword.trim()) {
        return this.followList;
      }

      const keyword = this.followSearchKeyword.toLowerCase();
      return this.followList.filter(user =>
          user.nickname.toLowerCase().includes(keyword)
      );
    },

    filteredCollectionList() {
      const keyword = this.collectionSearchKeyword.trim().toLowerCase();

      if (!keyword) {
        return this.collectionList;
      }

      return this.collectionList.filter(item => {
        const matchUser = item.username.toLowerCase().includes(keyword);

        const matchTitle = item.title.toLowerCase().includes(keyword);

        const matchTags = item.tags.some(tag => tag.toLowerCase().includes(keyword));

        return matchUser || matchTitle || matchTags;
      });
    }

  },

  created() {
    // 读取本地个性化配置（性别、生日、签名）
    const localData = localStorage.getItem('user_local_custom_data');
    if (localData) {
      const parsed = JSON.parse(localData);
      if (parsed.birthday) this.userInfo.birthday = parsed.birthday;
      if (parsed.signature) this.userInfo.signature = parsed.signature;
      if (parsed.gender) this.userInfo.gender = parsed.gender;
    }

    // 获取服务器核心数据
    this.fetchUserInfo();
  },

  methods: {
    // 获取用户信息接口
    async fetchUserInfo() {
      try {
        let storedUserId = localStorage.getItem('userId');
        if (storedUserId === 'undefined' || storedUserId === 'null' || storedUserId === '') {
          storedUserId = null;
        }

        const finalUid = storedUserId ? String(storedUserId) : String(this.userInfo.id);

        if (!finalUid || finalUid === 'undefined') {
          return;
        }

        this.userInfo.id = finalUid;

        const res = await request.get('/user/info', {
          params: { userId: finalUid }
        });

        let serverData = null;
        if (res.code !== undefined) {
          serverData = res;
        } else if (res.data && res.data.code !== undefined) {
          serverData = res.data;
        } else {
          serverData = { code: 200, data: res.data || res };
        }

        if (serverData.code === 200 || serverData.code === 0) {
          const data = serverData.data || {};

          this.userInfo.nickname = data.username || this.userInfo.nickname;
          this.userInfo.phone = data.phone || this.userInfo.phone;
          this.userInfo.email = data.email || this.userInfo.email;
          if (data.avatar) this.userInfo.avatar = data.avatar;
          if (data.createTime) this.userInfo.registerTime = data.createTime.replace('T', ' ');
        } else {
          const errorMsg = serverData.msg || serverData.message || '获取信息失败';
          console.error('业务报错:', errorMsg);
        }
      } catch (e) {
        console.error('请求发生异常:', e);
      }
    },

    openEditModal() {
      // 将当前展示的数据同步到编辑表单对象中
      this.editForm = {
        username: this.userInfo.nickname,
        phone: this.userInfo.phone,
        email: this.userInfo.email,
        birthday: this.userInfo.birthday,
        signature: this.userInfo.signature,
        gender: this.userInfo.gender
      };
      this.showEditModal = true;
    },

    // 关闭编辑模态框
    closeEditModal() {
      this.showEditModal = false;
    },

    // 保存编辑信息
    async saveUserInfo() {
      try {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (!this.editForm.username.trim() ||
            !this.editForm.phone.trim() ||
            !this.editForm.email.trim() ||
            !this.editForm.birthday ||
            !this.editForm.signature.trim()) {
          alert('所有字段均不能为空，请检查输入');
          return;
        }

        if (!emailRegex.test(this.editForm.email)) {
          alert('请输入正确的邮箱格式');
          return;
        }

        const updateBody = {
          username: this.editForm.username,
          phone: this.editForm.phone,
          email: this.editForm.email,
          avatar: this.userInfo.avatar
        };

        const res = await request.put('/user/info', updateBody, {
          params: { userId: this.userInfo.id }
        });

        let serverCode, serverMsg;

        if (res.code !== undefined) {
          serverCode = res.code;
          serverMsg = res.msg;
        } else if (res.data && res.data.code !== undefined) {
          serverCode = res.data.code;
          serverMsg = res.data.msg;
        } else {
          serverCode = -1;
        }

        if (serverCode === 200 || serverCode === 0) {
          this.userInfo.nickname = this.editForm.username;
          this.userInfo.phone = this.editForm.phone;
          this.userInfo.email = this.editForm.email;

          this.userInfo.birthday = this.editForm.birthday;
          this.userInfo.signature = this.editForm.signature;
          this.userInfo.gender = this.editForm.gender;

          const localData = JSON.parse(localStorage.getItem('user_local_custom_data') || '{}');
          localData.birthday = this.editForm.birthday;
          localData.signature = this.editForm.signature;
          localData.gender = this.editForm.gender;

          localStorage.setItem('user_local_custom_data', JSON.stringify(localData));

          alert('修改成功！');
          this.showEditModal = false;

        } else {
          alert('保存失败：' + (serverMsg || '服务器未返回具体原因'));
        }
      } catch (error) {
        console.error('保存接口请求失败:', error);
        if (error.response && error.response.status === 400) {
          alert('请求参数错误(400)，请检查是否已登录');
        } else {
          alert('服务器连接异常，请稍后再试');
        }
      }
    },

    handleImageError(e) {
      console.warn('头像加载失败，已自动切换为默认头像');
      e.target.src = this.defaultAvatar;
      e.target.onerror = null;
    },

    //button更换头像
    changeAvatar() {
      this.$refs.fileInput.click();
    },

    async onFileChange(e) {
      const file = e.target.files[0];
      if (!file) return;

      if (file.size > 10 * 1024 * 1024) {
        alert('头像图片大小请勿超过 10MB');
        e.target.value = '';
        return;
      }

      const formData = new FormData();
      formData.append('avatar', file);

      try {
        const res = await request.post('/user/upload-avatar', formData, {
          params: { userId: this.userInfo.id },
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });

        let serverCode, serverMsg, serverData;

        if (res.code !== undefined) {
          serverCode = res.code;
          serverMsg = res.msg;
          serverData = res.data;
        } else if (res.data && res.data.code !== undefined) {
          serverCode = res.data.code;
          serverMsg = res.data.msg;
          serverData = res.data.data;
        } else {
          serverCode = 200;
          serverData = res.data || res;
        }

        if (serverCode === 200 || serverCode === 0) {
          const newAvatarUrl = serverData;
          localStorage.setItem('avatar', newAvatarUrl);
          this.userInfo.avatar = newAvatarUrl;
          const localData = JSON.parse(localStorage.getItem('user_local_custom_data') || '{}');
          localData.avatar = newAvatarUrl;
          localStorage.setItem('user_local_custom_data', JSON.stringify(localData));

          alert('头像更换成功！');
        } else {
          alert('上传失败：' + (serverMsg || '服务器未返回错误详情'));
        }
      } catch (error) {
        console.error('上传头像异常:', error);
        alert('网络异常或上传失败，请稍后再试');
      } finally {
        e.target.value = '';
      }
    },

    openAccountModal() {
      this.showAccountModal = true;
    },

    closeAccountModal() {
      this.showAccountModal = false;
      this.passwordForm = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    },

    // 打开更改密码模态框
    openChangePasswordModal() {
      this.closeAccountModal();
      this.showChangePasswordModal = true;
      this.verificationCode = '';
      this.passwordForm = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
    },

    // 关闭更改密码模态框
    closeChangePasswordModal() {
      this.showChangePasswordModal = false;
      this.passwordForm = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    },

    async handleSendVerifyCode() {
      if (!this.userInfo.email || this.userInfo.email === '暂未绑定') {
        alert('请先绑定邮箱！');
        return;
      }

      this.isLoading = true;
      try {
        const res = await request.post('/user/send-code', {
          email: this.userInfo.email
        });

        let code = res.code;
        if (res.data && res.data.code !== undefined) code = res.data.code;

        if (code === 200 || code === 0) {
          alert('验证码已发送，请查收邮件');
          this.startCountdown();
        } else {
          alert(res.msg || '发送失败');
        }
      } catch (error) {
        console.error(error);
        alert('网络错误，发送失败');
      } finally {
        this.isLoading = false;
      }
    },

    startCountdown() {
      this.countdown = 60;
      this.timer = setInterval(() => {
        if (this.countdown > 0) {
          this.countdown--;
        } else {
          clearInterval(this.timer);
          this.timer = null;
        }
      }, 1000);
    },

    // 确认更改密码
    confirmChangePassword: async function () {
      if (!this.verificationCode || this.verificationCode.length !== 6) {
        alert('请输入6位验证码');
        return;
      }
      if (!this.passwordForm.oldPassword || !this.passwordForm.newPassword) {
        alert('请填写完整的密码信息');
        return;
      }
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        alert('两次输入的新密码不一致');
        return;
      }

      const payload = {
        userId: this.userInfo.id,
        email: this.userInfo.email,
        code: this.verificationCode,
        oldPassword: this.passwordForm.oldPassword,
        newPassword: this.passwordForm.newPassword,
        confirmPassword: this.passwordForm.confirmPassword
      };

      try {
        const res = await request.post('/user/new-password', payload);

        let serverCode = res.code;
        let serverMsg = res.msg;
        if (res.data && res.data.code !== undefined) {
          serverCode = res.data.code;
          serverMsg = res.data.msg;
        }

        if (serverCode === 200 || serverCode === 0) {
          alert('密码修改成功！请重新登录');
          this.closeChangePasswordModal();
          this.handleLogout();
        } else {
          alert(serverMsg || '修改失败，请检查旧密码或验证码是否正确');
        }
      } catch (error) {
        console.error('修改密码请求异常:', error);
        alert('网络错误或服务器异常，请稍后再试');
      }
    },

    // 切换账号
    switchAccount() {
      this.closeAccountModal();
      this.showSwitchAccountModal = true;
    },

    closeSwitchAccountModal() {
      this.showSwitchAccountModal = false;
    },

    handleLogout() {
      localStorage.removeItem('token');
      localStorage.removeItem('userId');
      localStorage.removeItem('username');

      this.showSwitchAccountModal = false;

      this.$router.push({ name: 'login' });
    },

    //我的关注
    openFollowModal() {
      this.showFollowModal = true;
    },

    closeFollowModal() {
      this.showFollowModal = false;
      this.showFollowSearch = false;
      this.followSearchKeyword = '';
    },

    confirmUnfollow(user) {
      if (confirm(`确定要取消关注 ${user.nickname} 吗？`)) {
        alert(`已取消关注 ${user.nickname} （静态数据模拟，列表仍存在该人）`);
      }
    },

    // 打开我的收藏模态框
    openCollectionModal() {
      this.showCollectionModal = true;
    },

    // 关闭我的收藏模态框
    closeCollectionModal() {
      this.showCollectionModal = false;
      this.showCollectionSearch = false;
      this.collectionSearchKeyword = '';
    },

    // 确认跳转到收藏的帖子
    confirmNavigateToCollection(collection) {
      if (confirm(`确定要跳转到收藏：${collection.title} 吗？`)) {
        alert(`正在跳转到收藏：${collection.title}（功能暂未实现）`);
      }
    },

    //处理触发：仅保留了账号、关注、收藏
    handleManageItemClick(itemId) {
      if (itemId === 6) { // 账号管理
        this.openAccountModal();
      } else if (itemId === 5) { // 我的关注
        this.openFollowModal();
      } else if (itemId === 1) { // 我的收藏
        this.openCollectionModal();
      }
    }
  }
}
</script>

<style scoped>
/* 页面整体样式 */
.my-info-page {
  min-height: 100vh;
  background-color: #f9fafb;
  padding: 2rem;
  padding-top: 2rem;
  padding-left: 4rem; /* 为侧边栏预留空间 */
}

/* 主容器 */
.info-container {
  max-width: 56rem; /* 对应max-w-4xl */
  margin: 0 auto;
  background-color: #ffffff;
  border-radius: 0.75rem; /* 对应rounded-xl */
  box-shadow: 0 4px 6px -1px rgb(0 0 0 / 0.1), 0 2px 4px -2px rgb(0 0 0 / 0.1);
  padding: 1.5rem;
}

/* 页面标题 */
.page-title {
  font-size: 1.875rem; /* text-3xl */
  font-weight: 700;
  color: #111827; /* text-gray-900 */
  margin-bottom: 2rem;
}

/* 通用卡片样式 */
.info-card {
  border-radius: 0.5rem;
  background-color: #f9fafb;
  padding: 1.5rem;
  margin-bottom: 1.5rem;
}

/* 卡片标题 */
.card-title {
  font-size: 1.25rem; /* text-xl */
  font-weight: 600;
  color: #1f2937; /* text-gray-800 */
  margin: 0 0 1.25rem 0;
  padding-bottom: 0.75rem;
  border-bottom: 1px solid #e5e7eb; /* 分隔线 */
}

/* 基础信息卡片 */
.base-info-card {
  display: flex;
  flex-direction: column;
}

.base-info-content {
  display: flex;
  align-items: flex-start;
  gap: 2rem;
  margin-bottom: 1.5rem;
}

.avatar-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.user-avatar {
  width: 8rem;
  height: 8rem;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #e5e7eb;
  margin-bottom: 1rem;
}

.change-avatar-btn {
  padding: 0.375rem 0.75rem;
  background-color: #f3f4f6;
  border: 1px solid #d1d5db;
  border-radius: 0.375rem;
  color: #4b5563;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 0.875rem;
}
.change-avatar-btn:hover {
  background-color: #e5e7eb;
  color: #111827;
}

.info-list {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1rem;
  padding-top: 1rem;
}

.info-item {
  display: flex;
  align-items: center;
  font-size: 1rem;
}

.info-label {
  color: #6b7280; /* text-gray-500 */
  font-weight: 500;
  width: 8rem;
}

.info-value {
  color: #1f2937; /* text-gray-800 */
  flex: 1;
}

.edit-base-info-btn {
  align-self: flex-end;
  padding: 0.5rem 1rem;
  background-color: #2563eb; /* blue-600 */
  color: #ffffff;
  border: none;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: background-color 0.2s ease;
}
.edit-base-info-btn:hover {
  background-color: #1d4ed8; /* blue-700 */
}

/* 数据统计卡片 */
.stats-content {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}
@media (min-width: 768px) {
  .stats-content {
    flex-direction: row;
    justify-content: space-between;
  }
}

.stats-group {
  flex: 1;
}

/* 数据统计卡片内的项目列表（微调间距，适配长方形卡片） */
.stats-item-list {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
  gap: 1.25rem; /* 略微增大间距，让长方形卡片排列更美观 */
}

/* 长方形卡片样式（核心修改） */
.stats-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center; /* 垂直居中内容，适配长方形高度 */
  padding: 1.25rem 1rem; /* 上下内边距增大，凸显长方形 */
  background-color: #ffffff;
  border-radius: 0.5rem;
  min-width: 8rem; /* 增大最小宽度，拉长卡片 */
  min-height: 6.5rem; /* 新增最小高度，定义长方形比例 */
  box-shadow: 0 2px 4px rgb(0 0 0 / 0.05); /* 默认轻微阴影 */
  transition: all 0.2s ease; /* 过渡动画，让悬停效果更顺滑 */
}

/* 鼠标悬停时的阴影效果 */
.stats-item:hover {
  box-shadow: 0 4px 12px rgb(0 0 0 / 0.1); /* 加深阴影，提升层次感 */
  transform: translateY(-2px); /* 轻微上浮，增强交互体验 */
}

.stats-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #2563eb; /* blue-600 */
  margin-bottom: 0.5rem;
}

.stats-name {
  font-size: 0.875rem;
  color: #6b7280; /* text-gray-500 */
}

/* 个人管理卡片 */
.manage-btn-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(12rem, 1fr));
  gap: 1rem;
}

.manage-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 1.5rem 1rem;
  background-color: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: all 0.2s ease;
  gap: 0.75rem;
}
.manage-btn:hover {
  background-color: #f3f4f6;
  border-color: #d1d5db;
  transform: translateY(-2px);
}

.manage-btn-icon {
  width: 1.5rem;
  height: 1.5rem;
  color: #2563eb; /* blue-600 */
}

.manage-btn-text {
  font-size: 0.875rem;
  color: #1f2937; /* text-gray-800 */
  font-weight: 500;
}

.manage-btn.stroke-icon-btn .manage-btn-icon {
  fill: none; /* 取消填充 */
  stroke: currentColor; /* 添加描边颜色（继承文字颜色） */
  stroke-width: 2; /* 描边粗细，可调整 */
  stroke-linecap: round; /* 描边端点圆角，更美观 */
  stroke-linejoin: round; /* 描边拐角圆角，更美观 */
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

/* 单选按钮组 */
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

.radio-item:hover {
  background-color: #f3f4f6;
}

.radio-item input {
  cursor: pointer;
}

/* 按钮组 */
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

/* 账号管理模态框样式 */
.account-info-section {
  margin-bottom: 1.5rem;
  padding: 1rem;
  background-color: #f3f4f6;
  border-radius: 0.5rem;
}

.account-text {
  margin: 0;
  font-size: 1rem;
  color: #374151;
  text-align: center;
}

.account-actions {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.account-action-btn {
  padding: 0.75rem 1.5rem;
  border-radius: 0.5rem;
  border: 1px solid #d1d5db;
  background-color: #f9fafb;
  color: #4b5563;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.account-action-btn:hover {
  background-color: #f3f4f6;
  transform: translateY(-1px);
}

.account-action-btn.primary {
  background-color: #2563eb;
  color: white;
  border-color: #2563eb;
}

.account-action-btn.primary:hover {
  background-color: #1d4ed8;
}

/* 关注列表样式 */
.follow-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-height: 400px;
  overflow-y: auto;
  padding-right: 0.5rem;
}

.follow-list::-webkit-scrollbar {
  width: 6px;
}
.follow-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}
.follow-list::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 4px;
}
.follow-list::-webkit-scrollbar-thumb:hover {
  background: #9ca3af;
}

.follow-item {
  display: flex;
  align-items: center;
  padding: 0.75rem;
  border: 1px solid #e5e7eb;
  border-radius: 0.5rem;
  transition: all 0.2s ease;
}

.follow-item:hover {
  background-color: #f9fafb;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.user-avatar-sm {
  width: 3rem;
  height: 3rem;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 0.75rem;
}

.follow-info {
  flex: 1;
}

.follow-username {
  font-weight: 500;
  color: #1f2937;
}

.unfollow-btn {
  padding: 0.375rem 0.75rem;
  background-color: #dc2626; /* red-600 */
  color: white;
  border: none;
  border-radius: 0.375rem;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background-color 0.2s ease;
}

.unfollow-btn:hover {
  background-color: #b91c1c; /* red-700 */
}

/* 我的收藏列表样式 */
.collection-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-height: 400px; /* 设置最大高度以出现滚动条 */
  overflow-y: auto; /* 垂直滚动条 */
  padding-right: 0.5rem;
}

.collection-list::-webkit-scrollbar {
  width: 6px;
}

.collection-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 10px;
}

.collection-list::-webkit-scrollbar-thumb {
  background: #c5c5c5;
  border-radius: 10px;
}

.collection-list::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.collection-item {
  display: flex;
  align-items: flex-start;
  padding: 0.75rem;
  border: 1px solid #e5e7eb;
  border-radius: 0.5rem;
  transition: all 0.2s ease;
  cursor: pointer;
}

.collection-item:hover {
  background-color: #f3f4f6;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transform: translateY(-1px);
}

.collection-user-info {
  display: flex;
  flex: 1;
  gap: 0.75rem;
}

.user-avatar-xs {
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 0.75rem;
}

.collection-post-info {
  flex: 1;
}

.collection-username {
  font-size: 0.875rem;
  color: #6b7280; /* text-gray-500 */
  margin-bottom: 0.25rem;
}

.collection-title {
  font-weight: 700; /* 加粗 */
  color: #1f2937; /* text-gray-800 */
  margin-bottom: 0.25rem;
  font-size: 1rem;
}

.collection-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.25rem;
}

.collection-tag {
  padding: 0.125rem 0.5rem;
  background-color: #fef3c7; /* yellow-200 */
  color: #d97706; /* yellow-600 */
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 500;
}

/* 动画控制 */
.scale-enter-active {
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.scale-leave-active {
  transition: all 0.25s cubic-bezier(0.36, 0, 0.66, -0.56);
}

.scale-enter-from {
  opacity: 0;
  transform: scale(0);
}

.scale-leave-to {
  opacity: 0;
  transform: scale(0);
}

.scale-enter-to,
.scale-leave-from {
  opacity: 1;
  transform: scale(1);
}

.verify-tip {
  font-size: 0.875rem;
  color: #666;
  margin-bottom: 0.5rem;
  background: #eff6ff;
  padding: 0.5rem;
  border-radius: 4px;
}

.verify-code-row {
  display: flex;
  gap: 0.75rem;
}

.code-input {
  flex: 1; /* 输入框占据剩余空间 */
}

.send-code-btn {
  width: 7rem;
  padding: 0 0.5rem;
  font-size: 0.875rem;
  color: #2563eb;
  background-color: transparent;
  border: 1px solid #2563eb;
  border-radius: 0.375rem;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
}

.send-code-btn:hover {
  background-color: #eff6ff;
}

.send-code-btn.disabled {
  color: #9ca3af;
  border-color: #d1d5db;
  background-color: #f3f4f6;
  cursor: not-allowed;
}

.age-tag {
  margin-left: 0.5rem;
  color: #2563eb; /* 蓝色高亮 */
  font-weight: 600;
  font-size: 0.9em;
  background-color: #eff6ff;
  padding: 2px 6px;
  border-radius: 4px;
}

.completion-box {
  width: 100%;
  margin-top: 1.5rem; /* 与上方按钮拉开距离 */
  padding-top: 1rem;
  border-top: 1px dashed #e5e7eb; /* 加个虚线分割 */
}

.completion-text {
  display: flex;
  justify-content: space-between;
  font-size: 0.875rem;
  color: #4b5563;
  margin-bottom: 0.5rem;
}

.completion-num {
  font-weight: 700;
  color: #2563eb;
}

.progress-bg {
  width: 100%;
  height: 0.5rem; /* 8px高度 */
  background-color: #e5e7eb;
  border-radius: 9999px; /* 圆角 */
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background-color: #10b981; /* 绿色代表健康/完成，也可以用 #2563eb 蓝色 */
  border-radius: 9999px;
  transition: width 0.5s ease-in-out; /* 宽度变化的动画 */
}

.completion-tip {
  font-size: 0.75rem; /* 12px */
  color: #9ca3af;
  margin-top: 0.5rem;
  text-align: center;
  line-height: 1.4;
}

/* 搜索框 */
.header-actions {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.icon-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 0.25rem;
  border-radius: 0.25rem;
  color: #6b7280;
  display: flex; /* 修复图标垂直居中 */
  transition: all 0.2s;
}

.icon-btn:hover, .icon-btn:active {
  background-color: #f3f4f6;
  color: #2563eb; /* 悬停变蓝 */
}

.search-bar-box {
  margin-bottom: 1rem;
  animation: slideDown 0.2s ease-out;
}

.search-input {
  width: 100%;
  border-color: #2563eb; /* 搜索框默认高亮一点边框 */
  background-color: #f8fafc;
}

@keyframes slideDown {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.empty-tip {
  text-align: center;
  color: #9ca3af;
  padding: 2rem 0;
  font-size: 0.875rem;
}

</style>