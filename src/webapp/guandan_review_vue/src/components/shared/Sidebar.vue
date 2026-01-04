<template>
  <!-- 侧边栏容器 -->
  <div class="sidebar">
    <!-- AI分析 -->
    <div class="sidebar-section">
      <router-link to="/chat" class="sidebar-item">AI分析</router-link>
    </div>

    <!-- 论坛相关 -->
    <div class="sidebar-section">
      <div class="accordion-header " @click="toggle">
        <span :class="{'accordion-item-open':isOpen,'accordion-item-close':!isOpen}"
        >论坛  </span>
        <span class="myIcon">
        {{isOpen ? '⏷':'⏵'}}
        </span>
      </div>
      <!-- 折叠的内容区域 -->
      <div class="accordion-content" v-if="isOpen">
        <slot>
          <router-link to="/post-page" class="sidebar-sub-item">浏览论坛</router-link>
          <router-link to="/post-page" class="sidebar-sub-item">关注的人</router-link>
          <router-link to="/post-page" class="sidebar-sub-item">我的发帖</router-link>
        </slot>
      </div>

    </div>

    <div class="sidebar-section">
          <router-link to="/gameHall" class="sidebar-item">对局大厅</router-link>
    </div>
    <!-- 我的信息 -->
    <div class="sidebar-section">
      <router-link to="/MyInfoView" class="sidebar-item">我的信息</router-link>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue';
export default {
  name: "Sidebar",
  setup(){
    // 控制展开状态的响应式变量
    const isOpen = ref(false)
// 切换展开/收起的方法
    const toggle = () => {
      isOpen.value = !isOpen.value
    }
    return{
      toggle,
      isOpen,
    }
  },

}



</script>

<style scoped>
/* 全局样式重置（可选，避免默认样式干扰） */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  list-style: none;
  text-decoration: none;
}

/* 侧边栏容器样式 */
.sidebar {
  /* 宽度128px */
  width: 128px;
  /* 高度铺满页面 */
  height: 100vh;
  /* 固定定位，滚动页面时不偏移 */
  position: fixed;
  /* 侧边栏背景色（可自定义） */
  background-color: #f8f9fa;
  /* 内边距，让内容不贴边 */
  padding: 40px 0;
  /* 文字居中对齐 */
  text-align: center;
  /* 边框阴影（可选，增加层次感） */
  box-shadow: 2px 0 5px rgba(0, 0, 0, 0.05);
  /* 确保 Sidebar 在 Header 下方 */
  z-index: 1000; /* 低于 Header 的 z-index */
  /* 新增：防止滚动时被遮挡 */
  overflow-y: auto;

}

/* 侧边栏区域样式 */
.sidebar-section {
  /* 区域之间的间距（增大上下间隔） */
  margin: 30px 0;
  /* 区域内边距，配合分隔线显示 */
  padding-top: 10px;
}

/* 区域分隔线（仅给非第一个区域添加顶部分隔线，不引人注意） */
.sidebar-section:not(:first-child) {
  border-top: 1px solid #e9ecef;
}


/* 侧边栏选项样式 */
.sidebar-item {
  /* 选项内边距，增大点击区域，提升体验 */
  padding: 12px 0;
  /* 文字颜色（可自定义） */
  color: #333;
  /* 鼠标悬浮光标 */
  cursor: pointer;
  /* 文字大小（可自定义） */
  font-size: 14px;
  /* 选项间距 */
  margin: 8px 0;
  /* 圆角（可选，柔和样式） */
  border-radius: 4px;
  /* 过渡效果，hover时平滑变化 */
  transition: background-color 0.2s ease;

  /* 新增/关键：强制块级显示，独占一行 */
  display: block;
  /* 清除a标签默认下划线 */
  text-decoration: none
}

.accordion-item-close{
  /* 选项内边距，增大点击区域，提升体验 */
  padding: 12px 0;
  /* 文字颜色（可自定义） */
  color: #333;
  /* 鼠标悬浮光标 */
  cursor: pointer;
  /* 文字大小（可自定义） */
  font-size: 14px;
  /* 选项间距 */
  margin: 8px 0;
  /* 圆角（可选，柔和样式） */
  border-radius: 4px;
  /* 过渡效果，hover时平滑变化 */
  transition: background-color 0.2s ease;
  /* 清除a标签默认下划线 */
  text-decoration: none
}

.accordion-item-open{
  /* 选项内边距，增大点击区域，提升体验 */
  padding: 12px 0;
  /* 文字颜色（可自定义） */
  color: #007bff;
  /* 鼠标悬浮光标 */
  cursor: pointer;
  /* 文字大小（可自定义） */
  font-size: 14px;
  /* 选项间距 */
  margin: 8px 0;
  /* 圆角（可选，柔和样式） */
  border-radius: 4px;
  /* 过渡效果，hover时平滑变化 */
  transition: background-color 0.2s ease;
  /* 清除a标签默认下划线 */
  text-decoration: none
}

.sidebar-sub-item {
  /* 缩进以显示层级关系 */
  padding-left: 20px;
  /* 较小的字体以区分层级 */
  font-size: 13px;
  /* 较浅的颜色表示次级 */
  color: #666;
  /* 继承父级的其他样式 */
  padding-top: 8px;
  padding-bottom: 8px;
  cursor: pointer;
  border-radius: 4px;
  transition: background-color 0.2s ease;
  display: block;
  text-decoration: none;
  margin: 4px 0;
}


/* 选项悬浮效果 */
.sidebar-item:hover {
  background-color: #e9ecef;
  color: #007bff;
}

.accordion-item-close:hover {
  color: #007bff;
}

.sidebar-sub-item:hover {
  background-color: #f1f3f5;
  color: #007bff;
}


.myIcon {
  width: 1em;
  height: 1em;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #6b7280; /* 灰色 */
  transition: color 0.2s ease;
}

.myIcon:hover {
  color: #3b82f6; /* 蓝色 */
}


</style>

