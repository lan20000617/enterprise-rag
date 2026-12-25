<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, CircleClose, Delete, Loading, Promotion } from '@element-plus/icons-vue'
import { getKnowledgeBaseList } from '../api/knowledgeBase'
import type { KnowledgeBaseVO } from '../api/knowledgeBase'
import { isAbortError, ragChatStream } from '../api/ragChat'

interface ChatMessage {
  id: number
  role: 'user' | 'assistant'
  content: string
}

const knowledgeBases = ref<KnowledgeBaseVO[]>([])
const knowledgeBaseLoading = ref(false)
const selectedKnowledgeBaseId = ref<number | null>(null)

const messages = ref<ChatMessage[]>([])
const input = ref('')
const sending = ref(false)
const streamingMessageId = ref<number | null>(null)
const errorMessage = ref('')
const messageListRef = ref<HTMLElement | null>(null)
let nextMessageId = 1
let abortController: AbortController | null = null

const canSend = computed(() => {
  return (
    selectedKnowledgeBaseId.value !== null &&
    input.value.trim().length > 0 &&
    !sending.value
  )
})

function getErrorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '问答请求失败，请稍后重试'
}

async function loadKnowledgeBases() {
  knowledgeBaseLoading.value = true
  try {
    const { data } = await getKnowledgeBaseList()
    knowledgeBases.value = data ?? []
  } catch (error) {
    ElMessage.error(getErrorMessage(error))
  } finally {
    knowledgeBaseLoading.value = false
  }
}

async function scrollToBottom() {
  await nextTick()
  const el = messageListRef.value
  if (el) {
    el.scrollTop = el.scrollHeight
  }
}

function handleClear() {
  if (sending.value) {
    return
  }
  messages.value = []
  errorMessage.value = ''
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key !== 'Enter' || event.shiftKey || event.isComposing) {
    return
  }
  event.preventDefault()
  if (canSend.value) {
    handleSend()
  }
}

function handleStop() {
  abortController?.abort()
}

async function handleSend() {
  if (!canSend.value || selectedKnowledgeBaseId.value === null) {
    return
  }

  const knowledgeBaseId = selectedKnowledgeBaseId.value
  const question = input.value.trim()

  errorMessage.value = ''
  messages.value.push({
    id: nextMessageId++,
    role: 'user',
    content: question
  })
  messages.value.push({
    id: nextMessageId++,
    role: 'assistant',
    content: ''
  })
  const assistantMessage = messages.value[messages.value.length - 1]
  streamingMessageId.value = assistantMessage.id
  input.value = ''
  sending.value = true
  await scrollToBottom()

  const controller = new AbortController()
  abortController = controller
  let aborted = false

  try {
    await ragChatStream(
      { knowledgeBaseId, question },
      {
        signal: controller.signal,
        onToken: (token) => {
          if (controller.signal.aborted) {
            return
          }
          assistantMessage.content += token
          void scrollToBottom()
        }
      }
    )
  } catch (error) {
    if (controller.signal.aborted || isAbortError(error)) {
      aborted = true
      if (!assistantMessage.content) {
        assistantMessage.content = '已停止生成'
      }
    } else {
      const message = getErrorMessage(error)
      errorMessage.value = message
      ElMessage.error(message)
      if (!assistantMessage.content) {
        assistantMessage.content = '回答生成失败，请稍后重试'
      }
    }
  } finally {
    if (abortController === controller) {
      abortController = null
      sending.value = false
      streamingMessageId.value = null
    }
    if (!aborted) {
      await scrollToBottom()
    }
  }
}

watch(selectedKnowledgeBaseId, () => {
  if (sending.value) {
    return
  }
  messages.value = []
  errorMessage.value = ''
})

onMounted(loadKnowledgeBases)

onBeforeUnmount(() => {
  abortController?.abort()
})
</script>

<template>
  <section class="rag-chat-view">
    <div class="page-header">
      <div class="page-header__text">
        <h2>智能问答RAG</h2>
        <p>选择知识库并提问，回答将基于知识库中的内容生成。</p>
      </div>
      <div class="page-header__actions">
        <el-select
          v-model="selectedKnowledgeBaseId"
          :loading="knowledgeBaseLoading"
          :disabled="sending"
          filterable
          clearable
          placeholder="请选择知识库"
          class="knowledge-select"
        >
          <el-option
            v-for="item in knowledgeBases"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
        <el-button :disabled="sending || messages.length === 0" @click="handleClear">
          <el-icon><Delete /></el-icon>
          <span>清空记录</span>
        </el-button>
      </div>
    </div>

    <div class="chat-card">
      <div ref="messageListRef" class="message-list">
        <div v-if="messages.length === 0 && !sending" class="chat-empty">
          <el-icon :size="40"><ChatDotRound /></el-icon>
          <p>请选择一个知识库并输入问题开始问答</p>
          <span>支持多行输入，Enter 发送，Shift + Enter 换行</span>
        </div>

        <div
          v-for="message in messages"
          :key="message.id"
          class="message-row"
          :class="`message-row--${message.role}`"
        >
          <div class="message-avatar">
            {{ message.role === 'user' ? '我' : 'AI' }}
          </div>
          <div
            class="message-bubble"
            :class="[
              `message-bubble--${message.role}`,
              {
                'message-bubble--loading':
                  message.role === 'assistant' &&
                  message.id === streamingMessageId &&
                  !message.content
              }
            ]"
          >
            <template
              v-if="
                message.role === 'assistant' &&
                message.id === streamingMessageId &&
                !message.content
              "
            >
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>正在思考中...</span>
            </template>
            <template v-else>{{ message.content }}</template>
          </div>
        </div>
      </div>

      <div class="composer">
        <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          show-icon
          closable
          class="composer-error"
          @close="errorMessage = ''"
        />
        <el-input
          v-model="input"
          type="textarea"
          :autosize="{ minRows: 2, maxRows: 6 }"
          resize="none"
          maxlength="2000"
          show-word-limit
          :disabled="sending"
          placeholder="请输入问题，Enter 发送，Shift + Enter 换行"
          @keydown="handleKeydown"
        />
        <div class="composer-footer">
          <span class="composer-tip">
            {{
              selectedKnowledgeBaseId === null
                ? '请先选择知识库'
                : '回答内容由大模型基于所选知识库生成，请自行甄别'
            }}
          </span>
          <el-button v-if="sending" type="danger" @click="handleStop">
            <el-icon><CircleClose /></el-icon>
            <span>停止生成</span>
          </el-button>
          <el-button v-else type="primary" :disabled="!canSend" @click="handleSend">
            <el-icon><Promotion /></el-icon>
            <span>发送</span>
          </el-button>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.rag-chat-view {
  display: flex;
  flex-direction: column;
  gap: var(--app-gap);
  height: calc(100vh - var(--app-header-height) - var(--app-content-padding) * 2);
  min-height: 520px;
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

.page-header__actions {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  gap: 12px;
}

.knowledge-select {
  width: 240px;
}

.chat-card {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
  background: var(--color-card-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--app-card-radius);
}

.message-list {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 20px;
  min-height: 0;
  padding: 24px;
  overflow-y: auto;
}

.chat-empty {
  display: flex;
  flex: 1;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--color-text-secondary);
  text-align: center;
}

.chat-empty .el-icon {
  color: #c0c4cc;
}

.chat-empty p {
  margin: 8px 0 0;
  font-size: 14px;
  color: var(--color-text-primary);
}

.chat-empty span {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  max-width: 80%;
}

.message-row--user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-row--assistant {
  align-self: flex-start;
}

.message-avatar {
  display: flex;
  flex: 0 0 34px;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  font-size: 12px;
  font-weight: 600;
  border-radius: 50%;
}

.message-row--user .message-avatar {
  color: #ffffff;
  background: var(--color-primary);
}

.message-row--assistant .message-avatar {
  color: var(--color-primary);
  background: #ecf5ff;
}

.message-bubble {
  padding: 10px 14px;
  font-size: 14px;
  line-height: 1.65;
  white-space: pre-wrap;
  word-break: break-word;
  border-radius: 8px;
}

.message-bubble--user {
  color: #ffffff;
  background: var(--color-primary);
  border-top-right-radius: 2px;
}

.message-bubble--assistant {
  color: var(--color-text-primary);
  background: #f5f7fa;
  border: 1px solid var(--color-border);
  border-top-left-radius: 2px;
}

.message-bubble--loading {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--color-text-secondary);
}

.composer {
  flex: 0 0 auto;
  padding: 16px 20px 18px;
  border-top: 1px solid var(--color-border);
  background: #fafbfc;
}

.composer-error {
  margin-bottom: 12px;
}

.composer-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 12px;
}

.composer-tip {
  font-size: 12px;
  color: var(--color-text-secondary);
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .page-header__actions {
    width: 100%;
  }

  .knowledge-select {
    flex: 1;
    width: auto;
  }

  .message-row {
    max-width: 92%;
  }
}
</style>
