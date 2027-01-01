<template>
  <div class="user-edit-page">
    <div class="page-header">
      <h1 class="page-title">编辑个人资料</h1>
      <p class="page-desc">修改头像、昵称和个人简介，保存后立即生效</p>
    </div>

    <div class="form-section">
      <a-card :bordered="false" class="form-card">
        <a-spin :spinning="loading">
          <a-form
            :model="formData"
            :label-col="{ span: 4 }"
            :wrapper-col="{ span: 16 }"
            @finish="handleSubmit"
          >
            <a-form-item label="账号">
              <a-input :value="formData.userAccount" disabled />
            </a-form-item>

            <a-form-item
              label="昵称"
              name="userName"
              :rules="[{ required: true, message: '请输入昵称' }]"
            >
              <a-input
                v-model:value="formData.userName"
                placeholder="请输入昵称"
                :maxlength="20"
                show-count
              />
            </a-form-item>

            <a-form-item label="头像" name="userAvatar">
              <div class="avatar-editor">
                <div class="avatar-preview">
                  <a-avatar :size="96" :src="formData.userAvatar">
                    {{ formData.userName?.[0] || 'U' }}
                  </a-avatar>
                </div>
                <div class="avatar-actions">
                  <a-upload
                    accept="image/jpeg,image/png,image/gif,image/webp"
                    :show-upload-list="false"
                    :before-upload="handleAvatarUpload"
                    :disabled="uploading"
                  >
                    <a-button :loading="uploading">
                      <CloudUploadOutlined />
                      上传本地头像
                    </a-button>
                  </a-upload>
                  <a-button
                    v-if="formData.userAvatar"
                    html-type="button"
                    danger
                    :disabled="uploading"
                    @click="handleRemoveAvatar"
                  >
                    <DeleteOutlined />
                    移除头像
                  </a-button>
                  <div class="avatar-tip">支持 jpg / jpeg / png / gif / webp，文件大小不超过 5MB</div>
                </div>
              </div>
              <a-input
                v-model:value="formData.userAvatar"
                placeholder="上传后自动填充，也可以直接填写图片 URL"
                :maxlength="1024"
                allow-clear
              />
            </a-form-item>

            <a-form-item label="个人简介" name="userProfile">
              <a-textarea
                v-model:value="formData.userProfile"
                placeholder="介绍一下自己"
                :maxlength="200"
                :rows="4"
                show-count
              />
            </a-form-item>

            <a-form-item label="角色">
              <a-tag v-if="formData.userRole === 'admin'" color="red">管理员</a-tag>
              <a-tag v-else color="blue">普通用户</a-tag>
            </a-form-item>

            <a-form-item label="注册时间">
              <a-input
                :value="formData.createTime ? dayjs(formData.createTime).format('YYYY-MM-DD HH:mm:ss') : '-'"
                disabled
              />
            </a-form-item>

            <a-form-item :wrapper-col="{ offset: 4, span: 16 }">
              <a-space>
                <a-button
                  type="primary"
                  html-type="submit"
                  :loading="submitting"
                  :disabled="uploading"
                >
                  <SaveOutlined />
                  保存
                </a-button>
                <a-button @click="handleCancel">
                  <RollbackOutlined />
                  返回
                </a-button>
              </a-space>
            </a-form-item>
          </a-form>
        </a-spin>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import {
  CloudUploadOutlined,
  DeleteOutlined,
  RollbackOutlined,
  SaveOutlined,
} from '@ant-design/icons-vue'
import { updateUser, uploadUserAvatar } from '@/api/userController'
import { useLoginUserStore } from '@/stores/LoginUser'

const router = useRouter()
const loginUserStore = useLoginUserStore()
const MAX_AVATAR_SIZE = 5 * 1024 * 1024
const ALLOWED_AVATAR_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']

const formData = ref<API.LoginUserVO>({
  userAccount: '',
  userName: '',
  userAvatar: '',
  userProfile: '',
  userRole: 'user',
  createTime: '',
})

const loading = ref(false)
const submitting = ref(false)
const uploading = ref(false)

const doUploadAvatar = async (file: File) => {
  uploading.value = true
  try {
    const res = await uploadUserAvatar(file)
    if (res.data.code === 200 && res.data.data) {
      formData.value.userAvatar = res.data.data
      message.success('头像上传成功，保存后生效')
    } else {
      message.error('头像上传失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    console.error('头像上传失败', error)
    message.error('头像上传失败，请稍后重试')
  } finally {
    uploading.value = false
  }
}

const handleAvatarUpload = (file: File) => {
  if (!ALLOWED_AVATAR_TYPES.includes(file.type)) {
    message.error('头像格式仅支持 jpg、jpeg、png、gif、webp')
    return false
  }
  if (file.size > MAX_AVATAR_SIZE) {
    message.error('头像大小不能超过 5MB')
    return false
  }
  void doUploadAvatar(file)
  return false
}

const handleRemoveAvatar = () => {
  formData.value.userAvatar = ''
}

const fillForm = (user: API.LoginUserVO) => {
  formData.value = {
    id: user.id,
    userAccount: user.userAccount,
    userName: user.userName || '',
    userAvatar: user.userAvatar || '',
    userProfile: user.userProfile || '',
    userRole: user.userRole,
    createTime: user.createTime,
  }
}

const loadUser = async () => {
  loading.value = true
  try {
    await loginUserStore.fetchLoginUser()
  } catch (error) {
    console.error('获取用户信息失败', error)
  } finally {
    loading.value = false
  }

  const user = loginUserStore.loginUser
  if (!user?.id) {
    message.warning('请先登录')
    await router.replace({ path: '/user/login', query: { redirect: '/user/edit' } })
    return
  }
  fillForm(user)
}

const handleSubmit = async () => {
  if (!formData.value.id) {
    message.error('用户信息不存在')
    return
  }

  submitting.value = true
  try {
    const res = await updateUser({
      id: formData.value.id,
      userName: formData.value.userName,
      userAvatar: formData.value.userAvatar,
      userProfile: formData.value.userProfile,
    })
    if (res.data.code === 200) {
      await loginUserStore.fetchLoginUser()
      fillForm(loginUserStore.loginUser)
      message.success('保存成功')
    } else {
      message.error('保存失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('保存失败')
    console.error(error)
  } finally {
    submitting.value = false
  }
}

const handleCancel = () => {
  router.push('/')
}

onMounted(() => {
  loadUser()
})
</script>

<style scoped>
.user-edit-page {
  min-height: 100vh;
  background: transparent;
  padding: 24px;
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 32px;
  border-radius: 12px;
  margin-bottom: 24px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.page-desc {
  font-size: 14px;
  margin: 0;
  opacity: 0.9;
}

.form-section {
  max-width: 1000px;
  margin: 0 auto;
}

.form-card {
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.avatar-editor {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 16px;
  margin-bottom: 12px;
  border: 1px dashed #d9d9d9;
  border-radius: 12px;
  background: #fafafa;
}

.avatar-preview {
  flex-shrink: 0;
}

.avatar-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px 12px;
}

.avatar-tip {
  width: 100%;
  font-size: 12px;
  color: #8c8c8c;
}

@media (max-width: 768px) {
  .user-edit-page {
    padding: 16px;
  }

  .page-header {
    padding: 16px;
  }

  .page-title {
    font-size: 20px;
  }

  :deep(.ant-form-item-label) {
    text-align: left;
  }

  :deep(.ant-form-item) {
    flex-direction: column;
  }

  :deep(.ant-form-item-label),
  :deep(.ant-form-item-control) {
    max-width: 100% !important;
  }

  .avatar-editor {
    align-items: flex-start;
  }
}

@media (max-width: 480px) {
  .user-edit-page {
    padding: 12px;
  }

  .page-header {
    padding: 12px;
  }

  .page-title {
    font-size: 18px;
  }

  .page-desc {
    font-size: 12px;
  }
}
</style>
