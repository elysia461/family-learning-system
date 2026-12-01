<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">AI 智能分析</div>
        <div class="page-desc">薄弱学科识别、综合分析、个性化建议与报告生成</div>
      </div>
      <el-button type="primary" :icon="Document" @click="genReport">生成周报</el-button>
    </div>

    <el-row :gutter="16">
      <el-col :md="12" :xs="24">
        <el-card shadow="never">
          <template #header>薄弱学科识别</template>
          <el-table :data="weakness" size="small">
            <el-table-column prop="subject" label="学科" width="90" />
            <el-table-column prop="score" label="最近成绩" width="90" />
            <el-table-column prop="level" label="等级" width="90">
              <template #default="{ row }">
                <el-tag :type="row.level === '待加强' ? 'danger' : 'warning'" size="small">
                  {{ row.level }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="reason" label="原因分析" />
          </el-table>
        </el-card>
      </el-col>

      <el-col :md="12" :xs="24">
        <el-card shadow="never">
          <template #header>个性化建议</template>
          <el-empty v-if="suggestions.length === 0" description="暂无建议" />
          <div v-for="(s, i) in suggestions" :key="i" class="suggest-item">
            <el-tag size="small" type="primary" class="suggest-index">{{ i + 1 }}</el-tag>
            <span>{{ s }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>综合分析</template>
      <p class="summary">{{ summary }}</p>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import { useChildrenStore } from '@/stores/children'
import { getWeakness, getSummary, getSuggestions, getReport } from '@/api/analysis'

const childrenStore = useChildrenStore()
const currentChild = computed(() => childrenStore.current)

const weakness = ref([])
const summary = ref('')
const suggestions = ref([])

const load = async () => {
  const childId = currentChild.value?.id
  weakness.value = await getWeakness(childId)
  summary.value = await getSummary(childId)
  suggestions.value = await getSuggestions(childId)
}

const genReport = async () => {
  const res = await getReport({ childId: currentChild.value?.id, period: 'week' })
  ElMessage.success('报告已生成：' + res.generatedAt)
}

onMounted(load)
watch(currentChild, load)
</script>

<style scoped>
.suggest-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 0;
  font-size: 14px;
  border-bottom: 1px dashed var(--hair);
}
.suggest-item:last-child {
  border-bottom: none;
}
.suggest-index {
  flex-shrink: 0;
}
.summary {
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
  color: var(--ink);
}
</style>
