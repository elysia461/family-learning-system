<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">成绩与学习情况</div>
        <div class="page-desc">记录成绩、学习时长，以图表呈现趋势</div>
      </div>
      <el-button type="primary" :icon="Plus" @click="openAdd">录入成绩</el-button>
    </div>

    <el-row :gutter="16">
      <el-col :md="16" :xs="24">
        <el-card shadow="never">
          <template #header>各科成绩趋势</template>
          <BaseChart :option="trendOption" height="320px" />
        </el-card>
      </el-col>
      <el-col :md="8" :xs="24">
        <el-card shadow="never">
          <template #header>成绩列表</template>
          <el-table :data="grades" size="small" height="320">
            <el-table-column prop="subject" label="科目" width="70" />
            <el-table-column prop="name" label="考试" width="100" />
            <el-table-column label="成绩" width="80">
              <template #default="{ row }">
                <span :class="{ weak: row.score < 80 }">{{ row.score }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="examDate" label="日期" />
            <el-table-column label="操作" width="56" align="center">
              <template #default="{ row }">
                <el-button link type="danger" size="small" @click="removeGrade(row)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="addVisible" title="录入成绩" width="480px">
      <el-form :model="gradeForm" label-width="80px">
        <el-form-item label="科目" required>
          <el-select v-model="gradeForm.subject" style="width: 100%">
            <el-option v-for="s in subjects" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="考试名称">
          <el-input v-model="gradeForm.name" placeholder="如：第一次月考" />
        </el-form-item>
        <el-form-item label="分数" required>
          <el-input-number v-model="gradeForm.score" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="考试日期">
          <el-date-picker v-model="gradeForm.examDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitGrade">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import BaseChart from '@/components/BaseChart.vue'
import { useChildrenStore } from '@/stores/children'
import { useSubjectsStore } from '@/stores/subjects'
import { getGrades, addGrade, getGradeTrend, deleteGrade } from '@/api/grade'

const childrenStore = useChildrenStore()
const subjectsStore = useSubjectsStore()
const currentChild = computed(() => childrenStore.current)

const grades = ref([])
const trend = ref({ subjects: [], dates: [], list: [] })

const subjects = computed(() => subjectsStore.list)

const addVisible = ref(false)
const saving = ref(false)
const gradeForm = reactive({ subject: '语文', name: '', score: 90, examDate: '' })

const trendOption = computed(() => {
  const { subjects: subj, dates, list } = trend.value
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: subj, top: 0 },
    grid: { left: 40, right: 20, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: dates },
    yAxis: { type: 'value', min: 0, max: 100 },
    series: subj.map((s) => ({
      name: s,
      type: 'line',
      smooth: false,
      symbol: 'circle',
      symbolSize: 5,
      itemStyle: { borderColor: '#ffffff', borderWidth: 1 },
      data: dates.map((d) => {
        const g = list.find((x) => x.subject === s && x.examDate === d)
        return g ? g.score : null
      }),
    })),
  }
})

const load = async () => {
  const childId = currentChild.value?.id
  grades.value = await getGrades({ childId })
  trend.value = await getGradeTrend(childId)
}

const openAdd = () => {
  Object.assign(gradeForm, { subject: '语文', name: '', score: 90, examDate: '' })
  addVisible.value = true
}

const submitGrade = async () => {
  saving.value = true
  try {
    await addGrade({ ...gradeForm, childId: currentChild.value?.id, fullScore: 100 })
    ElMessage.success('录入成功')
    addVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const removeGrade = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除「${row.subject} · ${row.name}」这条成绩吗？`, '删除成绩', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  await deleteGrade(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
watch(currentChild, load)
</script>

<style scoped>
.weak {
  color: var(--alarm);
  font-weight: 600;
}
</style>
