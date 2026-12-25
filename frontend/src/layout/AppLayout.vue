<script setup lang="ts">
import { onMounted } from 'vue'
import AppSidebar from './components/AppSidebar.vue'
import AppHeader from './components/AppHeader.vue'
import { useAuthStore } from '../stores/auth'

const authStore = useAuthStore()

onMounted(() => {
  authStore.fetchCurrentUser().catch(() => {
    // 401 已由请求拦截器统一清除本地登录状态并跳转登录页
  })
})
</script>

<template>
  <div class="app-layout">
    <AppSidebar class="app-layout__sidebar" />
    <div class="app-layout__main">
      <AppHeader class="app-layout__header" />
      <main class="app-layout__content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.app-layout {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background: var(--color-page-bg);
  color: var(--color-text-primary);
}

.app-layout__sidebar {
  flex: 0 0 var(--app-sidebar-width);
  width: var(--app-sidebar-width);
  height: 100%;
}

.app-layout__main {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  height: 100vh;
  overflow: hidden;
}

.app-layout__header {
  flex: 0 0 var(--app-header-height);
}

.app-layout__content {
  flex: 1;
  min-height: 0;
  padding: var(--app-content-padding);
  overflow-y: auto;
  background: var(--color-page-bg);
}
</style>
