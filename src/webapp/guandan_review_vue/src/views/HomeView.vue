<template>
  <div class="home-view min-h-screen bg-gradient-to-br from-gray-50 to-gray-100">
    <!-- 导航栏 -->
    <!--<nav class="bg-white shadow-sm border-b border-gray-200">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex items-center">
            <div class="flex-shrink-0 flex items-center">
              <span class="text-2xl font-bold text-gray-800">🎴 掼蛋</span>
            </div>
            <div class="hidden sm:ml-6 sm:flex sm:space-x-8">
              <router-link
                to="/"
                class="border-transparent text-gray-700 hover:text-gray-900 hover:border-gray-300 inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium border-b-2 border-gray-900"
              >
                首页
              </router-link>
              <router-link
                to="/setup"
                class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium"
              >
                游戏设置
              </router-link>
              <router-link
                  to="/player/me"
                  class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium"
              >
                我的手牌
              </router-link>
              <router-link
                  to="/player/next"
                  class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium"
              >
                下家手牌
              </router-link>
              <router-link
                  to="/player/opposite"
                  class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium"
              >
                对家手牌
              </router-link>
              <router-link
                  to="/player/previous"
                  class="border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300 inline-flex items-center px-1 pt-1 border-b-2 text-sm font-medium"
              >
                上家手牌
              </router-link>
            </div>
          </div>
        </div>
      </div>
    </nav> -->

    <!-- 主内容区 -->
    <main class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <!-- 英雄区域 -->
        <div class="text-center mb-16">
          <h1 class="text-4xl font-extrabold text-gray-900 sm:text-5xl md:text-6xl leading-loose">
            <span class="block stagger-animation">掼 蛋 扑 克 牌</span>
            <span class="block text-gray-700 mt-4 stagger-animation-delayed">模 拟 系 统</span>
          </h1>
          <p class="mt-6 max-w-md mx-auto text-base text-gray-600 sm:text-lg md:mt-8 md:text-xl md:max-w-3xl leading-relaxed">
            专业的掼蛋游戏复盘辅助工具，帮你记录、分析和管理牌局，提升游戏水平。
          </p>
        </div>

      <!-- 功能卡片 -->
      <div class="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-4 mb-16">
        <div class="bg-white overflow-hidden shadow-sm rounded-xl hover:shadow-md transition-shadow duration-300 border border-gray-200">
          <div class="p-6">
            <div class="flex items-center">
              <div class="flex-shrink-0">
                <div class="w-12 h-12 bg-gray-100 rounded-lg flex items-center justify-center">
                  <span class="text-2xl">🎮</span>
                </div>
              </div>
              <div class="ml-5">
                <h3 class="text-lg font-medium text-gray-900">游戏对战</h3>
                <p class="mt-1 text-sm text-gray-500">模拟真实掼蛋对局</p>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white overflow-hidden shadow-sm rounded-xl hover:shadow-md transition-shadow duration-300 border border-gray-200">
          <div class="p-6">
            <div class="flex items-center">
              <div class="flex-shrink-0">
                <div class="w-12 h-12 bg-gray-100 rounded-lg flex items-center justify-center">
                  <span class="text-2xl">🧠</span>
                </div>
              </div>
              <div class="ml-5">
                <h3 class="text-lg font-medium text-gray-900">智能记牌</h3>
                <p class="mt-1 text-sm text-gray-500">自动记忆已出牌型</p>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white overflow-hidden shadow-sm rounded-xl hover:shadow-md transition-shadow duration-300 border border-gray-200">
          <div class="p-6">
            <div class="flex items-center">
              <div class="flex-shrink-0">
                <div class="w-12 h-12 bg-gray-100 rounded-lg flex items-center justify-center">
                  <span class="text-2xl">📊</span>
                </div>
              </div>
              <div class="ml-5">
                <h3 class="text-lg font-medium text-gray-900">数据分析</h3>
                <p class="mt-1 text-sm text-gray-500">生成训练数据集</p>
              </div>
            </div>
          </div>
        </div>

        <div class="bg-white overflow-hidden shadow-sm rounded-xl hover:shadow-md transition-shadow duration-300 border border-gray-200">
          <div class="p-6">
            <div class="flex items-center">
              <div class="flex-shrink-0">
                <div class="w-12 h-12 bg-gray-100 rounded-lg flex items-center justify-center">
                  <span class="text-2xl">🎯</span>
                </div>
              </div>
              <div class="ml-5">
                <h3 class="text-lg font-medium text-gray-900">策略指导</h3>
                <p class="mt-1 text-sm text-gray-500">提供最佳出牌建议</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 开始游戏区域 -->
      <div class="bg-white rounded-2xl shadow-sm overflow-hidden border border-gray-200">
        <div class="px-6 py-12 sm:px-12 sm:py-16 lg:px-16">
          <div class="flex flex-col lg:flex-row lg:items-center lg:justify-between">
            <div class="flex-1">
              <h2 class="text-3xl font-extrabold text-gray-900 sm:text-4xl">
                <span class="block float-animation">上手试试？</span>
                <span class="block text-gray-600 mt-2 float-animation-sub">快速设置开始对局</span>
              </h2>
              <p class="mt-4 text-lg text-gray-600">
                设置游戏参数，选择随即或者自定义手牌，进入四人掼蛋对局，体验智能记牌和分析功能。
              </p>
            </div>
            <div class="mt-8 lg:mt-0 lg:ml-8">
              <div class="inline-flex rounded-lg shadow-sm">
                <router-link
                  to="/setup"
                  class="inline-flex items-center justify-center px-6 py-3 border border-transparent text-base font-medium rounded-lg text-white bg-gray-800 hover:bg-gray-900 transition-colors duration-300"
                >
                  开始游戏设置
                </router-link>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 玩家管理链接 -->
      <!-- <div class="mt-16">
        <h2 class="text-2xl font-bold text-gray-900 mb-6">玩家手牌管理</h2>
        <div class="grid grid-cols-2 gap-4 sm:grid-cols-4">
          <router-link
            v-for="player in players"
            :key="player.id"
            :to="`/player/${player.id}`"
            class="bg-white overflow-hidden rounded-xl shadow-sm hover:shadow-md transition-shadow duration-300 border border-gray-200"
          >
            <div class="px-5 py-6">
              <div class="flex items-center">
                <div :class="player.color" class="flex-shrink-0 w-12 h-12 rounded-lg flex items-center justify-center">
                  <span class="text-xl">{{ player.icon }}</span>
                </div>
                <div class="ml-4">
                  <h3 class="text-lg font-medium text-gray-900">{{ player.name }}</h3>
                  <p class="mt-1 text-sm text-gray-500">{{ player.description }}</p>
                </div>
              </div>
            </div>
          </router-link>
        </div>
      </div> -->

      <!-- 快速操作 -->
      <!-- <div class="mt-16 bg-white rounded-xl p-8 shadow-sm border border-gray-200">
        <h2 class="text-2xl font-bold text-gray-900 mb-6">快速操作</h2>
        <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <button
            @click="quickStart"
            class="bg-gray-50 overflow-hidden rounded-xl px-4 py-6 hover:bg-gray-100 transition-colors duration-300 border border-gray-200"
          >
            <div class="text-center">
              <span class="text-3xl mb-3 block">⚡</span>
              <h3 class="text-lg font-medium text-gray-900">快速开始</h3>
              <p class="mt-1 text-sm text-gray-500">使用默认设置立即开始</p>
            </div>
          </button>

          <button
            @click="manageCards"
            class="bg-gray-50 overflow-hidden rounded-xl px-4 py-6 hover:bg-gray-100 transition-colors duration-300 border border-gray-200"
          >
            <div class="text-center">
              <span class="text-3xl mb-3 block">🃏</span>
              <h3 class="text-lg font-medium text-gray-900">管理手牌</h3>
              <p class="mt-1 text-sm text-gray-500">编辑玩家手牌</p>
            </div>
          </button>

          <button
            @click="resetGame"
            class="bg-gray-50 overflow-hidden rounded-xl px-4 py-6 hover:bg-gray-100 transition-colors duration-300 border border-gray-200"
          >
            <div class="text-center">
              <span class="text-3xl mb-3 block">🔄</span>
              <h3 class="text-lg font-medium text-gray-900">重置游戏</h3>
              <p class="mt-1 text-sm text-gray-500">重新发牌开始</p>
            </div>
          </button>
        </div>
      </div> -->
    </main>
  </div>
</template>



<script>
import { useRouter } from 'vue-router'

export default {
  name: 'HomeView',
  setup() {
    const router = useRouter()

    const players = [
      { id: 'me', name: '我的手牌', icon: '👤', description: '管理我的13张手牌', color: 'bg-blue-100' },
      { id: 'next', name: '下家手牌', icon: '⬇️', description: '管理下家的手牌', color: 'bg-green-100' },
      { id: 'opposite', name: '对家手牌', icon: '⬆️', description: '管理对家的手牌', color: 'bg-yellow-100' },
      { id: 'previous', name: '上家手牌', icon: '⬅️', description: '管理上家的手牌', color: 'bg-purple-100' }
    ]

    function quickStart() {
      // 设置默认级牌
      localStorage.setItem('levelCard', '10')
      router.push('/game')
    }

    function manageCards() {
      router.push('/player/me')
    }

    function resetGame() {
      if (confirm('确定要重置游戏吗？所有手牌将被重新发牌。')) {
        localStorage.removeItem('cardGameState')
        location.reload()
      }
    }

    return {
      players,
      quickStart,
      manageCards,
      resetGame
    }
  }
}
</script>



<style scoped>
/* 现有的样式 */
.card-item {
  width: 80px;
  height: 112px;
  border: 2px solid #ddd;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 添加浮动动画样式 */
.float-animation {
  animation: gentleFloat 4s ease-in-out infinite;
  display: inline-block;
}

.float-animation-sub {
  animation: gentleFloat 4s ease-in-out infinite;
  animation-delay: 0.5s;
  display: inline-block;
}

@keyframes gentleFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
}

.card-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

/* 修改按钮的悬停效果 */
.inline-flex.rounded-lg.shadow-sm a {
  transition: all 0.3s ease-in-out !important;  display: inline-block;}

.inline-flex.rounded-lg.shadow-sm a:hover {
  transform: scale(1.05);}

/* 背景扑克牌符号装饰 - 密集小图案轮播版本 */
.home-view {
  position: relative;
  overflow: hidden;
}

.home-view::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
      url("data:image/svg+xml,%3Csvg width='24' height='24' viewBox='0 0 24 24' xmlns='http://www.w3.org/2000/svg'%3E%3Ccircle cx='12' cy='12' r='2' fill='%239ca3af' fill-opacity='0.6'/%3E%3C/svg%3E");
  background-size: 40px 40px;
  opacity: 0.15;
  z-index: 0;
  pointer-events: none;
  animation:
      cyclePatterns 16s infinite,
      flowBackground 10s linear infinite;
}

/* 流动动画 - 向左上角缓慢移动 */
@keyframes flowBackground {
  0% {
    background-position: 0 0;
  }
  100% {
    background-position: -40px -40px;
  }
}

/* 四种简约几何图案定义，带渐变过渡效果 */
@keyframes cyclePatterns {
  0%, 20% {
    /* 圆点图案 */
    background-image:
        url("data:image/svg+xml,%3Csvg width='24' height='24' viewBox='0 0 24 24' xmlns='http://www.w3.org/2000/svg'%3E%3Ccircle cx='12' cy='12' r='2' fill='%239ca3af' fill-opacity='0.6'/%3E%3C/svg%3E");
  }
  25%, 45% {
    /* 方格图案 */
    background-image:
        url("data:image/svg+xml,%3Csvg width='24' height='24' viewBox='0 0 24 24' xmlns='http://www.w3.org/2000/svg'%3E%3Crect x='6' y='6' width='12' height='12' fill='%239ca3af' fill-opacity='0.6'/%3E%3C/svg%3E");
  }
  50%, 70% {
    /* 三角形图案 */
    background-image:
        url("data:image/svg+xml,%3Csvg width='24' height='24' viewBox='0 0 24 24' xmlns='http://www.w3.org/2000/svg'%3E%3Cpolygon points='12,4 18,20 6,20' fill='%239ca3af' fill-opacity='0.6'/%3E%3C/svg%3E");
  }
  75%, 95% {
    /* 菱形图案 */
    background-image:
        url("data:image/svg+xml,%3Csvg width='24' height='24' viewBox='0 0 24 24' xmlns='http://www.w3.org/2000/svg'%3E%3Cpolygon points='12,4 20,12 12,20 4,12' fill='%239ca3af' fill-opacity='0.6'/%3E%3C/svg%3E");
  }

  /* 渐变过渡关键帧 */
  22.5%, 47.5%, 72.5%, 97.5% {
    opacity: 0.08;
  }

  2.5%, 27.5%, 52.5%, 77.5% {
    opacity: 0.15;
  }
}

/* 确保内容层在背景之上 */
.home-view > main {
  position: relative;
  z-index: 1;
}

</style>
