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
        <div class="my-hand hand-container horizontal">
          <div v-if="opposite.length === 0" class="empty-hand">手牌为空</div>
          <div v-else class="hand-cards-grouped-horizontal align-top">
            <div v-for="(group, gIndex) in groupedOpposite" :key="gIndex" class="card-column">
              <div
                  v-for="(item, cIndex) in group"
                  :key="item.originalIndex"
                  @click="toggleCard(item.originalIndex, 'opposite')"
                  :class="['hand-card-stacked-vertical', getCardClass(item), selectedCards.has(item.originalIndex) && currentPlayer === 'opposite' ? 'selected' : '']"
                  :style="{ zIndex: cIndex }"
              >
                {{ item.displayText || item.rank }}
              </div>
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
        <div class="my-hand hand-container vertical">
          <div v-if="previous.length === 0" class="empty-hand">手牌为空</div>
          <div v-else class="hand-cards-grouped-vertical">
            <div v-for="(group, gIndex) in groupedPrevious" :key="gIndex" class="card-row" :style="{ zIndex: gIndex }">
              <div
                  v-for="(item, cIndex) in group"
                  :key="item.originalIndex"
                  @click="toggleCard(item.originalIndex, 'previous')"
                  :class="['hand-card-stacked-horizontal', getCardClass(item), selectedCards.has(item.originalIndex) && currentPlayer === 'previous' ? 'selected' : '']"
                  :style="{ zIndex: cIndex }"
              >
                {{ item.displayText || item.rank }}
              </div>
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
                    :disabled="selectedCards.size === 0 || !isRightType || isGameOver"
                    :class="[
                      'btn-play',
                      (selectedCards.size > 0 && isRightType && !isGameOver) ? 'enabled' : 'disabled'
                    ]"
                >
                  出牌
                </button>

                <button
                    @click="passTurn"
                    :disabled="!canPass || isGameOver"
                    :class="[
                      'btn-pass',
                      (!canPass || isGameOver) ? 'disabled' : ''
                    ]"
                >
                  过牌
                </button>

                <button
                    @click="generateTrainingData"
                    class="btn-data enabled"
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
        <div class="my-hand hand-container vertical">
          <div v-if="next.length === 0" class="empty-hand">手牌为空</div>
          <div v-else class="hand-cards-grouped-vertical">
            <div v-for="(group, gIndex) in groupedNext" :key="gIndex" class="card-row" :style="{ zIndex: gIndex }">
              <div
                  v-for="(item, cIndex) in group"
                  :key="item.originalIndex"
                  @click="toggleCard(item.originalIndex, 'next')"
                  :class="['hand-card-stacked-horizontal', getCardClass(item), selectedCards.has(item.originalIndex) && currentPlayer === 'next' ? 'selected' : '']"
                  :style="{ zIndex: cIndex }"
              >
                {{ item.displayText || item.rank }}
              </div>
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
        <div class="my-hand hand-container horizontal">
          <div v-if="myHand.length === 0" class="empty-hand">手牌为空</div>
          <div v-else class="hand-cards-grouped-horizontal align-bottom">
            <div v-for="(group, gIndex) in groupedMe" :key="gIndex" class="card-column">
              <div
                  v-for="(item, cIndex) in group"
                  :key="item.originalIndex"
                  @click="toggleCard(item.originalIndex, 'me')"
                  :class="['hand-card-stacked-vertical', getCardClass(item), selectedCards.has(item.originalIndex) && currentPlayer === 'me' ? 'selected' : '']"
                  :style="{ zIndex: cIndex }"
              >
                {{ item.displayText || item.rank }}
              </div>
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
                v-if="confirmModal.showCancel"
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

    const stepCounter = ref(1)
    const finishOrder = ref([])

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

    const RANK_ORDER_MAP = {
      '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9,
      '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14,
      'joker-black': 15, 'joker-red': 16
    };

    const lastShotPlayer = ref('');
    const isGameOver = ref(false);

    const canGenerateData = computed(() => {
      return true; // 始终允许点击
    });

    const showConfirmModal = ref(false)
    const confirmModal = ref({
      title: '确认操作',
      content: '',
      confirmText: '确认',
      cancelText: '取消',
      showCancel: true,
      onConfirm: null,
      onCancel: null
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
        showCancel: true,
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
        showCancel: options.showCancel !== undefined ? options.showCancel : true,
        onConfirm: options.onConfirm || null,
        onCancel: options.onCancel || null
      }
      showConfirmModal.value = true
    }

    const showAlert = (content, title = '提示') => {
      showCustomConfirm({
        title: title,
        content: content,
        confirmText: '我知道了',
        showCancel: false,
        onConfirm: () => {}
      })
    }

    function getTeammate(player) {
      const map = {
        'me': 'opposite',
        'opposite': 'me',
        'next': 'previous',
        'previous': 'next'
      };
      return map[player];
    }

    function findNextActivePlayer(startPlayer) {
      const players = ['me', 'next', 'opposite', 'previous'];
      let startIndex = players.indexOf(startPlayer);

      for (let i = 1; i < 4; i++) {
        let nextIndex = (startIndex + i) % 4;
        let p = players[nextIndex];
        if (getHandCount(p) > 0) {
          return p;
        }
      }
      return null;
    }

    function handleRoundOver() {
      const winner = lastShotPlayer.value;

      passes.value = 0;
      preCardType.value = '无';
      currentCardType.value = '无';
      lastCardValue.value = null;
      LastCard.value = '无';

      if (getHandCount(winner) === 0) {
        const partner = getTeammate(winner);

        if (getHandCount(partner) > 0) {
          currentPlayer.value = partner;
        } else {
          const nextEnemy = findNextActivePlayer(winner);
          if(nextEnemy) currentPlayer.value = nextEnemy;
        }
      } else {
        currentPlayer.value = winner;
      }

      selectedCards.value.clear();
      PrePlayer.value = currentPlayer.value;
    }

    function getCardLogicValue(card) {
      if (card.suit === 'joker-red') return 20;
      if (card.suit === 'joker-black') return 19;

      if (card.rank === levelCard.value) {
        return  17;
      }

      const BASE_RANKS = {
        '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9,
        '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14
      };

      return BASE_RANKS[card.rank] || 0;
    }


    function getHandPower(cards, type) {
      const power = {
        level: 1,
        value: 0
      };

      switch (type) {
        case '天王炸': power.level = 10; break;
        case '八连炸': power.level = 8; break;
        case '七连炸': power.level = 7; break;
        case '六连炸': power.level = 6; break;
        case '同花顺': power.level = 5.5; break;
        case '五连炸': power.level = 5; break;
        case '四连炸': power.level = 4; break;
        default: power.level = 1; break;
      }

      const currentLevelRank = levelCard.value;
      const wildcards = cards.filter(c => c.suit === 'hearts' && c.rank === currentLevelRank);
      const wildcardCount = wildcards.length;
      const normalCards = cards.filter(c => !(c.suit === 'hearts' && c.rank === currentLevelRank));

      const getFaceValue = (rank) => {
        const order = { '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9, '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14 };
        return order[rank] || 0;
      };

      if (type === '顺子' || type === '同花顺') {
        const faceValues = normalCards.map(c => getFaceValue(c.rank)).sort((a, b) => b - a);

        if (faceValues.length === 0) {
          power.value = 14;
          return power;
        }

        const maxFace = faceValues[0];
        const minFace = faceValues[faceValues.length - 1];
        const hasAce = faceValues.includes(14);

        const maxNonAce = faceValues.find(v => v !== 14) || 0;
        if (hasAce && maxNonAce <= 5) {
          power.value = 5; // A-2-3-4-5 大小记为 5
          return power;
        }

        const span = maxFace - minFace;
        const gaps = (span + 1) - faceValues.length;
        const remainingWildcards = wildcardCount - gaps;

        power.value = Math.min(14, maxFace + Math.max(0, remainingWildcards));
        return power;
      }

      const logicValues = normalCards.map(getCardLogicValue).sort((a, b) => b - a);

      if (type.includes('炸') || type === '三带二' || type === '三同张' || type === '对子' || type === '单张') {
        if (logicValues.length === 0) {
          power.value = 17;
          return power;
        }

        const counts = {};
        logicValues.forEach(v => counts[v] = (counts[v] || 0) + 1);
        const sortedUnique = Object.keys(counts).map(Number).sort((a, b) => {
          const diff = counts[b] - counts[a];
          return diff !== 0 ? diff : b - a;
        });
        power.value = sortedUnique[0];
      }
      else if (type === '钢板' || type === '连对') {
        if ((type === '连对' || type === '钢板') && logicValues.includes(14) && logicValues.includes(2)) {
          const maxNonAce = logicValues.filter(v => v !== 14).sort((a,b)=>b-a)[0];
          if(maxNonAce <= 3) {
            power.value = maxNonAce;
            return power;
          }
        }
        power.value = logicValues[0];
      }

      return power;
    }

    function loadGameState() {
      const savedState = localStorage.getItem('cardGameState');
      if (savedState) {
        try {
          const parsed = JSON.parse(savedState);
          if (parsed.current) {
            gameState.value = parsed.current;
            initial_GameState.value = parsed.initial || {};
            playHistory.value = parsed.history || [];
            stepCounter.value = parsed.step || 1;
            finishOrder.value = parsed.finishOrder || [];
            isGameOver.value = parsed.isGameOver || false;
            levelCard.value = parsed.level || '2';
          } else {
            gameState.value = parsed;
            initial_GameState.value = JSON.parse(JSON.stringify(parsed));
          }
        } catch (e) {
          console.error('读取存档失败', e);
        }
      }
      sortAllPlayersHands();
    }

    function simulateInitialHands() {
      const suits = ['hearts', 'spades', 'diamonds', 'clubs'];
      const ranks = ['2', '3', '4', '5', '6', '7', '8', '9', '10', 'J', 'Q', 'K', 'A'];
      let deck = [];

      for (let i = 0; i < 2; i++) {
        for (let suit of suits) {
          for (let rank of ranks) {
            deck.push({ suit, rank });
          }
        }
        deck.push({ suit: 'joker-black', rank: 'joker-black' });
        deck.push({ suit: 'joker-red', rank: 'joker-red' });
      }

      for (let i = deck.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [deck[i], deck[j]] = [deck[j], deck[i]];
      }

      const hands = { me: [], next: [], opposite: [], previous: [] };
      let pIndex = 0;
      const players = ['me', 'next', 'opposite', 'previous'];

      deck.forEach(card => {
        if(pIndex < 4 * 27) {
          hands[players[pIndex % 4]].push(card);
          pIndex++;
        }
      });

      gameState.value = {
        me: hands.me,
        next: hands.next,
        opposite: hands.opposite,
        previous: hands.previous
      }

      initial_GameState.value = JSON.parse(JSON.stringify(gameState.value))

      playHistory.value = []
      stepCounter.value = 1
      finishOrder.value = []
      isGameOver.value = false
      passes.value = 0
      currentCardType.value = '无'
      preCardType.value = '无'
      LastCard.value = '无'
      lastShotPlayer.value = ''

      sortAllPlayersHands();

      saveGameState();
    }

    function sortAllPlayersHands() {
      const RANK_ORDER = {
        '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9,
        '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14,
        'joker-black': 15, 'joker-red': 16
      }

      const getSortWeight = (card) => {
        if (card.rank === levelCard.value && card.suit === 'hearts') {
          return 1000;
        }

        if (card.suit === 'joker-red') {
          return 900;
        }

        if (card.suit === 'joker-black') {
          return 800;
        }

        if (card.rank === levelCard.value) {
          return 500;
        }

        return RANK_ORDER[card.rank] || 0;
      }

      const suitPower = { 'hearts': 4, 'spades': 3, 'diamonds': 2, 'clubs': 1 };

      const players = ['me', 'next', 'opposite', 'previous']
      players.forEach(player => {
        if (gameState.value[player] && gameState.value[player].length > 0) {
          gameState.value[player].sort((a, b) => {
            const weightA = getSortWeight(a);
            const weightB = getSortWeight(b);

            if (weightA !== weightB) {
              return weightB - weightA;
            }

            if (weightA === weightB) {
              const suitA = suitPower[a.suit] || 0;
              const suitB = suitPower[b.suit] || 0;
              return suitB - suitA;
            }

            return 0;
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
        const newSet = new Set(selectedCards.value)
        if (newSet.has(index)) {
          newSet.delete(index)
        } else {
          newSet.add(index)
        }
        selectedCards.value = newSet
      }
      testType();
    }

    function testType() {
      const currentPlayerHand = getCurrentPlayerHand();
      const selectedCardsArray = Array.from(selectedCards.value)
          .sort((a, b) => a - b)
          .map(index => currentPlayerHand[index]);

      const myType = identifyCardType(selectedCardsArray);

      if (myType === '未知') {
        isRightType.value = false;
        return;
      }

      if (preCardType.value === '无' || preCardType.value === '过牌') {
        isRightType.value = true;
        return;
      }

      const myPower = getHandPower(selectedCardsArray, myType);
      const prevPower = getHandPower(lastCardValue.value, preCardType.value);

      if (myPower.level > prevPower.level) {
        isRightType.value = true;
      } else if (myPower.level < prevPower.level) {
        isRightType.value = false;
      } else {
        if (myPower.level >= 4) {
          isRightType.value = myPower.value > prevPower.value;
        } else {
          if (myType !== preCardType.value || selectedCardsArray.length !== lastCardValue.value.length) {
            isRightType.value = false;
          } else {
            isRightType.value = myPower.value > prevPower.value;
          }
        }
      }
    }

    function playCards() {
          if (selectedCards.value.size === 0) {
            showAlert('请选择要出的牌！')
            return
          }

          if (!isRightType.value) {
            showAlert('当前出牌不符合规则（牌型不对或管不上上家）！');
            return;
          }

          const currentPlayerHand = getCurrentPlayerHand()
          const cards = Array.from(selectedCards.value)
              .sort((a, b) => a - b)
              .map(index => currentPlayerHand[index])

          const cardType = identifyCardType(cards)
          if(cardType === '未知'){
            showAlert('请选择正确的牌型！');
            return;
          }

          currentCardType.value = cardType;
          lastShotPlayer.value = currentPlayer.value;

          const actionRecord = {
            index: stepCounter.value++,
            timestamp: Date.now(),
            player: currentPlayer.value,
            action: 'play',
            cardType: cardType,
            cards: cards.map(c => ({ suit: c.suit, rank: c.rank })),
            text: lastCards(cards)
          }

          playHistory.value.push(actionRecord)

          lastCardValue.value = cards;
          LastCard.value = actionRecord.text;

          removeCardsFromPlayer(currentPlayer.value, cards)

          if (getHandCount(currentPlayer.value) === 0) {
            if (!finishOrder.value.includes(currentPlayer.value)) {
              finishOrder.value.push(currentPlayer.value)
            }
          }

          selectedCards.value.clear()
          passes.value = 0;
          PrePlayer.value = currentPlayer.value;
          preCardType.value = currentCardType.value;

          const teamMy = ['me', 'opposite'];
          const teamOther = ['next', 'previous'];

          const isMyTeamDone = teamMy.every(p => finishOrder.value.includes(p));
          const isOtherTeamDone = teamOther.every(p => finishOrder.value.includes(p));

          const activePlayers = ['me', 'next', 'opposite', 'previous'].filter(p => getHandCount(p) > 0);

          if (isMyTeamDone || isOtherTeamDone || activePlayers.length <= 1) {
            isGameOver.value = true;
            saveGameState();

            let winMsg = '场上仅剩一名玩家。';
            if (isMyTeamDone) winMsg = '恭喜！我方阵营（我与对家）已全部出完手牌，获得胜利！';
            else if (isOtherTeamDone) winMsg = '对方阵营（上家与下家）已全部出完手牌，获得胜利。';

            setTimeout(() => {
              showAlert(`对局结束！\n${winMsg}\n您可以点击“完成对局”下载数据，或点击“结束游戏”退出。`, '游戏结束');
            }, 100);

            return;
          }


          const nextPlayer = findNextActivePlayer(currentPlayer.value);

          if (nextPlayer) {
            currentPlayer.value = nextPlayer;
          } else {
            endGame();
          }

          saveGameState();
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
      if (isGameOver.value) return;

      const PLAYER_ID_MAP = {
        'me': 'me', '我': 'me',
        'next': 'next', '下家': 'next',
        'opposite': 'opposite', '对家': 'opposite',
        'previous': 'previous', '上家': 'previous'
      };

      const currentPlayerId = PLAYER_ID_MAP[currentPlayer.value] || currentPlayer.value;

      playHistory.value.push({
        index: stepCounter.value++,
        timestamp: Date.now(),
        player: currentPlayerId,
        action: 'pass',
        cardType: '过牌',
        cards: [],
        text: '不要'
      })

      passes.value += 1;

      const nextActive = findNextActivePlayer(currentPlayerId);

      if (nextActive === lastShotPlayer.value || passes.value >= 3) {
        handleRoundOver();
      } else {
        currentPlayer.value = nextActive;
        selectedCards.value.clear();
      }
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

      if (checkSequence(sortedUniqueValues, wildcardCount, totalCardsNeeded)) {
        return true;
      }

      if (sortedUniqueValues.includes(14)) {
        const newValues = sortedUniqueValues.map(v => v === 14 ? 1 : v).sort((a, b) => a - b);
        if (checkSequence(newValues, wildcardCount, totalCardsNeeded)) {
          return true;
        }
      }

      return false;
    }

    function checkSequence(values, wcCount, targetLength) {
      if (values.length === 0) return true;

      for (let i = 0; i < values.length; i++) {
        let currentWildcards = wcCount;
        let currentLength = 1;
        let prevValue = values[i];

        for (let j = i + 1; j < values.length; j++) {
          const diff = values[j] - prevValue;

          if (diff === 0) continue;

          if (diff === 1) {
            currentLength++;
            prevValue = values[j];
          } else {
            const gapsNeeded = diff - 1;
            if (currentWildcards >= gapsNeeded) {
              currentWildcards -= gapsNeeded;
              currentLength += gapsNeeded + 1;
              prevValue = values[j];
            } else {
              break;
            }
          }
        }

        if (currentLength + currentWildcards >= targetLength) {
          return true;
        }
      }
      return false;
    }

    /**
     * 判断普通牌是否同花色（用于同花顺）
     */
    function isSameSuit(normalCards) {
      if (normalCards.length === 0) return true;

      const firstCard = normalCards.find(card => !(card.suit === 'hearts' && card.rank === levelCard.value)) || normalCards[0];

      if (!firstCard) return true;

      const targetSuit = firstCard.suit;

      return normalCards.every(card => {
        if (card.suit === 'hearts' && card.rank === levelCard.value) {
          return true;
        }
        return card.suit === targetSuit;
      });
    }

    function identifyCardType(cards) {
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

        if (values.length === 0 && wcCount > 0) {
          if (cards.length === 1) return '单张';
          if (cards.length === 2) return '对子';
          if (cards.length === 3) return '三同张';
          if (cards.length === 4) return '四连炸';
          if (cards.length >= 4) return getBombName(cards.length);
        }

        function getBombName(len) {
          const names = {4:'四连炸', 5:'五连炸', 6:'六连炸', 7:'七连炸', 8:'八连炸'};
          return names[len] || '炸弹';
        }

        switch (cards.length) {
          case 1: return '单张';
          case 2:
            if (jokerCount === 2) {
              if (jokers[0].suit === jokers[1].suit) {
                return '对子';
              }
              return '单张';
            }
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
              // 使用新的 isStraight 逻辑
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
              if (values.length === 2 &&
                  (((counts[0] + wcCount) === 3 || counts[0] === 3) && (counts[1] + (wcCount - (counts[0] === 3 ? 0 : 3 - counts[0]))) === 3) &&
                  Math.abs(values[0] - values[1]) === 1) {
                return '钢板';
              }

              if (values.length === 2 && values.includes(14) && values.includes(2)) {

                const c1 = counts[0];
                const c2 = counts[1];

                if(c1 + wcCount >= 3 && (c2 + (wcCount - (3-c1 > 0 ? 3-c1 : 0))) >= 3) {
                  return '钢板';
                }
              }

              if (values.length === 3 ){

                const diffSum = Math.abs(values[0] - values[1]) + Math.abs(values[1] - values[2]) + Math.abs(values[2] - values[0]);

                const isSmallConsecutive = values.includes(2) && values.includes(3) && values.includes(14);

                if(diffSum === 4 || isSmallConsecutive){
                  if(counts[0] <= 2 && wcCount >= (2-counts[0]) + (2-counts[1]) + (2-counts[2])){
                    return '连对';
                  }

                  if(wcCount === 2 && counts[0] !== 3) return '连对';
                  else if(wcCount === 1 && counts[0] !== 3) return '连对';
                  else if(wcCount === 0 && counts[0] === 2) return '连对';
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

    const canPass = computed(() => {
      return preCardType.value !== '无' && preCardType.value !== '过牌';
    })

    function generateTrainingData() {
      const PLAYER_ID_MAP = {
        'me': 'me', '我': 'me',
        'next': 'next', '下家': 'next',
        'opposite': 'opposite', '对家': 'opposite',
        'previous': 'previous', '上家': 'previous'
      };

      const matchData = {
        __dataType: 'guandan_match_data',
        __format: 'special_guandan_format',
        meta: {
          version: "2.0",
          gameId: `GD_${Date.now()}`,
          createTime: new Date().toISOString(),
          levelCard: levelCard.value,
          winner: finishOrder.value.length > 0
              ? (PLAYER_ID_MAP[finishOrder.value[0]] || finishOrder.value[0])
              : null,
          finishOrder: finishOrder.value.map(p => PLAYER_ID_MAP[p] || p)
        },

        initialState: {
          me: initial_GameState.value.me.map(c => ({suit: c.suit, rank: c.rank})),
          next: initial_GameState.value.next.map(c => ({suit: c.suit, rank: c.rank})),
          opposite: initial_GameState.value.opposite.map(c => ({suit: c.suit, rank: c.rank})),
          previous: initial_GameState.value.previous.map(c => ({suit: c.suit, rank: c.rank}))
        },

        timeline: playHistory.value.map(record => ({
          step: record.index,
          player: PLAYER_ID_MAP[record.player] || record.player,
          action: record.action,
          cardType: record.cardType === '过牌' ? 'PASS' : (record.cardType || null),
          cards: record.cards || [],
          timestamp: record.timestamp
        })),

        finalState: {
          hands: {
            me: gameState.value.me.length,
            next: gameState.value.next.length,
            opposite: gameState.value.opposite.length,
            previous: gameState.value.previous.length
          }
        }
      }

      const dataStr = JSON.stringify(matchData, null, 2)
      const dataBlob = new Blob([dataStr], { type: 'application/json' })
      const url = URL.createObjectURL(dataBlob)
      const link = document.createElement('a')

      const timeStr = new Date().toISOString().slice(0, 19).replace(/[:T]/g, '-');
      link.href = url
      link.download = `Guandan_Match_${timeStr}.json`

      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(url)

      showAlert('对局数据已生成！', '导出成功')
    }

    function saveGameState() {
      const data = {
        current: gameState.value,
        initial: initial_GameState.value, // 【新增】保存初始状态
        history: playHistory.value,
        step: stepCounter.value,
        finishOrder: finishOrder.value,
        isGameOver: isGameOver.value,
        level: levelCard.value
      }
      localStorage.setItem('cardGameState', JSON.stringify(data));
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
    }

    function restartGame() {
      showCustomConfirm({
        title: '重置本局',
        content: '确定要重玩这一局吗？\n手牌将恢复到初始状态，出牌记录将被清空。',
        confirmText: '重置',
        cancelText: '取消',
        onConfirm: () => {
          if (!initial_GameState.value || !initial_GameState.value.me || initial_GameState.value.me.length === 0) {
            showAlert('未找到初始手牌记录，无法重置本局。', '错误');
            return;
          }

          gameState.value = JSON.parse(JSON.stringify(initial_GameState.value));

          playHistory.value = [];
          stepCounter.value = 1;
          finishOrder.value = [];
          isGameOver.value = false;
          passes.value = 0;

          currentCardType.value = '无';
          preCardType.value = '无';
          LastCard.value = '无';
          lastShotPlayer.value = '';
          lastCardValue.value = null;
          selectedCards.value.clear();

          currentPlayer.value = 'me';
          PrePlayer.value = 'previous';

          sortAllPlayersHands();

          saveGameState();
        }
      });
    }

    function groupHand(handData) {
      if (!handData || handData.length === 0) return []

      const groups = []
      let currentGroup = []

      handData.forEach((card, index) => {
        const cardItem = { ...card, originalIndex: index }

        if (index === 0) {
          currentGroup.push(cardItem)
        } else {
          const prevCard = handData[index - 1]
          if (card.rank === prevCard.rank) {
            currentGroup.push(cardItem)
          } else {
            groups.push(currentGroup)
            currentGroup = [cardItem]
          }
        }
      })
      if (currentGroup.length > 0) groups.push(currentGroup)
      return groups
    }

    const groupedMe = computed(() => groupHand(gameState.value.me))
    const groupedNext = computed(() => groupHand(gameState.value.next))
    const groupedOpposite = computed(() => groupHand(gameState.value.opposite))
    const groupedPrevious = computed(() => groupHand(gameState.value.previous))
    
    function goHome() {
      router.push('/chat')
    }
    
    return {
      levelCard,
      showAlert,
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
      canPass,
      generateTrainingData,
      endGame,
      restartGame,
      groupedMe,
      groupedNext,
      groupedOpposite,
      groupedPrevious,
      goHome,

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
  background:
      linear-gradient(135deg, #add8e6 0%, #87ceeb 100%);

  /* 强制铺满屏幕，防止任何留白 */
  height: 100vh;
  width: 100vw;
  overflow: hidden;
  position: relative;

  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.game-container {
  display: grid;
  /* 左侧1.3份，中间8份，右侧1.3份 -> 总共10列逻辑 */
  grid-template-columns: 1.3fr repeat(8, 1fr) 1.3fr;
  /* 行定义保持不变 */
  grid-template-rows: auto 1fr 1fr 1fr 1fr 1fr 1fr 1fr 1fr auto;
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
  height: auto;

  transform: scale(0.9);
  transform-origin: top center; /* 保持顶部对齐 */
  width: 100%; /* 确保缩放后宽度正常 */
}

.player-area {
  /* 添加半透明背景基底和磨砂效果 */
  background: rgba(0, 40, 50, 0.3);

  /* 加上淡淡的浅色边框，勾勒出“盒子”的轮廓 */
  border: 1px solid rgba(255, 255, 255, 0.15);

  /* 加上轻微的阴影，增加立体感 */
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);

  /* 保留原有的布局属性 */
  border-radius: 15px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 20px;
  position: relative;

  overflow: visible !important; /* 强制允许内容溢出容器 */
  z-index: 20; /* 提升层级，确保高于 game-center (通常是0或auto) */
}

/* 对家：放在中间区域的顶部 */
.player-area.top {
  grid-column: 2 / 10; /* 从第2条线开始，到第10条线结束（占据中间8列） */
  grid-row: 1;
}

/* 我：放在中间区域的底部 */
.player-area.bottom {
  grid-column: 2 / 10; /* 占据中间8列 */
  grid-row: 10;
  min-height: 180px;
}

/* 上家（左侧）：占据最左侧一列，且纵向贯穿到底（全高度） */
.player-area.left {
  grid-column: 1;      /* 第1列 */
  grid-row: 1 / 11;    /* 跨越所有行 (1-10) */
  height: 100%;        /* 撑满高度 */
}

/* 下家（右侧）：占据最右侧一列，且纵向贯穿到底（全高度） */
.player-area.right {
  grid-column: 10;     /* 第10列 */
  grid-row: 1 / 11;    /* 跨越所有行 (1-10) */
  height: 100%;        /* 撑满高度 */
}

/* 游戏中心：限制在中间区域 */
.game-center {
  grid-column: 2 / 10; /* 占据中间8列 */
  grid-row: 2 / 10;    /* 占据中间行 */

  /* 保持原有样式 */
  background: rgba(21, 149, 137, 0.4);
  border-radius: 20px;
  border: 3px solid #67e615;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 30px;
  min-width: 300px;
  max-width: 600px;
  min-height: 300px;
  max-height: 400px;
  margin: auto; /* 居中 */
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
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 370px;
  position: relative;
  overflow: visible !important;
}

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

.btn-pass {
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);
  color: white;
}

.btn-pass.disabled {
  background: #9ca3af; /* 浅灰色 */
  color: #e5e7eb;
  cursor: not-allowed;
  transform: none !important; /* 禁止缩放 */
}

.btn-pass.disabled:hover {
  background: #9ca3af;
  transform: none !important;
}

/* --- 布局容器 --- */

/* 1. 水平分组容器 (适用于 我、对家) */
.hand-cards-grouped-horizontal {
  display: flex;
  flex-direction: row;
  justify-content: center;
  height: 100%;
  padding: 10px 0;
  gap: 10px; /* 列之间的间距 */
  width: 100%;
}

.hand-cards-grouped-horizontal.align-bottom {
  align-items: flex-end; /* 我：底部对齐 */
}

.hand-cards-grouped-horizontal.align-top {
  align-items: flex-start; /* 对家：顶部对齐 */
}

/* 2. 垂直分组容器 (适用于 上家、下家) */
.hand-cards-grouped-vertical {
  display: flex;
  flex-direction: column;
  align-items: center;     /* 居中对齐 */
  justify-content: center; /* 内容垂直居中 */
  width: 100%;
  height: 100%;            /* 占满容器 */
  padding: 0;              /* 减少内边距，给牌留出更多空间 */
}


/* --- 分组单元 --- */

/* 竖向列 (我、对家的一列牌) */
.card-column {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 50px; /* 牌宽度 */
}

/* 横向行 (上家、下家的一组牌) */
.card-row {
  display: flex;
  flex-direction: row;
  justify-content: center;
  height: 40px; /* 这里的height决定了行与行之间的叠放密度 */
  /* 如果height小于牌的高度(70px)，行之间就会产生叠放 */
  margin-bottom: 5px;
}

/* 如果是最后一行，不需要被叠放，给足空间 */
.hand-cards-grouped-vertical .card-row:last-child {
  height: 70px;
  margin-bottom: 0;
}


/* --- 牌的样式 --- */

/* 1. 竖向叠放的牌 (我、对家) */
.hand-card-stacked-vertical {
  width: 50px;
  height: 70px;
  background-color: #fff;
  border-radius: 4px;
  border: 1px solid #999;
  box-shadow: 1px 1px 3px rgba(0,0,0,0.2);
  display: flex;
  flex-direction: column;

  /* 【修改1】左上角对齐 */
  align-items: flex-start;
  padding-left: 5px;

  padding-top: 2px;
  font-weight: bold;
  font-size: 1rem;
  cursor: pointer;
  transition: transform 0.2s, margin 0.2s;

  /* 【修改2】调整叠放间距：减小负值，让露出的部分更多(30px) */
  margin-top: -40px;
}

/* 每列第一张牌不叠放 */
.card-column > div:first-child {
  margin-top: 0;
}

/* 2. 横向叠放的牌 (上家、下家) */
.hand-card-stacked-horizontal {
  width: 50px;
  height: 70px;
  background-color: #fff;
  border-radius: 4px;
  border: 1px solid #999;
  box-shadow: 1px 1px 3px rgba(0,0,0,0.2);
  display: flex;
  flex-direction: column;

  /* 【修改1】左上角对齐 */
  align-items: flex-start;
  padding-left: 5px;

  padding-top: 2px;
  font-weight: bold;
  font-size: 1rem;
  cursor: pointer;
  transition: transform 0.2s, margin 0.2s;

  /* 保持之前的横向叠放设置 */
  margin-left: -18px;
}

/* 每行第一张牌不叠放 */
.card-row > div:first-child {
  margin-left: 0;
}


/* --- 交互与状态 --- */

.hand-card-stacked-vertical:hover,
.hand-card-stacked-horizontal:hover {
  transform: translateY(-5px);
  z-index: 100 !important;
}

.hand-card-stacked-vertical.selected,
.hand-card-stacked-horizontal.selected {
  border: 2px solid #ffd700;
  transform: translateY(-10px); /* 向上悬浮 20px */
}

/* 修正容器高度以适应新的叠放模式 */
.hand-container.horizontal {
  height: 140px; /* 增加高度容纳竖向叠放 */
  overflow: visible;
}
.hand-container.vertical {
  height: 100%;          /* 占满父容器高度 */
  width: 100%;           /* 占满宽度 */
  overflow: visible;     /* 移除滚动条，允许内容自然展示 */
  display: flex;         /* 使用 Flex 布局 */
  justify-content: center; /* 水平居中 */
  align-items: center;     /* 垂直居中 */
}

/* 修正侧边栏布局，移除原有的grid限制，让它自然流式布局 */
.player-area.left .other-player-hand,
.player-area.right .other-player-hand {
  padding: 0;
  display: block;
}

/* 左侧（上家）：靠左对齐 */
.player-area.left .hand-cards-grouped-vertical {
  align-items: flex-start; /* 让每一行在容器中靠左 */
}
.player-area.left .card-row {
  justify-content: flex-start; /* 让牌在行内靠左排列 */
  padding-left: 10px; /* 稍微留点边距 */
}

/* 右侧（下家）：靠右对齐 */
.player-area.right .hand-cards-grouped-vertical {
  align-items: flex-end; /* 让每一行在容器中靠右 */
}
.player-area.right .card-row {
  justify-content: flex-end; /* 让牌在行内靠右排列 */
  padding-right: 10px; /* 稍微留点边距 */
}

/* 1. 对家（Top）：文字显示在手牌容器下侧 */
.player-area.top {
  flex-direction: column-reverse; /* 反转纵向排列，让 info 跑到底部 */
}
.player-area.top .player-info {
  margin-bottom: 0; /* 清除默认下方间距 */
  margin-top: 10px; /* 增加上方间距（与手牌隔开） */
}

/* 2. 上家（Left）：文字显示在手牌容器右侧 */
.player-area.left {
  flex-direction: row-reverse; /* 反转横向排列，让 info 跑到右边 */
  /* 确保垂直居中对齐 */
  align-items: center;
  justify-content: center;
}
.player-area.left .player-info {
  margin-bottom: 0;
  margin-left: 15px; /* 左侧增加间距（与手牌隔开） */
  margin-right: 0;
}

/* 3. 下家（Right）：文字显示在手牌容器左侧 */
.player-area.right {
  flex-direction: row; /* 正常横向排列，info 默认在左边 */
  /* 确保垂直居中对齐 */
  align-items: center;
  justify-content: center;
}
.player-area.right .player-info {
  margin-bottom: 0;
  margin-right: 15px; /* 右侧增加间距（与手牌隔开） */
}

/* 确保侧边玩家的手牌容器宽度自适应，不要被挤压 */
.player-area.left .hand-container.vertical,
.player-area.right .hand-container.vertical {
  width: auto; /* 允许根据内容调整宽度 */
  flex-grow: 0;
}

.player-area.bottom {
  z-index: 50 !important;
}

/* 2. 提升“对家”的层级，确保手牌溢出时盖在左右侧边栏之上 */
.player-area.top {
  z-index: 40 !important;
}

/* 3. 左右两侧保持基础层级，低于上下两家 */
.player-area.left,
.player-area.right {
  z-index: 30 !important;
}

</style>