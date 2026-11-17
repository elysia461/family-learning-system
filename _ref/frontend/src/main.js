import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import './styles/index.css'

// 已接入真实后端（/api 由 vite 代理到 localhost:8080），默认关闭 mock。
// 如需脱离后端、仅用本地 mock 演示，可在 .env 里设置 VITE_ENABLE_MOCK=true
if (import.meta.env.VITE_ENABLE_MOCK === 'true') {
  import('./mock/index.js')
}

const app = createApp(App)

// 全局注册 Element Plus 图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
