<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown, Bell, SwitchButton, UserFilled } from '@element-plus/icons-vue'
import { useAuthStore } from '../../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const sectionMap: Record<string, string> = {
  '/dashboard': '工作台',
  '/users': '工作台',
  '/knowledge-bases': '知识管理',
  '/documents': '知识管理',
  '/chat': 'AI 应用',
  '/agents': 'AI 应用'
}

const sectionTitle = computed(() => sectionMap[route.path] ?? '工作台')

const pageTitle = computed(() => {
  const title = route.meta.title
  return typeof title === 'string' ? title : '系统首页'
})

async function handleCommand(command: string) {
  if (command !== 'logout') {
    return
  }
  await authStore.logout()
  ElMessage.success('已退出登录')
  await router.replace('/login')
}
</script>

<template>
  <header class="app-header">
    <div class="header-breadcrumb">
      <span class="header-section">{{ sectionTitle }}</span>
      <span class="header-divider">/</span>
      <h1 class="header-title">{{ pageTitle }}</h1>
    </div>

    <div class="header-actions">
      <el-tooltip content="消息通知" placement="bottom">
        <button class="header-icon-button" type="button" aria-label="消息通知">
          <el-icon :size="18">
            <Bell />
          </el-icon>
        </button>
      </el-tooltip>

      <el-dropdown trigger="click" @command="handleCommand">
        <div class="header-user">
          <el-avatar :size="34" class="header-avatar">
            <el-icon :size="17">
              <UserFilled />
            </el-icon>
          </el-avatar>
          <div class="header-user__info">
            <span class="header-user__name">{{ authStore.displayName }}</span>
            <span class="header-user__role">{{ authStore.roleLabel }}</span>
          </div>
          <el-icon class="header-user__arrow" :size="12">
            <ArrowDown />
          </el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="logout">
              <el-icon><SwitchButton /></el-icon>
              <span>退出登录</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<style scoped>
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: var(--app-header-height);
  padding: 0 24px;
  background: var(--color-card-bg);
  border-bottom: 1px solid var(--color-border);
}

.header-breadcrumb {
  display: flex;
  align-items: center;
  min-width: 0;
  gap: 10px;
}

.header-section {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.header-divider {
  font-size: 13px;
  color: #c0c4cc;
}

.header-title {
  margin: 0;
  overflow: hidden;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 18px;
}

.header-icon-button {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  padding: 0;
  color: var(--color-text-secondary);
  cursor: pointer;
  background: transparent;
  border: none;
  border-radius: 8px;
  transition:
    color 0.2s ease,
    background-color 0.2s ease;
}

.header-icon-button:hover {
  color: var(--color-primary);
  background: #f5f7fa;
}

.header-user {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-left: 18px;
  cursor: pointer;
  border-left: 1px solid var(--color-border);
}

.header-avatar {
  color: var(--color-primary);
  background: #ecf5ff;
}

.header-user__info {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.header-user__name {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.header-user__role {
  margin-top: 2px;
  font-size: 11px;
  color: var(--color-text-secondary);
}

.header-user__arrow {
  color: #c0c4cc;
}
</style>
