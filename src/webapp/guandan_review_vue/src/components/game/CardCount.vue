<template>
  <div class="card-counter-container">
    <div class="counter left-counter">
      <h4>他人手牌</h4>
      <div
        v-for="item in leftItems"
        :key="item.key"
        class="counter-item"
      >
        <span>{{ item.displayName }}</span>
        <span>{{ item.count }}</span>
      </div>
    </div>

    <div class="counter right-counter">
      <h4></h4>
      <div
        v-for="item in rightItems"
        :key="item.key"
        class="counter-item"
      >
        <span>{{ item.displayName }}</span>
        <span>{{ item.count }}</span>
      </div>
    </div>
  </div>
</template>



<script>
import { computed } from 'vue'

export default {
  name: 'CardCounter',
  props: {
    cardCounter: {
      type: Object,
      required: true
    }
  },
  setup(props) {
    const displayOrder = ['大王', '小王', 'A', 'K', 'Q', 'J', '10', '9', '8', '7', '6', '5', '4', '3', '2']

    const items = computed(() => {
      return displayOrder.map(key => ({
        key,
        displayName: key,
        count: props.cardCounter[key] || 0
      })).filter(item => item.count > 0)
    })

    const leftItems = computed(() => {
      const midPoint = Math.ceil(items.value.length / 2)
      return items.value.slice(0, midPoint)
    })

    const rightItems = computed(() => {
      const midPoint = Math.ceil(items.value.length / 2)
      return items.value.slice(midPoint)
    })

    return {
      leftItems,
      rightItems
    }
  }
}
</script>



<style scoped>
.card-counter-container {
  position: fixed;
  top: 80px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  pointer-events: none;
  z-index: 100;
}

.counter {
  width: 150px;
  background-color: rgba(0, 0, 0, 0.85);
  color: #fff;
  padding: 15px;
  border-radius: 10px;
  font-family: Arial, sans-serif;
  font-size: 14px;
  margin: 0 20px;
  backdrop-filter: blur(5px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
}

.counter h4 {
  margin-top: 0;
  border-bottom: 2px solid rgba(255, 215, 0, 0.5);
  padding-bottom: 8px;
  text-align: center;
  color: #ffd700;
  font-size: 16px;
  margin-bottom: 12px;
}

.counter-item {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.counter-item:last-child {
  border-bottom: none;
}

.counter-item span:first-child {
  color: #e5e7eb;
}

.counter-item span:last-child {
  color: #ffd700;
  font-weight: bold;
}
</style>
