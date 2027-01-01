<template>
  <div id="userLoginPage" class="user-auth-page">
    <!-- 装饰性背景元素 -->
    <div class="decorative-circle circle-1"></div>
    <div class="decorative-circle circle-2"></div>
    <div class="decorative-circle circle-3"></div>
    
    <!-- 背景装饰图形 -->
    <div class="background-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
      <div class="shape shape-4"></div>
    </div>

    <!-- 左侧插画区域 -->
    <div class="illustration-section">
      <div class="illustration-content">
        <div class="illustration-icon">
          <RocketOutlined />
        </div>
        <h3 class="illustration-title">开启AI创作之旅</h3>
        <p class="illustration-desc">一句话生成完整网站应用<br/>让创意瞬间成为现实</p>
        <div class="feature-list">
          <div class="feature-item">
            <CheckCircleOutlined />
            <span>智能代码生成</span>
          </div>
          <div class="feature-item">
            <CheckCircleOutlined />
            <span>一键部署上线</span>
          </div>
          <div class="feature-item">
            <CheckCircleOutlined />
            <span>无需编程知识</span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="auth-card">
      <div class="auth-content">
        <!-- Logo 和标题区 -->
        <div class="header-section">
        <div class="logo-icon">
          <UserOutlined />
        </div>
        <h2 class="title">欢迎回来</h2>
        <div class="desc">登录 YuAI 智能平台，开启创作之旅</div>
      </div>

      <!-- 表单区 -->
      <a-form 
        :model="formState" 
        name="basic" 
        autocomplete="off" 
        @finish="handleSubmit"
        layout="vertical"
      >
        <a-form-item
          label="用户名"
          name="userAccount"
          :rules="[{ required: true, message: '请输入账号' }]"
        >
          <a-input 
            v-model:value="formState.userAccount" 
            placeholder="请输入账号"
            size="large"
          >
            <template #prefix>
              <UserOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item
          label="密码"
          name="userPassword"
          :rules="[
          { required: true, message: '请输入密码' },
          { min: 8, message: '密码长度不能小于8位'}]"
        >
          <a-input-password 
            v-model:value="formState.userPassword" 
            placeholder="请输入密码"
            size="large"
          >
            <template #prefix>
              <LockOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input-password>
        </a-form-item>

        <a-form-item>
          <a-button 
            type="primary" 
            html-type="submit" 
            size="large"
            class="submit-btn"
          >
            <LoginOutlined />
            立即登录
          </a-button>
        </a-form-item>

        <div class="tips">
          还没有账号？
          <RouterLink to="/user/register" class="link">立即注册</RouterLink>
        </div>
      </a-form>
      </div>
    </div>
  </div>
</template>
<script lang="ts" setup>
import { reactive } from 'vue'
import { userLogin } from '@/api/userController'
import { useRoute, useRouter } from 'vue-router'
import { useLoginUserStore } from '@/stores/LoginUser'
import { message } from 'ant-design-vue'
import { UserOutlined, LockOutlined, LoginOutlined, RocketOutlined, CheckCircleOutlined } from '@ant-design/icons-vue'

const formState = reactive<API.UserLoginRequest>({
  userAccount: '',
  userPassword: '',
})

const router = useRouter();
const route = useRoute();
const loginUserStore = useLoginUserStore();
/**
 * 提交表单
 * @param values
 */
const handleSubmit =async (values: any) => {
  const res = await userLogin(values);
  //登入成功
  if (res.data.code === 200 && res.data.data) {
    await loginUserStore.fetchLoginUser();
    message.success('登入成功')
    const redirect = route.query.redirect
    const target = typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')
      ? redirect
      : '/'
    router.push({
      path: target,
      replace: true,
    })
  }
  else {
    message.error('登入失败,'+ res.data.message)
  }

}
</script>

<style scoped>
#userLoginPage {
  min-height: 100vh;
  display: flex;
  align-items: stretch;
  justify-content: space-between;
  padding: 0;
  gap: 0;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  width: 100%;
}

/* 装饰性背景圆圈 */
.decorative-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(60px);
  animation: float 20s infinite ease-in-out;
}

.circle-1 {
  width: 500px;
  height: 500px;
  top: -150px;
  left: -150px;
  animation-delay: 0s;
}

.circle-2 {
  width: 350px;
  height: 350px;
  bottom: -100px;
  right: -100px;
  animation-delay: 3s;
}

.circle-3 {
  width: 280px;
  height: 280px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: 6s;
}

/* 背景装饰图形 */
.background-shapes {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  pointer-events: none;
  overflow: hidden;
}

.shape {
  position: absolute;
  opacity: 0.1;
}

.shape-1 {
  width: 200px;
  height: 200px;
  border: 3px solid white;
  border-radius: 30% 70% 70% 30% / 30% 30% 70% 70%;
  top: 10%;
  right: 10%;
  animation: rotate 25s linear infinite;
}

.shape-2 {
  width: 150px;
  height: 150px;
  border: 3px solid white;
  border-radius: 50%;
  bottom: 15%;
  left: 8%;
  animation: rotate 20s linear infinite reverse;
}

.shape-3 {
  width: 180px;
  height: 180px;
  border: 3px solid white;
  border-radius: 63% 37% 54% 46% / 55% 48% 52% 45%;
  top: 60%;
  right: 5%;
  animation: rotate 30s linear infinite;
}

.shape-4 {
  width: 120px;
  height: 120px;
  border: 3px solid white;
  border-radius: 40% 60% 60% 40% / 60% 30% 70% 40%;
  top: 20%;
  left: 15%;
  animation: rotate 22s linear infinite reverse;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(30px, -30px) scale(1.1);
  }
  66% {
    transform: translate(-20px, 20px) scale(0.9);
  }
}

@keyframes rotate {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

/* 插画区域 */
.illustration-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 80px;
  z-index: 1;
  animation: slideInLeft 0.8s ease-out;
  min-height: 100vh;
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.illustration-content {
  color: white;
  text-align: center;
  max-width: 500px;
  width: 100%;
}

.illustration-icon {
  width: 140px;
  height: 140px;
  margin: 0 auto 32px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20px);
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 64px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  animation: float 6s ease-in-out infinite;
}

.illustration-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 16px 0;
  text-shadow: 2px 4px 8px rgba(0, 0, 0, 0.2);
}

.illustration-desc {
  font-size: 18px;
  line-height: 1.8;
  margin: 0 0 40px 0;
  opacity: 0.95;
  text-shadow: 1px 2px 4px rgba(0, 0, 0, 0.1);
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  text-align: left;
  max-width: 320px;
  margin: 0 auto;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
  padding: 12px 20px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateX(8px);
}

.feature-item :deep(.anticon) {
  font-size: 20px;
  color: #52c41a;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
}

/* 认证卡片 */
.auth-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: 0;
  padding: 60px 80px;
  box-shadow: none;
  position: relative;
  z-index: 1;
  animation: slideUp 0.6s ease-out;
  min-height: 100vh;
}

.auth-content {
  width: 100%;
  max-width: 480px;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 头部区域 */
.header-section {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  color: white;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 12px 32px rgba(102, 126, 234, 0.6);
  }
}

.title {
  font-size: 28px;
  font-weight: 700;
  color: #262626;
  margin: 0 0 12px 0;
  background: linear-gradient(135deg, #5a67d8 0%, #667eea 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.desc {
  font-size: 15px;
  color: #4a5568;
  margin: 0;
  font-weight: 400;
}

/* 表单样式 */
.auth-card :deep(.ant-form-item-label > label) {
  font-weight: 600;
  color: #2d3748;
  font-size: 14px;
}

.auth-card :deep(.ant-input-affix-wrapper),
.auth-card :deep(.ant-input) {
  border-radius: 12px;
  border: 2px solid rgba(102, 126, 234, 0.2);
  background: rgba(255, 255, 255, 0.9);
  transition: all 0.3s;
}

.auth-card :deep(.ant-input-affix-wrapper:hover),
.auth-card :deep(.ant-input:hover) {
  border-color: rgba(102, 126, 234, 0.4);
  background: white;
}

.auth-card :deep(.ant-input-affix-wrapper:focus),
.auth-card :deep(.ant-input-affix-wrapper-focused),
.auth-card :deep(.ant-input:focus) {
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
}

.auth-card :deep(.ant-input-password) {
  border-radius: 12px;
}

/* 提交按钮 */
.submit-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
  transition: all 0.3s;
  margin-top: 8px;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(102, 126, 234, 0.4);
}

.submit-btn:active {
  transform: translateY(0);
}

/* 提示文字 */
.tips {
  text-align: center;
  color: #4a5568;
  font-size: 14px;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid rgba(102, 126, 234, 0.2);
}

.tips .link {
  color: #5a67d8;
  font-weight: 600;
  text-decoration: none;
  margin-left: 8px;
  transition: all 0.3s;
}

.tips .link:hover {
  color: #667eea;
  text-decoration: underline;
}

/* 响应式优化 */
@media (max-width: 1200px) {
  #userLoginPage {
    flex-direction: column;
    padding: 0;
  }

  .illustration-section {
    min-height: auto;
    padding: 50px 40px;
  }

  .illustration-icon {
    width: 100px;
    height: 100px;
    font-size: 48px;
  }

  .illustration-title {
    font-size: 28px;
  }

  .illustration-desc {
    font-size: 16px;
  }

  .auth-card {
    min-height: auto;
    padding: 50px 40px;
  }

  .auth-content {
    max-width: 100%;
  }
}

@media (max-width: 768px) {
  .illustration-section {
    padding: 40px 32px;
  }

  .illustration-icon {
    width: 80px;
    height: 80px;
    font-size: 40px;
    margin-bottom: 24px;
  }

  .illustration-title {
    font-size: 24px;
  }

  .illustration-desc {
    font-size: 15px;
    margin-bottom: 32px;
  }

  .feature-list {
    gap: 12px;
  }

  .feature-item {
    padding: 10px 16px;
    font-size: 14px;
  }

  .auth-card {
    padding: 40px 32px;
  }

  .logo-icon {
    width: 64px;
    height: 64px;
    font-size: 28px;
  }

  .title {
    font-size: 24px;
  }

  .desc {
    font-size: 14px;
  }

  .background-shapes .shape {
    opacity: 0.05;
  }
}

@media (max-width: 480px) {
  .illustration-section {
    display: none; /* 在小屏幕上隐藏插画区域 */
  }

  .auth-card {
    padding: 32px 24px;
  }

  .logo-icon {
    width: 56px;
    height: 56px;
    font-size: 24px;
  }

  .title {
    font-size: 22px;
  }

  .desc {
    font-size: 13px;
  }

  .submit-btn {
    height: 44px;
    font-size: 15px;
  }
}
</style>
