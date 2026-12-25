<script setup lang="ts">
import { Monitor } from '@element-plus/icons-vue'
</script>

<template>
  <section class="dashboard">
    <div class="welcome-card">
      <div class="welcome-content">
        <span class="welcome-label">智能知识管理</span>
        <h2>RAG</h2>
        <p>企业级知识库问答系统</p>
        <p class="welcome-desc">请通过左侧导航进入对应功能模块。</p>
      </div>
      <div class="welcome-icon" aria-hidden="true">
        <el-icon :size="34">
          <Monitor />
        </el-icon>
      </div>
    </div>
  </section>
</template>

<style scoped>
.dashboard {
  min-height: 100%;
}

.welcome-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--app-gap);
  padding: 32px;
  background: var(--color-card-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--app-card-radius);
}

.welcome-content {
  min-width: 0;
}

.welcome-label {
  display: inline-block;
  margin-bottom: 12px;
  font-size: 12px;
  font-weight: 500;
  color: var(--color-primary);
  letter-spacing: 0.08em;
}

.welcome-content h2 {
  margin: 0 0 12px;
  font-size: 24px;
  font-weight: 600;
  line-height: 1.35;
  color: var(--color-text-primary);
}

.welcome-content p {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--color-text-secondary);
}

.welcome-desc {
  margin-top: 8px !important;
  font-size: 13px !important;
}

.welcome-icon {
  display: flex;
  flex: 0 0 72px;
  align-items: center;
  justify-content: center;
  width: 72px;
  height: 72px;
  color: var(--color-primary);
  background: #ecf5ff;
  border-radius: 16px;
}

@media (max-width: 768px) {
  .welcome-card {
    padding: 24px;
  }

  .welcome-icon {
    display: none;
  }
}
</style>
