<template>
  <div class="app-update-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">{{ isAdmin ? '编辑应用（管理员）' : '编辑我的应用' }}</h1>
      <p class="page-desc">修改应用的基本信息</p>
    </div>

    <!-- 表单区域 -->
    <div class="form-section">
      <a-card :bordered="false" class="form-card">
        <a-spin :spinning="loading">
          <a-form
            :model="formData"
            :label-col="{ span: 4 }"
            :wrapper-col="{ span: 16 }"
            @finish="handleSubmit"
          >
            <!-- 应用ID（只读） -->
            <a-form-item label="应用ID">
              <a-input v-model:value="formData.id" disabled />
            </a-form-item>

            <!-- 应用名称 -->
            <a-form-item
              label="应用名称"
              name="appName"
              :rules="[{ required: true, message: '请输入应用名称' }]"
            >
              <a-input
                v-model:value="formData.appName"
                placeholder="请输入应用名称"
                :maxlength="50"
                show-count
              />
            </a-form-item>

            <!-- 应用封面 -->
            <a-form-item label="应用封面">
              <a-input
                v-model:value="formData.cover"
                placeholder="请输入封面图片URL"
                :maxlength="500"
              />
              <div v-if="formData.cover" class="cover-preview">
                <img :src="formData.cover" alt="封面预览" />
              </div>
            </a-form-item>

            <!-- 管理员专属字段 -->
            <template v-if="isAdmin">
              <!-- 优先级 -->
              <a-form-item label="优先级">
                <a-input-number
                  v-model:value="formData.priority"
                  :min="0"
                  :max="99"
                  style="width: 200px"
                />
                <a-tooltip title="优先级为99的应用将显示在精选列表中">
                  <QuestionCircleOutlined style="margin-left: 8px; color: #8c8c8c" />
                </a-tooltip>
              </a-form-item>
            </template>

            <!-- 创建信息（只读） -->
            <a-form-item label="创建时间">
              <a-input
                :value="formData.createTime ? dayjs(formData.createTime).format('YYYY-MM-DD HH:mm:ss') : '-'"
                disabled
              />
            </a-form-item>

            <a-form-item label="更新时间">
              <a-input
                :value="formData.updateTime ? dayjs(formData.updateTime).format('YYYY-MM-DD HH:mm:ss') : '-'"
                disabled
              />
            </a-form-item>

            <!-- 操作按钮 -->
            <a-form-item :wrapper-col="{ offset: 4, span: 16 }">
              <a-space>
                <a-button type="primary" html-type="submit" :loading="submitting">
                  <SaveOutlined />
                  保存
                </a-button>
                <a-button @click="handleCancel">
                  <RollbackOutlined />
                  取消
                </a-button>
                <a-popconfirm
                  title="确定要删除此应用吗？"
                  ok-text="确定"
                  cancel-text="取消"
                  @confirm="handleDelete"
                >
                  <a-button danger>
                    <DeleteOutlined />
                    删除应用
                  </a-button>
                </a-popconfirm>
              </a-space>
            </a-form-item>
          </a-form>
        </a-spin>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import {
  SaveOutlined,
  RollbackOutlined,
  DeleteOutlined,
  QuestionCircleOutlined,
} from '@ant-design/icons-vue'
import {
  getAppVoById,
  getAppVoByIdByAdmin,
  updateApp,
  updateAppByAdmin,
  deleteApp,
  deleteAppByAdmin,
} from '@/api/appController'
import { useLoginUserStore } from '@/stores/LoginUser'

const route = useRoute()
const router = useRouter()
const loginUserStore = useLoginUserStore()

// 判断是否为管理员模式
const isAdmin = computed(() => {
  return route.query.admin === 'true' && loginUserStore.loginUser.userRole === 'admin'
})

// 表单数据
const formData = ref<API.AppVO>({
  id: undefined,
  appName: '',
  cover: '',
  priority: 0,
  createTime: '',
  updateTime: '',
})

const loading = ref(false)
const submitting = ref(false)

// 加载应用信息
const loadAppInfo = async () => {
  const appId = route.query.id
  if (!appId) {
    message.error('应用ID不存在')
    router.back()
    return
  }

  loading.value = true
  try {
    let res
    if (isAdmin.value) {
      // 管理员使用专门的接口
      res = await getAppVoByIdByAdmin({ id: appId })
    } else {
      // 普通用户使用普通接口
      res = await getAppVoById({ id: appId})
    }

    if (res.data.code === 200 && res.data.data) {
      formData.value = res.data.data
    } else {
      message.error('获取应用信息失败: ' + (res.data.message || '未知错误'))
      router.back()
    }
  } catch (error) {
    message.error('获取应用信息失败')
    console.error(error)
    router.back()
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formData.value.id) {
    message.error('应用ID不存在')
    return
  }

  submitting.value = true
  try {
    let res
    if (isAdmin.value) {
      // 管理员更新
      res = await updateAppByAdmin({
        id: formData.value.id,
        appName: formData.value.appName,
        cover: formData.value.cover,
        priority: formData.value.priority,
      })
    } else {
      // 普通用户更新（可以更新应用名称和封面）
      res = await updateApp({
        id: formData.value.id,
        appName: formData.value.appName,
        cover: formData.value.cover,
      })
    }

    if (res.data.code === 200) {
      message.success('保存成功')
      router.back()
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

// 取消
const handleCancel = () => {
  router.back()
}

// 删除应用
const handleDelete = async () => {
  if (!formData.value.id) {
    message.error('应用ID不存在')
    return
  }

  try {
    let res
    if (isAdmin.value) {
      res = await deleteAppByAdmin({ id: formData.value.id })
    } else {
      res = await deleteApp({ id: formData.value.id })
    }

    if (res.data.code === 200) {
      message.success('删除成功')
      router.push('/')
    } else {
      message.error('删除失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('删除失败')
    console.error(error)
  }
}

// 页面加载时获取应用信息
onMounted(() => {
  loadAppInfo()
})
</script>

<style scoped>
.app-update-page {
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

.cover-preview {
  margin-top: 12px;
  width: 200px;
  height: 200px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  overflow: hidden;
}

.cover-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .app-update-page {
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
}

@media (max-width: 480px) {
  .app-update-page {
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

