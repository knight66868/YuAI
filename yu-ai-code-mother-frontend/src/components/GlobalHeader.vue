<template>
  <div class="global-header">
    <div class="header-container">
      <!-- Logo 和标题区域 -->
      <div class="logo-section">
        <img src="https://tse1.mm.bing.net/th/id/OIP.QEjcU3mDfY_QHOc0_UQK1AHaHZ?cb=12&pid=ImgDet&w=198&h=198&c=7&dpr=1.8&o=7&rm=3"
             alt="YuAI Logo" class="logo" />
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
                <a-menu-item @click="goEditProfile">
                  <EditOutlined />
                  编辑资料
                </a-menu-item>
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
import { ref, computed, watch } from 'vue'
import { message } from 'ant-design-vue'
import { useRoute, useRouter } from 'vue-router'
import { useLoginUserStore } from '@/stores/LoginUser'
import { EditOutlined, LogoutOutlined } from '@ant-design/icons-vue'
import { userLogout } from '@/api/userController'

const router = useRouter()
const route = useRoute()
const selectedKeys = ref<string[]>(['/'])

watch(
  () => route.path,
  (path) => {
    selectedKeys.value = [path]
  },
  { immediate: true },
)

//获取登录登录状态
const loginUserStore = useLoginUserStore()

// 菜单配置 - 使用正确的Ant Design Vue格式
const menuItems = [
  {
    key: '/',
    label: '首页'
  },
  {
    key: '/app/my',
    label: '我的应用',
    needLogin: true
  },
  {
    key: '/user/edit',
    label: '个人资料',
    needLogin: true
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
  },
  {
    key: '/admin/chatHistoryManage',
    label: '对话管理',
    adminOnly: true
  }
]

// 根据用户角色过滤菜单
const filteredMenuItems = computed(() => {
  const allowedItems = menuItems.filter(item => {
    // 如果有 adminOnly 标识，只有管理员能看到
    if (item.adminOnly) {
      return loginUserStore.loginUser.userRole === 'admin'
    }
    // 如果有 needLogin 标识，只有登录用户能看到
    if (item.needLogin) {
      return loginUserStore.loginUser && loginUserStore.loginUser.id
    }
    // 其他菜单项所有人都能看到
    return true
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

const goEditProfile = () => {
  router.push('/user/edit')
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
  background: transparent;
}

.header-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  max-width: 100%;
  margin: 0 auto;
  padding: 0 32px;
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
  color: white;
  text-shadow: 1px 2px 4px rgba(0, 0, 0, 0.2);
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

.header-menu :deep(.ant-menu-item) {
  color: rgba(255, 255, 255, 0.85);
  font-weight: 500;
}

.header-menu :deep(.ant-menu-item:hover) {
  color: white;
  background: rgba(255, 255, 255, 0.15);
}

.header-menu :deep(.ant-menu-item-selected) {
  color: white;
  background: rgba(255, 255, 255, 0.2);
  font-weight: 600;
}

.header-menu :deep(.ant-menu-item-selected::after) {
  border-bottom-color: white;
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

.user-section :deep(.ant-space),
.user-section :deep(.ant-avatar),
.user-section :deep(span) {
  color: white;
  font-weight: 500;
}

.user-section :deep(.ant-btn-primary) {
  background: rgba(255, 255, 255, 0.2);
  border: 2px solid rgba(255, 255, 255, 0.8);
  color: white;
  font-weight: 600;
  backdrop-filter: blur(10px);
}

.user-section :deep(.ant-btn-primary:hover) {
  background: rgba(255, 255, 255, 0.3);
  border-color: white;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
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
