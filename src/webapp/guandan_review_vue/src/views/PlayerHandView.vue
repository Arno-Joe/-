<template>
  <div class="player-hand-view min-h-screen bg-gray-50 relative">
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <!-- 快速切换玩家 -->
      <div class="mb-8">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-lg font-medium text-gray-900">切换玩家</h2>
          <div class="flex space-x-2">
            <button
                @click="openPopover('dealCards', $event)"
                class="px-3 py-1 text-sm bg-blue-100 text-blue-700 rounded-lg hover:bg-blue-200"
            >
              重新发牌
            </button>
            <button
                @click="openPopover('autoDealCards', $event)"
                class="px-3 py-1 text-sm bg-purple-100 text-purple-700 rounded-lg hover:bg-purple-200"
            >
              一键发牌
            </button>
            <button
                @click="startGame($event)"
                class="px-3 py-1 text-sm bg-green-100 text-green-700 rounded-lg hover:bg-green-200"
            >
              开始游戏
            </button>
          </div>
        </div>
        <div class="grid grid-cols-2 sm:grid-cols-4 gap-3">
          <button
              v-for="p in playerList"
              :key="p.id"
              @click="switchPlayer(p.id)"
              :class="[{
                'bg-blue-500 text-white shadow-lg': currentPlayer === p.id,
                'bg-white text-gray-800 hover:bg-gray-50 shadow hover:shadow-md': currentPlayer !== p.id
              }, 'px-4 py-3 rounded-lg text-center transition-all duration-200']"
          >
            <div class="font-medium">{{ p.name }}</div>
            <div class="text-xs opacity-75">{{ getPlayerHandCount(p.id) }}张</div>
          </button>
        </div>
      </div>

      <div class="grid grid-cols-1 gap-8">
        <!-- 第一行 -->
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <!-- 左侧：手牌列表 -->
          <div class="lg:col-span-2">
            <div class="bg-white rounded-xl shadow-lg overflow-hidden">
              <div class="px-6 py-4 border-b border-gray-200">
                <div class="flex items-center justify-between">
                  <h2 class="text-xl font-bold text-gray-800">手牌列表</h2>
                  <div class="flex space-x-3">
                    <button
                        @click="openPopover('clearHand', $event)"
                        class="px-4 py-2 bg-amber-500 hover:bg-amber-600 text-white rounded-lg transition-colors"
                    >
                      清空手牌
                    </button>
                    <button
                        @click="deleteSelected"
                        :disabled="selectedCard === null"
                        :class="[
                          'px-4 py-2 rounded-lg transition-colors',
                          selectedCard !== null ? 'bg-red-500 hover:bg-red-600 text-white' : 'bg-gray-300 text-gray-500 cursor-not-allowed'
                        ]"
                    >
                      删除选中
                    </button>
                  </div>
                </div>
              </div>

              <div class="p-6">
                <div v-if="hand.length === 0" class="text-center py-12">
                  <div class="text-6xl mb-4 opacity-50">🃏</div>
                  <h3 class="text-xl font-semibold text-gray-700 mb-2">手牌为空</h3>
                  <p class="text-gray-500">点击下方按钮添加扑克牌</p>
                </div>

                <div v-else class="flex flex-wrap gap-3 overflow-y-auto h-64">
                  <div
                      v-for="(card, index) in sortedHand"
                      :key="card.id"
                      @click="selectCard(index)"
                      :class="[
                        'card-item',
                        getCardColor(card.suit),
                        selectedCard === index ? 'selected' : ''
                      ]"
                  >
                    <div class="card-content">
                      <div class="card-rank">{{ card.rank || '' }}</div>
                      <div class="card-suit">{{ getSuitSymbol(card.suit) }}</div>
                      <div v-if="isJoker(card)" class="card-joker">
                        {{ card.suit === 'joker-red' ? '大王' : '小王' }}
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- 右侧：统计信息 -->
          <div class="lg:col-span-1">
            <div class="bg-white rounded-xl shadow-lg p-6 h-full">
              <h2 class="text-xl font-bold text-gray-800 mb-6">统计信息</h2>

              <div class="space-y-3">
                <div class="flex justify-between">
                  <span class="text-gray-600">当前手牌数：</span>
                  <span class="font-bold">{{ hand.length }} 张</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-600">花色分布：</span>
                  <span class="font-medium">{{ getSuitDistribution }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-600">可添加牌：</span>
                  <span class="font-medium">最多每张牌2副</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 第二行：添加扑克牌 -->
        <div class="bg-white rounded-xl shadow-lg p-6">
          <h2 class="text-xl font-bold text-gray-800 mb-6">添加扑克牌</h2>

          <!-- 普通花色 - 水平排列 -->
          <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
            <div
                v-for="suit in suits"
                :key="suit.id"
                class="suit-section p-4 rounded-lg"
                :class="suit.bgColor"
            >
              <h3 class="text-lg font-semibold text-white mb-3 flex items-center">
                <span>{{ suit.symbol }}</span>
                <span class="ml-2">{{ suit.name }}</span>
              </h3>
              <div class="grid grid-cols-4 gap-2">
                <button
                    v-for="rank in ranks"
                    :key="rank"
                    @click="addCard(suit.id, rank, $event)"
                    :disabled="isCardDisabled(suit.id, rank)"
                    :title="isCardDisabled(suit.id, rank) ? '该游戏牌已存在两张' : ''"
                    class="rank-btn"
                    :class="{ 'opacity-50 cursor-not-allowed': isCardDisabled(suit.id, rank) }"
                >
                  {{ rank }}
                </button>
              </div>
            </div>
          </div>

          <!-- 大小王 -->
          <div class="p-4 bg-gradient-to-r from-amber-400 to-amber-500 rounded-lg">
            <h3 class="text-lg font-semibold text-white mb-3">王牌</h3>
            <div class="grid grid-cols-2 gap-3">
              <button
                  @click="addCard('joker', 'joker-red', $event)"
                  :disabled="isCardDisabled('joker', 'joker-red')"
                  :title="isCardDisabled('joker', 'joker-red') ? '该游戏牌已存在两张' : ''"
                  class="joker-btn"
                  :class="[
                    isCardDisabled('joker', 'joker-red')
                    ? 'bg-red-500 opacity-50 cursor-not-allowed'
                    : 'bg-red-500 hover:bg-red-600'
                  ]"
              >
                大王
              </button>
              <button
                  @click="addCard('joker', 'joker-black', $event)"
                  :disabled="isCardDisabled('joker', 'joker-black')"
                  :title="isCardDisabled('joker', 'joker-black') ? '该游戏牌已存在两张' : ''"
                  class="joker-btn"
                  :class="[
                    isCardDisabled('joker', 'joker-black')
                    ? 'bg-gray-800 opacity-50 cursor-not-allowed'
                    : 'bg-gray-800 hover:bg-gray-900'
                  ]"
              >
                小王
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 气泡确认框（替代confirm） -->
    <div
        v-if="popover.visible"
        class="fixed z-50 bg-white rounded-lg shadow-lg p-4 w-64 transition-all duration-200 ease-out"
        :style="{
        top: `${popover.pos.top +8}px`,
        left: `${popover.pos.left - 124}px`,
        opacity: popover.visible ? 1 : 0,
        transform: popover.visible ? 'translateY(0)' : 'translateY(-4px)'
      }"
        @click.stop
    >
      <!-- 气泡箭头 -->
      <div class="absolute -top-2 left-1/2 -translate-x-1/2 w-4 h-4 bg-white rotate-45 shadow-sm"></div>
      <!-- 气泡内容 -->
      <h4 class="text-sm font-medium text-gray-800 mb-2">{{ popover.title }}</h4>
      <p class="text-xs text-gray-600 mb-3">{{ popover.content }}</p>
      <!-- 操作按钮 -->
      <div class="flex justify-end space-x-2">
        <button
            @click="closePopover"
            class="px-3 py-1 text-xs bg-gray-100 text-gray-700 rounded hover:bg-gray-200 transition-colors"
        >
          取消
        </button>
        <button
            @click="confirmPopover"
            class="px-3 py-1 text-xs bg-red-500 text-white rounded hover:bg-red-600 transition-colors"
        >
          确认
        </button>
      </div>
    </div>

    <!-- 气泡提示框（替代alert） -->
    <div
        v-if="toast.visible"
        class="absolute z-50 bg-white/95 backdrop-blur-md rounded-lg shadow-md px-3 py-2 text-xs text-gray-700 flex items-center gap-1 transition-all duration-200"
        :style="{
        top: `${toast.pos.top - 28}px`,
        left: `${toast.pos.left - 30}px`,
        opacity: toast.visible ? 1 : 0,
        transform: toast.visible ? 'translateY(0)' : 'translateY(4px)'
      }"
    >
      <svg class="h-4 w-4 text-amber-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
      </svg>
      {{ toast.content }}
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, watch, nextTick, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

export default {
  name: 'PlayerHandView',
  setup() {
    const route = useRoute()
    const router = useRouter()

    watch(
        () => route.params.id,
        (newId) => {
          if (newId && newId !== currentPlayer.value) {
            currentPlayer.value = newId
          }
        }
    )

    // 玩家信息
    const players = {
      me: { name: '我', title: '我的手牌' },
      next: { name: '下家', title: '下家的手牌' },
      opposite: { name: '对家', title: '对家的手牌' },
      previous: { name: '上家', title: '上家的手牌' }
    }

    // 获取当前玩家 ID
    const currentPlayer = ref(route.params.id || 'me')

    // 花色和点数
    const suits = [
      { id: 'spades', name: '黑桃', symbol: '♠', bgColor: 'bg-gray-800' },
      { id: 'hearts', name: '红桃', symbol: '♥', bgColor: 'bg-red-600' },
      { id: 'clubs', name: '梅花', symbol: '♣', bgColor: 'bg-green-700' },
      { id: 'diamonds', name: '方片', symbol: '♦', bgColor: 'bg-blue-600' }
    ]

    const ranks = ['2', '3', '4', '5', '6', '7', '8', '9', '10', 'J', 'Q', 'K', 'A']

    // 游戏状态
    const gameState = ref({
      me: [],
      next: [],
      opposite: [],
      previous: []
    })

    // 花色排序优先级
    const suitOrder = {
      'spades': 0,    // 黑桃
      'hearts': 1,    // 红桃
      'clubs': 2,     // 梅花
      'diamonds': 3,  // 方片
      'joker-red': 4, // 大王
      'joker-black': 4 // 小王
    };

    // 牌面大小顺序
    const rankOrder = {
      '2': 0, '3': 1, '4': 2, '5': 3, '6': 4, '7': 5,
      '8': 6, '9': 7, '10': 8, 'J': 9, 'Q': 10, 'K': 11, 'A': 12
    };

    // 创建一个新的计算属性用于排序后的手牌
    const sortedHand = computed(() => {
      return [...hand.value].sort((a, b) => {
        // 首先按花色排序
        const suitComparison = suitOrder[a.suit] - suitOrder[b.suit];
        if (suitComparison !== 0) {
          return suitComparison;
        }

        // 如果是王牌，大王排在小王前面
        if (a.suit.startsWith('joker') && b.suit.startsWith('joker')) {
          return a.suit === 'joker-red' ? -1 : 1;
        }

        // 同花色内按rank排序
        return rankOrder[a.rank] - rankOrder[b.rank];
      });
    });

    // 选中的牌
    const selectedCard = ref(null)

    // ===== 气泡交互相关（独立模块，不影响原有逻辑）=====
    const popover = ref({
      visible: false,
      type: '', // dealCards/autoDealCards/clearHand
      title: '',
      content: '',
      pos: { top: 0, left: 0 }
    })
    const toast = ref({
      visible: false,
      content: '',
      pos: { top: 0, left: 0 }
    })
    let toastTimer = null

    // 显示提示气泡（自动消失）
    const showToast = (content, pos) => {
      if (toastTimer) clearTimeout(toastTimer)
      toast.value = {
        visible: true,
        content,
        pos
      }
      toastTimer = setTimeout(() => {
        toast.value.visible = false
      }, 2500)
    }

    // 点击空白处关闭气泡
    const closePopover = () => {
      popover.value.visible = false
    }

    // 打开气泡确认框
    const openPopover = (type, e) => {
      e.stopPropagation()
      const rect = e.target.getBoundingClientRect()
      // 气泡位置计算
      popover.value.pos = {
        top: rect.top + window.scrollY + rect.height,
        left: rect.left + window.scrollX + rect.width/2
      }
      // 配置不同操作的气泡内容
      const configs = {
        dealCards: {
          title: '重新发牌',
          content: '确定要重新发牌吗？所有玩家的手牌将被重置。'
        },
        autoDealCards: {
          title: '一键发牌',
          content: '确定要一键发牌吗？所有玩家的手牌将被重置并随机分配。'
        },
        clearHand: {
          title: '清空手牌',
          content: `确定要清空${players[currentPlayer.value].name}的所有手牌吗？`
        }
      }
      popover.value = {
        ...popover.value,
        visible: true,
        type,
        ...configs[type]
      }
    }

    // 确认气泡操作
    const confirmPopover = () => {
      const { type } = popover.value
      // 执行对应原有逻辑
      if (type === 'dealCards') dealCards()
      if (type === 'autoDealCards') autoDealCards()
      if (type === 'clearHand') clearHand(true)
      closePopover()
    }

    // ===== 原有逻辑完全保留（仅替换内部的confirm/alert）=====
    const playerTitle = computed(() => {
      return players[currentPlayer.value]?.title || '手牌管理'
    })

    const hand = computed(() => {
      return gameState.value[currentPlayer.value] || []
    })

    const playerList = computed(() => {
      return Object.keys(players).map(id => ({
        id,
        name: players[id].name
      }))
    })

    // 加载游戏状态
    onMounted(() => {
      loadGameState()
      document.addEventListener('click', closePopover)
    })
    onUnmounted(() => {
      document.removeEventListener('click', closePopover)
      if (toastTimer) clearTimeout(toastTimer)
    })

    function startGame(e) {
      // 检查是否所有玩家都有27张牌
      const allPlayersHave27Cards = Object.values(gameState.value).every(
          playerHand => playerHand.length === 27
      );

      if (!allPlayersHave27Cards) {
        // 替换alert为气泡提示
        const rect = e.target.getBoundingClientRect()
        showToast('需要每个玩家都选择27张牌才能开始游戏！', {
          top: rect.top + window.scrollY,
          left: rect.left + window.scrollX + rect.width/2
        })
        return;
      }

      // 保存当前游戏状态后再跳转
      saveGameState();
      router.push('/game');
    }

    function loadGameState() {
      const savedState = localStorage.getItem('cardGameState')
      if (savedState) {
        gameState.value = JSON.parse(savedState)
      } else {
        // 如果没有保存的状态，初始化空状态
        gameState.value = {
          me: [],
          next: [],
          opposite: [],
          previous: []
        }
      }
    }

    function autoDealCards() {
      // 移除原有confirm，改为气泡触发后直接执行
      // 创建完整的牌组（每张牌2副）
      const fullDeck = [];

      // 添加普通牌（每种花色13张牌，每张2副）
      for (const suit of ['spades', 'hearts', 'clubs', 'diamonds']) {
        for (const rank of ranks) {
          const cardId = `${suit}-${rank}`;
          fullDeck.push({
            id: cardId,
            suit: suit,
            rank: rank,
            displayText: `${rank}${getSuitSymbol(suit) || ''}`
          });
          fullDeck.push({
            id: cardId,
            suit: suit,
            rank: rank,
            displayText: `${rank}${getSuitSymbol(suit) || ''}`
          });
        }
      }

      // 添加王牌（每张2副）
      fullDeck.push({
        id: 'joker-joker-red',  // 改为 suit-rank 格式
        suit: 'joker-red',
        rank: '',
        displayText: '大王'
      });
      fullDeck.push({
        id: 'joker-joker-red',  // 改为 suit-rank 格式
        suit: 'joker-red',
        rank: '',
        displayText: '大王'
      });
      fullDeck.push({
        id: 'joker-joker-black',  // 改为 suit-rank 格式
        suit: 'joker-black',
        rank: '',
        displayText: '小王'
      });
      fullDeck.push({
        id: 'joker-joker-black',  // 改为 suit-rank 格式
        suit: 'joker-black',
        rank: '',
        displayText: '小王'
      });

      // 洗牌算法（Fisher-Yates shuffle）
      for (let i = fullDeck.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [fullDeck[i], fullDeck[j]] = [fullDeck[j], fullDeck[i]];
      }

      // 初始化所有玩家手牌为空
      const newGameState = {
        me: [],
        next: [],
        opposite: [],
        previous: []
      };

      // 为每个玩家分配27张牌
      const players = ['me', 'next', 'opposite', 'previous'];
      let cardIndex = 0;

      // 给每个玩家分配27张牌
      for (const player of players) {
        for (let i = 0; i < 27; i++) {
          if (cardIndex < fullDeck.length) {
            newGameState[player].push(fullDeck[cardIndex]);
            cardIndex++;
          }
        }

        // 对每个玩家的手牌进行排序（使用与 sortedHand 相同的排序规则）
        newGameState[player].sort((a, b) => {
          // 首先按花色排序
          const suitComparison = suitOrder[a.suit] - suitOrder[b.suit];
          if (suitComparison !== 0) {
            return suitComparison;
          }

          // 如果是王牌，大王排在小王前面
          if (a.suit.startsWith('joker') && b.suit.startsWith('joker')) {
            return a.suit === 'joker-red' ? -1 : 1;
          }

          // 同花色内按rank排序
          return rankOrder[a.rank] - rankOrder[b.rank];
        });
      }

      // 更新游戏状态
      gameState.value = newGameState;
      saveGameState();

      // 强制触发视图更新
      nextTick();
    }

    function saveGameState() {
      localStorage.setItem('cardGameState', JSON.stringify(gameState.value))
    }

    function getPlayerHandCount(playerId) {
      return gameState.value[playerId]?.length || 0
    }

    function switchPlayer(playerId) {
      currentPlayer.value = playerId
      selectedCard.value = null
      // 更新路由但不触发页面重新加载
      router.push(`/player/${playerId}`)
    }

    function selectCard(index) {
      selectedCard.value = index
    }

    function addCard(suit, rank, e) {
      const cardId = `${suit}-${rank}`
      const isJoker = suit === 'joker'

      // 检查当前玩家手牌数是否已达上限
      if (hand.value.length >= 27) {
        const rect = e.target.getBoundingClientRect()
        showToast(`当前玩家手牌数已达上限（27张），无法继续添加手牌。`, {
          top: rect.top + window.scrollY,
          left: rect.left + window.scrollX + rect.width/2
        })
        return;
      }

      const newCard = {
        id: cardId,
        suit: isJoker ? rank : suit,
        rank: isJoker ? '' : rank,
        displayText: isJoker
            ? (rank === 'joker-red' ? '大王' : '小王')
            : `${rank}${getSuitSymbol(suit) || ''}`
      }

      // 检查整个游戏中是否已经有两张相同的牌
      let totalCardCount = 0;
      Object.values(gameState.value).forEach(playerHand => {
        totalCardCount += playerHand.filter(card => card.id === cardId).length;
      });

      if (totalCardCount >= 2) {
        const rect = e.target.getBoundingClientRect()
        showToast(`游戏中已经有两张 ${newCard.displayText} 了，不能再添加了。`, {
          top: rect.top + window.scrollY,
          left: rect.left + window.scrollX + rect.width/2
        })
        return;
      }

      gameState.value[currentPlayer.value].push(newCard);
      saveGameState();
    }

    function isCardDisabled(suit, rank) {
      const cardId = `${suit}-${rank}`;
      let totalCardCount = 0;
      Object.values(gameState.value).forEach(playerHand => {
        totalCardCount += playerHand.filter(card => card.id === cardId).length;
      });
      return totalCardCount >= 2;
    }

    function deleteSelected() {
      if (selectedCard.value !== null) {
        gameState.value[currentPlayer.value].splice(selectedCard.value, 1)
        selectedCard.value = null
        saveGameState()
      }
    }

    function clearHand(skipConfirm = false) {
      if (skipConfirm) {
        // 气泡确认后直接执行
        const playerNames = {
          me: '你',
          next: '下家',
          opposite: '对家',
          previous: '上家'
        }
        gameState.value[currentPlayer.value] = []
        selectedCard.value = null
        saveGameState()
        return
      }
      // 原有confirm已被气泡替代，此处保留兼容
      const playerNames = {
        me: '你',
        next: '下家',
        opposite: '对家',
        previous: '上家'
      }
      if (confirm(`确定要清空${playerNames[currentPlayer.value]}的所有手牌吗？`)) {
        gameState.value[currentPlayer.value] = []
        selectedCard.value = null
        saveGameState()
      }
    }

    function dealCards(skipConfirm = false) {
      if (skipConfirm) {
        // 气泡确认后直接执行
        gameState.value = {
          me: [],
          next: [],
          opposite: [],
          previous: []
        }
        saveGameState()
        return
      }
      // 原有confirm已被气泡替代，此处保留兼容
     // if (confirm('确定要重新发牌吗？所有玩家的手牌将被重置。')) {
        gameState.value = {
          me: [],
          next: [],
          opposite: [],
          previous: []
        }
        saveGameState()
      //}
    }

    function goBack() {
      router.push('/')
    }

    function getSuitSymbol(suit) {
      const symbols = {
        spades: '♠',
        hearts: '♥',
        clubs: '♣',
        diamonds: '♦'
      }
      return symbols[suit] || ''
    }

    function getCardColor(suit) {
      if (suit === 'hearts' || suit === 'diamonds' || suit === 'joker-red') {
        return 'text-red-600'
      } else if (suit === 'spades' || suit === 'clubs' || suit === 'joker-black') {
        return 'text-black'
      }
      return 'text-gray-800'
    }

    function isJoker(card) {
      return card.suit === 'joker-red' || card.suit === 'joker-black'
    }

    const getSuitDistribution = computed(() => {
      const distribution = {
        spades: 0,
        hearts: 0,
        clubs: 0,
        diamonds: 0,
        joker: 0
      }

      hand.value.forEach(card => {
        if (card.suit === 'joker-red' || card.suit === 'joker-black') {
          distribution.joker++
        } else if (distribution.hasOwnProperty(card.suit)) {
          distribution[card.suit]++
        }
      })

      return `♠${distribution.spades} ♥${distribution.hearts} ♣${distribution.clubs} ♦${distribution.diamonds} 🃏${distribution.joker}`
    })

    return {
      currentPlayer,
      playerTitle,
      hand,
      playerList,
      suits,
      ranks,
      selectedCard,
      switchPlayer,
      selectCard,
      addCard,
      deleteSelected,
      clearHand,
      dealCards,
      goBack,
      getPlayerHandCount,
      getSuitSymbol,
      getCardColor,
      isJoker,
      startGame,
      getSuitDistribution,
      isCardDisabled,
      sortedHand,
      autoDealCards,
      // 气泡相关方法
      popover,
      toast,
      openPopover,
      closePopover,
      confirmPopover
    }
  }
}
</script>

<style scoped>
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

.card-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.card-item.selected {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.3);
}

.card-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.card-rank {
  font-size: 1.5rem;
  font-weight: bold;
}

.card-suit {
  font-size: 2rem;
  margin-top: 4px;
}

.card-joker {
  font-size: 1.2rem;
  font-weight: bold;
}

.suit-section {
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.rank-btn {
  background-color: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  padding: 8px 4px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
  font-weight: bold;
}

.rank-btn:hover:not(:disabled) {
  background-color: rgba(255, 255, 255, 0.3);
  transform: scale(1.05);
}

.joker-btn {
  color: white;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  font-weight: bold;
  text-align: center;
}

.joker-btn:hover:not(:disabled) {
  transform: scale(1.05);
}

.rank-btn:disabled {
  cursor: not-allowed;
}

.joker-btn:disabled {
  cursor: not-allowed;
}

/* 气泡层级保证 */
:deep(.absolute.z-50) {
  z-index: 9999 !important;
}
</style>