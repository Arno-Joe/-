<template>
  <div class="setup-view min-h-screen bg-gradient-to-br from-gray-50 to-gray-100 flex flex-col items-center justify-center py-12 px-4 sm:px-6 lg:px-8">
    <div class="max-w-md w-full bg-white rounded-2xl shadow-sm p-8 border border-gray-200">
      <div class="text-center mb-8">
        <h1 class="text-3xl font-bold text-gray-900 mb-4">游戏设置</h1>
        <p class="text-gray-600">选择级牌开始游戏</p>
      </div>

      <div class="mb-6">
        <label for="level-card" class="block text-sm font-medium text-gray-700 mb-3">
          选择级牌：
        </label>
        <select
          id="level-card"
          v-model="levelCard"
          class="w-full p-3 text-lg border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-gray-500 focus:border-gray-500 transition"
        >
          <option value="2">2</option>
          <option value="3">3</option>
          <option value="4">4</option>
          <option value="5">5</option>
          <option value="6">6</option>
          <option value="7">7</option>
          <option value="8">8</option>
          <option value="9">9</option>
          <option value="10" selected>10</option>
          <option value="J">J</option>
          <option value="Q">Q</option>
          <option value="K">K</option>
          <option value="A">A</option>
        </select>
      </div>

      <div class="mb-6">
        <label class="block text-sm font-medium text-gray-700 mb-3">
          选择级牌花色：
        </label>
        <div class="grid grid-cols-4 gap-2">
          <button
            v-for="suit in suits"
            :key="suit.value"
            @click="selectSuit(suit.value)"
            :class="[
              'p-3 rounded-lg border text-center font-medium transition-colors duration-300',
              levelSuit === suit.value
                ? 'bg-gray-800 text-white border-gray-800'
                : 'bg-white text-gray-700 border-gray-300 hover:bg-gray-50'
            ]"
          >
            <div class="text-lg mb-1">{{ suit.symbol }}</div>
            <div class="text-xs">{{ suit.label }}</div>
          </button>
        </div>
      </div>

      <div class="mb-6">
        <div class="flex items-center justify-between mb-4">
          <span class="text-gray-700">游戏规则：</span>
          <span class="text-sm text-gray-500">掼蛋规则</span>
        </div>
        <ul class="space-y-2 text-sm text-gray-600">
          <li class="flex items-start">
            <span class="w-5 h-5 bg-gray-100 text-gray-600 rounded-full flex items-center justify-center mr-2 mt-0.5">1</span>
            <span>级牌：{{ getCurrentSuitSymbol }}{{ levelCard }}为万能牌</span>
          </li>
          <li class="flex items-start">
            <span class="w-5 h-5 bg-gray-100 text-gray-600 rounded-full flex items-center justify-center mr-2 mt-0.5">2</span>
            <span>支持各种牌型：单张、对子、顺子、炸弹等</span>
          </li>
          <li class="flex items-start">
            <span class="w-5 h-5 bg-gray-100 text-gray-600 rounded-full flex items-center justify-center mr-2 mt-0.5">3</span>
            <span>四张王牌（大小王各2张）组成天王炸</span>
          </li>
        </ul>
      </div>

      <div class="flex space-x-4">
        <button
          @click="goBack"
          class="flex-1 px-4 py-3 bg-gray-200 hover:bg-gray-300 text-gray-800 font-medium rounded-lg transition-colors duration-300"
        >
          返回
        </button>
        <button
          @click="handVueCheck"
          class="flex-1 px-4 py-3 bg-gray-800 hover:bg-gray-900 text-white font-medium rounded-lg transition-colors duration-300"
        >
          手牌准备
        </button>
      </div>

      <div class="mt-8 pt-6 border-t border-gray-200">
        <h3 class="text-lg font-semibold text-gray-800 mb-3">游戏说明</h3>
        <p class="text-sm text-gray-600">
          掼蛋是流行于中国江苏、安徽等地的一种扑克牌游戏。游戏需要4名玩家，两两一组进行对抗。
          通过设置页选择级牌后，系统会为每位玩家发13张牌，然后开始游戏。
        </p>
      </div>
    </div>
  </div>
</template>



<script>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'SetupView',
  setup() {
    const router = useRouter()
    const levelCard = ref('10')
    const levelSuit = ref('hearts') // 默认红桃

    const suits = [
      { value: 'clubs', label: '梅花', symbol: '♣' },
      { value: 'hearts', label: '红桃', symbol: '♥' },
      { value: 'diamonds', label: '方块', symbol: '♦' },
      { value: 'spades', label: '黑桃', symbol: '♠' }
    ]

    const getCurrentSuitSymbol = computed(() => {
      const suit = suits.find(s => s.value === levelSuit.value)
      return suit ? suit.symbol : ''
    })

    function selectSuit(suit) {
      levelSuit.value = suit
    }

    function handVueCheck() {
      // 保存级牌和花色到 localStorage
      localStorage.setItem('levelCard', levelCard.value)
      localStorage.setItem('levelSuit', levelSuit.value)
      // 跳转到玩家手牌页面，默认选择 me 角色
      router.push('/player/me')
    }

    function goBack() {
      router.push('/')
    }

    return {
      levelCard,
      levelSuit,
      suits,
      getCurrentSuitSymbol,
      selectSuit,
      handVueCheck,
      goBack
    }
  }
}
</script>



<style scoped>
.setup-view {
  background: transparent;
}


</style>
