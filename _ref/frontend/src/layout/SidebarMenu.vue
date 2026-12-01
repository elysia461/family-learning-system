<template>
  <el-menu
    :default-active="activeMenu"
    :collapse="collapsed"
    :collapse-transition="false"
    router
    class="sidebar-menu"
    background-color="transparent"
    text-color="#55616b"
    active-text-color="#0a3f72"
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
  border-radius: 0;
  font-size: 14px;
  transition: background-color 0.2s ease, color 0.2s ease;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: var(--paper-alt);
  color: var(--ink);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: var(--signal-wash);
  color: var(--signal-deep);
  box-shadow: none;
}

.sidebar-menu :deep(.el-menu-item.is-active .el-icon) {
  color: var(--signal);
}

.sidebar-menu :deep(.el-icon) {
  font-size: 17px;
  color: var(--ink-soft);
}

/* 折叠态居中 */
.sidebar-menu.el-menu--collapse :deep(.el-menu-item) {
  justify-content: center;
  padding: 0 !important;
}
</style>
