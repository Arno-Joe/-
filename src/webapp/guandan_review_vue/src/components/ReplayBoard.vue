<template>
  <div class="replay-board">

    <div class="top-bar">
      <div class="left-section">
        <button @click="$emit('back')" class="back-btn">
          <span class="arrow">←</span> 退出回放
        </button>
        <div class="info-box">
          <div class="info-item">
            级牌: <span class="highlight">{{ meta?.levelCard || '2' }}</span>
          </div>
          <div class="info-item">
            获胜: {{ getWinnerName(meta?.winner) }}
          </div>
        </div>
      </div>

      <div class="center-section">
        <div class="controls">
          <button @click="step(-1)" :disabled="currentStepIndex <= 0" class="control-btn" title="上一手">⏮</button>
          <button @click="togglePlay" class="play-btn">
            {{ isPlaying ? '⏸' : '▶' }}
          </button>
          <button @click="step(1)" :disabled="currentStepIndex >= totalSteps" class="control-btn" title="下一手">⏭</button>
          <select v-model="playbackSpeed" class="speed-select">
            <option :value="2000">0.5x</option>
            <option :value="1000">1.0x</option>
            <option :value="500">2.0x</option>
            <option :value="200">5.0x</option>
          </select>
        </div>

        <div class="progress-bar">
          <span>0</span>
          <input
              type="range"
              min="0"
              :max="totalSteps"
              v-model.number="currentStepIndex"
              class="slider"
          >
          <span>{{ totalSteps }}</span>
          <span class="step-num">{{ currentStepIndex }}</span>
        </div>
      </div>

      <div class="right-section">
        {{ new Date(meta?.createTime || Date.now()).toLocaleDateString() }}
      </div>
    </div>

    <div class="game-container">

      <div class="player-area top" :class="{ 'active-turn': activePlayer === 'opposite' }">
        <div class="player-info">
          <span class="player-name">对家</span>
          <span class="card-count">{{ currentFrame.hands.opposite.length }}张</span>
        </div>
        <div class="hand-container horizontal">
          <div class="hand-cards-grouped-horizontal align-top">
            <div v-for="(group, gIndex) in groupHand(currentFrame.hands.opposite)" :key="gIndex" class="card-column">
              <div
                  v-for="(item, cIndex) in group"
                  :key="cIndex"
                  :class="['hand-card-stacked-vertical', getCardClass(item)]"
                  :style="{ zIndex: cIndex }"
              >
                {{ getCardText(item) }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="player-area left" :class="{ 'active-turn': activePlayer === 'previous' }">
        <div class="player-info">
          <span class="player-name">上家</span>
          <span class="card-count">{{ currentFrame.hands.previous.length }}张</span>
        </div>
        <div class="hand-container vertical">
          <div class="hand-cards-grouped-vertical">
            <div v-for="(group, gIndex) in groupHand(currentFrame.hands.previous)" :key="gIndex" class="card-row" :style="{ zIndex: gIndex }">
              <div
                  v-for="(item, cIndex) in group"
                  :key="cIndex"
                  :class="['hand-card-stacked-horizontal', getCardClass(item)]"
                  :style="{ zIndex: cIndex }"
              >
                {{ getCardText(item) }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="game-center">
        <div class="level-card-display">级牌：{{ currentLevel }}</div>

        <Transition :name="playAnimName" mode="out-in">
          <div
              v-if="currentFrame.lastAction"
              :key="currentStepIndex"
              class="action-display"
          >
            <div class="player-turn-label">
              {{ getPlayerName(currentFrame.lastAction.player) }}
            </div>

            <div class="action-type-badge">
              {{ currentFrame.lastAction.cardType || '未知牌型' }}
            </div>

            <div v-if="currentFrame.lastAction.action === 'play'" class="played-cards-grid">
              <div v-for="(card, i) in currentFrame.lastAction.cards" :key="i"
                   :class="['hand-card-stacked-vertical', 'static-card', getCardClass(card)]">
                {{ getCardText(card) }}
              </div>
            </div>
            <div v-else class="pass-text">
              不要
            </div>
          </div>

          <div v-else class="waiting-text" key="waiting">
            准备开始回放...
          </div>
        </Transition>
      </div>

      <div class="player-area right" :class="{ 'active-turn': activePlayer === 'next' }">
        <div class="player-info">
          <span class="player-name">下家</span>
          <span class="card-count">{{ currentFrame.hands.next.length }}张</span>
        </div>
        <div class="hand-container vertical">
          <div class="hand-cards-grouped-vertical">
            <div v-for="(group, gIndex) in groupHand(currentFrame.hands.next)" :key="gIndex" class="card-row" :style="{ zIndex: gIndex }">
              <div
                  v-for="(item, cIndex) in group"
                  :key="cIndex"
                  :class="['hand-card-stacked-horizontal', getCardClass(item)]"
                  :style="{ zIndex: cIndex }"
              >
                {{ getCardText(item) }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="player-area bottom" :class="{ 'active-turn': activePlayer === 'me' }">
        <div class="player-info">
          <span class="player-name">我</span>
          <span class="card-count">{{ currentFrame.hands.me.length }}张</span>
        </div>
        <div class="hand-container horizontal">
          <div class="hand-cards-grouped-horizontal align-bottom">
            <div v-for="(group, gIndex) in groupHand(currentFrame.hands.me)" :key="gIndex" class="card-column">
              <div
                  v-for="(item, cIndex) in group"
                  :key="cIndex"
                  :class="['hand-card-stacked-vertical', getCardClass(item)]"
                  :style="{ zIndex: cIndex }"
              >
                {{ getCardText(item) }}
              </div>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onUnmounted } from 'vue'

const props = defineProps({
  data: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['back'])

const currentStepIndex = ref(0)
const isPlaying = ref(false)
const playbackSpeed = ref(1000)
let timer = null

const meta = computed(() => props.data.meta || {})
const timeline = computed(() => props.data.timeline || [])
const totalSteps = computed(() => timeline.value.length)
const currentLevel = computed(() => meta.value.levelCard || '2')

const currentFrame = computed(() => {
  const hands = {
    me: [...(props.data.initialState?.me || [])],
    next: [...(props.data.initialState?.next || [])],
    opposite: [...(props.data.initialState?.opposite || [])],
    previous: [...(props.data.initialState?.previous || [])]
  };

  ['me', 'next', 'opposite', 'previous'].forEach(p => sortCards(hands[p]));

  let lastAction = null;

  if (timeline.value && timeline.value.length > 0) {
    for (let i = 0; i < currentStepIndex.value; i++) {
      const record = timeline.value[i];
      if (!record) continue;

      lastAction = record;

      if (record.action === 'play') {
        const playerHand = hands[record.player];
        if (playerHand) {
          record.cards.forEach(cardToRemove => {
            const index = playerHand.findIndex(hCard =>
                hCard.suit === cardToRemove.suit && hCard.rank === cardToRemove.rank
            );
            if (index !== -1) playerHand.splice(index, 1);
          });
        }
      }
    }
  }

  return { hands, lastAction };
})

const activePlayer = computed(() => {
  if (currentFrame.value.lastAction) {
    return currentFrame.value.lastAction.player
  }
  return null
})

const nextPlayer = computed(() => {
  if (currentStepIndex.value < totalSteps.value) {
    return timeline.value[currentStepIndex.value].player
  }
  return null
})

// === 控制逻辑 ===
function togglePlay() { isPlaying.value = !isPlaying.value }
function step(delta) {
  const newVal = currentStepIndex.value + delta
  if (newVal >= 0 && newVal <= totalSteps.value) currentStepIndex.value = newVal
}

watch([isPlaying, playbackSpeed], ([playing, speed]) => {
  if (timer) clearInterval(timer)
  if (playing) {
    timer = setInterval(() => {
      if (currentStepIndex.value < totalSteps.value) currentStepIndex.value++
      else isPlaying.value = false
    }, speed)
  }
})

onUnmounted(() => { if (timer) clearInterval(timer) })

const RANK_ORDER = { '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9, '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14, 'joker-black': 15, 'joker-red': 16 }

function getSortWeight(card) {
  if (card.rank === currentLevel.value && card.suit === 'hearts') return 1000;
  if (card.suit === 'joker-red') return 900;
  if (card.suit === 'joker-black') return 800;
  if (card.rank === currentLevel.value) return 500;
  return RANK_ORDER[card.rank] || 0;
}

function sortCards(cards) {
  const suitPower = { 'hearts': 4, 'spades': 3, 'diamonds': 2, 'clubs': 1 };
  cards.sort((a, b) => {
    const wA = getSortWeight(a);
    const wB = getSortWeight(b);
    if (wA !== wB) return wB - wA;
    const sA = suitPower[a.suit] || 0;
    const sB = suitPower[b.suit] || 0;
    return sB - sA;
  });
}

function groupHand(handData) {
  if (!handData || handData.length === 0) return []
  const groups = []
  let currentGroup = []
  handData.forEach((card, index) => {
    if (index === 0) currentGroup.push(card)
    else {
      if (card.rank === handData[index - 1].rank) currentGroup.push(card)
      else { groups.push(currentGroup); currentGroup = [card] }
    }
  })
  if (currentGroup.length > 0) groups.push(currentGroup)
  return groups
}

function getWinnerName(code) { return { me: '我', next: '下家', opposite: '对家', previous: '上家' }[code] || '暂未决出赢家' }
function getPlayerName(code) {
  const nameMap = { me: '我', next: '下家', opposite: '对家', previous: '上家' };
  return nameMap[code] || code || '未知玩家';
}

// 修改了这里：返回自定义类名，而不是 Tailwind 类名
function getCardClass(card) {
  return ['hearts', 'diamonds', 'joker-red'].includes(card.suit) ? 'card-red' : 'card-black'
}

function getCardText(card) {
  if (card.suit === 'joker-red') return '大王'
  if (card.suit === 'joker-black') return '小王'
  const suitSymbol = { hearts: '♥', spades: '♠', diamonds: '♦', clubs: '♣' }[card.suit] || ''
  return `${card.rank}${suitSymbol}`
}

const playAnimName = computed(() => {
  const action = currentFrame.value.lastAction
  if (!action) return 'fade'

  switch (action.player) {
    case 'me': return 'play-me'
    case 'opposite': return 'play-opp'
    case 'previous': return 'play-prev'
    case 'next': return 'play-next'
    default: return 'fade'
  }
})

</script>

<style scoped>
.replay-board {
  background: linear-gradient(135deg, #add8e6 0%, #87ceeb 100%);
  height: 100vh;
  width: 100vw;
  overflow: hidden;
  position: relative;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  font-family: sans-serif;
}

.top-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 60px;
  background-color: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(5px);
  z-index: 100;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
  color: white;
}

.left-section, .center-section, .right-section { display: flex; align-items: center; }
.left-section { gap: 20px; }
.back-btn { background: none; border: none; color: #ffd700; font-weight: bold; cursor: pointer; display: flex; align-items: center; gap: 5px; font-size: 1rem; }
.back-btn:hover { transform: scale(1.05); }
.info-box { display: flex; flex-direction: column; font-size: 12px; opacity: 0.9; }
.highlight { color: #ffd700; font-weight: bold; }

.center-section { flex: 1; flex-direction: column; max-width: 500px; margin: 0 20px; }
.controls { display: flex; align-items: center; gap: 12px; margin-bottom: 2px; }
.control-btn { background: #374151; color: white; border: none; width: 28px; height: 28px; border-radius: 4px; cursor: pointer; }
.play-btn { width: 36px; height: 36px; border-radius: 50%; background: #ffd700; color: #000; border: none; font-size: 16px; cursor: pointer; display: flex; align-items: center; justify-content: center; }
.play-btn:hover { transform: scale(1.1); }
.speed-select { background: #1f2937; color: white; border: 1px solid #4b5563; border-radius: 4px; font-size: 12px; padding: 2px; }

.progress-bar { display: flex; align-items: center; gap: 8px; width: 100%; font-size: 12px; color: #e5e7eb; }
.slider { flex: 1; cursor: pointer; height: 4px; }
.step-num { min-width: 20px; text-align: right; color: #ffd700; }

.right-section { font-size: 12px; opacity: 0.8; }

.game-container {
  display: grid;
  grid-template-columns: 1.3fr repeat(8, 1fr) 1.3fr;
  grid-template-rows: auto 1fr 1fr 1fr 1fr 1fr 1fr 1fr 1fr auto;
  gap: 20px;
  max-width: 1400px;
  margin: 70px auto 0;
  padding: 20px;
  height: auto;

  transform: scale(0.9);
  transform-origin: top center;
  width: 100%;
}

.player-area {
  background: rgba(0, 40, 50, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.15);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
  border-radius: 15px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 20px;
  position: relative;
  overflow: visible !important;
  transition: all 0.3s ease;
}

.active-turn {
  border: 2px solid #ffd700;
  box-shadow: 0 0 20px rgba(255, 215, 0, 0.3);
  background: rgba(0, 40, 50, 0.5);
}

.player-area.top { grid-column: 2 / 10; grid-row: 1; flex-direction: column-reverse; z-index: 40; }
.player-area.bottom { grid-column: 2 / 10; grid-row: 10; min-height: 180px; z-index: 50; }
.player-area.left { grid-column: 1; grid-row: 1 / 11; height: 100%; flex-direction: row-reverse; z-index: 30; }
.player-area.right { grid-column: 10; grid-row: 1 / 11; height: 100%; flex-direction: row; z-index: 30; }

.player-info { color: white; font-weight: bold; font-size: 1.2rem; margin-bottom: 10px; display: flex; flex-direction: column; align-items: center; }
.card-count { background: rgba(255, 255, 255, 0.2); padding: 4px 12px; border-radius: 20px; font-size: 0.9rem; margin-top: 5px; }

.player-area.left .player-info { margin-left: 15px; margin-bottom: 0; }
.player-area.right .player-info { margin-right: 15px; margin-bottom: 0; }
.player-area.top .player-info { margin-top: 10px; margin-bottom: 0; }

.hand-container { display: flex; justify-content: center; align-items: center; width: 100%; position: relative; overflow: visible !important; }
.hand-container.horizontal { height: 140px; }
.hand-container.vertical { height: 100%; width: auto; flex-grow: 0; }

.hand-cards-grouped-horizontal { display: flex; flex-direction: row; justify-content: center; height: 100%; padding: 10px 0; gap: 10px; width: 100%; }
.hand-cards-grouped-horizontal.align-bottom { align-items: flex-end; }
.hand-cards-grouped-horizontal.align-top { align-items: flex-start; }

.hand-cards-grouped-vertical { display: flex; flex-direction: column; align-items: center; justify-content: center; width: 100%; height: 100%; }
.player-area.left .hand-cards-grouped-vertical { align-items: flex-start; }
.player-area.right .hand-cards-grouped-vertical { align-items: flex-end; }

.card-column { display: flex; flex-direction: column; align-items: center; width: 50px; }
.card-row { display: flex; flex-direction: row; justify-content: center; height: 40px; margin-bottom: 5px; }
.player-area.left .card-row { justify-content: flex-start; padding-left: 10px; }
.player-area.right .card-row { justify-content: flex-end; padding-right: 10px; }
.hand-cards-grouped-vertical .card-row:last-child { height: 70px; margin-bottom: 0; }

.hand-card-stacked-vertical, .hand-card-stacked-horizontal {
  width: 50px; height: 70px;
  background-color: #fff; border-radius: 4px; border: 1px solid #999;
  box-shadow: 1px 1px 3px rgba(0,0,0,0.2);
  display: flex; flex-direction: column;
  align-items: flex-start; padding-left: 5px; padding-top: 2px;
  font-weight: bold; font-size: 1rem;
  transition: transform 0.2s;
}

.hand-card-stacked-vertical { margin-top: -40px; }
.card-column > div:first-child { margin-top: 0; }

.hand-card-stacked-horizontal { margin-left: -18px; }
.card-row > div:first-child { margin-left: 0; }
.player-area.left .hand-card-stacked-horizontal { margin-left: -20px; margin-right: 0; } /* 上家特殊叠加 */
.player-area.left .card-row > div:first-child { margin-left: 0; }

.card-red { color: #e63946; }
.card-black { color: black; }

.game-center {
  grid-column: 2 / 10; grid-row: 2 / 10;
  background: rgba(21, 149, 137, 0.4);
  border-radius: 20px;
  border: 3px solid #67e615;
  display: flex; flex-direction: column;
  justify-content: center; align-items: center;
  padding: 30px;
  min-height: 300px; max-height: 400px;
  margin: auto;
  position: relative;
}

.level-card-display {
  position: absolute; top: 20px; right: 20px;
  background: linear-gradient(135deg, #d4af37 0%, #f0e68c 100%);
  color: #1a1a1a; padding: 5px 15px; border-radius: 50px; font-weight: bold;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.action-display { text-align: center; display: flex; flex-direction: column; align-items: center; }
.player-turn-label { color: #ffd700; font-size: 1.2rem; font-weight: bold; margin-bottom: 10px; }
.action-type-badge { background: rgba(0,0,0,0.3); color: white; padding: 5px 15px; border-radius: 15px; margin-bottom: 15px; font-size: 1rem; }
.played-cards-grid { display: flex; justify-content: center; gap: 5px; }

/* 出牌区卡片不需要负边距 */
.static-card { margin-top: 0 !important; margin-left: 0 !important; transform: none !important; }
.pass-text { font-size: 2rem; color: #ccc; font-weight: bold; letter-spacing: 5px; opacity: 0.8; }
.waiting-text { color: white; opacity: 0.6; }

/* === 动画 (保持一致) === */
.play-me-enter-from { opacity: 0; transform: translateY(50px) scale(0.8); }
.play-me-leave-to { opacity: 0; transform: scale(0.9); }
.play-opp-enter-from { opacity: 0; transform: translateY(-50px) scale(0.8); }
.play-opp-leave-to { opacity: 0; transform: scale(0.9); }
.play-prev-enter-from { opacity: 0; transform: translateX(-50px) scale(0.8); }
.play-prev-leave-to { opacity: 0; transform: scale(0.9); }
.play-next-enter-from { opacity: 0; transform: translateX(50px) scale(0.8); }
.play-next-leave-to { opacity: 0; transform: scale(0.9); }
.play-me-enter-active, .play-me-leave-active,
.play-opp-enter-active, .play-opp-leave-active,
.play-prev-enter-active, .play-prev-leave-active,
.play-next-enter-active, .play-next-leave-active,
.fade-enter-active, .fade-leave-active { transition: all 0.3s ease-out; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

</style>