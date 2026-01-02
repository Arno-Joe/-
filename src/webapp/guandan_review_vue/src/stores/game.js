import { defineStore } from 'pinia';

export const useGameStore = defineStore('game', {
  state: () => ({
    user: {
      userId: localStorage.getItem('userId') ,
      userName: localStorage.getItem('userName')
    },
    currentRoom: null,
    gameState: {
      handCards: [], // 手牌
      lastOutCards: [], // 上一家出牌
      turnUserId: null, // 当前出牌玩家ID
      roomPlayers: [] // 房间内玩家列表
    }
  }),
  actions: {
    setCurrentRoom(room) {
      this.currentRoom = room;
    },
    updateGameState(state) {
      this.gameState = { ...this.gameState, ...state };
    },
    clearRoomState() {
      this.currentRoom = null;
      this.gameState = {
        handCards: [],
        lastOutCards: [],
        turnUserId: null,
        roomPlayers: []
      };
    }
  }
});