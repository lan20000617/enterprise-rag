<script setup lang="ts">
import { User } from '@element-plus/icons-vue'
</script>

<template>
  <section class="user-view">
    <div class="placeholder-card">
      <div class="placeholder-icon">
        <el-icon :size="32">
          <User />
        </el-icon>
      </div>
      <h2>用户管理</h2>
      <p>用户管理页面开发中</p>
    </div>
  </section>
</template>

<style scoped>
.user-view {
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
</style>
