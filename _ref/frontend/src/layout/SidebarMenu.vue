<template>
  <el-menu
    :default-active="activeMenu"
    :collapse="collapsed"
    :collapse-transition="false"
    router
    class="sidebar-menu"
    background-color="transparent"
    text-color="rgba(255,255,255,0.62)"
    active-text-color="#ffffff"
  >
    <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
      <el-icon><component :is="item.icon" /></el-icon>
      <template #title>{{ item.title }}</template>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

defineProps({
  collapsed: { type: Boolean, default: false },
})

const route = useRoute()

const menus = [
  { path: '/dashboard', title: '首页', icon: 'HomeFilled' },
  { path: '/platform', title: '平台接入', icon: 'Connection' },
  { path: '/tasks', title: '学习任务', icon: 'List' },
  { path: '/grades', title: '成绩与学习', icon: 'DataAnalysis' },
  { path: '/analysis', title: 'AI 智能分析', icon: 'MagicStick' },
  { path: '/awards', title: '电子奖状', icon: 'Trophy' },
]

const activeMenu = computed(() => route.path)
</script>

<style scoped>
.sidebar-menu {
  border-right: none;
  padding: 8px 12px;
  position: relative;
  z-index: 1;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 100%;
}

.sidebar-menu.el-menu--collapse {
  width: 64px;
  margin: 0 auto;
  padding: 8px 4px;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 44px;
  line-height: 44px;
  margin: 4px 0;
  border-radius: 10px;
  font-size: 14px;
  transition: background-color 0.2s ease, color 0.2s ease;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.07);
  color: #fff;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, #1fb39e, #0d9488);
  color: #fff;
  box-shadow: 0 6px 16px -6px rgba(13, 148, 136, 0.6);
}

.sidebar-menu :deep(.el-menu-item.is-active .el-icon) {
  color: #fff;
}

.sidebar-menu :deep(.el-icon) {
  font-size: 17px;
}

/* 折叠态居中 */
.sidebar-menu.el-menu--collapse :deep(.el-menu-item) {
  justify-content: center;
  padding: 0 !important;
}
</style>
