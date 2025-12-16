import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useGameStore = defineStore('game', () => {
  // 常量定义
  const PLAYERS = {
    ME: 'me',
    NEXT: 'next',
    OPPOSITE: 'opposite',
    PREVIOUS: 'previous'
  }

  const SUITS = {
    spades: '♠',
    hearts: '♥',
    clubs: '♣',
    diamonds: '♦'
  }

  const RANKS = ['2', '3', '4', '5', '6', '7', '8', '9', '10', 'J', 'Q', 'K', 'A']
  const RANK_ORDER = { '2': 2, '3': 3, '4': 4, '5': 5, '6': 6, '7': 7, '8': 8, '9': 9, '10': 10, 'J': 11, 'Q': 12, 'K': 13, 'A': 14, 'joker-black': 15, 'joker-red': 16 }
  const SUIT_ORDER = { clubs: 1, diamonds: 2, hearts: 3, spades: 4, joker: 5 }

  // 响应式状态
  const gameState = ref({
    [PLAYERS.ME]: [],
    [PLAYERS.NEXT]: [],
    [PLAYERS.OPPOSITE]: [],
    [PLAYERS.PREVIOUS]: []
  })

  const levelCard = ref('')
  const currentPlayer = ref(PLAYERS.ME)
  const selectedCardId = ref(null)
  const roundLeader = ref('')
  const playedCardsHistory = ref([])
  const currentRound = ref(1)

  // 计算属性
  const currentHand = computed(() => gameState.value[currentPlayer.value])

  const cardCounter = computed(() => {
    const counter = {
      '大王': 0, '小王': 0,
      'A': 0, 'K': 0, 'Q': 0, 'J': 0, '10': 0, '9': 0, '8': 0,
      '7': 0, '6': 0, '5': 0, '4': 0, '3': 0, '2': 0
    }

    Object.keys(gameState.value).forEach(playerId => {
      if (playerId === PLAYERS.ME) return
      const hand = gameState.value[playerId]
      if (!hand) return
      hand.forEach(card => {
        const key = getCounterKey(card)
        if (counter.hasOwnProperty(key)) {
          counter[key]++
        }
      })
    })

    return counter
  })

  // 工具函数
  function getCounterKey(card) {
    if (card.suit === 'joker-red') return '大王'
    if (card.suit === 'joker-black') return '小王'
    return card.rank
  }

  function sortHand(hand) {
    hand.sort((a, b) => {
      const isAJoker = (card) => card.suit === 'joker-red' || card.suit === 'joker-black'
      const aIsJoker = isAJoker(a)
      const bIsJoker = isAJoker(b)

      if (!aIsJoker && !bIsJoker) {
        if (SUIT_ORDER[a.suit] !== SUIT_ORDER[b.suit]) {
          return SUIT_ORDER[a.suit] - SUIT_ORDER[b.suit]
        }
        return RANK_ORDER[a.rank] - RANK_ORDER[b.rank]
      } else if (aIsJoker && !bIsJoker) return 1
      else if (!aIsJoker && bIsJoker) return -1
      else return RANK_ORDER[a.suit] - RANK_ORDER[b.suit]
    })
  }

  // 初始化发牌
  function dealInitialCards() {
    const savedGameState = localStorage.getItem('cardGameState')
    if (savedGameState) {
      gameState.value = JSON.parse(savedGameState)
      return
    }

    // 创建一副完整的牌（不包括大小王，共52张）
    let deck = []
    for (const suitKey in SUITS) {
      for (const rank of RANKS) {
        deck.push({
          id: `${suitKey}-${rank}`,
          suit: suitKey,
          rank: rank,
          displayText: `${rank}${SUITS[suitKey]}`
        })
      }
    }

    // 洗牌 (Fisher-Yates 洗牌算法)
    for (let i = deck.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1))
      ;[deck[i], deck[j]] = [deck[j], deck[i]]
    }

    // 发牌：每人13张
    gameState.value[PLAYERS.ME] = deck.slice(0, 13)
    gameState.value[PLAYERS.NEXT] = deck.slice(13, 26)
    gameState.value[PLAYERS.OPPOSITE] = deck.slice(26, 39)
    gameState.value[PLAYERS.PREVIOUS] = deck.slice(39, 52)

    // 为每个玩家的手牌排序
    for (const player in gameState.value) {
      sortHand(gameState.value[player])
    }

    saveGameState()
  }

  // 保存游戏状态
  function saveGameState() {
    localStorage.setItem('cardGameState', JSON.stringify(gameState.value))
  }

  // 加载游戏状态
  function loadGameState() {
    const savedState = localStorage.getItem('cardGameState')
    if (savedState) {
      gameState.value = JSON.parse(savedState)
      return true
    }
    return false
  }

  // 添加牌到当前玩家的手牌
  function addCardToHand(suit, rank) {
    const cardId = `${suit}-${rank}`
    const isJoker = suit === 'joker'

    const newCard = {
      id: cardId,
      suit: isJoker ? rank : suit,
      rank: isJoker ? '' : rank,
      displayText: isJoker ? (rank === 'joker-red' ? '大王' : '小王') : `${rank}${SUITS[suit] || ''}`
    }

    const cardCount = currentHand.value.filter(card => card.id === cardId).length
    if (cardCount >= 2) {
      alert(`你已经有两张 ${newCard.displayText} 了，不能再添加了。`)
      return
    }

    gameState.value[currentPlayer.value].push(newCard)
    sortHand(gameState.value[currentPlayer.value])
    saveGameState()
  }

  // 删除选中的手牌
  function deleteSelectedCard() {
    if (selectedCardId.value !== null) {
      gameState.value[currentPlayer.value].splice(selectedCardId.value, 1)
      selectedCardId.value = null
      saveGameState()
    }
  }

  // 清空当前玩家的手牌
  function clearHand() {
    const playerNames = {
      [PLAYERS.ME]: '你的',
      [PLAYERS.NEXT]: '下家的',
      [PLAYERS.OPPOSITE]: '对家的',
      [PLAYERS.PREVIOUS]: '上家的'
    }

    if (confirm(`确定要清空${playerNames[currentPlayer.value]}所有手牌吗？此操作不可恢复。`)) {
      gameState.value[currentPlayer.value] = []
      selectedCardId.value = null
      saveGameState()
    }
  }

  // 重置游戏
  function resetGame() {
    if (confirm('确定要重置游戏吗？所有玩家的手牌都将被重新发牌。')) {
      localStorage.removeItem('cardGameState')
      location.reload()
    }
  }

  // 设置当前玩家
  function setCurrentPlayer(player) {
    currentPlayer.value = player
  }

  // 设置级牌
  function setLevelCard(card) {
    levelCard.value = card
    localStorage.setItem('levelCard', card)
  }

  return {
    // 状态
    gameState,
    levelCard,
    currentPlayer,
    selectedCardId,
    roundLeader,
    playedCardsHistory,
    currentRound,

    // 计算属性
    currentHand,
    cardCounter,
    PLAYERS,
    SUITS,
    RANKS,

    // 方法
    dealInitialCards,
    saveGameState,
    loadGameState,
    addCardToHand,
    deleteSelectedCard,
    clearHand,
    resetGame,
    setCurrentPlayer,
    setLevelCard,
    sortHand,
    getCounterKey
  }
})