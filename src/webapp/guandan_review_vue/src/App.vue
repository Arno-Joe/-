<template>
  <div id="app">
    <Navigation v-if="showNavigation" />

    <Sidebar v-if="!isCollapsed && showSidebar"/>
    <Header v-if="showHeader" />
    <router-view />
  </div>
  <!-- 收起/展开按钮 -->
  <button :class="{'collapse-btn':showSidebar,
                    'collapse-btn-disabled':!showSidebar}"
          @click="toggleCollapse" ref="collapseBtnRef">
    <span class="collapse-icon">☰</span>
  </button>
</template>

<script>
import {computed, ref,onMounted, onUnmounted} from 'vue'
import { useRoute } from 'vue-router'
import Navigation from './components/shared/Navigation.vue'
import Sidebar from "./components/shared/Sidebar.vue";
import Header from "./components/shared/Header.vue";
import router from "@/router/index.js";

export default {
  name: 'App',
  components: {
    Navigation,
    Sidebar,
    Header
  },
  setup() {
    const route = useRoute()
    const isCollapsed = ref(false)
    const collapseBtnRef = ref(null);
    const showNavigation = computed(() => {
      return route.name !== 'game' && route.name !== 'ChatMain' && route.name !== 'postPage' && route.name !== 'MyInfo' && route.name !== 'login' && route.name !== 'register'&& route.name !== 'admin'
    })
    const showHeader = computed(() => {
      return route.name !== 'game' && route.name !== 'MyInfo' && route.name !== 'login' && route.name !== 'home'&& route.name !== 'setup' && route.name !== 'player' && route.name !== 'register'&& route.name !== 'admin'
    })

    const showSidebar = computed(() => {
      return route.name !== 'game'  && route.name !== 'login' && route.name !== 'setup' && route.name !== 'player' && route.name !== 'register'&& route.name !== 'admin'
    })
    

    // 切换侧边栏收起状态
    const toggleCollapse = () => {
      isCollapsed.value = !isCollapsed.value;
    };

    // 新增：点击外部区域收起侧边栏
    const handleClickOutside = (event) => {
      if (isCollapsed.value) return;

      const sidebar = document.querySelector('.sidebar');
      const collapseBtn = document.querySelector('.collapse-btn');

      // 确保元素存在
      if (!sidebar || !collapseBtn){
        console.log("sidebar or collapseBtn is null")
        console.log("sidebar:"+sidebar)
        console.log("collapseBtn:"+collapseBtn)
        return;
      }

      // 检查点击目标
      const clickedInsideSidebar = sidebar.contains(event.target);
      const clickedOnCollapseBtn = collapseBtn.contains(event.target);

      // 点击按钮或侧边栏内部不收起
      if (clickedInsideSidebar || clickedOnCollapseBtn) return;

      // 点击外部区域才收起
      isCollapsed.value = true;
    };

    // 新增：添加点击事件监听
    onMounted(() => {
      setTimeout(() => {
        document.addEventListener('click', handleClickOutside)
      }, 100)
    })

    // 新增：移除事件监听
    onUnmounted(() => {
      document.removeEventListener('click', handleClickOutside)
    })

    return {
      collapseBtnRef,
      handleClickOutside,
      toggleCollapse,
      isCollapsed,
      showHeader,
      showSidebar,
      showNavigation
    }
  }

}
</script>

<style>
#app {

  min-height: 100vh;
  background-color: #f3f4f6;
}


/* 折叠按钮样式 - 只在收起状态显示 */
.collapse-btn {
  position: fixed;
  top: 10px;
  left: 10px;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #666;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #f8f9fa;
  transition: all 0.2s ease;
  z-index: 1000;
  font-size: 14px;
}

.collapse-btn-disabled{
  display: none;
}
.collapse-btn:hover {
  background-color: #e9ecef;
  color: #007bff;
  border-color: #007bff;
}

.collapse-btn:disabled {
  opacity: 0;
  pointer-events: none;
  visibility: hidden;
}

.collapse-icon {
  font-size: 16px;
  line-height: 1;
}
</style>