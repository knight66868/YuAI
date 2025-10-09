<template>
  <div class="user-manage-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">用户管理</h1>
      <p class="page-desc">管理系统中的所有用户信息</p>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <a-card :bordered="false" class="search-card">
        <a-form layout="inline" :model="searchParams" @finish="doSearch" class="search-form">
          <a-row :gutter="[16, 16]" style="width: 100%">
            <a-col :xs="24" :sm="12" :md="8" :lg="6">
              <a-form-item label="账号" name="userAccount">
                <a-input
                  v-model:value="searchParams.userAccount"
                  placeholder="输入账号"
                  allow-clear
                />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :md="8" :lg="6">
              <a-form-item label="用户名" name="userName">
                <a-input
                  v-model:value="searchParams.userName"
                  placeholder="输入用户名"
                  allow-clear
                />
              </a-form-item>
            </a-col>
            <a-col :xs="24" :sm="12" :md="8" :lg="6">
              <a-form-item label="用户角色" name="userRole">
                <a-select
                  v-model:value="searchParams.userRole"
                  placeholder="选择用户角色"
                  allow-clear
                  style="width: 100%"
                >
                  <a-select-option value="admin">管理员</a-select-option>
                  <a-select-option value="user">普通用户</a-select-option>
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
            <UsergroupAddOutlined />
            用户列表
            <a-tag color="blue">共 {{ total }} 条记录</a-tag>
          </a-space>
        </template>

        <a-table
          :columns="columns"
          :data-source="data"
          :pagination="pagination"
          :loading="loading"
          :scroll="{ x: 1200 }"
          @change="doTableChange"
          row-key="id"
          size="middle"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.dataIndex === 'userAvatar'">
              <a-avatar :src="record.userAvatar" :size="40">
                <template #icon><UserOutlined /></template>
              </a-avatar>
            </template>
            <template v-else-if="column.dataIndex === 'userName'">
              <div class="user-info">
                <div class="user-name">{{ record.userName || '未设置' }}</div>
                <div class="user-account">{{ record.userAccount }}</div>
              </div>
            </template>
            <template v-else-if="column.dataIndex === 'userRole'">
              <a-tag v-if="record.userRole === 'admin'" color="red">
                <CrownOutlined />
                管理员
              </a-tag>
              <a-tag v-else color="blue">
                <UserOutlined />
                普通用户
              </a-tag>
            </template>
            <template v-else-if="column.dataIndex === 'userProfile'">
              <div class="user-profile">
                {{ record.userProfile || '暂无简介' }}
              </div>
            </template>
            <template v-else-if="column.dataIndex === 'createTime'">
              <div class="create-time">
                {{ dayjs(record.createTime).format('YYYY-MM-DD') }}
                <br>
                <small>{{ dayjs(record.createTime).format('HH:mm:ss') }}</small>
              </div>
            </template>
            <template v-else-if="column.key === 'action'">
              <a-space>
                <a-popconfirm
                  title="确定要删除这个用户吗？"
                  ok-text="确定"
                  cancel-text="取消"
                  @confirm="() => handleDelete(record.id)"
                  @cancel="() => console.log('取消删除')"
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
import { deleteUser, listUserVoByPage } from '@/api/userController'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import {
  SearchOutlined,
  ReloadOutlined,
  UserOutlined,
  EditOutlined,
  DeleteOutlined,
  UsergroupAddOutlined,
  CrownOutlined
} from '@ant-design/icons-vue'

// 表格列定义
const columns = [
  {
    title: 'ID',
    dataIndex: 'id',
    width: 80,
    fixed: 'left',
  },
  {
    title: '头像',
    dataIndex: 'userAvatar',
    width: 80,
    align: 'center',
  },
  {
    title: '用户信息',
    dataIndex: 'userName',
    width: 200,
  },
  {
    title: '简介',
    dataIndex: 'userProfile',
    width: 250,
    ellipsis: true,
  },
  {
    title: '用户角色',
    dataIndex: 'userRole',
    width: 120,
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
    width: 150,
    fixed: 'right',
    align: 'center',
  },
]

// 数据
const data = ref<API.UserVO[]>([])
const total = ref(0)
const loading = ref(false)

// 搜索条件
const searchParams = reactive<API.UserQueryRequest>({
  pageNum: 1,
  pageSize: 10,
})

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await listUserVoByPage({
      ...searchParams,
    })
    if (res.data.data) {
      data.value = res.data.data.records ?? []
      total.value = res.data.data.totalRow ?? 0
    } else {
      message.error('获取数据失败，' + res.data.message)
    }
  } catch (error) {
    message.error('获取数据失败')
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
    userAccount: undefined,
    userName: undefined,
    userRole: undefined,
  })
  fetchData()
}

// 删除用户
const handleDelete = async (id:  string) => {
  if (!id) {
    return
  }

    const res = await deleteUser({id})//此id应为String
    if(res.data.code === 200){
      message.success('删除成功')
      fetchData()
    }
    else {
      message.error("删除失败: " + res.data.message)
    }
  }


// 页面加载时请求一次
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.user-manage-page {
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

.user-info {
  line-height: 1.4;
}

.user-name {
  font-weight: 500;
  color: #262626;
}

.user-account {
  font-size: 12px;
  color: #8c8c8c;
}

.user-profile {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.create-time {
  line-height: 1.4;
  text-align: center;
}

.create-time small {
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
  .user-manage-page {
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
