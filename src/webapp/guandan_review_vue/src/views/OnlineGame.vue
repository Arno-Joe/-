<template>
  <div class="game-container" v-if="gameStore.currentRoom || roomId">
    <!-- 顶部房间信息 + 退出按钮 -->
    <div class="game-header">
      <h2>掼蛋对战 - 房间 {{ roomId }}</h2>
      <el-button type="danger" icon="el-icon-back" @click="exitRoom">退出房间</el-button>
    </div>

    <!-- 玩家座位布局：上、左、右、下（自己） -->
    <div class="seat-container">
      <!-- 上方玩家（座位1） -->
      <div class="seat seat-top" v-if="getPlayerBySeat(1)">
        <div class="player-avatar">
          <img :src="getPlayerBySeat(1).avatar || defaultAvatar" alt="头像">
        </div>
        <div class="player-name">{{ getPlayerBySeat(1).userName || '未知玩家' }}</div>
        <div class="player-status" :class="getPlayerBySeat(1).isReady ? 'ready' : 'unready'">
          {{ getPlayerBySeat(1).isReady ? '已准备' : '未准备' }}
        </div>
        <div class="card-count" v-if="gameState.gameStarted">
          剩余手牌：{{ getPlayerBySeat(1).remainCardCount || '?' }}
        </div>
        <div class="last-out" v-if="getPlayerBySeat(1).userId === lastOutPlayerId">
          上轮出牌：{{ gameState.lastOutCards.join(' ') || '无' }}
        </div>
      </div>

      <!-- 左侧玩家（座位2） -->
      <div class="seat seat-left" v-if="getPlayerBySeat(2)">
        <div class="player-avatar">
          <img :src="getPlayerBySeat(2).avatar || defaultAvatar" alt="头像">
        </div>
        <div class="player-name">{{ getPlayerBySeat(2).userName || '未知玩家' }}</div>
        <div class="player-status" :class="getPlayerBySeat(2).isReady ? 'ready' : 'unready'">
          {{ getPlayerBySeat(2).isReady ? '已准备' : '未准备' }}
        </div>
        <div class="card-count" v-if="gameState.gameStarted">
          剩余手牌：{{ getPlayerBySeat(2).remainCardCount || '?' }}
        </div>
        <div class="last-out" v-if="getPlayerBySeat(2).userId === lastOutPlayerId">
          上轮出牌：{{ gameState.lastOutCards.join(' ') || '无' }}
        </div>
      </div>

      <!-- 右侧玩家（座位3） -->
      <div class="seat seat-right" v-if="getPlayerBySeat(3)">
        <div class="player-avatar">
          <img :src="getPlayerBySeat(3).avatar || defaultAvatar" alt="头像">
        </div>
        <div class="player-name">{{ getPlayerBySeat(3).userName || '未知玩家' }}</div>
        <div class="player-status" :class="getPlayerBySeat(3).isReady ? 'ready' : 'unready'">
          {{ getPlayerBySeat(3).isReady ? '已准备' : '未准备' }}
        </div>
        <div class="card-count" v-if="gameState.gameStarted">
          剩余手牌：{{ getPlayerBySeat(3).remainCardCount || '?' }}
        </div>
        <div class="last-out" v-if="getPlayerBySeat(3).userId === lastOutPlayerId">
          上轮出牌：{{ gameState.lastOutCards.join(' ') || '无' }}
        </div>
      </div>

      <!-- 自己（座位4） -->
      <div class="seat seat-bottom" v-if="getPlayerBySeat(4)">
        <div class="player-avatar">
          <img :src="getPlayerBySeat(4).avatar || defaultAvatar" alt="头像">
        </div>
        <div class="player-name">{{ getPlayerBySeat(4).userName }}</div>
        <div class="player-status" :class="getPlayerBySeat(4).isReady ? 'ready' : 'unready'">
          {{ getPlayerBySeat(4).isReady ? '已准备' : '未准备' }}
        </div>

        <!-- 准备/取消准备按钮（游戏未开始时显示） -->
        <div class="ready-btn" v-if="!gameState.gameStarted">
          <el-button
            type="primary"
            @click="sendReady(true)"
            v-if="!getPlayerBySeat(4).isReady"
          >
            准备
          </el-button>
          <el-button
            type="warning"
            @click="sendReady(false)"
            v-else
          >
            取消准备
          </el-button>
        </div>

        <!-- 手牌区域（仅自己可见） -->
        <div class="hand-cards" v-if="gameState.gameStarted">
          <div
            class="card-item"
            v-for="(card, index) in gameState.handCards"
            :key="index"
            @click="selectCard(index)"
            :class="{
              selected: selectedCardIndexes.includes(index),
              disabled: !isMyTurn
            }"
            :style="{
              pointerEvents: isMyTurn ? 'auto' : 'none',
              opacity: isMyTurn ? 1 : 0.6
            }"
          >
            {{ card }}
          </div>
        </div>

        <!-- 出牌操作按钮（仅自己回合显示） -->
        <div class="play-ops" v-if="gameState.gameStarted">
          <el-button
            type="success"
            icon="el-icon-send"
            @click="playCard"
            :disabled="!isMyTurn || selectedCardIndexes.length === 0"
          >
            出牌
          </el-button>
          <el-button
            type="info"
            icon="el-icon-refresh-left"
            @click="passCard"
            :disabled="!isMyTurn"
          >
            过牌
          </el-button>
          <el-button
            type="warning"
            icon="el-icon-close"
            @click="clearSelectedCards"
            :disabled="selectedCardIndexes.length === 0"
          >
            取消选择
          </el-button>
        </div>
      </div>
    </div>

    <!-- 牌局核心信息区 -->
    <div class="game-info">
      <div class="info-item">
        <span class="label">当前回合：</span>
        <span class="value">{{ getPlayerName(gameState.turnUserId) || '等待开局' }}</span>
      </div>
      <div class="info-item">
        <span class="label">上轮出牌：</span>
        <span class="value">{{ gameState.lastOutCards.join(' ') || '无' }}</span>
      </div>
      <div class="info-item">
        <span class="label">当前级：</span>
        <span class="value">
          南北 {{ gameState.scores.northSouth || 2 }} : {{ gameState.scores.eastWest || 2 }} 东西
        </span>
      </div>

      <!-- 开始游戏按钮（仅创建者+所有玩家准备后显示） -->
      <div class="start-btn" v-if="!gameState.gameStarted && isCreator && allPlayerReady">
        <el-button
          type="primary"
          size="large"
          icon="el-icon-play"
          @click="startGame"
        >
          开始游戏
        </el-button>
      </div>
    </div>

    <!-- 系统提示区 -->
    <div class="system-tips">
      {{ systemTip }}
    </div>
  </div>

  <!-- 加载中占位 -->
  <div class="loading-container" v-else>
    <el-icon size="40"><Loading /></el-icon>
    <p>正在加载牌局信息...</p>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus';
import { Loading } from '@element-plus/icons-vue';
// 状态管理
import { useGameStore } from '@/stores/game';
// API封装
import { getRoomInfo, updateReady, startGame as startGameApi } from '@/api/room';
// WebSocket封装
import { initStomp, subscribeRoom, sendGameOperation, disconnectStomp } from '@/utils/stomp';

// 初始化基础变量
const router = useRouter();
const route = useRoute();
const gameStore = useGameStore();
const roomId = route.query.roomId; // 从路由获取房间ID

// 本地状态
const selectedCardIndexes = ref([]); // 选中的手牌索引
const systemTip = ref('欢迎进入掼蛋房间，请等待所有玩家准备...'); // 系统提示
const myReadyState = ref(false); // 自己的准备状态
const loadingInstance = ref(null); // 加载实例

// 计算属性
// 是否是自己的回合
const isMyTurn = computed(() => {
  return gameStore.gameState.turnUserId === gameStore.user.userId && gameStore.gameState.gameStarted;
});

// 是否是房间创建者
const isCreator = computed(() => {
  return localStorage.getItem('userId') === gameStore.user.userId;
});

// 所有玩家是否已准备
const allPlayerReady = computed(() => {
  return gameStore.gameState.roomPlayers.every(player => player.isReady);
});

// 获取游戏状态
const gameState = computed(() => gameStore.gameState);

// 上一轮出牌玩家ID
const lastOutPlayerId = computed(() => {
  return gameStore.gameState.lastOutPlayerId || null;
});

// 根据座位号获取玩家信息
const getPlayerBySeat = (displaySeatNo) => {
  const roomPlayers = gameStore.gameState.roomPlayers || [];
  const player = roomPlayers.find(player => player?.displaySeatNo === displaySeatNo);
  return player || null;
};

// 座位映射
const getDisplayPlayers = (players, myUserIdStr) => {
  const myUserId = Number(myUserIdStr);
  if (!players || !Array.isArray(players)) return [];
  const validPlayers = Array.from(
    new Map(
      players
        .filter(p => p?.userId !== undefined)
        .map(p => [p.userId, p])
    ).values()
  );

  const myIndex = validPlayers.findIndex(p => p.userId === myUserId);
  const finalMyIndex = myIndex === -1 ? validPlayers.length : myIndex;

  const seatMap = {
    1: null, // 上（对家）
    2: null, // 左（上家）
    3: null, // 右（下家）
    4: null  // 下（自己）
  };

  if (myIndex !== -1) {
    seatMap[4] = {
      ...validPlayers[myIndex],
      displaySeatNo: 4,
      isReady: !!validPlayers[myIndex].ready
    };
  }
  validPlayers.forEach((player, index) => {
    if (player.userId === myUserId) return;
    const offset = (index - finalMyIndex + 4) % 4;
    let targetSeatNo = null;
    switch (offset) {
      case 1: targetSeatNo = 3; break;
      case 2: targetSeatNo = 1; break;
      case 3: targetSeatNo = 2; break;
      default: targetSeatNo = 1;
    }
    seatMap[targetSeatNo] = {
      ...player,
      displaySeatNo: targetSeatNo,
      isReady: !!player.ready
    };
  });

  const result = Object.values(seatMap).filter(p => p !== null);
  console.log("掼蛋逆时针座位分配结果：", result);
  return result;
};

// 根据用户ID获取玩家名称
const getPlayerName = (userId) => {
  if (!userId) return '未知';
  const player = gameStore.gameState.roomPlayers.find(p => p.userId === userId);
  return player?.userName || '未知玩家';
};

onMounted(async () => {
  if (!roomId) {
    ElMessage.warning('房间ID不能为空，即将返回大厅');
    setTimeout(() => router.push('/gameHall'), 2000);
    return;
  }

  // 显示加载中
  loadingInstance.value = ElLoading.service({
    lock: true,
    text: '加载牌局信息...',
    background: 'rgba(0, 0, 0, 0.7)'
  });

  try {
    await fetchGameState();
    initStomp(handleGameMessage);
    setTimeout(() => {
       subscribeRoom(roomId);
    }, 500);
  } catch (error) {
    ElMessage.error('初始化失败：' + (error.msg || '网络异常'));
    router.push('/gameHall');
  } finally {
    loadingInstance.value?.close();
  }

  // 定时刷新房间状态
  window.gameStateTimer = setInterval(fetchGameState, 10000);
});

onUnmounted(() => {
  disconnectStomp();
  clearInterval(window.gameStateTimer);
  gameStore.clearRoomState();
  loadingInstance.value?.close();
});

// 拉取后端牌局状态
const fetchGameState = async () => {
  try {
    const response = await getRoomInfo(roomId);
    const safeRoomInfo = response.data || {};
    const playerList = safeRoomInfo.players || [];
    const displayPlayers = getDisplayPlayers(playerList, gameStore.user.userId);

    gameStore.setCurrentRoom({
      roomId: safeRoomInfo.roomId || '',
      creatorId: safeRoomInfo.ownerId || 0,
      status: safeRoomInfo.status || 'WAIT'
    });

    const myPlayer = displayPlayers.find(p => p?.userId === gameStore.user.userId) || {};
    const myHandCards = myPlayer.handCards || [];
    const myReadyStatus = myPlayer.isReady || false;
    const currentPlayerIndex = safeRoomInfo.currentPlayerIndex || 0;

    let turnUserId = null;
    if (currentPlayerIndex >= 0 && currentPlayerIndex < displayPlayers.length) {
      turnUserId = displayPlayers[currentPlayerIndex]?.userId || null;
    } else if (displayPlayers.length > 0) {
      turnUserId = displayPlayers[0]?.userId || null;
    }

    const lastPlayedCards = safeRoomInfo.lastPlayedCards === null
      ? []
      : safeRoomInfo.lastPlayedCards || [];
    gameStore.updateGameState({
      roomPlayers: displayPlayers,
      handCards: myHandCards,
      turnUserId: turnUserId,
      lastOutCards: lastPlayedCards,
      gameStarted: safeRoomInfo.status === 'PLAYING',
      scores: {
        northSouth: safeRoomInfo.northSouthScore || 0,
        eastWest: safeRoomInfo.eastWestScore || 0
      },
      remainCardCount: myHandCards.length
    });
    myReadyState.value = myReadyStatus;

  } catch (error) {
    console.error('拉取房间状态失败:', error);
    ElMessage.error('同步房间信息失败，请刷新页面');
  }
};


const handleGameMessage = (message) => {
  const { type, content, data } = message;
  console.log('收到后端广播:', message);

  if (content) systemTip.value = content;
  switch (type) {
    case 'READY':
      const updatedPlayers = gameState.value.roomPlayers.map(player => {
        if (player.userId === data.playerId) {
          return { ...player, isReady: data.isReady };
        }
        return player;
      });
      gameStore.updateGameState({ roomPlayers: updatedPlayers });
      if (data.playerId === gameStore.user.userId) {
        myReadyState.value = data.isReady;
      }
      break;

    // 游戏开始
    case 'GAME_START':
      // 后端返回：{ handCards: [...], turnUserId: 1001, scores: { red:0, blue:0 } }
      gameStore.updateGameState({
        gameStarted: true,
        handCards: data.handCards,
        turnUserId: data.turnUserId,
        scores: data.scores,
        lastOutCards: [],
        lastOutPlayerId: null
      });
      ElMessage.success('游戏开始！');
      break;

    // 出牌成功
    case 'PLAY_CARD_SUCCESS':
      // 后端返回：{ outCards: [...], nextTurnUserId: 1002, remainHandCards: [...], lastOutPlayerId: 1001 }
      gameStore.updateGameState({
        lastOutCards: data.outCards,
        turnUserId: data.nextTurnUserId,
        handCards: data.remainHandCards,
        lastOutPlayerId: data.lastOutPlayerId,
        // 更新其他玩家剩余手牌数（后端返回）
        roomPlayers: gameState.value.roomPlayers.map(player => {
          if (player.userId === data.lastOutPlayerId) {
            return { ...player, remainCardCount: data.otherPlayerRemainCards[player.userId] };
          }
          return player;
        })
      });
      // 清空选中的牌
      selectedCardIndexes.value = [];
      break;

    // 出牌失败（后端判定非法）
    case 'PLAY_CARD_ERROR':
      ElMessage.error(content || '出牌失败：牌型不合法/非你的回合');
      break;

    // 过牌成功
    case 'PASS_SUCCESS':
      // 后端返回：{ nextTurnUserId: 1002 }
      gameStore.updateGameState({
        turnUserId: data.nextTurnUserId
      });
      break;

    // 游戏结束
    case 'GAME_END':
      // 后端返回：{ winnerTeam: 'red', scores: { red: 20, blue: 5 } }
      gameStore.updateGameState({
        gameStarted: false,
        scores: data.scores
      });
      ElMessageBox.alert(
        `游戏结束！${data.winnerTeam === 'red' ? '红队' : '蓝队'}获胜！\n最终分数：红队${data.scores.red} : ${data.scores.blue}蓝队`,
        '本局结束',
        {
          confirmButtonText: '返回大厅',
          callback: () => {
            router.push('/gameHall');
          }
        }
      );
      break;

    // 玩家断线
    case 'PLAYER_DISCONNECT':
      ElMessage.warning(`${getPlayerName(data.playerId)} 已断线`);
      break;

    // 未知消息类型
    default:
      break;
  }
};

// 核心方法3：选牌/取消选牌（纯UI交互）
const selectCard = (index) => {
  if (selectedCardIndexes.value.includes(index)) {
    // 取消选中
    selectedCardIndexes.value = selectedCardIndexes.value.filter(i => i !== index);
  } else {
    // 选中
    selectedCardIndexes.value.push(index);
  }
};

// 清空选中的牌
const clearSelectedCards = () => {
  selectedCardIndexes.value = [];
};

// 核心方法4：发送准备/取消准备指令
const sendReady = async (isReady) => {
  try {
    // 1. 调用HTTP接口更新后端状态（保底）
    await updateReady(roomId, gameStore.user.userId, isReady);
    // 2. 发送WebSocket指令（实时广播）
    sendGameOperation(roomId, {
      opType: isReady ? 'READY' : 'CANCEL_READY',
      userId: gameStore.user.userId,
      data: isReady
    });
  } catch (error) {
    ElMessage.error(`操作失败：${error.msg || '网络异常'}`);
  }
};

// 核心方法5：发送出牌指令（仅传数据，后端判合法性）
const playCard = () => {
  // 前端轻量预校验（仅减少无效请求）
  if (!isMyTurn.value) {
    ElMessage.warning('还没到你的回合！');
    return;
  }
  if (selectedCardIndexes.value.length === 0) {
    ElMessage.warning('请选择要出的牌！');
    return;
  }

  // 组装选中的牌（仅传索引对应的牌，不做任何判断）
  const playCards = selectedCardIndexes.value.map(index => gameState.value.handCards[index]);

  // 发送给后端判定
  sendGameOperation(roomId, {
    opType: 'PLAY_CARD',
    userId: gameStore.user.userId,
    data: playCards
  });

  // 清空选中（后端失败会通过广播提示，前端无需处理）
  clearSelectedCards();
};

// 核心方法6：发送过牌指令
const passCard = () => {
  if (!isMyTurn.value) {
    ElMessage.warning('还没到你的回合！');
    return;
  }

  // 发送给后端
  sendGameOperation(roomId, {
    opType: 'PASS',
    userId: gameStore.user.userId,
    data: null
  });
};

// 核心方法7：创建者开始游戏
const startGame = async () => {
  try {
    ElMessageBox.confirm(
      '所有玩家已准备，确认开始游戏？',
      '开始游戏',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    ).then(async () => {
      ElMessageBox.alert('敬请期待', '提示', {
          confirmButtonText: '确定',
          callback: () => {
             router.push('/gameHall');
          }
        });
      return;
      /*await startGameApi(roomId);
      sendGameOperation(roomId, {
        opType: 'START_GAME',
        userId: gameStore.user.userId,
        data: null
      });*/
    });
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`开始游戏失败：${error.msg || '系统异常'}`);
    }
  }
};

// 退出房间
const exitRoom = () => {
  ElMessageBox.confirm(
    '确认退出当前房间？',
    '退出房间',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 断开WebSocket
    disconnectStomp();
    // 清空状态
    gameStore.clearRoomState();
    // 返回大厅
    router.push('/gameHall');
  });
};
</script>

<style scoped>
/* 全局容器 */
.game-container {
  width: 100vw;
  height: 100vh;
  padding: 20px;
  box-sizing: border-box;
  background-color: #f0f8f0;
  position: relative;
}

/* 加载中 */
.loading-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 20px;
  background-color: #f0f8f0;
}

/* 顶部头部 */
.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e0e0e0;
}

.game-header h2 {
  margin: 0;
  color: #2f4f4f;
}

/* 座位容器 */
.seat-container {
  width: 100%;
  min-height: 600px;
  height: calc(100vh - 250px);
  position: relative;
}

/* 通用座位样式 */
.seat {
  position: absolute;
  width: 220px;
  height: 200px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 10px;
  box-sizing: border-box;
}

/* 座位定位 */
.seat-top {
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
}

.seat-left {
  left: 20px;
  top: 50%;
  transform: translateY(-50%);
}

.seat-right {
  right: 20px;
  top: 50%;
  transform: translateY(-50%);
}

.seat-bottom {
  bottom: -50px;
  left: 50%;
  transform: translateX(-50%);
}

/* 玩家头像 */
.player-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  overflow: hidden;
  margin-bottom: 10px;
  border: 2px solid #409eff;
}

.player-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 玩家名称/状态 */
.player-name {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.player-status {
  font-size: 14px;
  margin-bottom: 10px;
}

.ready {
  color: #67c23a;
}

.unready {
  color: #f56c6c;
}

/* 手牌区域 */
.hand-cards {
  display: flex;
  gap: 8px;
  justify-content: center;
  margin: 15px 0;
  flex-wrap: wrap;
  max-width: 100%;
}

.card-item {
  width: 60px;
  height: 85px;
  background: #fff;
  border: 2px solid #ccc;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
  color: #333;
  cursor: pointer;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
}

.card-item.selected {
  background: #ffd700;
  border-color: #ff9900;
  transform: translateY(-5px);
}

.card-item.disabled {
  cursor: not-allowed;
}

/* 出牌操作按钮 */
.play-ops {
  display: flex;
  gap: 15px;
  justify-content: center;
  margin-top: 10px;
}

/* 准备按钮 */
.ready-btn {
  margin: 10px 0;
}

/* 牌局信息区 */
.game-info {
  position: absolute;
  top: 100px;
  left: 50%;
  transform: translateX(-50%);
  background: #fff;
  padding: 15px 30px;
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  gap: 30px;
  flex-wrap: wrap;
  justify-content: center;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-item .label {
  font-size: 14px;
  color: #666;
}

.info-item .value {
  font-size: 14px;
  color: #333;
  font-weight: bold;
}

/* 开始游戏按钮 */
.start-btn {
  position: absolute;
  bottom: -50px;
  left: 50%;
  transform: translateX(-50%);
}

/* 系统提示 */
.system-tips {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 14px;
  color: #666;
  background: rgba(255, 255, 255, 0.8);
  padding: 8px 20px;
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 剩余手牌数/上轮出牌 */
.card-count, .last-out {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
}

.last-out {
  color: #409eff;
  font-weight: bold;
}

/* 响应式适配 */
@media (max-width: 1200px) {
  .seat-bottom {
    width: 90%;
  }
  .game-info {
    top: 80px;
    padding: 10px 20px;
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .seat {
    width: 180px;
    height: 180px;
  }
  .seat-left, .seat-right {
    display: none;
  }
  .seat-bottom {
    height: 250px;
  }
  .hand-cards {
    gap: 5px;
  }
  .card-item {
    width: 50px;
    height: 70px;
    font-size: 16px;
  }
  .game-info {
    flex-direction: column;
    gap: 10px;
    top: 60px;
    width: 80%;
  }
}
</style>