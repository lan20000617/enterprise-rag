<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { UploadRawFile, UploadRequestOptions } from 'element-plus'
import { ArrowLeft, Delete, Document, Upload, View } from '@element-plus/icons-vue'
import { getKnowledgeBaseById } from '../api/knowledgeBase'
import type { KnowledgeBaseVO } from '../api/knowledgeBase'
import {
  deleteDocument,
  getDocumentById,
  getDocumentList,
  uploadDocument
} from '../api/knowledgeDocument'
import type { KnowledgeDocumentVO } from '../api/knowledgeDocument'
import { getChunksByDocumentId } from '../api/knowledgeChunk'
import type { KnowledgeChunkVO } from '../api/knowledgeChunk'

type TagType = 'success' | 'warning' | 'info' | 'danger' | 'primary'

const ALLOWED_EXTENSIONS = ['txt', 'pdf', 'doc', 'docx']
const MAX_FILE_SIZE = 20 * 1024 * 1024

const route = useRoute()
const router = useRouter()

const knowledgeBaseId = computed<number | null>(() => {
  const value = route.query.knowledgeBaseId
  const raw = Array.isArray(value) ? value[0] : value
  if (typeof raw !== 'string' || !raw.trim()) {
    return null
  }
  const parsed = Number(raw)
  return Number.isInteger(parsed) && parsed > 0 ? parsed : null
})

const kbLoading = ref(false)
const knowledgeBase = ref<KnowledgeBaseVO | null>(null)
const docsLoading = ref(false)
const documents = ref<KnowledgeDocumentVO[]>([])
const uploading = ref(false)

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref<KnowledgeDocumentVO | null>(null)

const chunksVisible = ref(false)
const chunksLoading = ref(false)
const chunks = ref<KnowledgeChunkVO[]>([])
const chunksDocument = ref<KnowledgeDocumentVO | null>(null)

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

function formatFileSize(size: number): string {
  if (size < 1024) {
    return `${size} B`
  }
  if (size < 1024 * 1024) {
    return `${(size / 1024).toFixed(1)} KB`
  }
  return `${(size / (1024 * 1024)).toFixed(2)} MB`
}

function getStatusText(status: string | null): string {
  switch (status) {
    case 'PENDING':
      return '待处理'
    case 'PROCESSING':
      return '处理中'
    case 'COMPLETED':
      return '已完成'
    case 'FAILED':
      return '失败'
    default:
      return status || '-'
  }
}

function getStatusTagType(status: string | null): TagType {
  switch (status) {
    case 'COMPLETED':
      return 'success'
    case 'PROCESSING':
      return 'warning'
    case 'FAILED':
      return 'danger'
    default:
      return 'info'
  }
}

async function loadKnowledgeBase() {
  const id = knowledgeBaseId.value
  if (id === null) {
    knowledgeBase.value = null
    return
  }
  kbLoading.value = true
  try {
    const { data } = await getKnowledgeBaseById(id)
    knowledgeBase.value = data
  } catch (error) {
    knowledgeBase.value = null
    ElMessage.error(getErrorMessage(error))
  } finally {
    kbLoading.value = false
  }
}

async function loadDocuments() {
  const id = knowledgeBaseId.value
  if (id === null) {
    documents.value = []
    return
  }
  docsLoading.value = true
  try {
    const { data } = await getDocumentList(id)
    documents.value = data
  } catch (error) {
    documents.value = []
    ElMessage.error(getErrorMessage(error))
  } finally {
    docsLoading.value = false
  }
}

async function loadAll() {
  if (knowledgeBaseId.value === null) {
    knowledgeBase.value = null
    documents.value = []
    return
  }
  await Promise.all([loadKnowledgeBase(), loadDocuments()])
}

function beforeUpload(rawFile: UploadRawFile): boolean {
  const extension = rawFile.name.split('.').pop()?.toLowerCase() ?? ''
  if (!ALLOWED_EXTENSIONS.includes(extension)) {
    ElMessage.error('仅支持 TXT、PDF、DOC、DOCX 格式的文件')
    return false
  }
  if (rawFile.size === 0) {
    ElMessage.error('上传文件不能为空')
    return false
  }
  if (rawFile.size > MAX_FILE_SIZE) {
    ElMessage.error('文件大小不能超过20MB')
    return false
  }
  return true
}

async function handleUpload(options: UploadRequestOptions) {
  const id = knowledgeBaseId.value
  if (id === null) {
    return
  }
  uploading.value = true
  try {
    const { data } = await uploadDocument(id, options.file)
    if (data.status === 'FAILED') {
      ElMessage.warning(`文档已上传，但解析失败：${data.errorMessage ?? '未知错误'}`)
    } else {
      ElMessage.success(`文档上传并处理成功，共生成 ${data.chunkCount ?? 0} 个切片`)
    }
    await loadDocuments()
  } catch (error) {
    ElMessage.error(getErrorMessage(error))
  } finally {
    uploading.value = false
  }
}

async function openDetail(row: KnowledgeDocumentVO) {
  detail.value = row
  detailVisible.value = true
  detailLoading.value = true
  try {
    const { data } = await getDocumentById(row.id)
    detail.value = data
  } catch (error) {
    ElMessage.error(getErrorMessage(error))
  } finally {
    detailLoading.value = false
  }
}

async function openChunks(row: KnowledgeDocumentVO) {
  chunksDocument.value = row
  chunks.value = []
  chunksVisible.value = true
  chunksLoading.value = true
  try {
    const { data } = await getChunksByDocumentId(row.id)
    chunks.value = data
  } catch (error) {
    ElMessage.error(getErrorMessage(error))
  } finally {
    chunksLoading.value = false
  }
}

async function handleDelete(row: KnowledgeDocumentVO) {
  try {
    await ElMessageBox.confirm(
      `确定删除文档「${row.fileName}」吗？关联切片和已上传文件将一并删除。`,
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
    await deleteDocument(row.id)
    ElMessage.success('文档已删除')
    if (detail.value?.id === row.id) {
      detailVisible.value = false
    }
    if (chunksDocument.value?.id === row.id) {
      chunksVisible.value = false
    }
    await loadDocuments()
  } catch (error) {
    ElMessage.error(getErrorMessage(error))
  }
}

watch(knowledgeBaseId, () => {
  void loadAll()
})

onMounted(() => {
  void loadAll()
})
</script>

<template>
  <section class="document-view">
    <div v-if="knowledgeBaseId === null" class="placeholder-card">
      <div class="placeholder-icon">
        <el-icon :size="32">
          <Document />
        </el-icon>
      </div>
      <h2>文档管理</h2>
      <p>请从知识库管理页面选择知识库进入文档管理</p>
      <el-button class="back-button" type="primary" @click="router.push('/knowledge-bases')">
        返回知识库管理
      </el-button>
    </div>

    <template v-else>
      <div v-loading="kbLoading" class="page-header">
        <div class="page-header__left">
          <el-button link type="primary" class="back-link" @click="router.push('/knowledge-bases')">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回知识库</span>
          </el-button>
          <div class="page-header__title">
            <h2>{{ knowledgeBase?.name || `知识库 #${knowledgeBaseId}` }}</h2>
            <p>
              知识库 ID：{{ knowledgeBaseId }}
              <span v-if="knowledgeBase?.description"> · {{ knowledgeBase.description }}</span>
            </p>
          </div>
        </div>
        <el-upload
          :show-file-list="false"
          :http-request="handleUpload"
          :before-upload="beforeUpload"
          accept=".txt,.pdf,.doc,.docx"
          :disabled="uploading"
        >
          <el-button type="primary" :loading="uploading" :disabled="uploading">
            <el-icon><Upload /></el-icon>
            <span>上传文档</span>
          </el-button>
        </el-upload>
      </div>

      <div class="table-card">
        <div class="table-toolbar">
          <span class="table-toolbar__title">文档列表</span>
          <span class="table-toolbar__hint">支持 TXT、PDF、DOC、DOCX，单个文件不超过 20MB</span>
        </div>
        <el-table
          v-loading="docsLoading"
          :data="documents"
          stripe
          empty-text="该知识库下暂无文档，点击右上角“上传文档”开始上传"
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="fileName" label="文件名" min-width="200" show-overflow-tooltip />
          <el-table-column prop="fileType" label="类型" width="80">
            <template #default="{ row }">
              {{ row.fileType || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="fileSize" label="大小" width="110">
            <template #default="{ row }">
              {{ formatFileSize(row.fileSize) }}
            </template>
          </el-table-column>
          <el-table-column prop="chunkCount" label="切片数" width="90">
            <template #default="{ row }">
              {{ row.chunkCount ?? 0 }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="errorMessage" label="错误信息" min-width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <span v-if="row.errorMessage" class="error-text">{{ row.errorMessage }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="上传时间" width="170">
            <template #default="{ row }">
              {{ formatDateTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="openDetail(row)">
                <el-icon><View /></el-icon>
                <span>详情</span>
              </el-button>
              <el-button link type="primary" size="small" @click="openChunks(row)">
                <el-icon><Document /></el-icon>
                <span>切片</span>
              </el-button>
              <el-button link type="danger" size="small" @click="handleDelete(row)">
                <el-icon><Delete /></el-icon>
                <span>删除</span>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-dialog v-model="detailVisible" title="文档详情" width="640px">
        <div v-loading="detailLoading" class="detail-body">
          <el-descriptions v-if="detail" :column="1" border>
            <el-descriptions-item label="文档 ID">{{ detail.id }}</el-descriptions-item>
            <el-descriptions-item label="所属知识库 ID">
              {{ detail.knowledgeBaseId }}
            </el-descriptions-item>
            <el-descriptions-item label="文件名">{{ detail.fileName }}</el-descriptions-item>
            <el-descriptions-item label="文件类型">
              {{ detail.fileType || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="文件大小">
              {{ formatFileSize(detail.fileSize) }}
            </el-descriptions-item>
            <el-descriptions-item label="存储路径">
              {{ detail.filePath }}
            </el-descriptions-item>
            <el-descriptions-item label="文件哈希">
              <span class="hash-text">{{ detail.fileHash }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="切片数量">
              {{ detail.chunkCount ?? 0 }}
            </el-descriptions-item>
            <el-descriptions-item label="处理状态">
              <el-tag :type="getStatusTagType(detail.status)" size="small">
                {{ getStatusText(detail.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="错误信息">
              {{ detail.errorMessage || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="上传人 ID">
              {{ detail.createdBy ?? '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="上传时间">
              {{ formatDateTime(detail.createdAt) }}
            </el-descriptions-item>
            <el-descriptions-item label="更新时间">
              {{ formatDateTime(detail.updatedAt) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        <template #footer>
          <el-button @click="detailVisible = false">关闭</el-button>
        </template>
      </el-dialog>

      <el-dialog
        v-model="chunksVisible"
        :title="`文档切片${chunksDocument ? ` · ${chunksDocument.fileName}` : ''}`"
        width="820px"
      >
        <div v-loading="chunksLoading" class="chunks-body">
          <el-table
            :data="chunks"
            stripe
            max-height="440"
            empty-text="暂无切片数据"
          >
            <el-table-column prop="chunkIndex" label="序号" width="80" />
            <el-table-column prop="content" label="切片内容" min-width="420">
              <template #default="{ row }">
                <div class="chunk-content">{{ row.content }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="tokenCount" label="Token数" width="100">
              <template #default="{ row }">
                {{ row.tokenCount ?? '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="170">
              <template #default="{ row }">
                {{ formatDateTime(row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
        <template #footer>
          <el-button @click="chunksVisible = false">关闭</el-button>
        </template>
      </el-dialog>
    </template>
  </section>
</template>

<style scoped>
.document-view {
  display: flex;
  flex-direction: column;
  gap: var(--app-gap);
  min-height: 100%;
}

.placeholder-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 320px;
  padding: 48px 24px;
  text-align: center;
  background: var(--color-card-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--app-card-radius);
}

.placeholder-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  margin-bottom: 16px;
  color: var(--color-primary);
  background: #ecf5ff;
  border-radius: 16px;
}

.placeholder-card h2 {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.placeholder-card p {
  margin: 0;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.back-button {
  margin-top: 20px;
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

.page-header__left {
  display: flex;
  align-items: center;
  min-width: 0;
  gap: 16px;
}

.back-link {
  flex: 0 0 auto;
}

.page-header__title {
  min-width: 0;
  padding-left: 16px;
  border-left: 1px solid var(--color-border);
}

.page-header__title h2 {
  margin: 0 0 6px;
  overflow: hidden;
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.page-header__title p {
  margin: 0;
  overflow: hidden;
  font-size: 13px;
  color: var(--color-text-secondary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.table-card {
  padding: 16px 20px 20px;
  background: var(--color-card-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--app-card-radius);
}

.table-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}

.table-toolbar__title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.table-toolbar__hint {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.error-text {
  color: #f56c6c;
}

.detail-body {
  min-height: 120px;
}

.hash-text {
  word-break: break-all;
}

.chunks-body {
  min-height: 120px;
}

.chunk-content {
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .page-header__left {
    flex-direction: column;
    align-items: flex-start;
  }

  .page-header__title {
    padding-left: 0;
    border-left: none;
  }

  .table-toolbar {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
