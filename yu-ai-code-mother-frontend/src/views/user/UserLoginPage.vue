<template>
  <div id="userLoginPage" class="user-auth-page">
    <h2 class="title">大鱼AI应用生成平台-用户登入</h2>
    <div class="desc">不写一行代码创建应用，一键生成代码，一键启动服务</div>
    <a-form :model="formState" name="basic" autocomplete="off" @finish="handleSubmit">
      <a-form-item
        label="用户名"
        name="userAccount"
        :rules="[{ required: true, message: '请输入账号' }]"
      >
        <a-input v-model:value="formState.userAccount" placeholder="请输入账号" />
      </a-form-item>

      <a-form-item
        label="Password"
        name="userPassword"
        :rules="[
        { required: true, message: '请输入密码' },
        { min: 8, message: '密码长度不能小于8位'}]"
      >
        <a-input-password v-model:value="formState.userPassword" placeholder="请输入密码"/>
      </a-form-item>

      <div class="tips">
        没有账号
        <RouterLink to="/user/register">去注册</RouterLink>
      </div>

      <a-form-item >
        <a-button type="primary" html-type="submit" style="width: 100%">登入</a-button>
      </a-form-item>
    </a-form>
  </div>

</template>
<script lang="ts" setup>
import { reactive } from 'vue'
import { userLogin } from '@/api/userController'
import { useRouter } from 'vue-router'
import { useLoginUserStore } from '@/stores/LoginUser'
import { message } from 'ant-design-vue'

const formState = reactive<API.UserLoginRequest>({
  userAccount: '',
  userPassword: '',
})

const router = useRouter();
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
    router.push({
      path: '/',
      replace: true,
    })
  }
  else {
    message.error('登入失败,'+ res.data.message)
  }

}
</script>

<style>
#userLoginPage {
  max-width: 480px;
  margin: 0 auto;
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.title {
  text-align: center;
  margin-bottom: 16px;
}

.desc {
  text-align: center;
  color : #bbb;
  margin-bottom: 16px;
}

.tips {
  text-align: right;
  color: #bbb;
  font-size: 13px;
  margin-top: 16px;
}

/* 响应式优化 */
@media (max-width: 768px) {
  #userLoginPage {
    padding: 24px;
    margin: 16px;
    max-width: none;
  }
}

@media (max-width: 480px) {
  #userLoginPage {
    padding: 20px;
    margin: 8px;
  }
  
  .title {
    font-size: 20px;
  }
}
</style>
