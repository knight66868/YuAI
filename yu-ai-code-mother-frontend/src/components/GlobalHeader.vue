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
          :selected-keys="selectedKeys"
          mode="horizontal"
          :items="filteredMenuItems"
          class="header-menu"
          @click="handleMenuClick"
        />
      </div>

      <!-- 用户操作区域 -->
      <div class="user-section">
        <div v-if="loginUserStore.loginUser.id">
          <a-dropdown>
            <a-space>
              <a-avatar :src="loginUserStore.loginUser.userAvatar"/>
              {{ loginUserStore.loginUser.userName || '无名' }}
            </a-space>
            <template #overlay>
              <a-menu>
                <a-menu-item @click="doLogout">
                  <LogoutOutlined />
                    退出登录
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
        <div v-else>
          <a-button type="primary" href="/user/login"> 登录 </a-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { message } from 'ant-design-vue'
import type { MenuProps } from 'ant-design-vue'
import { useRouter } from 'vue-router'
import { useLoginUserStore } from '@/stores/LoginUser'
import { LogoutOutlined } from '@ant-design/icons-vue'
import { userLogout } from '@/api/userController'

const router = useRouter()
const selectedKeys = ref<string[]>(['/'])

//获取登录登录状态
const loginUserStore = useLoginUserStore()

// 菜单配置 - 使用正确的Ant Design Vue格式
const menuItems = [
  {
    key: '/',
    label: '首页'
  },
  {
    key: '/admin/userManage',
    label: '用户管理',
    adminOnly: true
  },
  {
    key: '/admin/appManage',
    label: '应用管理',
    adminOnly: true
  }
]

// 根据用户角色过滤菜单
const filteredMenuItems = computed(() => {
  const allowedItems = menuItems.filter(item => {
    // 如果菜单项没有adminOnly标识，所有人都能看到
    if (!item.adminOnly) {
      return true
    }
    // 如果有adminOnly标识，只有管理员能看到
    return loginUserStore.loginUser.userRole === 'admin'
  })
  
  // 转换为Ant Design Vue需要的格式
  return allowedItems.map(item => ({
    key: item.key,
    label: item.label
  }))
})

// 菜单点击事件
const handleMenuClick = ({ key }: { key: string }) => {
  selectedKeys.value = [key]
  router.push(key)
}

 // 登出按钮点击事件
const doLogout = async () => {
  const res = await userLogout();
  if(res.data.code===200) {
    loginUserStore.setLoginUser(
      {
        userName: '未登入'
      }
    )
    message.success('退出成功')
    await router.push({
      path: '/user/login',
    })
  }
    else{
      message.error(res.data.message)
    }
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
  min-width: 200px;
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
  min-width: 300px;
}

.header-menu {
  border-bottom: none;
  background: transparent;
  width: 100%;
  min-width: 200px;
}

.header-menu :deep(.ant-menu-overflow-item) {
  display: flex !important;
}

.header-menu :deep(.ant-menu-overflow) {
  display: flex !important;
}

.user-section {
  flex-shrink: 0;
  min-width: 120px;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .header-container {
    padding: 0 16px;
  }

  .menu-section {
    margin: 0 16px;
    min-width: 200px;
  }
  
  .logo-section {
    min-width: 150px;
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
    /* 不再隐藏菜单，而是调整样式 */
    margin: 0 8px;
    min-width: 150px;
  }
  
  .logo-section {
    min-width: 120px;
  }
  
  .site-title {
    display: none; /* 在小屏幕上隐藏标题文字，保留菜单 */
  }
}

@media (max-width: 480px) {
  .header-container {
    padding: 0 8px;
  }

  .site-title {
    font-size: 16px;
    display: none;
  }

  .logo {
    height: 28px;
    margin-right: 8px;
  }
  
  .menu-section {
    margin: 0 4px;
    min-width: 120px;
  }
  
  .logo-section {
    min-width: 60px;
  }
}
</style>
