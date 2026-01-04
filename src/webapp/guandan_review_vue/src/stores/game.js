import { defineStore } from 'pinia';

export const useGameStore = defineStore('game', {
  state: () => ({
    user: {
      userId: localStorage.getItem('userId') ,
      userName: localStorage.getItem('username'),
      avatar: localStorage.getItem('avatar')
    },
    currentRoom: null,
    gameState: {
      handCards: [], // 手牌
      lastOutCards: [], // 上一家出牌
      turnUserId: null, // 当前出牌玩家ID
      roomPlayers: [], // 房间内玩家列表
      gameStarted: false,
      remainCardCount: 0,
      scores: {
        northSouth: 0,
        eastWest: 0
      },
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