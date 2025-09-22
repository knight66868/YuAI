<template>
  <div class="home-page">
    <div class="welcome-section">
      <h1 class="title">欢迎来到 YuAI 智能平台</h1>
      <p class="description">
        一个基于 Vue 3 + TypeScript + Ant Design Vue 构建的现代化前端应用
      </p>
      <div class="features">
        <a-row :gutter="24">
          <a-col :xs="24" :sm="12" :lg="8">
            <a-card title="响应式设计" class="feature-card">
              <p>完美适配桌面端、平板和移动设备</p>
            </a-card>
          </a-col>
          <a-col :xs="24" :sm="12" :lg="8">
            <a-card title="现代化技术栈" class="feature-card">
              <p>Vue 3 + TypeScript + Vite 的强大组合</p>
            </a-card>
          </a-col>
          <a-col :xs="24" :sm="12" :lg="8">
            <a-card title="优雅的UI组件" class="feature-card">
              <p>基于 Ant Design Vue 的精美界面</p>
            </a-card>
          </a-col>
        </a-row>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 首页逻辑
</script>

<style scoped>
.home-page {
  padding: 40px 0;
}

.welcome-section {
  text-align: center;
  margin-bottom: 60px;
}

.title {
  font-size: 48px;
  font-weight: bold;
  color: #1890ff;
  margin-bottom: 24px;
  background: linear-gradient(135deg, #1890ff, #722ed1);
  background-clip: text;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.description {
  font-size: 18px;
  color: #666;
  margin-bottom: 40px;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
  line-height: 1.6;
}

.features {
  margin-top: 40px;
}

.feature-card {
  height: 120px;
  margin-bottom: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-radius: 8px;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .title {
    font-size: 36px;
  }
  
  .description {
    font-size: 16px;
    padding: 0 16px;
  }
  
  .home-page {
    padding: 20px 0;
  }
}

@media (max-width: 480px) {
  .title {
    font-size: 28px;
  }
  
  .description {
    font-size: 14px;
  }
}
</style> 