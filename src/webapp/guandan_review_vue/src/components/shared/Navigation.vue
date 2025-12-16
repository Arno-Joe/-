<template>
  <nav class="navigation">
    <div class="container mx-auto px-4 py-4">
      <div class="flex flex-col md:flex-row justify-between items-center">
        <div class="mb-4 md:mb-0">
          <h1 class="text-2xl font-bold text-gray-800">掼蛋手牌管理器</h1>
        </div>

        <ul class="flex flex-wrap justify-center gap-4">
          <li v-for="link in navLinks" :key="link.to">
            <router-link
              :to="link.to"
              :class="[
                'nav-link',
                $route.path === link.to ? 'active' : ''
              ]"
            >
              {{ link.text }}
            </router-link>
          </li>
        </ul>
      </div>
    </div>
  </nav>
</template>



<script>

export default {
  name: 'Navigation',
  setup() {
    const navLinks = [
      { to: '/', text: '首页' },
      { to: '/setup', text: '准备游戏' }
    ]

    return {
      navLinks
    }
  }
}
</script>



<style scoped>
.navigation {
  background: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.nav-link {
  display: inline-block;
  padding: 10px 20px;
  background-color: #e5e7eb;
  color: #374151;
  text-decoration: none;
  font-weight: bold;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.nav-link:hover {
  background-color: #d1d5db;
  color: #111827;
}

.nav-link.active {
  background-color: #3b82f6;
  color: white;
}
</style>
