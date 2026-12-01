<template>
  <div class="login-page">
    <!-- 左侧：票面封面 -->
    <aside class="cover">
      <div class="cover-art">
        <img :src="artHeader" alt="" />
      </div>

      <div class="cover-ticket">
        <span>FAMILY · LEARNING · SYSTEM</span>
        <span class="cover-ticket-status">{{ mode === 'login' ? 'SIGN IN' : 'SIGN UP' }}</span>
      </div>

      <img class="cover-mark" :src="artTree" alt="" />

      <div class="cover-body">
        <h1 class="cover-title">学习管理系统</h1>
        <p class="cover-sub">家长端 · 与 Web 端共用一套账号</p>

        <p class="cover-tagline">
          任务、成绩、分析三块拼在一起，<br />
          就是孩子这一周的样子。
        </p>

        <ul class="cover-points">
          <li><span class="dia" />学习任务，一目了然</li>
          <li><span class="dia" />成绩趋势，心中有数</li>
          <li><span class="dia" />成长印记，值得珍藏</li>
        </ul>
      </div>

      <div class="cover-greet">
        <img :src="artBunnies" alt="" />
      </div>

      <div class="cover-foot">
        <div class="cover-seals">
          <img class="stamp" :src="sealMail" alt="" />
          <img class="stamp" :src="sealFish" alt="" />
          <img class="stamp is-sm" :src="sealJeep" alt="" />
        </div>
        <span class="cover-foot-text">DATA · /api</span>
      </div>
    </aside>

    <!-- 右侧：登录票 -->
    <main class="form-side">
      <div class="sheet-card">
        <div class="sheet-head">
          <span class="sheet-title">{{ mode === 'login' ? '家长登录' : '注册新账号' }}</span>
          <span class="sheet-index">01</span>
        </div>

        <p class="sheet-sub">
          {{ mode === 'login' ? '登录后继续管理孩子的学习' : '注册后即可保存孩子的学习数据' }}
        </p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          @keyup.enter="onSubmit"
        >
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名（2-20 个字符）" :prefix-icon="User" />
          </el-form-item>
          <el-form-item v-if="mode === 'register'" prop="nickname">
            <el-input v-model="form.nickname" placeholder="昵称（选填）" :prefix-icon="UserFilled" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码（至少 6 位）"
              show-password
              :prefix-icon="Lock"
            />
          </el-form-item>
          <el-form-item v-if="mode === 'register'" prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="确认密码"
              show-password
              :prefix-icon="Lock"
            />
          </el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="onSubmit">
            {{ mode === 'login' ? '登 录' : '注 册' }}
          </el-button>
          <div class="login-tip">
            <template v-if="mode === 'login'">
              <span>还没有账号？</span>
              <a class="link" @click="switchMode('register')">立即注册</a>
              <span class="sep">·</span>
              <span>演示账号 demo / demo123</span>
            </template>
            <template v-else>
              <span>已有账号？</span>
              <a class="link" @click="switchMode('login')">返回登录</a>
            </template>
          </div>
        </el-form>
      </div>

      <div class="form-perf"></div>

      <img class="form-doodle" :src="artEnvelope" alt="" />
    </main>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, UserFilled, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import artHeader from '@/assets/art-header.jpg'
import artBunnies from '@/assets/doodle/bunnies.png'
import artEnvelope from '@/assets/doodle/envelope.png'
import artTree from '@/assets/art-tree.jpg'
import sealMail from '@/assets/seal-mail.png'
import sealFish from '@/assets/seal-fish.png'
import sealJeep from '@/assets/seal-jeep.png'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const mode = ref('login')
const form = reactive({ username: '', nickname: '', password: '', confirmPassword: '' })

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度 2-20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' },
  ],
  confirmPassword: [
    {
      validator: (_rule, value, cb) => {
        if (mode.value === 'register' && !value) cb(new Error('请再次输入密码'))
        else if (mode.value === 'register' && value !== form.password) cb(new Error('两次输入的密码不一致'))
        else cb()
      },
      trigger: 'blur',
    },
  ],
}

const switchMode = (m) => {
  mode.value = m
  formRef.value?.clearValidate()
}

const onSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    if (mode.value === 'login') {
      await userStore.login({ username: form.username, password: form.password })
      ElMessage.success('登录成功')
    } else {
      await userStore.register({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
      })
      ElMessage.success('注册成功，已自动登录')
    }
    router.push(route.query.redirect || '/dashboard')
  } catch (e) {
    /* 错误提示已在拦截器统一处理 */
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  background: var(--ground);
  background-image: linear-gradient(var(--grid) 1px, transparent 1px),
    linear-gradient(90deg, var(--grid) 1px, transparent 1px);
  background-size: 12px 12px;
}

/* ---- 左侧票面 ---- */
.cover {
  flex: 1.08;
  min-width: 0;
  display: flex;
  flex-direction: column;
  background: var(--paper);
  border-right: 1px solid var(--ink);
}

.cover-mark {
  position: absolute;
  left: 0;
  bottom: 56px;
  width: 66%;
  opacity: 0.08;
  -webkit-mask-image: linear-gradient(to bottom, transparent 0%, #000 45%, #000 100%);
  mask-image: linear-gradient(to bottom, transparent 0%, #000 45%, #000 100%);
  pointer-events: none;
}

.cover {
  position: relative;
}

.cover-art {
  height: 186px;
  overflow: hidden;
  border-bottom: 1px solid var(--ink);
  background: var(--paper-alt);
}

.cover-art img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center 42%;
  display: block;
}

.cover-body {
  flex: 1;
  padding: 40px 8% 10px;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
}

.cover-ticket {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: 0;
  padding: 8px 8%;
  background: var(--signal-deep);
  color: #fff;
  font-size: 11px;
  letter-spacing: 2px;
}

.cover-ticket-status {
  color: #9fd0ff;
}

.cover-title {
  position: relative;
  margin: 26px 0 0;
  padding-left: 18px;
  font-size: 30px;
  font-weight: 600;
  letter-spacing: 3px;
  color: var(--signal-deep);
}

.cover-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0.6em;
  width: 8px;
  height: 8px;
  background: var(--gold);
  transform: rotate(45deg);
}

.cover-sub {
  margin: 8px 0 0;
  font-size: 13px;
  letter-spacing: 1px;
  color: var(--ink-faint);
}

.cover-tagline {
  margin: 34px 0 26px;
  font-size: 15px;
  line-height: 1.9;
  color: var(--ink-soft);
}

.cover-points {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.cover-points li {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13.5px;
  color: var(--ink);
}

.dia {
  width: 6px;
  height: 6px;
  background: var(--gold);
  transform: rotate(45deg);
  flex-shrink: 0;
}

.cover-greet {
  padding: 0 8% 6px;
  display: flex;
  justify-content: flex-start;
}

.cover-greet img {
  width: 160px;
  height: auto;
  opacity: 0.85;
}

.cover-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 8% 22px;
  border-top: 1px dashed var(--hair);
}

.cover-seals {
  display: flex;
  align-items: center;
  gap: 8px;
}

.cover-foot-text {
  font-size: 10.5px;
  letter-spacing: 1.8px;
  color: var(--ink-faint);
}

/* ---- 右侧表单 ---- */
.form-side {
  position: relative;
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.sheet-card {
  position: relative;
  width: 372px;
  background: var(--paper);
  border: 1px solid var(--ink);
  padding: 22px 22px 24px;
}

.sheet-card::before,
.sheet-card::after {
  content: '';
  position: absolute;
  width: 9px;
  height: 9px;
  border: 1.5px solid var(--signal);
}
.sheet-card::before {
  top: 5px;
  left: 5px;
  border-right: 0;
  border-bottom: 0;
}
.sheet-card::after {
  right: 5px;
  bottom: 5px;
  border-left: 0;
  border-top: 0;
}

.sheet-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 10px;
  border-bottom: 1px dashed var(--hair);
}

.sheet-title {
  position: relative;
  padding-left: 16px;
  font-size: 17px;
  font-weight: 600;
  letter-spacing: 1.2px;
  color: var(--ink);
}

.sheet-index {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  letter-spacing: 1.6px;
  color: var(--ink-faint);
}

.form-doodle {
  position: absolute;
  right: 84px;
  bottom: 64px;
  width: 76px;
  height: auto;
  opacity: 0.45;
  pointer-events: none;
}

.sheet-sub {
  margin: 12px 0 18px;
  font-size: 12.5px;
  letter-spacing: 0.4px;
  color: var(--ink-faint);
}

.login-btn {
  width: 100%;
  margin-top: 4px;
  height: 44px;
  font-size: 14px;
  letter-spacing: 0.32em;
}

.login-tip {
  margin-top: 16px;
  font-size: 12px;
  color: var(--ink-faint);
  text-align: center;
  letter-spacing: 0.3px;
}

.login-tip .link {
  color: var(--signal);
  cursor: pointer;
  margin: 0 2px;
}

.login-tip .sep {
  margin: 0 6px;
  color: var(--hair);
}

.form-perf {
  width: 372px;
  margin-top: 26px;
  position: relative;
  border-top: 1px dashed var(--hair);
}

.form-perf::before,
.form-perf::after {
  content: '';
  position: absolute;
  top: -5px;
  width: 9px;
  height: 9px;
  border: 1px solid var(--hair);
  border-radius: 50%;
  background: var(--ground);
}
.form-perf::before {
  left: -5px;
}
.form-perf::after {
  right: -5px;
}

@media (max-width: 900px) {
  .cover {
    display: none;
  }
}
</style>
