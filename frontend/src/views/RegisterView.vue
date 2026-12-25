<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const formRef = ref<FormInstance>()
const submitting = ref(false)
const errorMessage = ref('')

const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (_rule: unknown, value: string, callback: (error?: Error) => void) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
    return
  }
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
    return
  }
  callback()
}

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /\S/, message: '用户名不能为空白字符', trigger: 'blur' },
    { max: 50, message: '用户名长度不能超过50个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /\S/, message: '密码不能为空白字符', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度必须在6到100个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirmPassword, trigger: 'blur' }]
}

function getErrorMessage(error: unknown): string {
  return error instanceof Error ? error.message : '注册失败，请稍后重试'
}

async function handleRegister() {
  if (submitting.value || !formRef.value) {
    return
  }
  submitting.value = true
  errorMessage.value = ''
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    submitting.value = false
    return
  }

  try {
    await authStore.register({
      username: form.username.trim(),
      password: form.password,
      confirmPassword: form.confirmPassword
    })
    ElMessage.success('注册成功，请登录')
    await router.replace({ path: '/login', query: { username: form.username.trim() } })
  } catch (error) {
    errorMessage.value = getErrorMessage(error)
    ElMessage.error(errorMessage.value)
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card">
      <div class="auth-brand">
        <div class="auth-brand__mark">RAG</div>
        <div class="auth-brand__subtitle">企业级知识库问答系统</div>
      </div>

      <h2 class="auth-title">注册账号</h2>
      <p class="auth-desc">创建普通用户账号，注册后可使用系统功能</p>

      <el-alert
        v-if="errorMessage"
        :title="errorMessage"
        type="error"
        show-icon
        closable
        class="auth-error"
        @close="errorMessage = ''"
      />

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        size="large"
        @submit.prevent="handleRegister"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            autocomplete="username"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码（6-100个字符）"
            autocomplete="new-password"
            show-password
            :prefix-icon="Lock"
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            autocomplete="new-password"
            show-password
            :prefix-icon="Lock"
            @keyup.enter="handleRegister"
          />
        </el-form-item>
        <el-button
          type="primary"
          class="auth-submit"
          :loading="submitting"
          native-type="submit"
          @click="handleRegister"
        >
          注册
        </el-button>
      </el-form>

      <div class="auth-footer">
        <span>已有账号？</span>
        <router-link to="/login">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 24px;
  background:
    radial-gradient(circle at 15% 20%, rgba(64, 158, 255, 0.18), transparent 45%),
    radial-gradient(circle at 85% 80%, rgba(167, 139, 250, 0.16), transparent 45%),
    var(--color-page-bg);
}

.auth-card {
  width: 100%;
  max-width: 420px;
  padding: 36px 36px 30px;
  background: var(--color-card-bg);
  border: 1px solid var(--color-border);
  border-radius: 14px;
  box-shadow: 0 18px 48px rgba(23, 36, 58, 0.12);
}

.auth-brand {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  margin-bottom: 26px;
}

.auth-brand__mark {
  font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif;
  font-size: 32px;
  font-weight: 800;
  font-style: italic;
  line-height: 1.1;
  color: transparent;
  letter-spacing: 0.12em;
  background: linear-gradient(135deg, #2f7fe0 0%, #409eff 45%, #8b6cf6 100%);
  background-clip: text;
  -webkit-background-clip: text;
  filter: drop-shadow(0 2px 8px rgba(64, 158, 255, 0.3));
}

.auth-brand__subtitle {
  font-size: 13px;
  color: var(--color-text-secondary);
  letter-spacing: 0.04em;
}

.auth-title {
  margin: 0 0 6px;
  font-size: 22px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.auth-desc {
  margin: 0 0 22px;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.auth-error {
  margin-bottom: 16px;
}

.auth-submit {
  width: 100%;
  margin-top: 6px;
}

.auth-footer {
  display: flex;
  justify-content: center;
  gap: 4px;
  margin-top: 20px;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.auth-footer a {
  color: var(--color-primary);
  text-decoration: none;
}

.auth-footer a:hover {
  text-decoration: underline;
}
</style>
