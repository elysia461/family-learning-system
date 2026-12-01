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
        <span class="logo-mark">LM</span>
        <span v-show="expanded" class="logo-text">
          <span class="logo-name">学习管理系统</span>
          <span class="logo-sub">家长端 · WEB</span>
        </span>
      </div>

      <SidebarMenu :collapsed="!expanded" />
    </aside>

    <!-- 右侧主体：固定偏移，不随侧边栏展开而移动 -->
    <div class="body-col">
      <div class="ticket header-ticket">
        <span>FAMILY · LEARNING · SYSTEM</span>
        <span class="ticket-status">WEB CONSOLE</span>
      </div>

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

      <main ref="mainRef" class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>

        <img v-if="!overflow" class="page-doodle" :src="doodle" alt="" />

        <div class="page-foot">
          <span class="page-foot-text">FAMILY · LEARNING · SYSTEM</span>
          <span class="page-foot-text foot-data">
            <img class="foot-doodle" :src="doodleJeep" alt="" />
            DATA · /api
          </span>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import SidebarMenu from './SidebarMenu.vue'
import ChildSwitcher from './ChildSwitcher.vue'
import { useUserStore } from '@/stores/user'
import { useChildrenStore } from '@/stores/children'
import doodleCloud from '@/assets/doodle/cloud.png'
import doodleSleep from '@/assets/doodle/sleep.png'
import doodleMouths from '@/assets/doodle/mouths.png'
import doodleEnvelope from '@/assets/doodle/envelope.png'
import doodleBunnies from '@/assets/doodle/bunnies.png'
import doodleDuck from '@/assets/doodle/duck.png'
import doodleJeep from '@/assets/doodle/jeep.png'

const DOODLES = {
  '/dashboard': doodleCloud,
  '/tasks': doodleSleep,
  '/grades': doodleMouths,
  '/analysis': doodleEnvelope,
  '/awards': doodleBunnies,
  '/platform': doodleDuck,
}
const doodle = computed(() => DOODLES[route.path] || doodleCloud)

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const childrenStore = useChildrenStore()

const mainRef = ref(null)
const overflow = ref(false)
const expanded = ref(false)
const currentTitle = computed(() => route.meta.title || '')

// 内容一屏放得下才在右下角贴小图案，内容撑破时自动收起，免得压住卡片
const measure = () => {
  const el = mainRef.value
  if (!el) return
  overflow.value = el.scrollHeight - el.clientHeight > 16
}

onMounted(() => {
  childrenStore.fetchChildren()
  measure()
  window.addEventListener('resize', measure)
  setTimeout(measure, 600)
  setTimeout(measure, 1400)
})

watch(
  () => route.path,
  () => {
    overflow.value = false
    nextTick(() => setTimeout(measure, 400))
    setTimeout(measure, 1000)
  }
)

onUnmounted(() => window.removeEventListener('resize', measure))

const onCommand = async (cmd) => {
  if (cmd === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    await userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.header-ticket {
  flex-shrink: 0;
}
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
  background: var(--paper);
  border-right: 1px solid var(--hair);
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
  background: linear-gradient(180deg, var(--signal-wash) 0%, transparent 42%);
}

.aside.is-expanded {
  width: 232px;
  box-shadow: 6px 0 0 rgba(13, 19, 25, 0.04);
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
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 30px;
  height: 30px;
  background: var(--signal-deep);
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 1px;
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.logo-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--ink);
  letter-spacing: 0.6px;
}

.logo-sub {
  font-size: 10px;
  color: var(--ink-faint);
  letter-spacing: 1.4px;
  margin-top: 2px;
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
  background: var(--paper);
  border-bottom: 1px solid var(--ink);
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
  color: var(--ink-faint);
  letter-spacing: 0.6px;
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
  background: var(--hair);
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
  border-radius: 0;
  background: var(--signal-wash);
  color: var(--signal-deep);
  font-weight: 600;
  border: 1px solid var(--signal);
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
  position: relative;
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  background-color: var(--ground);
  background-image: linear-gradient(var(--grid) 1px, transparent 1px),
    linear-gradient(90deg, var(--grid) 1px, transparent 1px);
  background-size: 12px 12px;
  padding: 20px 24px 0;
  overflow: auto;
}

.page-foot {
  margin-top: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 2px 12px;
  border-top: 1px dashed var(--hair);
}

.page-foot-text {
  font-size: 10.5px;
  letter-spacing: 1.8px;
  color: var(--ink-faint);
}

.foot-data {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.foot-doodle {
  width: 18px;
  height: auto;
  opacity: 0.45;
}

/* 右下角小图案：只做纸张上的贴纸，不参与排版 */
.page-doodle {
  position: absolute;
  right: 34px;
  bottom: 74px;
  max-width: 128px;
  height: auto;
  width: auto;
  opacity: 0.55;
  pointer-events: none;
  user-select: none;
}
</style>
