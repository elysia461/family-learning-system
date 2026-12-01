<template>
  <div class="not-found">
    <div class="code">404</div>
    <p class="msg">页面不存在</p>
    <el-button type="primary" @click="router.push('/dashboard')">返回首页</el-button>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<style scoped>
.not-found {
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
}
.code {
  font-size: 72px;
  font-weight: 700;
  color: var(--hair);
}
.msg {
  font-size: 16px;
  color: var(--ink-faint);
}
</style>
