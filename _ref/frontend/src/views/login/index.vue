<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <aside class="brand">
      <div class="brand-glow brand-glow--a" />
      <div class="brand-glow brand-glow--b" />

      <div class="brand-inner">
        <div class="brand-logo">
          <svg viewBox="0 0 32 32" width="40" height="40" aria-hidden="true">
            <rect width="32" height="32" rx="9" fill="url(#loginGrad)" />
            <path
              d="M16 23V15M16 15c0-3.4-3.2-5.4-6.4-4.3.9 2.9 3.6 4.2 6.4 4.3Zm0 0c0-3.4 3.2-5.4 6.4-4.3-.9 2.9-3.6 4.2-6.4 4.3Z"
              fill="none"
              stroke="#fff"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            />
            <defs>
              <linearGradient id="loginGrad" x1="0" y1="0" x2="1" y2="1">
                <stop offset="0" stop-color="#2ab9a7" />
                <stop offset="1" stop-color="#0b6e64" />
              </linearGradient>
            </defs>
          </svg>
        </div>

        <h1 class="brand-title">成长记</h1>
        <p class="brand-sub">家庭学习管家</p>

        <p class="brand-tagline">
          把孩子的学习、成绩与成长，<br />
          温柔地收进一个地方。
        </p>

        <ul class="brand-points">
          <li><span class="dot" />学习任务，一目了然</li>
          <li><span class="dot" />成绩趋势，心中有数</li>
          <li><span class="dot" />成长印记，值得珍藏</li>
        </ul>
      </div>

      <div class="brand-foot">家庭少儿智能学习管理系统</div>
    </aside>

    <!-- 右侧表单区 -->
    <main class="form-side">
      <div class="form-card">
        <div class="form-head">
          <h2>{{ mode === 'login' ? '欢迎回来' : '创建账号' }}</h2>
          <p>{{ mode === 'login' ? '登录后继续管理孩子的学习' : '注册后即可保存孩子的学习数据' }}</p>
        </div>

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
    </main>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, UserFilled, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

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
  height: 100vh;
  display: flex;
  background: #fff;
}

/* ---- 品牌区 ---- */
.brand {
  flex: 1.05;
  min-width: 0;
  background: linear-gradient(160deg, #0e3a37 0%, #0a2a28 60%, #09221f 100%);
  color: #fff;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 0 8%;
}

.brand-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(70px);
  opacity: 0.5;
  animation: float-soft 9s ease-in-out infinite;
  pointer-events: none;
}

.brand-glow--a {
  width: 360px;
  height: 360px;
  background: radial-gradient(circle, rgba(42, 185, 167, 0.55), transparent 70%);
  top: -80px;
  right: -60px;
}

.brand-glow--b {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(52, 211, 153, 0.3), transparent 70%);
  bottom: -60px;
  left: -40px;
  animation-delay: -4s;
}

.brand-inner {
  position: relative;
  z-index: 1;
  max-width: 380px;
}

.brand-logo {
  margin-bottom: 26px;
  filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.3));
}

.brand-title {
  font-size: 34px;
  font-weight: 700;
  margin: 0;
  letter-spacing: 0.01em;
}

.brand-sub {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.65);
  margin: 6px 0 0;
}

.brand-tagline {
  font-size: 16px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.85);
  margin: 40px 0 28px;
}

.brand-points {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.brand-points li {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.72);
}

.brand-points .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #34d399;
  box-shadow: 0 0 0 3px rgba(52, 211, 153, 0.2);
}

.brand-foot {
  position: absolute;
  bottom: 28px;
  left: 8%;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
}

/* ---- 表单区 ---- */
.form-side {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fbfcfd;
}

.form-card {
  width: 360px;
}

.form-head {
  margin-bottom: 30px;
}

.form-head h2 {
  font-size: 26px;
  font-weight: 700;
  margin: 0;
  letter-spacing: -0.01em;
  color: var(--ink-900);
}

.form-head p {
  font-size: 14px;
  color: var(--ink-500);
  margin: 8px 0 0;
}

.login-btn {
  width: 100%;
  margin-top: 8px;
  height: 44px;
  font-size: 15px;
  letter-spacing: 0.2em;
}

.login-tip {
  margin-top: 16px;
  font-size: 12px;
  color: var(--ink-400);
  text-align: center;
}

.login-tip .link {
  color: var(--brand-500);
  cursor: pointer;
  margin: 0 2px;
}

.login-tip .sep {
  margin: 0 6px;
  color: var(--ink-300);
}

@media (max-width: 768px) {
  .brand {
    display: none;
  }
}
</style>
