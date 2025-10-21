<template>
  <div class="home-page">
    <!-- 网站标题和提示词输入区 -->
    <div class="header-section">
      <div class="title-area">
        <h1 class="main-title">AI 应用生成平台</h1>
        <p class="subtitle">一句话轻松创建网站应用</p>
      </div>

      <div class="input-section">
        <div class="input-wrapper">
          <div class="input-container">
            <a-textarea
              v-model:value="userPrompt"
              placeholder="帮我创建个人博客网站✨"
              :rows="4"
              :maxlength="2000"
              show-count
              class="prompt-input"
            />
          </div>
          <a-button
            type="primary"
            size="large"
            class="submit-button"
            :loading="creating"
            @click="handleCreate"
            :disabled="!userPrompt.trim()"
          >
            <RocketOutlined />
          </a-button>
        </div>

        <!-- 快捷标签 -->
        <div class="quick-tags">
          <div
            v-for="tag in quickTags"
            :key="tag.title"
            class="tag-item"
            @click="userPrompt = tag.prompt"
          >
            {{ tag.title }}
          </div>
        </div>
      </div>
    </div>

    <!-- 我的作品 -->
    <div class="section my-apps-section">
      <div class="section-header">
        <h2 class="section-title">我的作品</h2>
      </div>
      <a-card :bordered="false" class="content-card">
        <!-- 未登录提示 -->
        <div v-if="!isUserLoggedIn" class="login-prompt">
          <a-empty description="请先登录以查看您的作品">
            <a-button type="primary" @click="goToLogin">前往登录</a-button>
          </a-empty>
        </div>

        <!-- 已登录显示应用列表 -->
        <template v-else>
          <a-row :gutter="[24, 24]">
            <a-col
              v-for="app in myApps"
              :key="app.id"
              :xs="24"
              :sm="12"
              :md="8"
              :lg="6"
            >
            <a-card hoverable class="app-card">
              <template #cover>
                <div class="app-cover">
                  <img
                    v-if="app.cover"
                    :src="app.cover"
                    :alt="app.appName"
                  />
                  <div v-else class="default-cover">
                    <AppstoreOutlined :style="{ fontSize: '48px' }" />
                  </div>
                </div>
              </template>
              
              <!-- 卡片内容：左右布局 -->
              <div class="card-body">
                <div class="user-avatar-section">
                  <a-avatar :size="48" :src="loginUserStore.loginUser.userAvatar">
                    {{ loginUserStore.loginUser.userName?.[0] || 'U' }}
                  </a-avatar>
                </div>
                <div class="app-info-section">
                  <div class="app-title">{{ app.appName || '未命名应用' }}</div>
                  <div class="user-name">{{ loginUserStore.loginUser.userName || '未知用户' }}</div>
                </div>
              </div>

              <template #actions>
                <a-button type="primary" @click="goToChat(app.id)">
                  查看对话
                </a-button>
                <a-button
                  v-if="app.deployKey"
                  @click="openDeployedApp(app.deployKey)"
                >
                  查看作品
                </a-button>
              </template>
            </a-card>
            </a-col>
          </a-row>

          <!-- 空状态 -->
          <a-empty
            v-if="myApps.length === 0 && !myLoading"
            description="还没有创建任何应用"
          >
            <a-button type="primary" @click="scrollToInput">立即创建</a-button>
          </a-empty>

          <!-- 分页 -->
          <div v-if="myApps.length > 0" class="pagination-wrapper">
            <a-pagination
              v-model:current="myPageNum"
              v-model:page-size="myPageSize"
              :total="myTotal"
              :show-size-changer="false"
              :show-total="(total) => `共 ${total} 个应用`"
              @change="loadMyApps"
            />
          </div>

          <a-spin :spinning="myLoading" class="loading-spin" />
        </template>
      </a-card>
    </div>

    <!-- 精选案例 -->
    <div class="section good-apps-section">
      <div class="section-header">
        <h2 class="section-title">精选案例</h2>
      </div>
      <a-card :bordered="false" class="content-card">
        <a-row :gutter="[24, 24]">
          <a-col
            v-for="app in goodApps"
            :key="app.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
          >
            <a-card hoverable class="app-card">
              <template #cover>
                <div class="app-cover">
                  <img
                    v-if="app.cover"
                    :src="app.cover"
                    :alt="app.appName"
                  />
                  <div v-else class="default-cover">
                    <AppstoreOutlined :style="{ fontSize: '48px' }" />
                  </div>
                </div>
              </template>
              
              <!-- 卡片内容：左右布局 -->
              <div class="card-body">
                <div class="user-avatar-section">
                  <a-avatar
                    :size="48"
                    :src="app.user?.userAvatar"
                  >
                    {{ app.user?.userName?.[0] || 'U' }}
                  </a-avatar>
                </div>
                <div class="app-info-section">
                  <div class="app-title">{{ app.appName || '未命名应用' }}</div>
                  <div class="user-name">{{ app.user?.userName || '未知用户' }}</div>
                </div>
              </div>

              <template #actions>
                <!-- 只有自己的应用才显示"查看对话"按钮 -->
                <a-button 
                  v-if="isUserLoggedIn && app.userId === loginUserStore.loginUser.id"
                  type="primary" 
                  @click="goToChat(app.id)"
                >
                  查看对话
                </a-button>
                <!-- 显示"查看作品"按钮，对于非自己的应用设为主按钮 -->
                <a-button
                  v-if="app.deployKey"
                  :type="(!isUserLoggedIn || app.userId !== loginUserStore.loginUser.id) ? 'primary' : 'default'"
                  @click="openDeployedApp(app.deployKey)"
                >
                  查看作品
                </a-button>
              </template>
            </a-card>
          </a-col>
        </a-row>

        <!-- 空状态 -->
        <a-empty
          v-if="goodApps.length === 0 && !goodLoading"
          description="暂无精选应用"
        />

        <!-- 分页 -->
        <div v-if="goodApps.length > 0" class="pagination-wrapper">
          <a-pagination
            v-model:current="goodPageNum"
            v-model:page-size="goodPageSize"
            :total="goodTotal"
            :show-size-changer="false"
            :show-total="(total) => `共 ${total} 个应用`"
            @change="loadGoodApps"
          />
        </div>

        <a-spin :spinning="goodLoading" class="loading-spin" />
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import {
  RocketOutlined,
  AppstoreOutlined,
} from '@ant-design/icons-vue'
import { addApp, listMyAppVoByPage, listGoodAppVoByPage } from '@/api/appController'
import { useLoginUserStore } from '@/stores/LoginUser'
import { DEPLOY_BASE_URL } from '@/config'

const router = useRouter()
const loginUserStore = useLoginUserStore()

// 判断用户是否已登录
const isUserLoggedIn = computed(() => {
  return loginUserStore.loginUser && loginUserStore.loginUser.id
})

// 用户提示词
const userPrompt = ref('')
const creating = ref(false)

// 快捷标签
const quickTags = [
  {
    title: '个人博客网站',
    prompt: '帮我创建一个个人博客网站，包含首页、文章列表页和文章详情页。首页展示最新文章和个人简介，使用现代化的卡片式布局。文章列表支持分类筛选，文章详情页支持 Markdown 渲染。整体采用简洁优雅的设计风格，配色以蓝白为主。'
  },
  {
    title: '企业官网',
    prompt: '帮我创建一个企业官网，包含公司介绍、产品展示、新闻动态和联系我们等页面。首页要有大气的轮播图和公司核心业务介绍，产品展示采用网格布局，新闻动态按时间倒序展示。整体风格要商务专业，配色以深蓝和金色为主。'
  },
  {
    title: '在线简历',
    prompt: '帮我创建一个在线个人简历网站，包含个人信息、工作经历、项目经验、技能特长等模块。采用单页设计，各模块之间有平滑滚动效果。整体风格要现代简约，突出个人特色，配色可以用渐变色。要有响应式设计，支持手机和电脑浏览。'
  },
  {
    title: '产品落地页',
    prompt: '帮我创建一个产品落地页（Landing Page），用于推广一款 SaaS 产品。需要包含产品亮点介绍、功能特性展示、价格方案对比、用户评价和注册表单。采用长页面设计，视觉冲击力强，配色鲜艳活泼，有明显的 CTA 按钮引导用户注册。'
  },
  {
    title: '电商商城',
    prompt: '帮我创建一个电商商城网站，包含商品分类、商品列表、商品详情、购物车和结算页面。首页展示热门商品和促销活动，商品详情页有图片轮播、规格选择和用户评价。整体采用现代电商风格，配色活泼明快，注重用户购物体验。'
  },
  {
    title: '作品集展示',
    prompt: '帮我创建一个创意作品集网站，适合设计师、摄影师、艺术家展示作品。采用瀑布流或网格布局展示作品缩略图，点击可查看大图和详细介绍。整体风格要有艺术感，配色简约高级，突出作品本身。支持分类筛选和全屏浏览模式。'
  },
  {
    title: '餐厅官网',
    prompt: '帮我创建一个餐厅官网，包含餐厅介绍、菜单展示、环境展示、预订功能和联系方式。首页要有诱人的美食大图和餐厅特色介绍，菜单页面按分类展示菜品，每道菜有图片和价格。整体风格要温馨雅致，配色以暖色调为主。'
  },
  {
    title: '在线教育平台',
    prompt: '帮我创建一个在线教育平台网站，包含课程分类、课程列表、课程详情、讲师介绍和学习中心。首页展示热门课程和优秀讲师，课程详情页有课程大纲、学习人数和用户评价。整体风格要专业清新，配色以蓝色和绿色为主，营造学习氛围。'
  },
]

// 我的应用
const myApps = ref<API.AppVO[]>([])
const myPageNum = ref(1)
const myPageSize = ref(20)
const myTotal = ref(0)
const myLoading = ref(false)

// 精选应用
const goodApps = ref<API.AppVO[]>([])
const goodPageNum = ref(1)
const goodPageSize = ref(20)
const goodTotal = ref(0)
const goodLoading = ref(false)

// 创建应用
const handleCreate = async () => {
  if (!userPrompt.value.trim()) {
    message.warning('请输入提示词')
    return
  }

  // 检查是否登录
  if (!isUserLoggedIn.value) {
    message.warning('请先登录后再创建应用')
    router.push('/user/login')
    return
  }

  creating.value = true
  try {
    const res = await addApp({
      initPrompt: userPrompt.value.trim(),
    })

    if (res.data.code === 200 && res.data.data) {
      message.success('应用创建成功')
      const appId = res.data.data
      // 跳转到对话页面
      router.push({
        path: '/app/chat',
        query: { id: appId },
      })
    } else {
      message.error('创建失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('创建失败,请稍后重试')
    console.error(error)
  } finally {
    creating.value = false
  }
}

// 加载我的应用
const loadMyApps = async () => {
  // 只有登录用户才加载我的应用
  if (!isUserLoggedIn.value) {
    return
  }

  myLoading.value = true
  try {
    const res = await listMyAppVoByPage({
      pageNum: myPageNum.value,
      pageSize: myPageSize.value,
    })

    if (res.data.code === 200 && res.data.data) {
      myApps.value = res.data.data.records || []
      myTotal.value = res.data.data.totalRow || 0
    } else {
      message.error('加载我的应用失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('加载我的应用失败')
    console.error(error)
  } finally {
    myLoading.value = false
  }
}

// 加载精选应用
const loadGoodApps = async () => {
  goodLoading.value = true
  try {
    const res = await listGoodAppVoByPage({
      pageNum: goodPageNum.value,
      pageSize: goodPageSize.value,
    })

    if (res.data.code === 200 && res.data.data) {
      goodApps.value = res.data.data.records || []
      goodTotal.value = res.data.data.totalRow || 0
    } else {
      message.error('加载精选应用失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('加载精选应用失败')
    console.error(error)
  } finally {
    goodLoading.value = false
  }
}

// 跳转到对话页面
const goToChat = (appId?: number) => {
  if (!appId) return
  router.push({
    path: '/app/chat',
    query: { id: appId },
  })
}

// 打开部署的作品
const openDeployedApp = (deployKey: string) => {
  if (!deployKey) return
  const url = `${DEPLOY_BASE_URL}/${deployKey}`
  window.open(url, '_blank')
}

// 格式化时间
const formatTime = (time?: string) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

// 滚动到输入框
const scrollToInput = () => {
  const inputSection = document.querySelector('.input-section')
  inputSection?.scrollIntoView({ behavior: 'smooth' })
}

// 跳转到登录页
const goToLogin = () => {
  router.push('/user/login')
}

// 页面加载时获取数据
onMounted(() => {
  // 只有登录用户才加载我的应用
  if (isUserLoggedIn.value) {
    loadMyApps()
  }
  // 精选应用无论是否登录都可以查看
  loadGoodApps()
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  background: transparent;
  padding: 0;
  width: 100%;
}

/* 头部区域 */
.header-section {
  padding: 80px 24px 120px;
  text-align: center;
  position: relative;
  width: 100%;
}

.title-area {
  margin-bottom: 48px;
}

.main-title {
  font-size: 64px;
  font-weight: bold;
  color: white;
  margin: 0 0 16px 0;
  text-shadow: 2px 4px 8px rgba(0, 0, 0, 0.2);
  letter-spacing: 2px;
}

.subtitle {
  font-size: 22px;
  color: rgba(255, 255, 255, 0.95);
  margin: 0;
  font-weight: 300;
}

.input-section {
  max-width: 1000px;
  margin: 0 auto;
}

.input-wrapper {
  display: flex;
  gap: 20px;
  align-items: center;
  justify-content: center;
}

.input-container {
  flex: 1;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 28px;
  padding: 28px 32px;
  box-shadow: 0 8px 32px rgba(99, 102, 241, 0.12),
              0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.input-container::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 28px;
  padding: 2px;
  background: linear-gradient(135deg, 
    rgba(102, 126, 234, 0.3), 
    rgba(118, 75, 162, 0.3), 
    rgba(240, 147, 251, 0.3));
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  opacity: 0;
  transition: opacity 0.4s;
}

.input-container:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 48px rgba(99, 102, 241, 0.2),
              0 4px 16px rgba(0, 0, 0, 0.06);
  border-color: rgba(255, 255, 255, 1);
}

.input-container:hover::before {
  opacity: 1;
}

.prompt-input {
  width: 100%;
  font-size: 16px;
  resize: none;
  border: none !important;
  box-shadow: none !important;
  background: transparent;
  transition: all 0.3s;
  outline: none !important;
  line-height: 1.8;
}

.prompt-input:focus,
.prompt-input:hover {
  border: none !important;
  box-shadow: none !important;
  outline: none !important;
}

.prompt-input::placeholder {
  color: #a0a5b8;
  font-weight: 400;
}

.submit-button {
  flex-shrink: 0;
  height: 64px;
  width: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  padding: 0;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: 3px solid rgba(255, 255, 255, 0.9);
  position: relative;
  overflow: hidden;
  animation: rocketPulse 2s ease-in-out infinite;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4),
              0 4px 12px rgba(0, 0, 0, 0.1);
}

.submit-button::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.3) 0%, transparent 70%);
  transform: translate(-50%, -50%) scale(0);
  border-radius: 50%;
  transition: transform 0.6s ease;
}

.submit-button::after {
  content: '';
  position: absolute;
  inset: -2px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  z-index: -1;
  opacity: 0;
  transition: opacity 0.3s;
}

@keyframes rocketPulse {
  0%, 100% {
    box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4),
                0 4px 12px rgba(0, 0, 0, 0.1),
                0 0 0 0 rgba(102, 126, 234, 0.4);
  }
  50% {
    box-shadow: 0 12px 32px rgba(102, 126, 234, 0.5),
                0 6px 16px rgba(0, 0, 0, 0.15),
                0 0 0 12px rgba(102, 126, 234, 0);
  }
}

@keyframes rocketShake {
  0%, 100% { transform: scale(1.2) rotate(-8deg); }
  25% { transform: scale(1.25) rotate(-12deg) translateY(-3px); }
  50% { transform: scale(1.2) rotate(-5deg) translateY(-6px); }
  75% { transform: scale(1.25) rotate(-12deg) translateY(-3px); }
}

.submit-button:hover:not(:disabled) {
  animation: rocketShake 0.5s ease-in-out infinite;
  background: linear-gradient(135deg, #764ba2 0%, #f093fb 100%);
  border-color: rgba(255, 255, 255, 1);
  box-shadow: 0 12px 32px rgba(102, 126, 234, 0.6),
              0 6px 20px rgba(240, 147, 251, 0.4),
              0 0 0 4px rgba(255, 255, 255, 0.3);
}

.submit-button:hover:not(:disabled)::before {
  transform: translate(-50%, -50%) scale(2);
  opacity: 0;
}

.submit-button:hover:not(:disabled)::after {
  opacity: 1;
}

.submit-button:active:not(:disabled) {
  transform: scale(1.05) rotate(-15deg) translateY(-8px);
  animation: none;
  box-shadow: 0 16px 40px rgba(102, 126, 234, 0.5),
              0 8px 24px rgba(240, 147, 251, 0.3);
}

.submit-button:disabled {
  opacity: 0.5;
  animation: none;
  cursor: not-allowed;
}

.submit-button :deep(.anticon) {
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
  animation: rocketFloat 3s ease-in-out infinite;
}

@keyframes rocketFloat {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-3px) rotate(-2deg); }
}

.quick-tags {
  margin-top: 24px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: center;
}

.tag-item {
  cursor: pointer;
  font-size: 14px;
  padding: 12px 24px;
  background: linear-gradient(135deg, 
    rgba(255, 255, 255, 0.2) 0%, 
    rgba(255, 255, 255, 0.1) 100%);
  color: white;
  border-radius: 24px;
  backdrop-filter: blur(20px) saturate(180%);
  border: 1.5px solid rgba(255, 255, 255, 0.4);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 600;
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1),
              inset 0 1px 0 rgba(255, 255, 255, 0.3);
  letter-spacing: 0.5px;
}

.tag-item::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  transform: translate(-50%, -50%);
  transition: width 0.6s, height 0.6s;
}

.tag-item::after {
  content: '✨';
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%) scale(0);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 16px;
}

.tag-item:hover {
  background: linear-gradient(135deg, 
    rgba(255, 255, 255, 0.4) 0%, 
    rgba(255, 255, 255, 0.25) 100%);
  transform: translateY(-4px) scale(1.05);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.25),
              0 4px 12px rgba(255, 255, 255, 0.2),
              inset 0 1px 0 rgba(255, 255, 255, 0.5);
  border-color: rgba(255, 255, 255, 0.6);
  padding-right: 38px;
}

.tag-item:hover::before {
  width: 300px;
  height: 300px;
  opacity: 0;
}

.tag-item:hover::after {
  transform: translateY(-50%) scale(1) rotate(180deg);
}

.tag-item:active {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

/* 内容区域 */
.section {
  max-width: 1400px;
  margin: 40px auto 40px;
  padding: 0 24px;
}

.section-header {
  margin-bottom: 24px;
}

.section-title {
  font-size: 32px;
  font-weight: bold;
  color: white;
  margin: 0;
  text-shadow: 1px 2px 4px rgba(0, 0, 0, 0.1);
}

.content-card {
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  min-height: 400px;
  position: relative;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

/* 应用卡片 */
.app-card {
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
  height: 100%;
}

.app-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.app-card :deep(.ant-card-actions) {
  background: #fafafa;
}

.app-card :deep(.ant-card-actions > li) {
  margin: 8px 0;
}

.app-card :deep(.ant-card-actions .ant-btn) {
  width: 100%;
}

.app-cover {
  height: 200px;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.app-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.default-cover {
  color: white;
  font-size: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}

/* 移除card的默认padding，使用自定义布局 */
.app-card :deep(.ant-card-body) {
  padding: 0;
}

/* 卡片内容左右布局 */
.card-body {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 16px;
  min-height: 80px;
}

.user-avatar-section {
  flex-shrink: 0;
}

.app-info-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.app-title {
  font-size: 16px;
  font-weight: 600;
  color: #262626;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

.user-name {
  font-size: 13px;
  color: #8c8c8c;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-info {
  font-size: 12px;
  color: #8c8c8c;
}

.app-time {
  font-size: 12px;
  color: #8c8c8c;
}

.author-name {
  font-size: 12px;
  color: #595959;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #f0f0f0;
}

/* 加载状态 */
.loading-spin {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

/* 登录提示 */
.login-prompt {
  padding: 60px 24px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-title {
    font-size: 42px;
    letter-spacing: 1px;
  }

  .subtitle {
    font-size: 18px;
  }

  .header-section {
    padding: 60px 16px 100px;
  }

  .input-container {
    padding: 20px;
  }

  .section {
    margin: 32px auto 24px;
    padding: 0 16px;
  }

  .section-title {
    font-size: 28px;
  }

  .app-cover {
    height: 160px;
  }

  .submit-button {
    height: 44px;
    width: 44px;
  }
}

@media (max-width: 480px) {
  .main-title {
    font-size: 32px;
    letter-spacing: 0;
  }

  .subtitle {
    font-size: 16px;
  }

  .header-section {
    padding: 40px 12px 80px;
  }

  .input-wrapper {
    flex-direction: column;
    gap: 16px;
  }

  .input-container {
    padding: 20px 24px;
  }

  .submit-button {
    width: 64px;
    height: 64px;
    align-self: center;
  }

  .section {
    margin: 24px auto 20px;
    padding: 0 12px;
  }

  .section-title {
    font-size: 24px;
  }

  .app-cover {
    height: 140px;
  }
}
</style> 