<template>
  <div class="my-apps-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">我的应用</h1>
      <p class="page-desc">管理和编辑我创建的所有应用</p>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-card :bordered="false" class="search-card">
        <a-form layout="inline" :model="searchParams" @finish="doSearch" class="search-form">
          <a-row :gutter="[16, 16]" style="width: 100%">
            <a-col :xs="24" :sm="12" :md="8" :lg="6">
              <a-form-item label="应用名称" name="appName">
                <a-input
                  v-model:value="searchParams.appName"
                  placeholder="输入应用名称"
                  allow-clear
                />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :md="8" :lg="6">
              <a-form-item>
                <a-space>
                  <a-button type="primary" html-type="submit" :loading="loading">
                    <SearchOutlined />
                    搜索
                  </a-button>
                  <a-button @click="resetSearch">
                    <ReloadOutlined />
                    重置
                  </a-button>
                </a-space>
              </a-form-item>
            </a-col>
          </a-row>
        </a-form>
      </a-card>
    </div>

    <!-- 表格区域 -->
    <div class="table-section">
      <a-card :bordered="false" class="table-card">
        <template #title>
          <a-space>
            <AppstoreOutlined />
            应用列表
            <a-tag color="blue">共 {{ total }} 条记录</a-tag>
          </a-space>
        </template>

        <a-table
          :columns="columns"
          :data-source="data"
          :pagination="pagination"
          :loading="loading"
          :scroll="{ x: 1400 }"
          @change="doTableChange"
          row-key="id"
          size="middle"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'cover'">
              <img
                v-if="record.cover"
                :src="record.cover"
                alt="封面"
                class="app-cover-img"
              />
              <span v-else class="no-cover">无封面</span>
            </template>
            <template v-else-if="column.dataIndex === 'appName'">
              <div class="app-info">
                <div class="app-name-text">{{ record.appName || '未命名应用' }}</div>
                <div class="app-id">ID: {{ record.id }}</div>
              </div>
            </template>
            <template v-else-if="column.dataIndex === 'codeGenType'">
              <a-tag :color="getCodeGenTypeColor(record.codeGenType)">
                {{ getCodeGenTypeText(record.codeGenType) }}
              </a-tag>
            </template>
            <template v-else-if="column.dataIndex === 'deployedTime'">
              <div v-if="record.deployedTime" class="time-info">
                {{ dayjs(record.deployedTime).format('YYYY-MM-DD') }}
                <br>
                <small>{{ dayjs(record.deployedTime).format('HH:mm:ss') }}</small>
              </div>
              <span v-else class="no-deploy">未部署</span>
            </template>
            <template v-else-if="column.dataIndex === 'createTime'">
              <div class="time-info">
                {{ dayjs(record.createTime).format('YYYY-MM-DD') }}
                <br>
                <small>{{ dayjs(record.createTime).format('HH:mm:ss') }}</small>
              </div>
            </template>
            <template v-else-if="column.key === 'action'">
              <a-space>
                <a-button
                  type="primary"
                  size="small"
                  @click="() => handleViewChat(record.id)"
                >
                  <CommentOutlined />
                  查看对话
                </a-button>
                <a-button
                  v-if="record.deployKey"
                  size="small"
                  @click="() => handleViewApp(record.deployKey)"
                >
                  <EyeOutlined />
                  查看作品
                </a-button>
                <a-button
                  type="primary"
                  size="small"
                  @click="() => handleEdit(record.id)"
                >
                  <EditOutlined />
                  编辑
                </a-button>
                <a-popconfirm
                  title="确定要删除这个应用吗？"
                  ok-text="确定"
                  cancel-text="取消"
                  @confirm="() => handleDelete(record.id)"
                >
                  <a-button danger size="small">
                    <DeleteOutlined />
                    删除
                  </a-button>
                </a-popconfirm>
              </a-space>
            </template>
          </template>
        </a-table>
      </a-card>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  listMyAppVoByPage,
  deleteApp,
} from '@/api/appController'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import {
  SearchOutlined,
  ReloadOutlined,
  AppstoreOutlined,
  EditOutlined,
  DeleteOutlined,
  CommentOutlined,
  EyeOutlined,
} from '@ant-design/icons-vue'
import { getCodeGenTypeText, getCodeGenTypeColor } from '@/constants/codeGenType'
import { DEPLOY_BASE_URL } from '@/config'

const router = useRouter()

// 表格列定义
const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    width: 80,
    fixed: 'left',
  },
  {
    title: '封面',
    dataIndex: 'cover',
    width: 100,
    align: 'center',
  },
  {
    title: '应用名称',
    dataIndex: 'appName',
    width: 200,
  },
  {
    title: '生成类型',
    dataIndex: 'codeGenType',
    width: 150,
    align: 'center',
  },
  {
    title: '部署状态',
    dataIndex: 'deployedTime',
    width: 150,
    align: 'center',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 150,
    align: 'center',
  },
  {
    title: '操作',
    key: 'action',
    width: 360,
    fixed: 'right',
    align: 'center',
  },
]

// 数据
const data = ref<API.AppVO[]>([])
const total = ref(0)
const loading = ref(false)

// 搜索条件
const searchParams = reactive<API.AppQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await listMyAppVoByPage({
      ...searchParams,
    })
    if (res.data.code === 200 && res.data.data) {
      data.value = res.data.data.records ?? []
      total.value = res.data.data.totalRow ?? 0
    } else {
      message.error('获取数据失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('获取数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 分页参数
const pagination = computed(() => {
  return {
    current: searchParams.pageNum ?? 1,
    pageSize: searchParams.pageSize ?? 10,
    total: total.value,
    showSizeChanger: true,
    showQuickJumper: true,
    showTotal: (total: number, range: number[]) =>
      `第 ${range[0]}-${range[1]} 条，共 ${total} 条`,
    pageSizeOptions: ['10', '20', '50', '100'],
  }
})

// 表格变化处理
const doTableChange = (page: any) => {
  searchParams.pageNum = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 搜索
const doSearch = () => {
  searchParams.pageNum = 1
  fetchData()
}

// 重置搜索
const resetSearch = () => {
  Object.assign(searchParams, {
    pageNum: 1,
    pageSize: 10,
    appName: undefined,
  })
  fetchData()
}

// 查看对话
const handleViewChat = (id?: number) => {
  if (!id) return
  router.push({
    path: '/app/chat',
    query: { id, view: '1' }
  })
}

// 查看作品
const handleViewApp = (deployKey?: string) => {
  if (!deployKey) return
  const url = `${DEPLOY_BASE_URL}/${deployKey}`
  window.open(url, '_blank')
}

// 编辑应用
const handleEdit = (id?: number) => {
  if (!id) return
  router.push({
    path: '/app/update',
    query: { id }
  })
}

// 删除应用
const handleDelete = async (id?: number) => {
  if (!id) return

  try {
    const res = await deleteApp({ id })
    if (res.data.code === 200) {
      message.success('删除成功')
      fetchData()
    } else {
      message.error('删除失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('删除失败')
    console.error(error)
  }
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.my-apps-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 24px;
}

.page-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 32px;
  border-radius: 12px;
  margin-bottom: 8px;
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

.search-section {
  flex-shrink: 0;
}

.search-card {
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.search-form {
  width: 100%;
}

.search-form .ant-form-item {
  margin-bottom: 0;
  width: 100%;
}

.search-form .ant-form-item-label {
  white-space: nowrap;
}

.table-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.table-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.table-card :deep(.ant-card-body) {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 0;
}

.table-card :deep(.ant-table-wrapper) {
  flex: 1;
}

/* 表格内容样式 */
.app-cover-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.no-cover {
  color: #8c8c8c;
  font-size: 12px;
}

.app-info {
  line-height: 1.4;
}

.app-name-text {
  font-weight: 500;
  color: #262626;
}

.app-id {
  font-size: 12px;
  color: #8c8c8c;
}

.time-info {
  line-height: 1.4;
  text-align: center;
}

.time-info small {
  color: #8c8c8c;
}

.no-deploy {
  color: #8c8c8c;
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .page-header {
    padding: 20px;
  }

  .page-title {
    font-size: 22px;
  }
}

@media (max-width: 768px) {
  .my-apps-page {
    gap: 12px;
    padding: 16px;
  }

  .page-header {
    padding: 16px;
    margin-bottom: 4px;
  }

  .page-title {
    font-size: 20px;
  }

  .page-desc {
    font-size: 13px;
  }

  .search-form .ant-col {
    margin-bottom: 16px;
  }
}

@media (max-width: 480px) {
  .my-apps-page {
    padding: 12px;
  }

  .page-header {
    padding: 12px;
    text-align: center;
  }

  .page-title {
    font-size: 18px;
  }

  .page-desc {
    font-size: 12px;
  }
}
</style>


