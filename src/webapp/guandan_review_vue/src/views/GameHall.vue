<template>
  <div class="game-hall-container">
    <!-- 顶部操作区 -->
    <div class="hall-header">
      <h1>掼蛋游戏大厅</h1>
      <div class="hall-actions">
        <!-- 创建房间按钮 -->
        <el-button
          type="primary"
          size="large"
          icon="el-icon-plus"
          @click="handleCreateRoom"
        >
          创建新房间
        </el-button>
        <!-- 筛选控件：只看人数不满的房间 -->
        <el-checkbox
          v-model="onlyNotFull"
          @change="fetchRoomList"
        >
          仅显示人数不满的房间
        </el-checkbox>
      </div>
    </div>

    <!-- 房间列表区域 -->
    <div class="room-list">
      <el-card v-if="roomList.length === 0" class="empty-card">
        <div class="empty-tip">
          <el-icon size="40">
            <CircleClose />
          </el-icon>
          <p>暂无在线房间 {{ onlyNotFull ? '（已筛选人数不满）' : '' }}</p>
          <el-button type="text" @click="handleCreateRoom">立即创建</el-button>
        </div>
      </el-card>

      <el-card
        v-for="room in roomList"
        :key="room.roomId"
        class="room-card"
        shadow="hover"
      >
        <div class="room-card-header">
          <span class="room-id">房间ID：{{ room.roomId }}</span>
          <el-tag :type="room.status === 0 ? 'info' : 'warning'">
            {{ room.status === 0 ? '等待中' : '游戏中' }}
          </el-tag>
        </div>
        <div class="room-card-body">
          <div class="room-info-item">
            <span>创建者：</span>
            <span>{{ room.creatorName || '未知' }}</span>
          </div>
          <div class="room-info-item">
            <span>当前人数：</span>
            <span class="player-count">
              {{ room.playerCount }} / {{ room.maxPlayerCount || 4 }}
            </span>
          </div>
          <div class="room-info-item">
            <span>创建时间：</span>
            <span>{{ formatTime(room.createTime) }}</span>
          </div>
        </div>
        <div class="room-card-footer">
          <el-button
            type="success"
            icon="el-icon-user-add"
            @click="handleJoinRoom(room.roomId)"
            :disabled="isRoomFullAndNotInRoom(room)"
          >
            加入房间
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted,onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { CircleClose } from '@element-plus/icons-vue';
import { createRoom, joinRoom, getRoomList } from '@/api/room';
import { useGameStore } from '@/stores/game';

const router = useRouter();
const gameStore = useGameStore();
const onlyNotFull = ref(false);
const roomList = ref([]);

onMounted(() => {
  fetchRoomList();
  // 定时刷新房间列表（每5秒）
  window.roomListTimer = setInterval(fetchRoomList, 5000);
});

onUnmounted(() => {
  clearInterval(window.roomListTimer);
});

/**
 * 获取房间列表
 */
/**
 * 获取房间列表
 */
const fetchRoomList = async () => {
  try {
    const res = await getRoomList(onlyNotFull.value);
    roomList.value = (res.data || []).map(room => {
      const owner = room.players.find(player => player.userId === room.ownerId);
      const isInRoom = room.players.some(player =>
        player.userId === gameStore.user.userId
      );

      return {
        roomId: room.roomId,
        creatorName: owner?.userName || '未知',
        playerCount: room.players.length,
        maxPlayerCount: 4,
        status: room.status === 'WAIT' ? 0 : 1,
        players: room.players, // 保留玩家列表用于判断
        createTime: room.gameStartTime || Date.now(),
        isInRoom: isInRoom // 添加是否在房间的标记
      };
    });
  } catch (error) {
    console.error('获取房间列表失败:', error);
    ElMessage.error('获取房间列表失败，请稍后重试');
  }
};


/**
 * 创建房间
 */
const handleCreateRoom = async () => {
  try {
    ElMessageBox.confirm(
      '确认创建新房间？',
      '创建房间',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    ).then(async () => {
      const roomId = await createRoom(
        gameStore.user.userId,
        gameStore.user.userName,
        gameStore.user.avatar
      );
      ElMessage.success(`房间创建成功！ID：${roomId.data}`);
      handleJoinRoom(roomId.data)
    });
  } catch (error) {
    if (error !== 'cancel') {
      console.error('创建房间失败:', error);
      ElMessage.error('创建房间失败：' + (error.msg || '系统异常'));
    }
  }
};

/**
 * 加入房间
 * @param {String} roomId 房间ID
 */
const handleJoinRoom = async (roomId) => {
  try {
    // 查找房间信息以确定是否为重连
    const room = roomList.value.find(r => r.roomId === roomId);
    const isReconnect = room && room.players &&
      room.players.some(player => player.userId === gameStore.user.userId);

    const confirmMessage = isReconnect
      ? `确认重新连接到房间【${roomId}】？`
      : `确认加入房间【${roomId}】？`;

    ElMessageBox.confirm(
      confirmMessage,
      isReconnect ? '重新连接' : '加入房间',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    ).then(async () => {
      const success = await joinRoom(
        roomId,
        gameStore.user.userId,
        gameStore.user.userName,
        gameStore.user.avatar
      );
      if (success) {
        const message = isReconnect ? '重连成功！' : '加入房间成功！';
        ElMessage.success(message);
        router.push({
          path: '/onlineGame',
          query: { roomId }
        });
      }
    });
  } catch (error) {
    if (error !== 'cancel') {
      console.error('加入房间失败:', error);
      ElMessage.error('加入房间失败：' + (error.msg || '房间不存在/人数已满/游戏中'));
    }
  }
};


const isRoomFullAndNotInRoom = (room) => {
  if (room.playerCount < 4) return false;
  const isInRoom = room.players && room.players.some(player =>
    player.userId === Number(gameStore.user.userId)
  );
  return !isInRoom;
};

/**
 * 格式化时间
 * @param {String/Number} time 时间
 * @returns {String} 格式化后的时间
 */
const formatTime = (time) => {
  if (!time) return '未知';
  const date = new Date(time);
  return `${date.getFullYear()}-${(date.getMonth()+1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
};
</script>

<style scoped>
.game-hall-container {
  width: 1200px;
  margin: 0 auto;
  padding: 90px 30px 30px 30px;
  position: relative;
}

/* 顶部操作区 */
.hall-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}
.hall-actions {
  display: flex;
  align-items: center;
  gap: 20px;
}

/* 房间列表 */
.room-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

/* 空状态卡片 */
.empty-card {
  grid-column: 1 / -1;
  text-align: center;
  padding: 50px 0;
}
.empty-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  color: #999;
}

/* 房间卡片 */
.room-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.room-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}
.room-id {
  font-weight: bold;
  color: #333;
}
.room-card-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.room-info-item {
  display: flex;
  justify-content: space-between;
  color: #666;
}
.player-count {
  color: #409eff;
  font-weight: bold;
}
.room-card-footer {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 响应式适配 */
@media (max-width: 1200px) {
  .game-hall-container {
    width: 90%;
  }
}
@media (max-width: 768px) {
  .room-list {
    grid-template-columns: 1fr;
  }
  .hall-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
}
</style>