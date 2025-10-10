<template>
  <div class="chat-history-manage-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">对话管理</h1>
      <p class="page-desc">管理系统中的所有对话历史记录</p>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-card :bordered="false" class="search-card">
        <a-form layout="inline" :model="searchParams" @finish="doSearch" class="search-form">
          <a-row :gutter="[16, 16]" style="width: 100%">
            <a-col :xs="24" :sm="12" :md="8" :lg="6">
              <a-form-item label="应用ID" name="appId">
                <a-input-number
                  v-model:value="searchParams.appId"
                  placeholder="输入应用ID"
                  style="width: 100%"
                  :min="0"
                />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :md="8" :lg="6">
              <a-form-item label="用户ID" name="userId">
                <a-input-number
                  v-model:value="searchParams.userId"
                  placeholder="输入用户ID"
                  style="width: 100%"
                  :min="0"
                />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :md="8" :lg="6">
              <a-form-item label="消息类型" name="messageType">
                <a-select
                  v-model:value="searchParams.messageType"
                  placeholder="选择消息类型"
                  allow-clear
                  style="width: 100%"
                >
                  <a-select-option value="user">用户消息</a-select-option>
                  <a-select-option value="ai">AI消息</a-select-option>
                </a-select>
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
            <MessageOutlined />
            对话历史列表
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
            <template v-if="column.dataIndex === 'id'">
              <span class="chat-id">{{ record.id }}</span>
            </template>
            <template v-else-if="column.dataIndex === 'appId'">
              <a-tag color="processing">{{ record.appId }}</a-tag>
            </template>
            <template v-else-if="column.dataIndex === 'userId'">
              <a-tag color="cyan">{{ record.userId }}</a-tag>
            </template>
            <template v-else-if="column.dataIndex === 'messageType'">
              <a-tag :color="record.messageType === 'user' ? 'blue' : 'green'">
                <UserOutlined v-if="record.messageType === 'user'" />
                <RobotOutlined v-else />
                {{ record.messageType === 'user' ? '用户' : 'AI' }}
              </a-tag>
            </template>
            <template v-else-if="column.dataIndex === 'message'">
              <a-tooltip :title="record.message">
                <div class="message-text">
                  {{ record.message || '无' }}
                </div>
              </a-tooltip>
            </template>
            <template v-else-if="column.dataIndex === 'createTime'">
              <div class="time-info">
                {{ dayjs(record.createTime).format('YYYY-MM-DD') }}
                <br>
                <small>{{ dayjs(record.createTime).format('HH:mm:ss') }}</small>
              </div>
            </template>
          </template>
        </a-table>
      </a-card>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, reactive, ref, onMounted } from 'vue'
import { listAllChatHistoryByPageForAdmin } from '@/api/chatHistoryController'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import {
  SearchOutlined,
  ReloadOutlined,
  MessageOutlined,
  UserOutlined,
  RobotOutlined,
} from '@ant-design/icons-vue'

// 表格列定义
const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    width: 100,
    fixed: 'left',
  },
  {
    title: '应用ID',
    dataIndex: 'appId',
    width: 100,
    align: 'center',
  },
  {
    title: '用户ID',
    dataIndex: 'userId',
    width: 100,
    align: 'center',
  },
  {
    title: '消息类型',
    dataIndex: 'messageType',
    width: 120,
    align: 'center',
  },
  {
    title: '消息内容',
    dataIndex: 'message',
    width: 400,
    ellipsis: true,
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 150,
    align: 'center',
  },
]

// 数据
const data = ref<API.ChatHistory[]>([])
const total = ref(0)
const loading = ref(false)

// 搜索条件
const searchParams = reactive<API.ChatHistoryQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await listAllChatHistoryByPageForAdmin({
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
    appId: undefined,
    userId: undefined,
    messageType: undefined,
  })
  fetchData()
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.chat-history-manage-page {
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
.chat-id {
  font-weight: 500;
  color: #262626;
}

.message-text {
  max-width: 350px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.5;
}

.time-info {
  line-height: 1.4;
  text-align: center;
}

.time-info small {
  color: #8c8c8c;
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
  .chat-history-manage-page {
    gap: 12px;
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

