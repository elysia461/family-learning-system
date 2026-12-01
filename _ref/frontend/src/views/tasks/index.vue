<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">学习任务管理</div>
        <div class="page-desc">按科目归类，统一管理手动创建与平台同步的任务</div>
      </div>
      <div class="header-actions">
        <el-button :icon="CirclePlus" @click="openAddSubject">添加学科</el-button>
        <el-button type="primary" :icon="Plus" @click="openAdd">新建任务</el-button>
      </div>
    </div>

    <el-card shadow="never" class="task-card">
      <div class="filter-bar">
        <el-radio-group v-model="statusFilter" @change="load">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="pending">未开始</el-radio-button>
          <el-radio-button label="doing">进行中</el-radio-button>
          <el-radio-button label="done">已完成</el-radio-button>
        </el-radio-group>
        <span class="filter-count">共 {{ tasks.length }} 项</span>
      </div>

      <el-empty
        v-if="groupedTasks.length === 0"
        description="暂无任务"
        :image-size="100"
      />

      <div v-for="group in groupedTasks" :key="group.subject" class="subject-block">
        <div class="subject-head">
          <span class="subject-badge" :class="'tone-' + toneOf(group.subject)">
            {{ group.subject }}
          </span>
          <span class="subject-count">{{ group.tasks.length }} 项</span>
          <span class="subject-progress" v-if="group.tasks.length">
            <span class="subject-progress-bar">
              <span
                class="subject-progress-inner"
                :style="{ width: (group.done / group.tasks.length) * 100 + '%' }"
              />
            </span>
            <span class="subject-progress-text">完成 {{ group.done }}/{{ group.tasks.length }}</span>
          </span>
        </div>

        <div class="task-list">
          <div
            v-for="t in group.tasks"
            :key="t.id"
            class="task-row"
            :class="{ 'is-done': t.status === 'done', 'is-doing': t.status === 'doing' }"
          >
            <span class="task-cat" :class="'tone-' + toneOf(group.subject)">
              {{ t.category }}
            </span>

            <div class="task-main">
              <div class="task-title">{{ t.title }}</div>
              <div class="task-meta">
                <el-tag size="small" :type="t.source === 'sync' ? 'warning' : 'info'" effect="plain">
                  {{ t.source === 'sync' ? '平台同步' : '手动' }}
                </el-tag>
                <span class="task-due">
                  <el-icon><Clock /></el-icon>
                  截止 {{ t.dueAt }}
                </span>
              </div>
            </div>

            <el-select
              :model-value="t.status"
              size="small"
              class="task-status"
              @change="(v) => onChangeStatus(t, v)"
            >
              <el-option label="未开始" value="pending" />
              <el-option label="进行中" value="doing" />
              <el-option label="已完成" value="done" />
            </el-select>
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="addVisible" title="新建任务" width="480px" align-center append-to-body>
      <el-form :model="taskForm" label-position="top">
        <el-form-item label="任务内容" required>
          <el-input v-model="taskForm.title" placeholder="请输入任务内容" />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="科目">
            <el-select v-model="taskForm.subject" style="width: 100%">
              <el-option v-for="s in subjects" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="taskForm.category" style="width: 100%" allow-create filterable>
              <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="截止时间">
          <el-date-picker
            v-model="taskForm.dueAt"
            type="datetime"
            placeholder="选择截止时间"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitTask">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="subjectVisible" title="添加学科" width="400px" align-center>
      <div class="dialog-intro">新增后，「新建任务」里就会多出这个学科选项。</div>
      <el-form @submit.prevent>
        <el-form-item>
          <el-input
            v-model="newSubject"
            placeholder="如：科学、历史、编程…"
            maxlength="12"
            @keyup.enter="submitSubject"
          />
        </el-form-item>
      </el-form>
      <div class="quick-subjects">
        <span class="quick-label">快捷添加</span>
        <el-tag
          v-for="s in quickSubjects"
          :key="s"
          class="quick-tag"
          :effect="subjectsStore.list.includes(s) ? 'dark' : 'plain'"
          @click="pickSubject(s)"
        >
          {{ s }}
        </el-tag>
      </div>
      <template #footer>
        <el-button @click="subjectVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSubject">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, CirclePlus } from '@element-plus/icons-vue'
import { useChildrenStore } from '@/stores/children'
import { useSubjectsStore } from '@/stores/subjects'
import { getTasks, addTask, setTaskStatus } from '@/api/task'

const childrenStore = useChildrenStore()
const subjectsStore = useSubjectsStore()
const currentChild = computed(() => childrenStore.current)

const tasks = ref([])
const statusFilter = ref('')

const subjects = computed(() => subjectsStore.list)
const categories = ['作业', '背诵', '打卡', '练习', '试卷', '阅读', '写作', '听力', '单词', '实验']

const TONE_SEQ = ['rose', 'blue', 'violet', 'green', 'amber', 'cyan']

const toneOf = (subject) => {
  const idx = subjectsStore.list.indexOf(subject)
  return idx >= 0 ? TONE_SEQ[idx % TONE_SEQ.length] : 'slate'
}

const groupedTasks = computed(() => {
  const groups = {}
  for (const t of tasks.value) {
    ;(groups[t.subject] ||= []).push(t)
  }
  const order = [
    ...subjectsStore.list,
    ...Object.keys(groups).filter((s) => !subjectsStore.list.includes(s)),
  ]
  return order.filter((s) => groups[s]).map((subject) => {
    const list = [...groups[subject]].sort((a, b) => {
      const ca = categories.indexOf(a.category)
      const cb = categories.indexOf(b.category)
      if (ca !== cb) return (ca === -1 ? 999 : ca) - (cb === -1 ? 999 : cb)
      return (a.dueAt || '').localeCompare(b.dueAt || '')
    })
    return {
      subject,
      tasks: list,
      done: list.filter((t) => t.status === 'done').length,
    }
  })
})

const addVisible = ref(false)
const saving = ref(false)
const taskForm = reactive({ title: '', subject: '语文', category: '作业', dueAt: '' })

const load = async () => {
  tasks.value = await getTasks({
    childId: currentChild.value?.id,
    status: statusFilter.value || undefined,
  })
}

const openAdd = () => {
  Object.assign(taskForm, { title: '', subject: '语文', category: '作业', dueAt: '' })
  addVisible.value = true
}

const submitTask = async () => {
  if (!taskForm.title) {
    ElMessage.warning('请输入任务内容')
    return
  }
  saving.value = true
  try {
    await addTask({ ...taskForm, childId: currentChild.value?.id })
    ElMessage.success('创建成功')
    addVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const onChangeStatus = async (row, status) => {
  await setTaskStatus(row.id, status)
  ElMessage.success('状态已更新')
  load()
}

// —— 添加学科 ——
const subjectVisible = ref(false)
const newSubject = ref('')
const quickSubjects = ['科学', '历史', '地理', '生物', '编程', '音乐', '美术']

const openAddSubject = () => {
  newSubject.value = ''
  subjectVisible.value = true
}

const pickSubject = (s) => {
  newSubject.value = s
}

const submitSubject = () => {
  const name = newSubject.value.trim()
  if (!name) {
    ElMessage.warning('请输入学科名称')
    return
  }
  if (!subjectsStore.addSubject(name)) {
    ElMessage.warning('该学科已存在')
    return
  }
  ElMessage.success('已添加学科「' + name + '」')
  subjectVisible.value = false
}

onMounted(load)
watch(currentChild, load)
</script>

<style scoped>
.task-card :deep(.el-card__body) {
  padding: 20px 20px 8px;
}

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.filter-count {
  font-size: 13px;
  color: var(--ink-400);
}

/* ---- 科目分组 ---- */
.subject-block {
  margin-bottom: 22px;
}

.subject-head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.subject-badge {
  font-size: 15px;
  font-weight: 700;
  padding: 4px 14px;
  border-radius: 8px;
  letter-spacing: 0.02em;
}

.subject-count {
  font-size: 13px;
  color: var(--ink-500);
}

.subject-progress {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
}

.subject-progress-bar {
  width: 120px;
  height: 6px;
  border-radius: 4px;
  background: var(--ink-100);
  overflow: hidden;
}

.subject-progress-inner {
  display: block;
  height: 100%;
  border-radius: 4px;
  background: linear-gradient(90deg, var(--signal-mid), var(--signal));
  transition: width 0.3s ease;
}

.subject-progress-text {
  font-size: 12px;
  color: var(--ink-400);
}

/* ---- 任务行 ---- */
.task-list {
  border: 1px solid var(--border);
  border-radius: var(--radius-md);
  background: #fff;
  overflow: hidden;
}

.task-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 18px;
  border-bottom: 1px solid var(--border);
  transition: background-color 0.15s ease;
}

.task-row:last-child {
  border-bottom: none;
}

.task-row:hover {
  background: var(--paper-alt);
}

.task-row.is-done .task-title {
  color: var(--ink-400);
  text-decoration: line-through;
}

.task-row.is-doing .task-title {
  color: #2f7d4f;
}

.task-cat {
  font-size: 12px;
  font-weight: 600;
  padding: 3px 10px;
  border-radius: 6px;
  white-space: nowrap;
  flex-shrink: 0;
}

.task-main {
  flex: 1;
  min-width: 0;
}

.task-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--ink-900);
}

.task-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 5px;
}

.task-due {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--ink-400);
}

.task-status {
  width: 118px;
  flex-shrink: 0;
}

/* ---- 科目 / 分类色调 ---- */
.tone-rose {
  background: #fbeeec;
  color: var(--alarm);
}
.tone-blue {
  background: #e8f0fd;
  color: var(--signal);
}
.tone-violet {
  background: var(--signal-wash);
  color: var(--signal-deep);
}
.tone-green {
  background: #eef6f1;
  color: #2f7d4f;
}
.tone-slate {
  background: var(--hair);
  color: var(--ink-soft);
}
.tone-amber {
  background: #fbf4e6;
  color: #a8701c;
}
.tone-cyan {
  background: var(--signal-wash);
  color: var(--signal-mid);
}

/* ---- 顶栏按钮组 ---- */
.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

/* ---- 添加学科弹窗 ---- */
.dialog-intro {
  font-size: 13px;
  color: var(--ink-500);
  margin-bottom: 16px;
}

.quick-subjects {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 4px;
}

.quick-label {
  font-size: 12px;
  color: var(--ink-400);
  margin-right: 2px;
}

.quick-tag {
  cursor: pointer;
  transition: transform 0.15s ease;
}

.quick-tag:hover {
  transform: translateY(-1px);
}

/* ---- 表单 ---- */
.form-row {
  display: flex;
  gap: 14px;
}

.form-row :deep(.el-form-item) {
  flex: 1;
  min-width: 0;
}
</style>
