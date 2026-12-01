<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">第三方平台接入</div>
        <div class="page-desc">绑定学习平台账号，自动同步作业、成绩与学习记录</div>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col v-for="p in platforms" :key="p.id" :md="8" :xs="24">
        <el-card shadow="never" class="platform-card">
          <div class="platform-head">
            <span class="platform-name">{{ p.name }}</span>
            <el-tag :type="p.status === 'connected' ? 'success' : 'info'" size="small">
              {{ p.status === 'connected' ? '已绑定' : '未绑定' }}
            </el-tag>
          </div>
          <div class="platform-meta">类型：{{ p.type }}</div>
          <div class="platform-meta" v-if="p.boundAt">绑定时间：{{ p.boundAt }}</div>
          <div class="platform-actions">
            <template v-if="p.status === 'connected'">
              <el-button size="small" @click="onSync(p)">手动同步</el-button>
              <el-button size="small" type="danger" plain @click="onUnbind(p)">解绑</el-button>
            </template>
            <el-button v-else size="small" type="primary" @click="onBind(p)">绑定</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never">
      <template #header>同步记录</template>
      <el-table :data="syncRecords" size="small">
        <el-table-column prop="at" label="时间" width="180" />
        <el-table-column label="平台" width="140">
          <template #default="{ row }">
            {{ platformName(row.platformId) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'success' ? 'success' : 'danger'" size="small">
              {{ row.status === 'success' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="结果说明" />
        <el-table-column prop="count" label="数据条数" width="90" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getPlatforms,
  bindPlatform,
  unbindPlatform,
  getSyncRecords,
  triggerSync,
} from '@/api/platform'

const platforms = ref([])
const syncRecords = ref([])

const platformName = (id) => platforms.value.find((p) => p.id === id)?.name || id

const load = async () => {
  platforms.value = await getPlatforms()
  syncRecords.value = await getSyncRecords()
}

const onBind = async (p) => {
  await bindPlatform({ id: p.id })
  ElMessage.success(`已绑定「${p.name}」`)
  load()
}

const onUnbind = async (p) => {
  await unbindPlatform(p.id)
  ElMessage.success(`已解绑「${p.name}」`)
  load()
}

const onSync = async (p) => {
  await triggerSync(p.id)
  ElMessage.success('同步完成')
  load()
}

onMounted(load)
</script>

<style scoped>
.platform-card {
  margin-bottom: 16px;
}
.platform-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.platform-name {
  font-size: 15px;
  font-weight: 600;
}
.platform-meta {
  font-size: 13px;
  color: var(--ink-faint);
  margin-bottom: 4px;
}
.platform-actions {
  margin-top: 12px;
}
</style>
