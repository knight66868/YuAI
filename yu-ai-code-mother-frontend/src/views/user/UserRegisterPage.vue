<template>
  <div id="userRegisterPage" class="user-auth-page">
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
          <BulbOutlined />
        </div>
        <h3 class="illustration-title">AI赋能创作</h3>
        <p class="illustration-desc">加入YuAI智能平台<br/>让AI成为你的创作伙伴</p>
        <div class="feature-grid">
          <div class="feature-card">
            <ThunderboltOutlined />
            <span>快速生成</span>
          </div>
          <div class="feature-card">
            <CodeOutlined />
            <span>智能编码</span>
          </div>
          <div class="feature-card">
            <CloudUploadOutlined />
            <span>一键部署</span>
          </div>
          <div class="feature-card">
            <StarOutlined />
            <span>精品案例</span>
          </div>
        </div>
      </div>
    </div>
    
    <div class="auth-card">
      <div class="auth-content">
        <!-- Logo 和标题区 -->
        <div class="header-section">
        <div class="logo-icon">
          <UserAddOutlined />
        </div>
        <h2 class="title">欢迎加入</h2>
        <div class="desc">注册 YuAI 智能平台，开启AI创作之旅</div>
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
            placeholder="请输入密码（至少8位）"
            size="large"
          >
            <template #prefix>
              <LockOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input-password>
        </a-form-item>

        <a-form-item
          label="确认密码"
          name="checkPassword"
          :rules="[
          { required: true, message: '请再次输入密码' },
          { min: 8, message: '密码长度不能小于8位'},
          { validator: validatePassword, trigger: 'change' }]"
        >
          <a-input-password 
            v-model:value="formState.checkPassword" 
            placeholder="请再次输入密码"
            size="large"
          >
            <template #prefix>
              <SafetyOutlined style="color: rgba(0, 0, 0, 0.25)" />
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
            <UserAddOutlined />
            立即注册
          </a-button>
        </a-form-item>

        <div class="tips">
          已有账号？
          <RouterLink to="/user/login" class="link">立即登录</RouterLink>
        </div>
      </a-form>
      </div>
    </div>
  </div>

</template>
<script lang="ts" setup>
import { reactive } from 'vue'
import { userRegister } from '@/api/userController'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { 
  UserOutlined, 
  LockOutlined, 
  SafetyOutlined, 
  UserAddOutlined,
  BulbOutlined,
  ThunderboltOutlined,
  CodeOutlined,
  CloudUploadOutlined,
  StarOutlined
} from '@ant-design/icons-vue'

const formState = reactive<API.UserRegisterRequest>({
  userAccount: '',
  userPassword: '',
  checkPassword: '',
})

const router = useRouter();

/**
 * 验证密码一致性
 * @param rule
 * @param value
 */
const validatePassword = async (rule: any, value: string) => {
  if (value === '') {
    return Promise.reject(new Error('请再次输入密码'))
  } else if (value !== formState.userPassword) {
    return Promise.reject(new Error('两次输入的密码不一致'))
  } else {
    return Promise.resolve()
  }
}

/**
 * 提交表单
 * @param values
 */
const handleSubmit =async (values: any) => {
  const res = await userRegister(values);
  //注册成功
  if (res.data.code === 200 && res.data.data) {
    message.success('注册成功，请登录')
    router.push({
      path: '/user/login',
      replace: true,
    })
  }
  else {
    message.error('注册失败,'+ res.data.message)
  }

}
</script>

<style scoped>
#userRegisterPage {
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
  width: 120px;
  height: 120px;
  margin: 0 auto 28px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20px);
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 56px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  animation: float 6s ease-in-out infinite;
}

.illustration-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 16px 0;
  text-shadow: 2px 4px 8px rgba(0, 0, 0, 0.2);
}

.illustration-desc {
  font-size: 17px;
  line-height: 1.8;
  margin: 0 0 36px 0;
  opacity: 0.95;
  text-shadow: 1px 2px 4px rgba(0, 0, 0, 0.1);
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  max-width: 360px;
  margin: 0 auto;
}

.feature-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 12px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s;
  font-size: 14px;
  font-weight: 500;
}

.feature-card:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-4px);
}

.feature-card :deep(.anticon) {
  font-size: 32px;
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
  margin-bottom: 32px;
}

.logo-icon {
  width: 75px;
  height: 75px;
  margin: 0 auto 22px;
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
  font-size: 26px;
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
.auth-card :deep(.ant-form-item) {
  margin-bottom: 18px;
}

.auth-card :deep(.ant-form-item-label) {
  padding-bottom: 6px;
}

.auth-card :deep(.ant-form-item-label > label) {
  font-weight: 600;
  color: #2d3748;
  font-size: 13px;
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
  height: 46px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
  transition: all 0.3s;
  margin-top: 6px;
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
  margin-top: 20px;
  padding-top: 20px;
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
  #userRegisterPage {
    flex-direction: column;
    padding: 0;
  }

  .illustration-section {
    min-height: auto;
    padding: 50px 40px;
  }

  .illustration-icon {
    width: 90px;
    height: 90px;
    font-size: 44px;
  }

  .illustration-title {
    font-size: 26px;
  }

  .illustration-desc {
    font-size: 16px;
  }

  .feature-grid {
    gap: 12px;
  }

  .feature-card {
    padding: 16px 10px;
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
    margin-bottom: 20px;
  }

  .illustration-title {
    font-size: 22px;
  }

  .illustration-desc {
    font-size: 15px;
    margin-bottom: 28px;
  }

  .feature-grid {
    gap: 10px;
    max-width: 300px;
  }

  .feature-card {
    padding: 14px 8px;
    font-size: 13px;
  }

  .feature-card :deep(.anticon) {
    font-size: 28px;
  }

  .auth-card {
    padding: 40px 32px;
  }

  .logo-icon {
    width: 60px;
    height: 60px;
    font-size: 26px;
    margin-bottom: 16px;
  }

  .header-section {
    margin-bottom: 24px;
  }

  .title {
    font-size: 22px;
  }

  .desc {
    font-size: 13px;
  }

  .auth-card :deep(.ant-form-item) {
    margin-bottom: 14px;
  }

  .background-shapes .shape {
    opacity: 0.05;
  }
}

@media (max-width: 480px) {
  .illustration-section {
    display: none; /* 在小屏幕上隐藏插画区域，节省空间 */
  }

  .auth-card {
    padding: 32px 24px;
  }

  .logo-icon {
    width: 52px;
    height: 52px;
    font-size: 22px;
    margin-bottom: 12px;
  }

  .header-section {
    margin-bottom: 20px;
  }

  .title {
    font-size: 20px;
  }

  .desc {
    font-size: 12px;
  }

  .auth-card :deep(.ant-form-item) {
    margin-bottom: 12px;
  }

  .auth-card :deep(.ant-form-item-label) {
    padding-bottom: 2px;
  }

  .submit-btn {
    height: 42px;
    font-size: 14px;
  }

  .tips {
    margin-top: 12px;
    padding-top: 12px;
    font-size: 12px;
  }
}
</style>
