<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Delete, Document, Edit, Plus, View } from '@element-plus/icons-vue'
import {
  createKnowledgeBase,
  deleteKnowledgeBase,
  getKnowledgeBaseById,
  getKnowledgeBaseList,
  updateKnowledgeBase
} from '../api/knowledgeBase'
import type { KnowledgeBaseVO } from '../api/knowledgeBase'

const router = useRouter()

const loading = ref(false)
const knowledgeBases = ref<KnowledgeBaseVO[]>([])

const formDialogVisible = ref(false)
const formDialogTitle = ref('新建知识库')
const submitting = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<{ name: string; description: string; createdBy: number | null }>({
  name: '',
  description: '',
  createdBy: null
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入知识库名称', trigger: 'blur' },
    { pattern: /\S/, message: '知识库名称不能为空白字符', trigger: 'blur' },
    { max: 100, message: '知识库名称长度不能超过100个字符', trigger: 'blur' }
  ],
  description: [
    { max: 500, message: '知识库描述长度不能超过500个字符', trigger: 'blur' }
  ]
}

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref<KnowledgeBaseVO | null>(null)

function getErrorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '操作失败，请稍后重试'
}

function formatDateTime(value: string | null): string {
  if (!value) {
    return '-'
  }
  const normalized = value.replace('T', ' ')
  return normalized.length > 19 ? normalized.slice(0, 19) : normalized
}

async function loadKnowledgeBases() {
  loading.value = true
  try {
    const { data } = await getKnowledgeBaseList()
    knowledgeBases.value = data
  } catch (error) {
    ElMessage.error(getErrorMessage(error))
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.name = ''
  form.description = ''
  form.createdBy = null
  editingId.value = null
  formRef.value?.clearValidate()
}

function openCreateDialog() {
  resetForm()
  formDialogTitle.value = '新建知识库'
  formDialogVisible.value = true
}

function openEditDialog(row: KnowledgeBaseVO) {
  resetForm()
  editingId.value = row.id
  formDialogTitle.value = '编辑知识库'
  form.name = row.name
  form.description = row.description ?? ''
  form.createdBy = row.createdBy
  formDialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  const payload = {
    name: form.name.trim(),
    description: form.description.trim() || undefined,
    createdBy: form.createdBy ?? undefined
  }

  submitting.value = true
  try {
    if (editingId.value === null) {
      await createKnowledgeBase(payload)
      ElMessage.success('知识库创建成功')
    } else {
      await updateKnowledgeBase(editingId.value, payload)
      ElMessage.success('知识库更新成功')
    }
    formDialogVisible.value = false
    await loadKnowledgeBases()
  } catch (error) {
    ElMessage.error(getErrorMessage(error))
  } finally {
    submitting.value = false
  }
}

async function openDetail(row: KnowledgeBaseVO) {
  detail.value = row
  detailVisible.value = true
  detailLoading.value = true
  try {
    const { data } = await getKnowledgeBaseById(row.id)
    detail.value = data
  } catch (error) {
    ElMessage.error(getErrorMessage(error))
  } finally {
    detailLoading.value = false
  }
}

async function handleDelete(row: KnowledgeBaseVO) {
  try {
    await ElMessageBox.confirm(
      `确定删除知识库「${row.name}」吗？若知识库下仍有关联文档，后端将拒绝删除。`,
      '删除确认',
      {
        type: 'warning',
        confirmButtonText: '删除',
        cancelButtonText: '取消'
      }
    )
  } catch {
    return
  }

  try {
    await deleteKnowledgeBase(row.id)
    ElMessage.success('知识库已删除')
    if (detail.value?.id === row.id) {
      detailVisible.value = false
    }
    await loadKnowledgeBases()
  } catch (error) {
    ElMessage.error(getErrorMessage(error))
  }
}

function goToDocuments(row: KnowledgeBaseVO) {
  router.push({
    path: '/documents',
    query: { knowledgeBaseId: String(row.id) }
  })
}

function goToDocumentsFromDetail() {
  if (detail.value) {
    goToDocuments(detail.value)
  }
}

onMounted(loadKnowledgeBases)
</script>

<template>
  <section class="knowledge-base-view">
    <div class="page-header">
      <div class="page-header__text">
        <h2>知识库管理</h2>
        <p>维护企业知识库，并从知识库进入文档管理。</p>
      </div>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        <span>新建知识库</span>
      </el-button>
    </div>

    <div class="table-card">
      <el-table
        v-loading="loading"
        :data="knowledgeBases"
        stripe
        empty-text="暂无知识库，点击右上角“新建知识库”开始创建"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="知识库名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.description || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdBy" label="创建人ID" width="110">
          <template #default="{ row }">
            {{ row.createdBy ?? '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" width="170">
          <template #default="{ row }">
            {{ formatDateTime(row.updatedAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDetail(row)">
              <el-icon><View /></el-icon>
              <span>详情</span>
            </el-button>
            <el-button link type="primary" size="small" @click="openEditDialog(row)">
              <el-icon><Edit /></el-icon>
              <span>编辑</span>
            </el-button>
            <el-button link type="primary" size="small" @click="goToDocuments(row)">
              <el-icon><Document /></el-icon>
              <span>文档管理</span>
            </el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              <span>删除</span>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="formDialogVisible"
      :title="formDialogTitle"
      width="560px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="知识库名称" prop="name">
          <el-input
            v-model="form.name"
            maxlength="100"
            show-word-limit
            placeholder="请输入知识库名称"
          />
        </el-form-item>
        <el-form-item label="知识库描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="请输入知识库描述（可选）"
          />
        </el-form-item>
        <el-form-item label="创建人ID" prop="createdBy">
          <el-input-number
            v-model="form.createdBy"
            :min="1"
            :step="1"
            controls-position="right"
            placeholder="可选"
            class="creator-input"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="知识库详情" width="600px">
      <div v-loading="detailLoading" class="detail-body">
        <el-descriptions v-if="detail" :column="1" border>
          <el-descriptions-item label="知识库 ID">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="知识库名称">{{ detail.name }}</el-descriptions-item>
          <el-descriptions-item label="知识库描述">
            {{ detail.description || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建人ID">
            {{ detail.createdBy ?? '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(detail.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">
            {{ formatDateTime(detail.updatedAt) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" :disabled="!detail" @click="goToDocumentsFromDetail">
          进入文档管理
        </el-button>
      </template>
    </el-dialog>
  </section>
</template>

<style scoped>
.knowledge-base-view {
  display: flex;
  flex-direction: column;
  gap: var(--app-gap);
  min-height: 100%;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--app-gap);
  padding: 20px 24px;
  background: var(--color-card-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--app-card-radius);
}

.page-header__text {
  min-width: 0;
}

.page-header__text h2 {
  margin: 0 0 6px;
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.page-header__text p {
  margin: 0;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.table-card {
  padding: 16px 20px 20px;
  background: var(--color-card-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--app-card-radius);
}

.creator-input {
  width: 100%;
}

.detail-body {
  min-height: 120px;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
