<template>
  <div class="game-view min-h-screen bg-green-900">
    <!-- 游戏界面 -->
    <div class="game-container">
      <!-- 顶部：对家 -->
      <div class="player-area top">
        <div class="player-info">
          <span class="player-name">对家</span>
          <span class="card-count">{{ getHandCount('opposite') }}张</span>
        </div>
        <!-- 对家的手牌 -->
        <div class="my-hand hand-container horizontal">
          <div v-if="opposite.length === 0" class="empty-hand">
            手牌为空
          </div>
          <div v-else class="other-player-hand hand-scrollable">
            <div
                v-for="(card, index) in opposite"
                :key="index"
                @click="toggleCard(index , 'opposite')"
                :class="[
                'hand-card',
                getCardClass(card),
                selectedCards.has(index) && currentPlayer === 'opposite' ? 'selected' : ''
              ]"
            >
              {{ card.displayText || card.rank }}
            </div>
          </div>
        </div>
      </div>

      <!-- 左侧：上家 -->
      <div class="player-area left">
        <div class="player-info">
          <span class="player-name">上家</span>
          <span class="card-count">{{ getHandCount('previous') }}张</span>
        </div>
        <!-- 上家的手牌 -->
        <div class="my-hand hand-container vertical">
          <div v-if="previous.length === 0" class="empty-hand">
            手牌为空
          </div>
          <div v-else class="other-player-hand hand-scrollable-vertical">
            <div
                v-for="(card, index) in previous"
                :key="index"
                @click="toggleCard(index , 'previous')"
                :class="[
          'hand-card',
          getCardClass(card),
          selectedCards.has(index) && currentPlayer === 'previous'? 'selected' : ''
        ]"
            >
              {{ card.displayText || card.rank }}
            </div>
          </div>
        </div>
      </div>

      <!-- 中央：游戏区域 -->
      <div class="game-center">
        <!-- 级牌显示 -->
        <div class="level-card">
          级牌：{{ levelCard }}
        </div>

        <!-- 出牌区域 -->
        <div class="played-cards">
          <div class="text-center mb-4">
            <div class="text-yellow-300 font-bold">上一手出牌：{{ PrePlayerName }}</div>
            <div class="text-white mt-1">{{ currentCardType }}</div>
            <div class="text-white mt-1">{{ LastCard }}</div>
          </div>

          <!-- 出牌历史 -->
          <div class="game-controls">
            <div class="controls-container">
              <div class="player-turn">
                当前轮到：<span class="font-bold">{{ currentPlayerName }}</span>
              </div>

              <div class="action-buttons">
                <button
                    @click="playCards"
                    :disabled="selectedCards.size === 0 || !isRightType "
                    :class="[
              'btn-play',
              selectedCards.size > 0 && isRightType ? 'enabled' : 'disabled'
            ]"
                >
                  出牌
                </button>

                <button
                    @click="passTurn"
                    class="btn-pass"
                >
                  过牌
                </button>

                <button
                    @click="generateTrainingData"
                    :class="[
              'btn-data',
              currentPlayer === 'me' ? 'enabled' : 'disabled'
            ]"
                >
                  完成对局
                </button>
              </div>

              <div class="game-actions">
                <button
                    @click="endGame"
                    class="btn-end"
                >
                  结束游戏
                </button>

                <button
                    @click="restartGame"
                    class="btn-restart"
                >
                  重新开始
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：下家 -->
      <div class="player-area right">
        <div class="player-info">
          <span class="player-name">下家</span>
          <span class="card-count">{{ getHandCount('next') }}张</span>
        </div>
        <!-- 下家的手牌 -->
        <div class="my-hand hand-container vertical">
          <div v-if="next.length === 0" class="empty-hand">
            手牌为空
          </div>
          <div v-else class="other-player-hand hand-scrollable-vertical">
            <div
                v-for="(card, index) in next"
                :key="index"
                @click="toggleCard(index , 'next')"
                :class="[
          'hand-card',
          getCardClass(card),
          selectedCards.has(index) && currentPlayer === 'next' ? 'selected' : ''
        ]"
            >
              {{ card.displayText || card.rank }}
            </div>
          </div>
        </div>
      </div>

      <!-- 底部：我 -->
      <div class="player-area bottom">
        <div class="player-info">
          <span class="player-name">我</span>
          <span class="card-count">{{ getHandCount('me') }}张</span>
        </div>
        <!-- 我的手牌 -->
        <div class="my-hand hand-container horizontal">
          <div v-if="myHand.length === 0" class="empty-hand">
            手牌为空
          </div>
          <div v-else class="hand-cards hand-scrollable">
            <div
                v-for="(card, index) in myHand"
                :key="index"
                @click="toggleCard(index , 'me')"
                :class="[
                'hand-card',
                getCardClass(card),
                selectedCards.has(index) && currentPlayer === 'me' ? 'selected' : ''
              ]"
            >
              {{ card.displayText || card.rank }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 返回按钮 -->
    <button
        @click="goHome"
        class="back-home"
    >
      返回首页
    </button>
    <!-- 自定义确认弹窗 -->
    <div v-show="showConfirmModal" class="fixed inset-0 flex items-center justify-center z-50 bg-black/50 backdrop-blur-sm">
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-md mx-4 transform transition-all duration-300 ease-in-out"
           :class="showConfirmModal ? 'opacity-100 scale-100' : 'opacity-0 scale-95'">
        <div class="p-6">
          <!-- 弹窗标题 -->
          <h3 class="text-xl font-bold text-gray-800 mb-4">{{ confirmModal.title }}</h3>
          <!-- 弹窗内容 -->
          <p class="text-gray-600 mb-6">{{ confirmModal.content }}</p>
          <!-- 按钮组 -->
          <div class="flex justify-end space-x-3">
            <button
                @click="handleConfirmCancel"
                class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300 transition-colors focus:outline-none focus:ring-2 focus:ring-gray-300 focus:ring-offset-2"
            >
              {{ confirmModal.cancelText || '取消' }}
            </button>
            <button
                @click="handleConfirmOk"
                class="px-4 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition-colors focus:outline-none focus:ring-2 focus:ring-red-400 focus:ring-offset-2"
            >
              {{ confirmModal.confirmText || '确认' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>


<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'GameView',
  setup() {
    const router = useRouter()
    
    // 游戏状态
    const levelCard = ref(localStorage.getItem('levelCard') || '10')
    const currentPlayer = ref('me')
    const PrePlayer = ref('previous')
    const selectedCards = ref(new Set())
    const playHistory = ref([])
    const currentCardType = ref('无')
    const preCardType = ref('无')
    const isRightType = ref(true)
    const LastCard = ref('无')
    const passes = ref(0)
    const lastCardValue = ref([])


    const showConfirmModal = ref(false)
    const confirmModal = ref({
      title: '确认操作',
      content: '',
      confirmText: '确认',
      cancelText: '取消',
      onConfirm: null,
      onCancel: null
    })



    
    // 玩家手牌（模拟数据）
    const gameState = ref({
      me: [],
      next: [],
      opposite: [],
      previous: []
    })

    const initial_GameState = ref({
      me: [],
      next: [],
      opposite: [],
      previous: []
    })
    
    // 计算属性
    const currentPlayerName = computed(() => {
      const names = {
        me: '我',
        next: '下家',
        opposite: '对家',
        previous: '上家'
      }
      return names[currentPlayer.value] || currentPlayer.value
    })

    const PrePlayerName = computed(() => {
      const names = {
        me: '我',
        next: '下家',
        opposite: '对家',
        previous: '上家'
      }
      return names[PrePlayer.value] || PrePlayer.value
    })
    
    const myHand = computed(() => {
      return gameState.value.me || []
    })

    const next = computed(() => {
      return gameState.value.next || []
    })

    const opposite = computed(() => {
      return gameState.value.opposite || []
    })

    const previous = computed(() => {
      return gameState.value.previous || []
    })

    const recentHistory = computed(() => {
      return playHistory.value.slice(-5).reverse()
    })
    
    // 生命周期
    onMounted(() => {
      loadGameState()
      if (myHand.value.length === 0) {
        simulateInitialHands()
      }
    })
    
    // 方法


    const handleConfirmCancel = () => {
      showConfirmModal.value = false
      if (typeof confirmModal.value.onCancel === 'function') {
        confirmModal.value.onCancel()
      }
      resetConfirmModal()
    }

    const handleConfirmOk = () => {
      showConfirmModal.value = false
      if (typeof confirmModal.value.onConfirm === 'function') {
        confirmModal.value.onConfirm()
      }
      resetConfirmModal()
    }

    const resetConfirmModal = () => {
      confirmModal.value = {
        title: '确认操作',
        content: '',
        confirmText: '确认',
        cancelText: '取消',
        onConfirm: null,
        onCancel: null
      }
    }

    const showCustomConfirm = (options) => {
      confirmModal.value = {
        title: options.title || '确认操作',
        content: options.content || '',
        confirmText: options.confirmText || '确认',
        cancelText: options.cancelText || '取消',
        onConfirm: options.onConfirm || null,
        onCancel: options.onCancel || null
      }
      showConfirmModal.value = true
    }

    function loadGameState() {

        const savedState = localStorage.getItem('cardGameState')
        const savedInitialState = localStorage.getItem('cardGameState')
        if (savedState !== null) {
          gameState.value = JSON.parse(savedState)
        }
        if (savedInitialState !== null) {
          initial_GameState.value = JSON.parse(savedInitialState)
        }
        //initial.value = false

      sortAllPlayersHands();
    }

    function simulateInitialHands() {
      gameState.value = {
        me: [
          { suit: 'hearts', rank: 'A', displayText: 'A♥' },
          { suit: 'spades', rank: 'K', displayText: 'K♠' },
          { suit: 'diamonds', rank: 'Q', displayText: 'Q♦' },
          { suit: 'clubs', rank: 'J', displayText: 'J♣' },
          { suit: 'hearts', rank: '10', displayText: '10♥' }
        ],
        next: [
          { suit: 'spades', rank: '2', displayText: '2♠' },
          { suit: 'hearts', rank: '3', displayText: '3♥' }
        ],
        opposite: [
          { suit: 'diamonds', rank: '4', displayText: '4♦' },
          { suit: 'clubs', rank: '5', displayText: '5♣' }
        ],
        previous: [
          { suit: 'joker-red', displayText: '大王' },
          { suit: 'joker-black', displayText: '小王' }
        ]
      }
    }

    function sortAllPlayersHands() {
      // 定义牌面大小映射
      const RANK_ORDER = {
        '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9,
        '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14,
        'joker-black': 15, 'joker-red': 16
      }

      // 对每个玩家的手牌进行排序
      const players = ['me', 'next', 'opposite', 'previous']
      players.forEach(player => {
        if (gameState.value[player] && gameState.value[player].length > 0) {
          gameState.value[player].sort((a, b) => {
            // 先按牌面大小排序
            // 级牌特殊处理
            const isALevel = a.rank === levelCard.value;
            const isBLevel = b.rank === levelCard.value;

            if (isALevel && !isBLevel) return 1;  // A是级牌，B不是，A排前面
            if (!isALevel && isBLevel) return -1;   // B是级牌，A不是，B排前面
            if (isALevel && isBLevel) {
              // 两张都是级牌，按花色排序
              const suitOrder = { 'spades': 1, 'hearts': 2, 'diamonds': 3, 'clubs': 4 };
              return (suitOrder[a.suit] || 5) - (suitOrder[b.suit] || 5);
            }
            const rankDiff = (RANK_ORDER[a.rank] || 0) - (RANK_ORDER[b.rank] || 0)
            if (rankDiff !== 0) {
              return rankDiff
            }
            // 如果牌面相同，按花色排序（黑桃>红心>方块>梅花）
            const suitOrder = { 'spades': 1, 'hearts': 2, 'diamonds': 3, 'clubs': 4 }
            return (suitOrder[a.suit] || 5) - (suitOrder[b.suit] || 5)
          })
        }
      })
    }

    
    function getHandCount(player) {
      return gameState.value[player]?.length || 0
    }
    
    function getCardClass(card) {
      if (card.suit === 'hearts' || card.suit === 'diamonds' || card.suit === 'joker-red') {
        return 'card-red'
      } else if (card.suit === 'spades' || card.suit === 'clubs' || card.suit === 'joker-black') {
        return 'card-black'
      }
      return ''
    }
    
    function toggleCard(index , player) {
      if(currentPlayer.value && currentPlayer.value === player){
        if (selectedCards.value.has(index)) {
          selectedCards.value.delete(index)
        } else {
          selectedCards.value.add(index)
        }
      }
      testType();
    }


    function cardTypeCompare(card1, card2){
      const RANK_ORDER = {
        '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9,
        '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14,
        'joker-black': 15, 'joker-red': 16
      };
      let index = 0;
      while (
          (card1[index].suit === 'hearts' && card1[index].rank === levelCard.value )
          || (card2[index].suit === 'hearts' && card2[index].rank === levelCard.value )
          ){
        if(index < card1.length - 1) {
          index++;
        }else{
          break
        }
      }
      const rank1 = RANK_ORDER[card1[0].rank] || 0;
      const rank2 = RANK_ORDER[card2[0].rank] || 0;

      if (rank1 > rank2) {
        return card2[0].rank !== levelCard.value;
      } else {
        return card1[0].rank === levelCard.value;
      }

    }



    function isLarger(card1, card2, cardType){
      const RANK_ORDER = {
        '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9,
        '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14,
        'joker-black': 15, 'joker-red': 16
      };

      if (cardType === '单张') {
        const rank1 = RANK_ORDER[card1[0].rank] || 0;
        const rank2 = RANK_ORDER[card2[0].rank] || 0;

        if (rank1 > rank2) {
          return card2[0].rank !== levelCard.value;
        } else {
          return card1[0].rank === levelCard.value;
        }
      }else if(cardType === '对子'){
        return cardTypeCompare(card1, card2)
      }else if(cardType === '三同张' || cardType === '钢板' || cardType === '三带二'){
        return cardTypeCompare(card1, card2)
      }else if(cardType === '连对'){
        return cardTypeCompare(card1, card2)
      }else if(cardType === '顺子' || cardType === '同花顺'){
        return cardTypeCompare(card1, card2)
      }else if(cardType === '天王炸弹'){
        return true
      }else{
        if(card1.length === card2.length){
          return cardTypeCompare(card1, card2)
        }else{
          return card1.length > card2.length
        }
      }
    }
/*
    function testType(){
      const currentPlayerHand = getCurrentPlayerHand();
      const selectedCardsArray = Array.from(selectedCards.value)
          .sort((a, b) => a - b)
          .map(index => currentPlayerHand[index]);

      const cardType = identifyCardType(selectedCardsArray);
      if(cardType === '未知' ){
        isRightType.value = false;
      } else {
        if(preCardType === '无'){
          isRightType.value = true;
        } else if(cardType.includes('炸') || cardType.includes('同花顺')) {
          isRightType.value = true;
        }
        // 其他情况需要比较牌型是否一致
        else if(cardType !== preCardType.value) {
          isRightType.value = false;
        }
        else {
          isRightType.value = true;
        }
      }

        if(isRightType.value === true && preCardType.value !== '无'){
          if(lastCardValue){
            if(isLarger(selectedCardsArray, lastCardValue.value, preCardType)){
              isRightType.value = true;
            }else{
              isRightType.value = false;
            }
          }
        }


    }*/

    function testType(){
      const currentPlayerHand = getCurrentPlayerHand();
      const selectedCardsArray = Array.from(selectedCards.value)
          .sort((a, b) => a - b)
          .map(index => currentPlayerHand[index]);

      const cardType = identifyCardType(selectedCardsArray);
      if(cardType === '未知' ){
        isRightType.value = false;
        return;
      }

      // 如果还没有出过牌（第一手牌）
      if(preCardType.value === '无'){
        isRightType.value = true;
        return;
      }

      // 如果要出的牌是炸弹或同花顺，可以直接出
    /*  if(cardType.includes('炸') || cardType.includes('同花顺')) {
        isRightType.value = true;
        return;
      }*/

      // 其他情况需要比较牌型是否一致
      if(cardType !== preCardType.value) {
        isRightType.value = false;
        return;
      }

      // 牌型一致时，比较牌的大小
      if(lastCardValue.value && lastCardValue.value.length > 0){
        isRightType.value = isLarger(selectedCardsArray, lastCardValue.value, preCardType.value);
      } else {
        isRightType.value = true;
      }
    }



    function playCards() {
      if (selectedCards.value.size === 0) {
        alert('请选择要出的牌！')
        return
      }

      // 获取选中的牌（根据当前玩家）
      const currentPlayerHand = getCurrentPlayerHand()
      const cards = Array.from(selectedCards.value)
          .sort((a, b) => a - b)
          .map(index => currentPlayerHand[index])

      // 识别牌型
      const cardType = identifyCardType(cards)
      currentCardType.value = cardType
      if(currentCardType === '未知'){
        alert('请选择正确的牌型！');
        return;
      }
      // 记录出牌历史
      playHistory.value.push({
        player: currentPlayerName.value,
        action: 'play',
        cards: cards,
        type: cardType,
        timestamp: new Date().toLocaleTimeString()
      })
      lastCardValue.value = cards;
      LastCard.value = lastCards(cards);

      // 从手牌中移除（根据当前玩家）
      removeCardsFromPlayer(currentPlayer.value, cards)

      // 清空选择
      selectedCards.value.clear()

      // 切换到下一个玩家
      nextTurn()

      // 保存游戏状态
      saveGameState()
    }

    function lastCards(cards) {
      let cardText = '';
      for(let i = 0; i < cards.length; i++){
        cardText += cards[i].displayText || cards[i].rank;
        cardText += ' '
      }
      return cardText;
    }


    function getCurrentPlayerHand() {
      switch(currentPlayer.value) {
        case 'me':
          return myHand.value
        case 'next':
          return gameState.value.next || []
        case 'opposite':
          return gameState.value.opposite || []
        case 'previous':
          return gameState.value.previous || []
        default:
          return []
      }
    }

    function removeCardsFromPlayer(playerType, cards) {
      cards.forEach((_, index) => {
        const realIndex = Array.from(selectedCards.value).sort((a, b) => b - a)[index]
        switch(playerType) {
          case 'me':
            gameState.value.me.splice(realIndex, 1)
            break
          case 'next':
            gameState.value.next.splice(realIndex, 1)
            break
          case 'opposite':
            gameState.value.opposite.splice(realIndex, 1)
            break
          case 'previous':
            gameState.value.previous.splice(realIndex, 1)
            break
        }
      })
    }


    function passTurn() {
      playHistory.value.push({
        player: currentPlayerName.value,
        action: 'pass',
        timestamp: new Date().toLocaleTimeString()
      })
      
      currentCardType.value = '过牌'
      passes.value += 1;
      nextTurn()
    }
    
    function nextTurn() {
      PrePlayer.value = currentPlayer.value;
      if(currentCardType.value !== '过牌') {
        preCardType.value = currentCardType.value;
      }
      if(passes.value >= 3){
        preCardType.value = '无'
        currentCardType.value = '无'
        passes.value = 0;
        lastCardValue.value = null;
      }
      const players = ['me', 'next', 'opposite', 'previous']
      const currentIndex = players.indexOf(currentPlayer.value)
      currentPlayer.value = players[(currentIndex + 1) % players.length]
      selectedCards.value.clear()
    }

    /**
     * 顺子判断逻辑
     */
    function isStraight(sortedUniqueValues, wildcardCount) {
      const totalCardsNeeded = 5;
      const totalAvailableCards = sortedUniqueValues.length + wildcardCount;

      if (totalAvailableCards < totalCardsNeeded) {
        return false;
      }

      if (sortedUniqueValues.length === 0) {
        return wildcardCount >= totalCardsNeeded;
      }

      for (let i = 0; i < sortedUniqueValues.length; i++) {
        let currentWildcards = wildcardCount;
        let currentSequenceLength = 1;
        let nextExpectedValue = sortedUniqueValues[i] + 1;

        for (let j = i + 1; j < sortedUniqueValues.length; j++) {
          const currentValue = sortedUniqueValues[j];

          if (currentValue === nextExpectedValue) {
            currentSequenceLength++;
            nextExpectedValue++;
          } else if (currentValue > nextExpectedValue) {
            const gaps = currentValue - nextExpectedValue;
            if (currentWildcards >= gaps) {
              currentWildcards -= gaps;
              currentSequenceLength += gaps + 1;
              nextExpectedValue = currentValue + 1;
            } else {
              break;
            }
          }
        }

        if (currentSequenceLength < totalCardsNeeded) {
          const needed = totalCardsNeeded - currentSequenceLength;
          if (currentWildcards >= needed) {
            return true;
          }
        } else {
          return true;
        }
      }

      return false;
    }

    /**
     * 判断普通牌是否同花色（用于同花顺）
     */
    function isSameSuit(normalCards) {
      if (normalCards.length === 0) return false;
      const firstCard = normalCards.find(card => !(card.suit === 'hearts' && card.rank === levelCard)) || normalCards[0];
      const targetSuit = firstCard.suit;

      return normalCards.every(card => {
        if (card.suit === 'hearts' && card.rank === levelCard) {
          return true;
        }
        return card.suit === targetSuit;
      });
    }

    function identifyCardType(cards) {
      /*if (cards.length === 0) return '无'
      if (cards.length === 1) return '单张'
      if (cards.length === 2) {
        if (cards[0].rank === cards[1].rank) return '对子'
        return '两张牌'
      }
      if (cards.length === 3) return '三张'
      if (cards.length === 4) return '炸弹'
      if (cards.length >= 5) return '顺子或连对'
      return '未知牌型'*/
        if (cards.length === 0) return '未知';

        const RANK_ORDER = { '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9, '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14, 'joker-black': 15, 'joker-red': 16 }
        const jokers = cards.filter(c => c.suit.includes('joker'));
        const normalCards = cards.filter(c => !c.suit.includes('joker'));
        const wildcards = normalCards.filter(c => c.suit === 'hearts' && c.rank === levelCard.value);
        const realCards = normalCards.filter(c => !(c.suit === 'hearts' && c.rank === levelCard.value));
        const wcCount = wildcards.length;
        const jokerCount = jokers.length;
        const hasJoker = jokerCount > 0;

        if (cards.length === 4) {
          const blackJ = jokers.filter(c => c.suit === 'joker-black').length;
          const redJ = jokers.filter(c => c.suit === 'joker-red').length;
          if (blackJ === 2 && redJ === 2) {
            return '天王炸';
          }
        }

        const valueMap = new Map();
        realCards.forEach(card => {
          const value = RANK_ORDER[card.rank];
          if (value === undefined) {
            console.warn('无效牌值：', card.rank);
            return;
          }
          valueMap.set(value, (valueMap.get(value) || 0) + 1);
        });
        const values = Array.from(valueMap.keys()).sort((a, b) => a - b);
        const counts = Array.from(valueMap.values()).sort((a, b) => b - a);

        switch (cards.length) {
          case 1: return '单张';
          case 2:
            if (jokerCount === 2) return '单张';
            if (values.length === 1 && (counts[0] + wcCount) === 2) return '对子';
            break;
          case 3:
            if (values.length === 1 && (counts[0] + wcCount) === 3) return '三同张';
            break;
          case 4:
            if (values.length === 1 && (counts[0] + wcCount) === 4) return '四连炸';
            break;
          case 5:
            if (values.length === 1 && (counts[0] + wcCount) === 5) return '五连炸';
            if (!hasJoker) {
              if (isStraight(values, wcCount)) {
                if (isSameSuit(normalCards)) {
                  return '同花顺';
                }
                return '顺子';
              }
            }
            if (values.length <= 2 && !hasJoker) {
              if ((counts[0] >= 3 || counts[0] + wcCount >= 3) &&
                  (counts.length > 1 && (counts[1] >= 2 || counts[1] + (wcCount - (counts[0] >= 3 ? 0 : 3 - counts[0])) >= 2) ||
                      (counts[0] + wcCount >= 5))) {
                return '三带二';
              }
            }
            break;
          case 6:
            if (values.length === 1 && (counts[0] + wcCount) === 6) return '六连炸';
            if (!hasJoker) {
              // 钢板（两个三张）
              if (values.length === 2 &&
                  (((counts[0] + wcCount) === 3 || counts[0] === 3) && (counts[1] + (wcCount - (counts[0] === 3 ? 0 : 3 - counts[0]))) === 3) &&
                  Math.abs(values[0] - values[1]) === 1) {
                return '钢板';
              }
              if (values.length === 3 ){
                if(Math.abs(values[0] - values[1])+Math.abs(values[1] - values[2])+Math.abs(values[2] - values[0])===4){
                  if(wcCount === 2 && counts[0] !== 3){
                    return '连对'
                  }else if(wcCount === 1 && counts[0] !== 3){
                    return '连对'
                  }else if(wcCount === 0 && counts[0] === 2){
                    return '连对'
                  }
                }
              }
            }
            break;
          case 7:
            if (values.length === 1 && (counts[0] + wcCount) === 7) return '七连炸';
            break;
          case 8:
            if (values.length === 1 && (counts[0] + wcCount) === 8) return '八连炸';
            break;
        }

        return '未知';
    }
    
    function generateTrainingData() {
      if (currentPlayer.value !== 'me') {
        alert('只有在你的回合才能生成训练数据！')
        return
      }
      
      const data = {
        timestamp: new Date().toISOString(),
        levelCard: levelCard.value,
        myHand: myHand.value,
        playHistory: playHistory.value,
        gameState: gameState.value
      }
      
      // 创建并下载 JSON 文件
      const dataStr = JSON.stringify(data, null, 2)
      const dataBlob = new Blob([dataStr], { type: 'application/json' })
      const url = URL.createObjectURL(dataBlob)
      const link = document.createElement('a')
      link.href = url
      link.download = `掼蛋训练数据_${new Date().toISOString().slice(0, 19).replace(/:/g, '-')}.json`
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(url)
      
      alert('训练数据已生成并下载！')
    }
    
    function saveGameState() {
      localStorage.setItem('cardGameState', JSON.stringify(gameState.value))
    }
    
    function endGame() {
      showCustomConfirm({
        title: '结束游戏',
        content: '确定要结束当前游戏吗？',
        confirmText: '确认结束',
        cancelText: '取消',
        onConfirm: () => {
          router.push('/chat')
        }
      });
      //if (confirm('确定要结束当前游戏吗？')) {
      //router.push('/chat')
      //}
    }
    
    function restartGame() {
      showCustomConfirm({
        title: '重新开始',
        content: '确定要重新开始游戏吗？当前游戏进度将丢失。',
        confirmText: '重新开始',
        cancelText: '取消',
        onConfirm: () => {
          localStorage.setItem('cardGameState', JSON.stringify(initial_GameState.value))
          location.reload()
        }
      });
     // if (confirm('确定要重新开始游戏吗？当前游戏进度将丢失。')) {
        //localStorage.removeItem('cardGameState')
      //  localStorage.setItem('cardGameState', JSON.stringify(initial_GameState.value))
        //simulateInitialHands()
       // location.reload()
      //}
    }
    
    function goHome() {
      router.push('/chat')
    }
    
    return {
      levelCard,
      currentPlayer,
      selectedCards,
      playHistory,
      currentCardType,
      isRightType,
      LastCard,
      currentPlayerName,
      PrePlayerName,
      preCardType,
      myHand,
      next,
      opposite,
      previous,
      recentHistory,
      getHandCount,
      getCardClass,
      toggleCard,
      playCards,
      passTurn,
      generateTrainingData,
      endGame,
      restartGame,
      goHome,
      // 弹窗相关
      showConfirmModal,
      confirmModal,
      handleConfirmOk,
      handleConfirmCancel

    }
  }
}
</script>

<style scoped>

.game-view {
  background: linear-gradient(135deg, #add8e6 0%, #87ceeb 100%);  min-height: 100vh;  position: relative;}

.game-container {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr 1fr 1fr 1fr 1fr 1fr 1fr 1fr; /* 10等列 */
  grid-template-rows: auto 1fr 1fr 1fr 1fr 1fr 1fr 1fr 1fr auto; /* 10行，边缘自适应，中间等分 */
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
  height: auto;
  /* calc(100vh - 200px) */
}

.player-area {
  background: rgba(0, 0, 0, 0.3);  border-radius: 15px;  border: 2px solid rgba(255, 255, 255, 0.1);  display: flex;  flex-direction: column;  justify-content: center;  align-items: center;  padding: 20px;  position: relative;}

/* 调整各玩家区域在10行10列网格中的位置 */
.player-area.top {
  grid-column: 1 / span 10;  /* 横跨所有10列 */  grid-row: 1;               /* 放置在第1行 */}

.player-area.bottom {
  grid-column: 1 / span 10;  /* 横跨所有10列 */  grid-row: 10;              /* 放置在第10行 */  min-height: 180px;}

.player-area.left {
  grid-column: 1;            /* 放置在第1列 */  grid-row: 2 / span 8;      /* 纵跨第2到第9行 */}

.player-area.right {
  grid-column: 10;           /* 放置在第10列 */  grid-row: 2 / span 8;      /* 纵跨第2到第9行 */}

.game-center {
  grid-column: 2 / span 8;   /* 占据中间8列 */
  grid-row: 2 / span 8;      /* 占据中间8行 */
  background: rgba(0, 0, 0, 0.4);
  border-radius: 20px;
  border: 3px solid #d4af37;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 30px;
  min-width: 300px;
  max-width: 600px;
  min-height: 300px;
  max-height: 400px;
}

.player-info {
  color: white;  font-weight: bold;  font-size: 1.2rem;  margin-bottom: 10px;  display: flex;  flex-direction: column;  align-items: center;}

.card-count {
  background: rgba(255, 255, 255, 0.2);  padding: 4px 12px;  border-radius: 20px;  font-size: 0.9rem;  margin-top: 5px;}

.level-card {
  position: absolute;  top: 20px;  right: 20px;  background: linear-gradient(135deg, #d4af37 0%, #f0e68c 100%);  color: #1a1a1a;  padding: 10px 20px;  border-radius: 50px;  font-weight: bold;  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);}

.played-cards {
  text-align: center;  color: white;}

.play-history {
  margin-top: 20px;  background: rgba(0, 0, 0, 0.3);  padding: 15px;  border-radius: 10px;  max-height: 200px;  overflow-y: auto;}

/* 新增的固定尺寸手牌容器样式 */
.hand-container {
  display: flex;  justify-content: center;  align-items: center;  width: 100%;  height: 370px; /* 统一高度，支持垂直滚动 */  position: relative;}

.hand-container.horizontal {
  height: 100px;  width: 100%;}

.hand-container.vertical {
  height: 200px;  width: 370px; }

/* 调整滚动容器 */
.hand-scrollable,
.hand-scrollable-vertical {
  width: 100%;  height: 100%;  padding: 5px;  box-sizing: border-box;}

.hand-scrollable {
  overflow-x: hidden;  overflow-y: auto; /* 改为垂直滚动 */  white-space: normal;}

.hand-scrollable-vertical {
  overflow-y: auto;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
}

/* 手牌样式 */
.hand-card {
  flex-shrink: 0;  width: 50px;  height: 70px;  margin: 2px -20px;  position: relative;  z-index: 1;  display: flex;  flex-direction: column;  justify-content: flex-start;  align-items: flex-start;  padding: 5px;  box-sizing: border-box;}

.other-player-hand > div:first-child,
.hand-cards > div:first-child {
  margin-left: 2px;}

.other-player-hand > div:last-child,
.hand-cards > div:last-child {
  margin-right: 2px;}

/* 确保我和对家的手牌水平排列 */
.player-area.top .other-player-hand,
.player-area.bottom .hand-cards {
  flex-direction: row !important;  /* 强制水平排列 */  flex-wrap: nowrap;               /* 不换行 */}

/* 我和对家的手牌样式调整 */
.player-area.top .hand-card,
.player-area.bottom .hand-card {
  margin: 0 -20px;  /* 水平重叠 */}

.player-area.top .other-player-hand > div:first-child,
.player-area.bottom .hand-cards > div:first-child {
  margin-left: 2px;}

.player-area.top .other-player-hand > div:last-child,
.player-area.bottom .hand-cards > div:last-child {
  margin-right: 2px;}

/* 上家手牌：横向排两行，每行开头对齐+牌水平重叠 */
.player-area.right .other-player-hand,
.player-area.left .other-player-hand {
  display: flex !important;
  flex-wrap: wrap !important;
  flex-direction: row !important;
  align-items: flex-start;
  /* 关键：用padding-left固定每行开头位置，抵消子元素的负margin偏移 */
  padding: 10px 10px 10px 40px !important; /* 左侧补30px，刚好抵消下面的margin-left: -20px */
  width: 100%;
  min-height: 140px; /* 足够容纳两行牌 */
  box-sizing: border-box; /* 避免padding撑大宽度 */
}

.player-area.right .hand-card,
.player-area.left .hand-card {
  margin: 0 0 0 -40px !important; /* 只给左侧负边距，实现水平重叠（右侧无负边距，避免行尾偏移） */
  transform: none;
  width: 50px;
  height: 70px;
  position: relative;
  z-index: 1;
}

/* 确保每行首尾对齐 */
.player-area.right .other-player-hand > div:first-child,
.player-area.left .other-player-hand > div:first-child {
  margin-left: 0;
}

.player-area.right .other-player-hand > div:last-child,
.player-area.left .other-player-hand > div:last-child {
  margin-right: 0;
}

/* 手牌区域容器 */
.other-player-hand,
.hand-cards {
  display: flex;  flex-direction: column; /* 统一垂直排列 */  flex-wrap: wrap;  gap: 5px;  width: 100%;  height: 100%;  justify-content: center;  align-content: flex-start;}

.other-player-hand {
  flex-direction: row;}

.hand-cards {
  flex-direction: row;}

.hand-card:hover {
  transform: translateY(-3px);  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);}

.hand-card.selected {
  border-color: #ffd700;  box-shadow: 0 0 10px rgba(255, 215, 0, 0.5);  transform: translateY(-5px);}

.card-red {
  color: #e63946;}

.card-black {
  color: black;}

.empty-hand {
  color: rgba(255, 255, 255, 0.5);  font-style: italic;  padding: 20px;}

.game-controls {
  position: relative;  bottom: auto;  left: auto;  min-width: 250px;  margin-top: 20px;}

.controls-container {
  display: flex;  flex-direction: column;  gap: 10px;}

.played-cards {
  display: flex;  flex-direction: column;  align-items: center;  width: 100%;}

.player-turn {
  color: #ffd700;  font-size: 1.2rem;  text-align: center;  font-weight: bold;}

.action-buttons {
  display: flex;  justify-content: center;  gap: 15px;}

.action-buttons button {
  padding: 12px 30px;  border: none;  border-radius: 8px;  font-size: 0.9rem;  font-weight: bold;  cursor: pointer;  transition: all 0.3s ease;  max-height: 100px;  max-width: 200px;}

.btn-play.enabled {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);  color: white;}

.btn-play.enabled:hover {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);  transform: scale(1.05);}

.btn-play.disabled {
  background: #6b7280;  color: #d1d5db;  cursor: not-allowed;}

.btn-pass {
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);  color: white;}

.btn-pass:hover {
  background: linear-gradient(135deg, #4b5563 0%, #374151 100%);  transform: scale(1.05);}

.btn-data.enabled {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);  color: white;}

.btn-data.enabled:hover {
  background: linear-gradient(135deg, #1d4ed8 0%, #1e40af 100%);  transform: scale(1.05);}

.btn-data.disabled {
  background: #4b5563;  color: #d1d5db;  cursor: not-allowed;}

.game-actions {
  display: flex;  justify-content: center;  gap: 30px;}

.game-actions button {
  padding: 12px 30px;  border: none;  border-radius: 6px;  font-size: 1rem;  cursor: pointer;  transition: all 0.3s ease;  margin: 10px;}

.btn-end {
  background: #ef4444;  color: white;}

.btn-end:hover {
  background: #dc2626;}

.btn-restart {
  background: #f59e0b;  color: white;}

.btn-restart:hover {
  background: #d97706;}

.back-home {
  position: absolute;  top: 20px;  left: 20px;  background: rgba(0, 0, 0, 0.7);  color: white;  padding: 10px 20px;  border: 2px solid #ffd700;  border-radius: 8px;  font-weight: bold;  cursor: pointer;  transition: all 0.3s;  z-index: 101;}

.back-home:hover {
  background: rgba(0, 0, 0, 0.9);  transform: scale(1.05);}
</style>