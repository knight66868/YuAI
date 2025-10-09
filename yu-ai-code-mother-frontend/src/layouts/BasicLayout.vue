<template>
  <a-layout class="basic-layout">
    <!-- 头部导航 -->
    <a-layout-header class="layout-header">
      <GlobalHeader />
    </a-layout-header>

    <!-- 主体内容区域 -->
    <a-layout-content class="main-content">
      <div class="content-wrapper">
        <router-view />
      </div>
    </a-layout-content>

    <!-- 底部版权信息 -->
    <a-layout-footer class="layout-footer">
      <GlobalFooter />
    </a-layout-footer>
  </a-layout>
</template>

<script setup lang="ts">
import GlobalHeader from '../components/GlobalHeader.vue'
import GlobalFooter from '../components/GlobalFooter.vue'
</script>

<style scoped>
.basic-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: transparent;
}

.layout-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  height: 64px;
  line-height: 64px;
  padding: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
}

.main-content {
  flex: 1;
  padding: 0;
  background: transparent;
  overflow: auto;
}

.content-wrapper {
  min-height: calc(100vh - 64px - 64px); /* 减去头部和底部高度 */
  max-width: 100%;
  margin: 0;
  padding: 0;
  background: transparent;
}

.layout-footer {
  margin-top: auto;
  padding: 0;
  background: linear-gradient(135deg, #434343 0%, #000000 100%);
  box-shadow: 0 -4px 16px rgba(0, 0, 0, 0.2);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .content-wrapper {
    padding: 0;
  }
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 0;
  }
}

@media (max-width: 480px) {
  .content-wrapper {
    padding: 0;
  }
}

/* 特殊页面样式处理 */
.content-wrapper:has(.user-auth-page) {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}
</style>
