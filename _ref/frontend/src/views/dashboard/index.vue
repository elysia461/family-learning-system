<template>
  <div class="page">
    <div class="page-head">
      <div>
        <div class="page-title">本周概览</div>
        <div class="page-sub">任务、学习时长与待办，一屏看完这一周。</div>
      </div>
      <div class="page-mark">WEEK · REPORT</div>
    </div>

    <el-row :gutter="16">
      <el-col v-for="card in cards" :key="card.label" :xs="12" :sm="12" :md="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat">
            <div class="stat-icon" :class="'stat-icon--' + card.tone">
              <el-icon><component :is="card.icon" /></el-icon>
            </div>
            <div>
              <div class="stat-value">{{ card.value }}</div>
              <div class="stat-label">{{ card.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :md="16" :xs="24">
        <el-card shadow="never">
          <template #header>本周学习时长（分钟）</template>
          <BaseChart :option="studyTimeOption" height="320px" />
        </el-card>
      </el-col>
      <el-col :md="8" :xs="24">
        <el-card shadow="never" class="todo-card">
          <template #header>待办任务</template>
          <el-empty v-if="todoTasks.length === 0" description="暂无待办任务" :image-size="80" />
          <div v-for="t in todoTasks" :key="t.id" class="todo-item">
            <div class="todo-dot" />
            <div class="todo-content">
              <div class="todo-title">{{ t.title }}</div>
              <div class="todo-meta">{{ t.subject }} · 截止 {{ t.dueAt }}</div>
            </div>
          </div>
          <button v-if="hasMore" class="todo-more" @click="goTasks">
            查看全部 {{ todoTotal }} 项待办
            <el-icon><ArrowRight /></el-icon>
          </button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import BaseChart from '@/components/BaseChart.vue'
import { useChildrenStore } from '@/stores/children'
import { getTasks, getTaskStats } from '@/api/task'
import { getStudyTime } from '@/api/grade'
import { getAwardStats } from '@/api/award'

const router = useRouter()
const childrenStore = useChildrenStore()
const currentChild = computed(() => childrenStore.current)

const stats = ref({ total: 0, done: 0, doing: 0, pending: 0, rate: 0 })
const awardStats = ref({ total: 0 })
const studyTime = ref({ days: [], minutes: [] })
const todoTasks = ref([])
const todoTotal = ref(0)

const hasMore = computed(() => todoTotal.value > todoTasks.value.length)

const studyTimeOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 40, right: 20, top: 30, bottom: 30 },
  xAxis: { type: 'category', data: studyTime.value.days },
  yAxis: { type: 'value', name: '分钟' },
  series: [
    {
      type: 'line',
      smooth: false,
      symbol: 'circle',
      symbolSize: 5,
      areaStyle: { color: 'rgba(22, 104, 184, 0.10)' },
      itemStyle: { color: '#1668b8', borderColor: '#ffffff', borderWidth: 1 },
      lineStyle: { width: 1.5, color: '#1668b8' },
      data: studyTime.value.minutes,
    },
  ],
}))

const cards = computed(() => [
  { label: '本周任务', value: stats.value.total, icon: 'List', tone: 'teal' },
  { label: '已完成', value: stats.value.done, icon: 'CircleCheck', tone: 'green' },
  { label: '完成率', value: stats.value.rate + '%', icon: 'TrendCharts', tone: 'amber' },
  { label: '荣誉奖状', value: awardStats.value.total, icon: 'Trophy', tone: 'rose' },
])

const load = async () => {
  const childId = currentChild.value?.id
  stats.value = await getTaskStats(childId)
  awardStats.value = await getAwardStats(childId)
  studyTime.value = await getStudyTime(childId)
  const tasks = await getTasks({ childId, status: 'pending' })
  todoTotal.value = tasks.length
  todoTasks.value = tasks.slice(0, 5)
}

const goTasks = () => router.push('/tasks')

onMounted(load)
watch(currentChild, load)
</script>

<style scoped>
.stat-card {
  margin-bottom: 16px;
}
.stat {
  display: flex;
  align-items: center;
  gap: 14px;
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.stat-icon--teal {
  background: var(--brand-50);
  color: var(--brand-600);
}

.stat-icon--green {
  background: #eef6f1;
  color: #2f7d4f;
}

.stat-icon--amber {
  background: #fbf4e6;
  color: #a8701c;
}

.stat-icon--rose {
  background: #fbeeec;
  color: var(--alarm);
}
.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--ink);
  line-height: 1.2;
}
.stat-label {
  font-size: 13px;
  color: var(--ink-faint);
}
.todo-card {
  min-height: 320px;
}
.todo-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px dashed var(--hair);
}
.todo-item:last-child {
  border-bottom: none;
}
.todo-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--alarm);
  margin-top: 6px;
  flex-shrink: 0;
}
.todo-title {
  font-size: 14px;
  color: var(--ink);
}
.todo-meta {
  font-size: 12px;
  color: var(--ink-faint);
  margin-top: 2px;
}
.todo-more {
  width: 100%;
  margin-top: 12px;
  padding: 9px 0;
  border: none;
  background: var(--brand-50);
  color: var(--brand-600);
  font-size: 13px;
  font-weight: 500;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  transition: background-color 0.2s ease, color 0.2s ease;
}
.todo-more:hover {
  background: var(--brand-100);
  color: var(--brand-700);
}
</style>
