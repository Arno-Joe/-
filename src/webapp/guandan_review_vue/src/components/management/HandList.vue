<template>
  <div class="hand-list-container">
    <ul v-if="hand.length > 0" class="hand-list">
      <li
        v-for="(card, index) in hand"
        :key="card.id"
        @click="$emit('select-card', index)"
        :class="[
          'hand-card',
          card.suit,
          selectedCardId === index ? 'selected' : ''
        ]"
      >
        {{ card.displayText }}
      </li>
    </ul>
    <div v-else class="empty-hand">
      <div class="empty-icon">🃏</div>
      <p class="empty-text">手牌为空</p>
      <p class="empty-hint">点击上方按钮添加牌</p>
    </div>
  </div>
</template>



<script>
export default {
  name: 'HandList',
  props: {
    hand: {
      type: Array,
      required: true
    },
    selectedCardId: {
      type: Number,
      default: null
    }
  },
  emits: ['select-card']
}
</script>



<style scoped>
.hand-list-container {
  min-height: 300px;
}

.hand-list {
  list-style-type: none;
  padding: 0;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.hand-card {
  background-color: white;
  border: 2px solid #ddd;
  padding: 12px 18px;
  border-radius: 10px;
  font-size: 1.2rem;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 80px;
  text-align: center;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.hand-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.15);
}

.hand-card.selected {
  border-color: #3b82f6;
  background-color: #eff6ff;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.3);
}

.hand-card.spades,
.hand-card.clubs {
  color: black;
}

.hand-card.hearts,
.hand-card.diamonds {
  color: #e63946;
}

.hand-card.joker-red {
  color: white;
  background-color: #ef4444;
  border-color: #dc2626;
}

.hand-card.joker-black {
  color: white;
  background-color: #1e3a8a;
  border-color: #1e40af;
}

.empty-hand {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  color: #9ca3af;
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-text {
  font-size: 1.5rem;
  font-weight: bold;
  margin-bottom: 0.5rem;
}

.empty-hint {
  font-size: 1rem;
}
</style>
