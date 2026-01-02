<!-- src/views/MyInfoPage.vue -->
<template>
  <div class="my-info-page">
    <!-- 个人信息主容器 -->
    <div class="info-container">
      <!-- 页面标题 -->
      <h1 class="page-title">我的个人信息</h1>

      <!-- 基础信息模块 -->
      <div class="info-card base-info-card">
        <h2 class="card-title">基础信息</h2>
        <div class="base-info-content">
          <!-- 头像区域 -->
          <div class="avatar-wrap">
            <img
                :src="userInfo.avatar"
                alt="个人头像"
                class="user-avatar"
            >
            <button class="change-avatar-btn" @click="changeAvatar">更换头像</button>

            <input
                type="file"
                ref="fileInput"
                style="display:none"
                accept="image/*"
                @change="onFileChange"
            >
          </div>
          <!-- 信息列表 -->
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
              <span class="info-value">{{ userInfo.birthday }}</span>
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
        <!-- 将编辑按钮修改为 -->
        <button class="edit-base-info-btn" @click="openEditModal">编辑基础信息</button>
      </div>
      <div class="info-card stats-card">
        <h2 class="card-title">社交数据</h2>
        <div class="stats-content">
          <!-- 社交数据 -->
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
              <div class="stats-item">
                <span class="stats-value">{{ userStats.social.fansCount }}</span>
                <span class="stats-name">粉丝数</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 数据统计模块 -->
      <div class="info-card stats-card">
        <h2 class="card-title">游戏数据</h2>
        <div class="stats-content">
          <!-- 游戏数据 -->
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

      <!-- 个人管理功能模块 -->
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

    <!--模态框 -->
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

    <!-- 账号管理模态框 -->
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

    <!-- 更改密码模态框 -->
    <Transition name="scale">
      <div class="modal-overlay" v-if="showChangePasswordModal" @click="closeChangePasswordModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">更改密码</h3>
            <button class="modal-close-btn" @click="closeChangePasswordModal">×</button>
          </div>
          <div class="modal-body">
            <form class="password-form" @submit.prevent="confirmChangePassword">
              <!-- 旧密码 -->
              <!-- 旧密码 -->
              <div class="form-group">
                <label class="form-label">旧密码</label>
                <input
                    :type="showOldPassword ? 'text' : 'password'"
                    class="form-input password-input"
                    v-model="passwordForm.oldPassword"
                    placeholder="请输入旧密码"
                />
              </div>

              <!-- 新密码 -->
              <div class="form-group">
                <label class="form-label">新密码</label>
                <input
                    :type="showNewPassword ? 'text' : 'password'"
                    class="form-input password-input"
                    v-model="passwordForm.newPassword"
                    placeholder="请输入新密码"
                />
              </div>

              <!-- 确认新密码 -->
              <div class="form-group">
                <label class="form-label">确认新密码</label>
                <input
                    :type="showConfirmPassword ? 'text' : 'password'"
                    class="form-input password-input"
                    v-model="passwordForm.confirmPassword"
                    placeholder="请再次输入新密码"
                />
              </div>

              <!-- 按钮组 -->
              <div class="form-actions">
                <button type="button" class="btn-cancel" @click="closeChangePasswordModal">取消</button>
                <button type="submit" class="btn-save">确认</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 关注列表模态框 -->
    <Transition name="scale">
      <div class="modal-overlay" v-if="showFollowModal" @click="closeFollowModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">我的关注</h3>
            <button class="modal-close-btn" @click="closeFollowModal">×</button>
          </div>
          <div class="modal-body">
            <div class="follow-list">
              <div
                  class="follow-item"
                  v-for="follow in followList"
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

    <!-- 粉丝列表模态框 -->
    <Transition name="scale">
      <div class="modal-overlay" v-if="showFollowerModal" @click="closeFollowerModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">我的粉丝</h3>
            <button class="modal-close-btn" @click="closeFollowerModal">×</button>
          </div>
          <div class="modal-body">
            <div class="follower-list">
              <div
                  class="follower-item"
                  v-for="follower in followerList"
                  :key="follower.id"
              >
                <div class="follower-avatar">
                  <img :src="follower.avatar" :alt="follower.nickname" class="user-avatar-sm">
                </div>
                <div class="follower-info">
                  <div class="follower-username">{{ follower.nickname }}</div>
                </div>
                <button
                    class="follow-back-btn"
                    @click="confirmFollowBack(follower)"
                >
                  回关
                </button>
                <button
                    class="remove-follower-btn"
                    @click="confirmRemoveFollower(follower)"
                >
                  移除粉丝
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 黑名单列表模态框 -->
    <Transition name="scale">
      <div class="modal-overlay" v-if="showBlacklistModal" @click="closeBlacklistModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">我的黑名单</h3>
            <button class="modal-close-btn" @click="closeBlacklistModal">×</button>
          </div>
          <div class="modal-body">
            <div class="blacklist-list">
              <div
                  class="blacklist-item"
                  v-for="blacklistUser in blacklistList"
                  :key="blacklistUser.id"
              >
                <div class="blacklist-avatar">
                  <img :src="blacklistUser.avatar" :alt="blacklistUser.nickname" class="user-avatar-sm">
                </div>
                <div class="blacklist-info">
                  <div class="blacklist-username">{{ blacklistUser.nickname }}</div>
                </div>
                <button
                    class="remove-blacklist-btn"
                    @click="confirmRemoveFromBlacklist(blacklistUser)"
                >
                  移除黑名单
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>

    <!-- 浏览历史模态框 -->
    <Transition name="scale">
      <div class="modal-overlay" v-if="showHistoryModal" @click="closeHistoryModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">浏览历史</h3>
            <button class="modal-close-btn" @click="closeHistoryModal">×</button>
          </div>
          <div class="modal-body">
            <div class="history-list">
              <div
                  class="history-item"
                  v-for="history in historyList"
                  :key="history.id"
                  @click="confirmNavigateToPost(history)"
              >
                <div class="history-user-info">
                  <img :src="history.avatar" :alt="history.username" class="user-avatar-xs">
                  <div class="history-post-info">
                    <div class="history-username">{{ history.username }}</div>
                    <div class="history-title">{{ history.title }}</div>
                    <div class="history-tags">
                  <span
                      class="history-tag"
                      v-for="tag in history.tags"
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

    <!-- 我的收藏模态框 -->
    <Transition name="scale">
      <div class="modal-overlay" v-if="showCollectionModal" @click="closeCollectionModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h3 class="modal-title">我的收藏</h3>
            <button class="modal-close-btn" @click="closeCollectionModal">×</button>
          </div>
          <div class="modal-body">
            <div class="collection-list">
              <div
                  class="collection-item"
                  v-for="collection in collectionList"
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

  </div>
</template>

<script>
import request from '../utils/request';

export default {
  name: 'MyInfoPage',
  data() {
    return {
      // 基础个人信息
      userInfo: {
        id: "1", // ！！！必须有ID，否则接口报错
        avatar: "https://picsum.photos/200/200?random=10",
        nickname: "加载中...",
        phone: "暂未绑定", // 增加初始手机号
        email: "暂未绑定", // 增加初始邮箱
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
          fansCount: 342 // 粉丝数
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
        gender: '',   // 保留
        birthday: '', // 暂时静态处理
        signature: '' // 暂时静态处理
      },
      // 性别选项
      genderOptions: [
        { label: '男', value: '男' },
        { label: '女', value: '女' },
        { label: '保密', value: '保密' }
      ],
      // 个人管理功能列表
      manageItems: [
        {
          id: 1,
          name: "我的收藏",
          iconPath: "M5 4a2 2 0 012-2h6a2 2 0 012 2v14l-5-2.5L5 18V4z"
        },
        {
          id: 2,
          name: "浏览历史",
          iconPath: "M10 18a8 8 0 1 0 0-16 8 8 0 0 0 0 16Zm.75-13a.75.75 0 0 0-1.5 0v5c0 .414.336.75.75.75h4a.75.75 0 0 0 0-1.5h-3.25V5Z",
          isStroke: true
        },
        {
          id: 3,
          name: "我的黑名单",
          iconPath: "M6.28 5.22a.75.75 0 00-1.06 1.06L8.94 10l-3.72 3.72a.75.75 0 101.06 1.06L10 11.06l3.72 3.72a.75.75 0 101.06-1.06L11.06 10l3.72-3.72a.75.75 0 00-1.06-1.06L10 8.94 6.28 5.22z"
        },
        {
          id: 4,
          name: "我的粉丝",
          iconPath: "M10 5a3 3 0 1 1-6 0 3 3 0 0 1 6 0ZM1.615 16.428a1.224 1.224 0 0 1-.569-1.175 6.002 6.002 0 0 1 11.908 0c.058.467-.172.92-.57 1.174A9.953 9.953 0 0 1 7 18a9.953 9.953 0 0 1-5.385-1.572ZM16.25 5.75a.75.75 0 0 0-1.5 0v2h-2a.75.75 0 0 0 0 1.5h2v2a.75.75 0 0 0 1.5 0v-2h2a.75.75 0 0 0 0-1.5h-2v-2Z"
        },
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
      currentAccount: 'user@example.com', // 当前账号
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },

      //我的关注
      showFollowModal: false,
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

      // 我的粉丝
      showFollowerModal: false,
      followerList: [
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

      // 黑名单列表
      showBlacklistModal: false,
      blacklistList: [
        {
          id: 1,
          nickname: "恶意用户1",
          avatar: "https://picsum.photos/100/100?random=5"
        },
        {
          id: 2,
          nickname: "违规用户2",
          avatar: "https://picsum.photos/100/100?random=6"
        },
        {
          id: 3,
          nickname: "广告账号3",
          avatar: "https://picsum.photos/100/100?random=7"
        }
      ],

      // 浏览历史
      showHistoryModal: false,
      historyList: [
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

      // 我的收藏
      showCollectionModal: false,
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
      ]

    }
  },

  created() {
    // 读取本地个性化配置（性别、生日、签名）
    const localData = localStorage.getItem('user_local_custom_data');
    if (localData) {
      const parsed = JSON.parse(localData);
      if (parsed.birthday) this.userInfo.birthday = parsed.birthday;
      if (parsed.signature) this.userInfo.signature = parsed.signature;
      // 【新增】读取本地性别
      if (parsed.gender) this.userInfo.gender = parsed.gender;
    }

    // 获取服务器核心数据
    this.fetchUserInfo();
  },

  methods: {
    // 获取用户信息接口
    // 获取用户信息接口
    async fetchUserInfo() {
      try {
        // 1. 本地缓存 ID 清洗
        let storedUserId = localStorage.getItem('userId');
        if (storedUserId === 'undefined' || storedUserId === 'null' || storedUserId === '') {
          storedUserId = null;
        }

        // 2. 确定最终 ID
        const finalUid = storedUserId ? String(storedUserId) : String(this.userInfo.id);
        console.log('发起请求，使用ID:', finalUid);

        if (!finalUid || finalUid === 'undefined') {
          console.warn('ID无效，停止请求');
          return;
        }

        this.userInfo.id = finalUid;

        // 3. 发起请求
        // 注意：这里得到的结果 res，可能直接就是数据对象，也可能是 axios 的 response 对象
        const res = await request.get('/user/info', {
          params: { userId: finalUid }
        });

        console.log('后端返回的原始数据:', res); // 建议保留这行，方便调试

        // ================= 核心修复部分 =================
        // 判断 res 到底是在哪一层
        // 情况A：request.js 拦截器直接返回了 body (res.code 存在)
        // 情况B：返回的是 axios 原生对象 (res.data.code 存在)

        let serverData = null;
        if (res.code !== undefined) {
          serverData = res; // 情况A
        } else if (res.data && res.data.code !== undefined) {
          serverData = res.data; // 情况B
        } else {
          // 情况C：完全没找到 code，可能是直接返回了 data 数据（极少见）或者结构完全不对
          // 尝试直接用 res 当作数据源
          serverData = { code: 200, data: res.data || res };
        }

        // 4. 处理业务逻辑
        if (serverData.code === 200 || serverData.code === 0) {
          // 注意：有时候后端 data 是 null (比如只有 code:200)，需要给个空对象防止报错
          const data = serverData.data || {};

          console.log('解析到的用户数据:', data);

          // 数据回显（增加空值保护）
          this.userInfo.nickname = data.username || this.userInfo.nickname;
          this.userInfo.phone = data.phone || this.userInfo.phone; // 如果 data.phone 是 null，这行不会报错，会保持原值
          this.userInfo.email = data.email || this.userInfo.email;
          if (data.avatar) this.userInfo.avatar = data.avatar;
          if (data.createTime) this.userInfo.registerTime = data.createTime.replace('T', ' ');

        } else {
          // 获取错误提示
          const errorMsg = serverData.msg || serverData.message || '获取信息失败';
          console.error('业务报错:', errorMsg);
          // 可以在这里加个弹窗： alert(errorMsg);
        }
      } catch (e) {
        console.error('请求发生异常:', e);
      }
    },

    // 打开编辑模态框
    openEditModal() {
      // 将当前展示的数据同步到编辑表单对象中
      this.editForm = {
        username: this.userInfo.nickname,
        phone: this.userInfo.phone,
        email: this.userInfo.email,
        birthday: this.userInfo.birthday,
        signature: this.userInfo.signature,
        gender: this.userInfo.gender // 【新增】将当前显示的性别同步到表单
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

        // 1. 非空校验
        if (!this.editForm.username.trim() ||
            !this.editForm.phone.trim() ||
            !this.editForm.email.trim() ||
            !this.editForm.birthday || // 本地字段
            !this.editForm.signature.trim()) { // 本地字段
          alert('所有字段均不能为空，请检查输入');
          return;
        }

        // 2. 格式校验
        if (!emailRegex.test(this.editForm.email)) {
          alert('请输入正确的邮箱格式');
          return;
        }

        // 3. 准备发送给后端的数据 (Body)
        // 注意：只发送后端接口支持的字段 (username, phone, email, avatar)
        const updateBody = {
          username: this.editForm.username,
          phone: this.editForm.phone,
          email: this.editForm.email,
          avatar: this.userInfo.avatar // 头像保持原样（如果模态框里没有修改头像的功能）
        };

        console.log('正在提交修改，ID:', this.userInfo.id);

        // 4. 调用后端 PUT 接口
        // 语法：request.put(url, data, config)
        // userId 必须放在 config.params 中，才能拼接到 URL 后面 (?userId=xxx)
        const res = await request.put('/user/info', updateBody, {
          params: { userId: this.userInfo.id }
        });

        // 5. 解析响应 (兼容 request.js 拦截器和原生 axios)
        let serverCode, serverMsg;

        if (res.code !== undefined) {
          // 情况A：拦截器直接返回了数据体
          serverCode = res.code;
          serverMsg = res.msg;
        } else if (res.data && res.data.code !== undefined) {
          // 情况B：返回的是 axios 原生 response
          serverCode = res.data.code;
          serverMsg = res.data.msg;
        } else {
          // 情况C：未知结构
          serverCode = -1;
        }

        // 6. 处理结果
        if (serverCode === 200 || serverCode === 0) {
          // === A. 更新视图数据 (后端字段) ===
          this.userInfo.nickname = this.editForm.username;
          this.userInfo.phone = this.editForm.phone;
          this.userInfo.email = this.editForm.email;

          // === B. 本地化持久存储 (前端独有字段: 性别、生日、签名) ===
          // 更新视图
          this.userInfo.birthday = this.editForm.birthday;
          this.userInfo.signature = this.editForm.signature;
          this.userInfo.gender = this.editForm.gender;

          // 写入 LocalStorage
          const localData = JSON.parse(localStorage.getItem('user_local_custom_data') || '{}');
          localData.birthday = this.editForm.birthday;
          localData.signature = this.editForm.signature;
          localData.gender = this.editForm.gender;

          localStorage.setItem('user_local_custom_data', JSON.stringify(localData));

          alert('修改成功！');
          this.showEditModal = false;

          // 可选：修改成功后重新拉取一次最新信息
          // this.fetchUserInfo();
        } else {
          alert('保存失败：' + (serverMsg || '服务器未返回具体原因'));
        }
      } catch (error) {
        console.error('保存接口请求失败:', error);
        // 如果是 400，通常是 userId 没传对或者参数格式不对
        if (error.response && error.response.status === 400) {
          alert('请求参数错误(400)，请检查是否已登录');
        } else {
          alert('服务器连接异常，请稍后再试');
        }
      }
    },

    // 更换头像
    // 点击“更换头像”按钮触发
    changeAvatar() {
      this.$refs.fileInput.click(); // 触发隐藏的 file input
    },

// 选中图片后的处理
    onFileChange(e) {
      const file = e.target.files[0];
      if (!file) return;

      // 限制图片大小（localStorage 只有 5MB 限制，建议图片不要超过 1MB）
      if (file.size > 1024 * 1024) {
        alert('头像图片请小于 1MB');
        return;
      }

      const reader = new FileReader();
      reader.onload = (event) => {
        const base64Image = event.target.result;

        // 1. 更新当前视图显示
        this.userInfo.avatar = base64Image;

        // 2. 存入本地存储进行持久化
        const localData = JSON.parse(localStorage.getItem('user_local_custom_data') || '{}');
        localData.avatar = base64Image;
        localStorage.setItem('user_local_custom_data', JSON.stringify(localData));

        alert('头像已保存至本地');
      };
      reader.readAsDataURL(file); // 将图片转为 Base64 字符串
    },

    // 打开账号管理模态框
    openAccountModal() {
      this.showAccountModal = true;
    },

    // 关闭账号管理模态框
    closeAccountModal() {
      this.showAccountModal = false;
      // 重置密码表单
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

    // 确认更改密码
    confirmChangePassword() {
      // 验证表单数据
      if (!this.passwordForm.oldPassword) {
        alert('请输入旧密码！');
        return;
      }

      if (!this.passwordForm.newPassword) {
        alert('请输入新密码！');
        return;
      }

      if (!this.passwordForm.confirmPassword) {
        alert('请确认新密码！');
        return;
      }

      // 模拟旧密码验证（静态数据验证）
      const validOldPassword = '123456'; // 模拟当前密码为'123456'
      if (this.passwordForm.oldPassword !== validOldPassword) {
        alert('旧密码不正确！');
        return;
      }

      // 验证新密码与确认密码是否一致
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        alert('新密码与确认密码不一致！');
        return;
      }

      // 密码强度验证（简单验证）
      if (this.passwordForm.newPassword.length < 6) {
        alert('新密码长度至少为6位！');
        return;
      }

      // 确认更改
      if (confirm('确定要更改密码吗？')) {
        alert('密码修改成功！（临时效果，刷新页面后将恢复默认值）');
        this.closeChangePasswordModal();
      }
    },

    // 暂时实现切换账号功能（显示提示）
    switchAccount() {
      alert('切换账号功能暂未实现（临时效果）');
    },

    //我的关注
    openFollowModal() {
      this.showFollowModal = true;
    },

    closeFollowModal() {
      this.showFollowModal = false;
    },

    confirmUnfollow(user) {
      if (confirm(`确定要取消关注 ${user.nickname} 吗？`)) {
        //提示取消
        alert(`已取消关注 ${user.nickname} （静态数据模拟，列表仍存在该人）`);
      }
    },

    // 我的粉丝
    openFollowerModal() {
      this.showFollowerModal = true;
    },

    closeFollowerModal() {
      this.showFollowerModal = false;
    },

    confirmFollowBack(user) {
      if (confirm(`确定要回关 ${user.nickname} 吗？`)) {
        // 提示回关成功
        alert(`已成功回关 ${user.nickname}（静态数据模拟，刷新后恢复）`);
      }
    },

    confirmRemoveFollower(user) {
      if (confirm(`确定要将 ${user.nickname} 从粉丝中移除吗？`)) {
        // 提示移除成功
        alert(`已将 ${user.nickname} 从粉丝中移除（静态数据模拟，列表仍存在该人）`);
      }
    },

    // 打开黑名单模态框
    openBlacklistModal() {
      this.showBlacklistModal = true;
    },

    // 关闭黑名单模态框
    closeBlacklistModal() {
      this.showBlacklistModal = false;
    },

    // 确认移除黑名单用户
    confirmRemoveFromBlacklist(user) {
      if (confirm(`确定要将 ${user.nickname} 从黑名单中移除吗？`)) {
        // 提示移除成功
        alert(`已将 ${user.nickname} 从黑名单中移除（静态数据模拟，列表仍存在该人）`);
      }
    },

    // 打开浏览历史模态框
    openHistoryModal() {
      this.showHistoryModal = true;
    },

    // 关闭浏览历史模态框
    closeHistoryModal() {
      this.showHistoryModal = false;
    },

    // 确认跳转到帖子
    confirmNavigateToPost(post) {
      if (confirm(`确定要跳转到帖子：${post.title} 吗？`)) {
        // 这里暂时不实现真正的跳转，只是显示提示
        alert(`正在跳转到帖子：${post.title}（功能暂未实现）`);
      }
    },

    // 打开我的收藏模态框
    openCollectionModal() {
      this.showCollectionModal = true;
    },

// 关闭我的收藏模态框
    closeCollectionModal() {
      this.showCollectionModal = false;
    },

// 确认跳转到收藏的帖子
    confirmNavigateToCollection(collection) {
      if (confirm(`确定要跳转到收藏：${collection.title} 吗？`)) {
        // 这里暂时不实现真正的跳转，只是显示提示
        alert(`正在跳转到收藏：${collection.title}（功能暂未实现）`);
      }
    },

    //处理触发
    handleManageItemClick(itemId) {
      if (itemId === 6) { // 账号管理
        this.openAccountModal();
      } else if (itemId === 5) { // 我的关注
        this.openFollowModal();
      } else if (itemId === 4) { // 我的粉丝
        this.openFollowerModal();
      } else if (itemId === 3) { // 我的黑名单
        this.openBlacklistModal();
      } else if (itemId === 2) { // 浏览历史
        this.openHistoryModal();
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

.stats-group-title {
  font-size: 1rem;
  font-weight: 600;
  color: #374151; /* text-gray-700 */
  margin: 0 0 1rem 0;
  text-align: center;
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

/* 粉丝列表样式 */
.follower-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.follower-item {
  display: flex;
  align-items: center;
  padding: 0.75rem;
  border: 1px solid #e5e7eb;
  border-radius: 0.5rem;
  transition: all 0.2s ease;
}

.follower-item:hover {
  background-color: #f9fafb;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.follower-info {
  flex: 1;
  margin: 0 0.75rem;
}

.follower-username {
  font-weight: 500;
  color: #1f2937;
}

.follow-back-btn {
  padding: 0.375rem 0.75rem;
  background-color: #2563eb; /* blue-600 */
  color: white;
  border: none;
  border-radius: 0.375rem;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background-color 0.2s ease;
  margin-right: 0.5rem;
}

.follow-back-btn:hover {
  background-color: #1d4ed8; /* blue-700 */
}

.remove-follower-btn {
  padding: 0.375rem 0.75rem;
  background-color: #dc2626; /* red-600 */
  color: white;
  border: none;
  border-radius: 0.375rem;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background-color 0.2s ease;
}

.remove-follower-btn:hover {
  background-color: #b91c1c; /* red-700 */
}

/* 黑名单列表样式 */
.blacklist-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.blacklist-item {
  display: flex;
  align-items: center;
  padding: 0.75rem;
  border: 1px solid #e5e7eb;
  border-radius: 0.5rem;
  transition: all 0.2s ease;
}

.blacklist-item:hover {
  background-color: #f9fafb;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.blacklist-info {
  flex: 1;
  margin: 0 0.75rem;
}

.blacklist-username {
  font-weight: 500;
  color: #1f2937;
}

.remove-blacklist-btn {
  padding: 0.375rem 0.75rem;
  background-color: #ef4444; /* red-500 */
  color: white;
  border: none;
  border-radius: 0.375rem;
  cursor: pointer;
  font-size: 0.875rem;
  transition: background-color 0.2s ease;
}

.remove-blacklist-btn:hover {
  background-color: #dc2626; /* red-600 */
}

/* 浏览历史列表样式 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  max-height: 400px; /* 设置最大高度以出现滚动条 */
  overflow-y: auto; /* 垂直滚动条 */
  padding-right: 0.5rem;
}

.history-list::-webkit-scrollbar {
  width: 6px;
}

.history-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 10px;
}

.history-list::-webkit-scrollbar-thumb {
  background: #c5c5c5;
  border-radius: 10px;
}

.history-list::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.history-item {
  display: flex;
  align-items: flex-start;
  padding: 0.75rem;
  border: 1px solid #e5e7eb;
  border-radius: 0.5rem;
  transition: all 0.2s ease;
  cursor: pointer;
}

.history-item:hover {
  background-color: #f3f4f6;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transform: translateY(-1px);
}

.history-user-info {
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

.history-post-info {
  flex: 1;
}

.history-username {
  font-size: 0.875rem;
  color: #6b7280; /* text-gray-500 */
  margin-bottom: 0.25rem;
}

.history-title {
  font-weight: 700; /* 加粗 */
  color: #1f2937; /* text-gray-800 */
  margin-bottom: 0.25rem;
  font-size: 1rem;
}

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 0.25rem;
}

.history-tag {
  padding: 0.125rem 0.5rem;
  background-color: #e0e7ff; /* indigo-200 */
  color: #4f46e5; /* indigo-600 */
  border-radius: 9999px;
  font-size: 0.75rem;
  font-weight: 500;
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

/* 更精细的动画控制 */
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

</style>