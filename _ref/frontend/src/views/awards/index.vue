<template>
  <div class="page">
    <div class="page-header">
      <div>
        <div class="page-title">电子奖状 · 荣誉墙</div>
        <div class="page-desc">上传奖状照片，OCR 识别后结构化留存，沉淀成长荣誉</div>
      </div>
      <el-button type="primary" :icon="Upload" @click="openAdd">上传奖状</el-button>
    </div>

    <el-card shadow="never">
      <template #header>荣誉墙（共 {{ awards.length }} 项）</template>
      <el-empty v-if="awards.length === 0" description="还没有奖状" />
      <el-row :gutter="16">
        <el-col v-for="a in awards" :key="a.id" :md="6" :sm="12" :xs="24">
          <div class="award-card">
            <el-button class="award-delete" link type="danger" size="small" @click="removeAward(a)">
              <el-icon><Delete /></el-icon>
            </el-button>
            <div v-if="a.image" class="award-photo">
              <img :src="a.image" :alt="a.title" />
            </div>
            <div v-else class="award-icon">
              <el-icon><Trophy /></el-icon>
            </div>
            <div class="award-title">{{ a.title }}</div>
            <div class="award-meta">{{ a.category }}</div>
            <div class="award-date">{{ a.date }}</div>
            <div class="award-desc">{{ a.description }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-dialog v-model="addVisible" title="上传奖状" width="480px">
      <el-form :model="awardForm" label-width="80px">
        <el-form-item label="奖项名称" required>
          <el-input v-model="awardForm.title" placeholder="如：三好学生" />
        </el-form-item>
        <el-form-item label="类别">
          <el-input v-model="awardForm.category" placeholder="如：校级荣誉 / 学科竞赛" />
        </el-form-item>
        <el-form-item label="获奖日期">
          <el-date-picker v-model="awardForm.date" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="照片">
          <el-upload
            :auto-upload="false"
            :limit="1"
            list-type="picture"
            accept="image/*"
            v-model:file-list="fileList"
          >
            <el-button :icon="Upload">选择图片</el-button>
            <template #tip>
              <div class="el-upload__tip">OCR 识别能力接入后自动提取奖项信息</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitAward">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Delete } from '@element-plus/icons-vue'
import { useChildrenStore } from '@/stores/children'
import { getAwards, addAward, deleteAward } from '@/api/award'

const childrenStore = useChildrenStore()
const currentChild = computed(() => childrenStore.current)

const awards = ref([])

const addVisible = ref(false)
const saving = ref(false)
const fileList = ref([])
const awardForm = reactive({ title: '', category: '', date: '' })

const load = async () => {
  awards.value = await getAwards({ childId: currentChild.value?.id })
}

const openAdd = () => {
  Object.assign(awardForm, { title: '', category: '', date: '' })
  fileList.value = []
  addVisible.value = true
}

const submitAward = async () => {
  if (!awardForm.title) {
    ElMessage.warning('请输入奖项名称')
    return
  }
  saving.value = true
  try {
    const file = fileList.value[0]?.raw
    const image = file ? await fileToDataUrl(file) : ''
    await addAward({
      ...awardForm,
      childId: currentChild.value?.id,
      image,
    })
    ElMessage.success('保存成功')
    addVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

// 读取并压缩图片：小图直接读取，大图压缩成 JPEG 后再上传，避免体积过大导致上传超时
const fileToDataUrl = async (file) => {
  if (file.size < 300 * 1024) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader()
      reader.onload = () => resolve(reader.result)
      reader.onerror = reject
      reader.readAsDataURL(file)
    })
  }
  const objectUrl = URL.createObjectURL(file)
  const img = new Image()
  await new Promise((resolve, reject) => {
    img.onload = resolve
    img.onerror = reject
    img.src = objectUrl
  })
  const maxDim = 1280
  const scale = Math.min(1, maxDim / Math.max(img.naturalWidth, img.naturalHeight))
  const canvas = document.createElement('canvas')
  canvas.width = Math.round(img.naturalWidth * scale)
  canvas.height = Math.round(img.naturalHeight * scale)
  canvas.getContext('2d').drawImage(img, 0, 0, canvas.width, canvas.height)
  URL.revokeObjectURL(objectUrl)
  return canvas.toDataURL('image/jpeg', 0.82)
}

const removeAward = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除「${row.title}」这张奖状吗？`, '删除奖状', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  await deleteAward(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
watch(currentChild, load)
</script>

<style scoped>
.award-card {
  position: relative;
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  padding: 22px 18px;
  text-align: center;
  margin-bottom: 16px;
  background: #fff;
  transition: box-shadow 0.25s ease, transform 0.25s ease,
    border-color 0.25s ease;
}
.award-delete {
  position: absolute;
  top: 10px;
  right: 10px;
}
.award-photo {
  height: 140px;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 0;
  overflow: hidden;
  background: var(--paper-alt);
}
.award-photo img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}
.award-card:hover {
  border-color: var(--signal);
  box-shadow: none;
  transform: none;
}
.award-icon {
  width: 52px;
  height: 52px;
  margin: 0 auto;
  border-radius: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  background: #fbf4e6;
  border: 1px solid var(--gold);
  color: #8a6a1f;
}
.award-title {
  font-size: 15px;
  font-weight: 600;
  margin-top: 12px;
  color: var(--ink);
}
.award-meta {
  font-size: 12px;
  color: var(--brand-500);
  margin-top: 4px;
  font-weight: 500;
}
.award-date {
  font-size: 12px;
  color: var(--ink-soft);
  margin-top: 4px;
}
.award-desc {
  font-size: 12px;
  color: var(--ink-faint);
  margin-top: 6px;
}
</style>
