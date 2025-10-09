<script setup lang="ts">
import BasicLayout from '@/layouts/BasicLayout.vue'
import { useLoginUserStore } from './stores/LoginUser'

const loginUserStore = useLoginUserStore()
loginUserStore.fetchLoginUser()
</script>

<template>
  <BasicLayout />
</template>

<style>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html,
body,
#app {
  height: 100%;
  width: 100%;
  overflow-x: hidden;
}

body {
  font-family:
    -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'Noto Sans',
    sans-serif;
  line-height: 1.5;
  color: #333;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  background-attachment: fixed;
  font-size: 14px;
}

#app {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

/* 覆盖 Ant Design 的一些默认样式 */
.ant-layout {
  background: transparent !important;
}

.ant-layout-content {
  display: flex;
  flex-direction: column;
}

.ant-layout-header {
  padding: 0 !important;
}

.ant-layout-footer {
  padding: 0 !important;
}

/* 表格响应式优化 */
.ant-table-wrapper {
  overflow-x: auto;
}

.ant-table {
  min-width: 800px;
}

/* 表单响应式优化 */
.ant-form-inline .ant-form-item {
  margin-bottom: 16px;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .ant-form-inline {
    display: block;
  }
  
  .ant-form-inline .ant-form-item {
    display: block;
    width: 100%;
  }
  
  .ant-table {
    font-size: 12px;
  }
  
  .ant-btn {
    height: 36px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  body {
    font-size: 13px;
  }
  
  .ant-table {
    font-size: 11px;
  }
  
  .ant-btn {
    height: 32px;
    font-size: 12px;
    padding: 0 8px;
  }
}

/* 滚动条美化 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
