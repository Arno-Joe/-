<template>
  <div class="card-buttons-container">
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <!-- 黑桃区域 -->
      <div class="suit-area bg-gray-800 text-white p-6 rounded-2xl shadow-lg">
        <h2 class="text-2xl mb-4">黑桃 (♠)</h2>
        <div class="card-grid">
          <button
            v-for="rank in RANKS"
            :key="`spades-${rank}`"
            @click="addCard('spades', rank)"
            class="card-btn"
          >
            {{ rank }}
          </button>
        </div>
      </div>

      <!-- 红桃区域 -->
      <div class="suit-area bg-red-600 text-white p-6 rounded-2xl shadow-lg">
        <h2 class="text-2xl mb-4">红桃 (♥)</h2>
        <div class="card-grid">
          <button
            v-for="rank in RANKS"
            :key="`hearts-${rank}`"
            @click="addCard('hearts', rank)"
            class="card-btn"
          >
            {{ rank }}
          </button>
        </div>
      </div>

      <!-- 梅花区域 -->
      <div class="suit-area bg-green-700 text-white p-6 rounded-2xl shadow-lg">
        <h2 class="text-2xl mb-4">梅花 (♣)</h2>
        <div class="card-grid">
          <button
            v-for="rank in RANKS"
            :key="`clubs-${rank}`"
            @click="addCard('clubs', rank)"
            class="card-btn"
          >
            {{ rank }}
          </button>
        </div>
      </div>

      <!-- 方片区域 -->
      <div class="suit-area bg-blue-600 text-white p-6 rounded-2xl shadow-lg">
        <h2 class="text-2xl mb-4">方片 (♦)</h2>
        <div class="card-grid">
          <button
            v-for="rank in RANKS"
            :key="`diamonds-${rank}`"
            @click="addCard('diamonds', rank)"
            class="card-btn"
          >
            {{ rank }}
          </button>
        </div>
      </div>
    </div>

    <!-- 大小王区域 -->
    <div class="mt-6 bg-yellow-500 text-gray-800 p-6 rounded-2xl shadow-lg text-center">
      <h2 class="text-2xl mb-4">王牌</h2>
      <button
        @click="addCard('joker', 'joker-red')"
        class="joker-btn bg-red-500 hover:bg-red-600"
      >
        大王
      </button>
      <button
        @click="addCard('joker', 'joker-black')"
        class="joker-btn bg-gray-800 hover:bg-gray-900"
      >
        小王
      </button>
    </div>
  </div>
</template>



<script>
import { ref } from 'vue'

export default {
  name: 'CardButtons',
  emits: ['add-card'],
  setup(_, { emit }) {
    const RANKS = ['2', '3', '4', '5', '6', '7', '8', '9', '10', 'J', 'Q', 'K', 'A']

    function addCard(suit, rank) {
      emit('add-card', suit, rank)
    }

    return {
      RANKS,
      addCard
    }
  }
}
</script>



<style scoped>
.card-buttons-container {
  width: 100%;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(70px, 1fr));
  gap: 12px;
}

.card-btn {
  background-color: rgba(255, 255, 255, 0.1);
  border: 2px solid rgba(255, 255, 255, 0.4);
  color: white;
  font-size: 1.4rem;
  font-weight: bold;
  padding: 15px 0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  min-height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.card-btn:hover {
  background-color: rgba(255, 255, 255, 0.2);
  border-color: white;
  transform: scale(1.08);
}

.joker-btn {
  color: white;
  font-size: 1.2rem;
  font-weight: bold;
  padding: 10px 30px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin: 0 10px;
  border: none;
  text-shadow: 0 0 2px rgba(0, 0, 0, 0.5);
}

.joker-btn:hover {
  transform: scale(1.05);
}
</style>
