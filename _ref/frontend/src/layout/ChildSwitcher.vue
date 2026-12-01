<template>
  <div class="child-switcher">
    <el-dropdown trigger="click" popper-class="child-dropdown" @command="onCommand">
      <div class="trigger">
        <span class="trigger-avatar" :class="{ empty: !current }">
          <el-icon v-if="!current"><User /></el-icon>
          <template v-else>{{ current.name.slice(0, 1) }}</template>
        </span>
        <span class="trigger-text">
          <span class="trigger-label">孩子信息</span>
          <span class="trigger-name">{{ current ? current.name : '尚未添加' }}</span>
        </span>
        <el-icon class="trigger-caret"><ArrowDown /></el-icon>
      </div>

      <template #dropdown>
        <el-dropdown-menu>
          <div class="dd-title">孩子档案</div>
          <el-dropdown-item
            v-for="child in childrenStore.list"
            :key="child.id"
            :command="{ type: 'switch', id: child.id }"
            :class="{ 'is-current': child.id === childrenStore.currentId }"
          >
            <span class="dd-avatar">{{ child.name.slice(0, 1) }}</span>
            <span class="dd-body">
              <span class="dd-name">{{ child.name }}</span>
              <span class="dd-meta">{{ child.grade || '未设置年级' }}</span>
            </span>
            <el-icon v-if="child.id === childrenStore.currentId" class="dd-check">
              <Check />
            </el-icon>
          </el-dropdown-item>

          <el-dropdown-item
            v-if="!childrenStore.list.length"
            disabled
            class="dd-empty"
          >
            还没有孩子档案，点击下方添加
          </el-dropdown-item>

          <el-dropdown-item divided :command="{ type: 'add' }" class="dd-add">
            <el-icon><Plus /></el-icon>
            添加孩子
          </el-dropdown-item>
        </el-dropdown-menu>
      </template>
    </el-dropdown>

    <!-- 添加孩子弹窗 -->
    <el-dialog
      v-model="addVisible"
      title="添加孩子"
      width="460px"
      align-center
      append-to-body
      class="add-child-dialog"
    >
      <div class="dialog-intro">填写孩子的基本信息，建立专属档案。</div>
      <el-form
        ref="formRef"
        :model="form"
        label-position="top"
        class="child-form"
      >
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" placeholder="请输入孩子姓名" maxlength="20" />
        </el-form-item>

        <el-form-item label="性别">
          <el-radio-group v-model="form.gender" class="gender-group">
            <el-radio-button value="男">男</el-radio-button>
            <el-radio-button value="女">女</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <div class="form-row">
          <el-form-item label="生日">
            <el-date-picker
              v-model="form.birthday"
              type="date"
              placeholder="选择生日"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="年级">
            <el-select v-model="form.grade" placeholder="请选择" style="width: 100%">
              <el-option v-for="g in grades" :key="g" :label="g" :value="g" />
            </el-select>
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item label="学校">
            <el-input v-model="form.school" placeholder="学校名称" maxlength="30" />
          </el-form-item>
          <el-form-item label="班级">
            <el-input v-model="form.className" placeholder="如：三（2）班" maxlength="20" />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">
          <el-icon v-if="!saving"><CirclePlus /></el-icon>
          添加
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useChildrenStore } from '@/stores/children'
import { addChild } from '@/api/family'

const childrenStore = useChildrenStore()
const current = computed(() => childrenStore.current)

const grades = [
  '幼儿园',
  '一年级',
  '二年级',
  '三年级',
  '四年级',
  '五年级',
  '六年级',
  '初一',
  '初二',
  '初三',
]

const addVisible = ref(false)
const saving = ref(false)
const formRef = ref(null)
const form = reactive({
  name: '',
  gender: '男',
  birthday: '',
  grade: '',
  school: '',
  className: '',
})

const resetForm = () =>
  Object.assign(form, {
    name: '',
    gender: '男',
    birthday: '',
    grade: '',
    school: '',
    className: '',
  })

const onCommand = (cmd) => {
  if (cmd.type === 'switch') {
    childrenStore.switchChild(cmd.id)
  } else if (cmd.type === 'add') {
    resetForm()
    addVisible.value = true
  }
}

const submit = async () => {
  if (!form.name.trim()) {
    ElMessage.warning('请输入孩子姓名')
    return
  }
  saving.value = true
  try {
    const child = await addChild({ ...form, name: form.name.trim() })
    ElMessage.success('添加成功')
    addVisible.value = false
    await childrenStore.fetchChildren()
    // 自动切换到新添加的孩子
    childrenStore.switchChild(child.id)
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.trigger {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 5px 10px 5px 5px;
  border-radius: 12px;
  cursor: pointer;
  outline: none;
  transition: background-color 0.2s ease;
}

.trigger:hover {
  background: var(--ink-100);
}

.trigger-avatar {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: linear-gradient(135deg, var(--signal-mid), var(--signal));
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.trigger-avatar.empty {
  background: var(--ink-200);
  color: var(--ink-500);
}

.trigger-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.trigger-label {
  font-size: 11px;
  color: var(--ink-400);
}

.trigger-name {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--ink-900);
  margin-top: 2px;
}

.trigger-caret {
  font-size: 12px;
  color: var(--ink-400);
  transition: transform 0.2s ease;
}

/* ---- 下拉面板内容 ---- */
.dd-title {
  padding: 6px 12px 4px;
  font-size: 11px;
  color: var(--ink-400);
  letter-spacing: 0.04em;
}

.dd-avatar {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: var(--brand-50);
  color: var(--brand-600);
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 13px;
}

.dd-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
  line-height: 1.3;
}

.dd-name {
  font-weight: 500;
  color: var(--ink-900);
}

.dd-meta {
  font-size: 12px;
  color: var(--ink-400);
  margin-top: 2px;
}

.dd-check {
  color: var(--brand-500);
}

.dd-empty {
  color: var(--ink-400);
  font-size: 13px;
}

.dd-add {
  color: var(--brand-600);
  font-weight: 600;
}

/* ---- 弹窗 ---- */
.dialog-intro {
  font-size: 13px;
  color: var(--ink-500);
  margin-bottom: 16px;
}

.form-row {
  display: flex;
  gap: 14px;
}

.form-row :deep(.el-form-item) {
  flex: 1;
  min-width: 0;
}

.gender-group {
  width: 100%;
}

.gender-group :deep(.el-radio-button__inner) {
  width: 88px;
}
</style>

<style>
/* 下拉面板 teleport 到 body，需全局样式 */
.child-dropdown {
  min-width: 248px;
}

.child-dropdown .el-dropdown-menu__item.is-current {
  background: var(--brand-50);
}
</style>
