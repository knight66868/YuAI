<template>
  <div class="global-header">
    <div class="header-container">
      <!-- Logo 和标题区域 -->
      <div class="logo-section">
        <img src="@/assets/yuai.png" alt="YuAI Logo" class="logo" />
        <span class="site-title">YuAI 智能平台</span>
      </div>

      <!-- 导航菜单 -->
      <div class="menu-section">
        <a-menu
          v-model:selectedKeys="selectedKeys"
          mode="horizontal"
          :items="menuItems"
          class="header-menu"
        />
      </div>

      <!-- 用户操作区域 -->
      <div class="user-section">
        <a-button type="primary" @click="handleLogin"> 登录 </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { MenuProps } from 'ant-design-vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const selectedKeys = ref<string[]>(['home'])

// 菜单配置
const menuItems: MenuProps['items'] = [
  {
    key: 'home',
    label: '首页',
  },
  {
    key: 'features',
    label: '功能特性',
  },
  {
    key: 'about',
    label: '关于我们',
  },
  {
    key: 'contact',
    label: '联系我们',
  },
]

// 登录按钮点击事件
const handleLogin = () => {
  console.log('跳转到登录页面')
  // TODO: 实现登录逻辑
}
</script>

<style scoped>
.global-header {
  width: 100%;
  background: #fff;
}

.header-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
}

.logo-section {
  display: flex;
  align-items: center;
  flex-shrink: 0;
}

.logo {
  height: 40px;
  width: auto;
  margin-right: 12px;
}

.site-title {
  font-size: 20px;
  font-weight: 600;
  color: #1890ff;
}

.menu-section {
  flex: 1;
  display: flex;
  justify-content: center;
  margin: 0 24px;
}

.header-menu {
  border-bottom: none;
  background: transparent;
}

.user-section {
  flex-shrink: 0;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .header-container {
    padding: 0 16px;
  }

  .menu-section {
    margin: 0 16px;
  }
}

@media (max-width: 768px) {
  .header-container {
    padding: 0 12px;
  }

  .site-title {
    font-size: 18px;
  }

  .logo {
    height: 32px;
  }

  .menu-section {
    display: none; /* 在小屏幕上隐藏菜单，可以后续添加汉堡菜单 */
  }
}

@media (max-width: 480px) {
  .header-container {
    padding: 0 8px;
  }

  .site-title {
    font-size: 16px;
  }

  .logo {
    height: 28px;
    margin-right: 8px;
  }
}
</style>
