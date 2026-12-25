<script setup lang="ts">
import { nextTick, ref } from 'vue'
import type { Component } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { MenuInstance } from 'element-plus'
import {
  ChatDotRound,
  Collection,
  Cpu,
  Document,
  Monitor,
  User
} from '@element-plus/icons-vue'

interface MenuItem {
  title: string
  path: string
  icon: Component
}

interface MenuGroup {
  title: string
  items: MenuItem[]
}

const menuGroups: MenuGroup[] = [
  {
    title: '工作台',
    items: [
      { title: '系统首页', path: '/dashboard', icon: Monitor },
      { title: '用户管理', path: '/users', icon: User }
    ]
  },
  {
    title: '知识管理',
    items: [
      { title: '知识库管理', path: '/knowledge-bases', icon: Collection },
      { title: '文档管理', path: '/documents', icon: Document }
    ]
  },
  {
    title: 'AI 应用',
    items: [
      { title: '智能问答RAG', path: '/chat', icon: ChatDotRound },
      { title: 'Agent 管理', path: '/agents', icon: Cpu }
    ]
  }
]

const route = useRoute()
const router = useRouter()
const menuRef = ref<MenuInstance | null>(null)

const handleSelect = async (index: string) => {
  const target = menuGroups
    .flatMap((group) => group.items)
    .find((item) => item.path === index)

  if (!target) {
    return
  }

  const routeExists = router.resolve(index).matched.length > 0
  if (!routeExists) {
    ElMessage.info(`「${target.title}」功能开发中`)
    await nextTick()
    menuRef.value?.updateActiveIndex(route.path)
    return
  }

  if (route.path !== index) {
    await router.push(index)
  }
}
</script>

<template>
  <aside class="app-sidebar">
    <div class="sidebar-brand">
      <span class="sidebar-brand__mark">RAG</span>
      <span class="sidebar-brand__subtitle">企业级知识库问答系统</span>
    </div>

    <el-menu
      ref="menuRef"
      :default-active="route.path"
      class="sidebar-menu"
      @select="handleSelect"
    >
      <el-menu-item-group v-for="group in menuGroups" :key="group.title">
        <template #title>
          <span class="sidebar-group-title">{{ group.title }}</span>
        </template>
        <el-menu-item v-for="item in group.items" :key="item.path" :index="item.path">
          <el-icon class="sidebar-menu-icon">
            <component :is="item.icon" />
          </el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu-item-group>
    </el-menu>
  </aside>
</template>

<style scoped>
.app-sidebar {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
  background: var(--color-sidebar-bg);
}

.sidebar-brand {
  display: flex;
  flex: 0 0 var(--app-header-height);
  flex-direction: column;
  align-items: flex-start;
  justify-content: center;
  gap: 2px;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.sidebar-brand__mark {
  display: inline-flex;
  align-items: center;
  font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif;
  font-size: 21px;
  font-weight: 800;
  font-style: italic;
  line-height: 1.1;
  color: transparent;
  letter-spacing: 0.12em;
  background: linear-gradient(135deg, #7cc4ff 0%, #409eff 45%, #a78bfa 100%);
  background-clip: text;
  -webkit-background-clip: text;
  filter: drop-shadow(0 2px 6px rgba(64, 158, 255, 0.35));
}

.sidebar-brand__subtitle {
  font-size: 11px;
  color: var(--color-sidebar-muted);
  letter-spacing: 0.04em;
  white-space: nowrap;
}

.sidebar-menu {
  flex: 1;
  min-height: 0;
  padding: 8px 0 16px;
  overflow-y: auto;
  border-right: none;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: var(--color-sidebar-text);
  --el-menu-active-color: #ffffff;
  --el-menu-hover-bg-color: var(--color-sidebar-hover-bg);
  --el-menu-item-height: 44px;
  --el-menu-sub-item-height: 44px;
  --el-menu-border-color: transparent;
}

.sidebar-menu::-webkit-scrollbar {
  width: 6px;
}

.sidebar-menu::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.14);
  border-radius: 3px;
}

.sidebar-menu::-webkit-scrollbar-track {
  background: transparent;
}

.sidebar-group-title {
  font-size: 12px;
  font-weight: 500;
  color: var(--color-sidebar-muted);
  letter-spacing: 0.04em;
}

.sidebar-menu :deep(.el-menu-item-group__title) {
  padding: 16px 20px 8px !important;
  line-height: 1.4;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 44px;
  margin: 2px 12px;
  padding-left: 16px !important;
  color: var(--color-sidebar-text);
  border-radius: 6px;
  transition:
    background-color 0.2s ease,
    color 0.2s ease;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  color: #ffffff;
  background: var(--color-sidebar-hover-bg);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  font-weight: 500;
  color: #ffffff;
  background: var(--color-sidebar-active-bg);
}

.sidebar-menu-icon {
  margin-right: 10px;
  font-size: 17px;
}
</style>
