<template>
  <div class="layout">
    <!-- 侧边栏：默认只显示图标，悬停时展开浮层，不挤压右侧主体 -->
    <aside
      class="aside"
      :class="{ 'is-expanded': expanded }"
      @mouseenter="expanded = true"
      @mouseleave="expanded = false"
    >
      <div class="logo">
        <span class="logo-mark">
          <svg viewBox="0 0 32 32" width="30" height="30" aria-hidden="true">
            <rect width="32" height="32" rx="9" fill="url(#brandGrad)" />
            <path
              d="M16 23V15M16 15c0-3.4-3.2-5.4-6.4-4.3.9 2.9 3.6 4.2 6.4 4.3Zm0 0c0-3.4 3.2-5.4 6.4-4.3-.9 2.9-3.6 4.2-6.4 4.3Z"
              fill="none"
              stroke="#fff"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            />
            <defs>
              <linearGradient id="brandGrad" x1="0" y1="0" x2="1" y2="1">
                <stop offset="0" stop-color="#2ab9a7" />
                <stop offset="1" stop-color="#0b6e64" />
              </linearGradient>
            </defs>
          </svg>
        </span>
        <span v-show="expanded" class="logo-text">
          <span class="logo-name">成长记</span>
          <span class="logo-sub">家庭学习管家</span>
        </span>
      </div>

      <SidebarMenu :collapsed="!expanded" />
    </aside>

    <!-- 右侧主体：固定偏移，不随侧边栏展开而移动 -->
    <div class="body-col">
      <header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/" class="crumb">
            <el-breadcrumb-item>首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentTitle && currentTitle !== '首页'">
              {{ currentTitle }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <ChildSwitcher />
          <span class="header-divider" />
          <el-dropdown @command="onCommand" trigger="click">
            <span class="user-info">
              <el-avatar :size="32" class="user-avatar">
                {{ userStore.displayName.slice(0, 1) }}
              </el-avatar>
              <span class="user-name">{{ userStore.displayName }}</span>
              <el-icon class="user-caret"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import SidebarMenu from './SidebarMenu.vue'
import ChildSwitcher from './ChildSwitcher.vue'
import { useUserStore } from '@/stores/user'
import { useChildrenStore } from '@/stores/children'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const childrenStore = useChildrenStore()

const expanded = ref(false)
const currentTitle = computed(() => route.meta.title || '')

onMounted(() => {
  childrenStore.fetchChildren()
})

const onCommand = async (cmd) => {
  if (cmd === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    await userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  position: relative;
  height: 100vh;
  overflow: hidden;
}

/* ---- 侧边栏（悬停展开浮层） ---- */
.aside {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 72px;
  z-index: 20;
  background: linear-gradient(180deg, #123a38 0%, #0d2b29 100%);
  transition: width 0.28s cubic-bezier(0.4, 0, 0.2, 1),
    box-shadow 0.28s ease;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: none;
}

.aside::after {
  content: '';
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: radial-gradient(
    120% 40% at 50% 0%,
    rgba(42, 185, 167, 0.14),
    transparent 60%
  );
}

.aside.is-expanded {
  width: 232px;
  box-shadow: 8px 0 32px rgba(9, 32, 30, 0.28);
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 0 21px;
  white-space: nowrap;
  position: relative;
  z-index: 1;
  flex-shrink: 0;
}

.aside.is-expanded .logo {
  padding: 0 20px;
}

.logo-mark {
  display: inline-flex;
  flex-shrink: 0;
  filter: drop-shadow(0 2px 6px rgba(0, 0, 0, 0.25));
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.logo-name {
  font-size: 16px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.02em;
}

.logo-sub {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.5);
  margin-top: 3px;
}

/* ---- 右侧主体（固定偏移） ---- */
.body-col {
  height: 100vh;
  margin-left: 72px;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.header {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: saturate(1.2) blur(10px);
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  padding: 0 20px;
  position: relative;
  z-index: 5;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  min-width: 0;
}

.crumb :deep(.el-breadcrumb__inner) {
  color: var(--ink-400);
  font-weight: 500;
}

.crumb :deep(.el-breadcrumb__inner.is-link:hover) {
  color: var(--brand-500);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.header-divider {
  width: 1px;
  height: 22px;
  background: var(--border);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 9px;
  cursor: pointer;
  color: var(--ink-900);
  outline: none;
}

.user-avatar {
  background: linear-gradient(135deg, #2ab9a7, #0d9488);
  color: #fff;
  font-weight: 600;
}

.user-name {
  font-size: 13.5px;
  font-weight: 500;
}

.user-caret {
  font-size: 12px;
  color: var(--ink-400);
}

.main {
  flex: 1;
  min-height: 0;
  background: var(--bg);
  padding: 20px 24px 28px;
  overflow: auto;
}
</style>
