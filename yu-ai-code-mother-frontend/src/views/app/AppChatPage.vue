<template>
  <div class="app-chat-page">
    <!-- 顶部栏 -->
    <div class="top-bar">
      <div class="app-info">
        <AppstoreOutlined class="app-icon" />
        <span class="app-name">{{ appInfo?.appName || '生成个人博客' }}</span>
        <a-tag
          v-if="appInfo?.codeGenType"
          :color="getCodeGenTypeColor(appInfo.codeGenType)"
          class="gen-type-tag"
        >
          {{ getCodeGenTypeText(appInfo.codeGenType) }}
        </a-tag>
      </div>
      <div class="actions">
        <a-space>
          <a-button @click="showAppDetailModal">
            <FileTextOutlined />
            应用详情
          </a-button>
          <a-button
            :loading="downloading"
            @click="handleDownload"
            :disabled="!appInfo?.id"
          >
            <DownloadOutlined />
            下载代码
          </a-button>
          <a-button
            type="primary"
            :loading="deploying"
            @click="handleDeploy"
            :disabled="!appInfo?.id"
          >
            <RocketOutlined />
            部署
          </a-button>
        </a-space>
      </div>
    </div>

    <!-- 应用详情弹窗 -->
    <a-modal
      v-model:open="appDetailVisible"
      title="应用详情"
      :footer="null"
      width="500px"
    >
      <div class="app-detail-content">
        <!-- 创建者信息 -->
        <div class="detail-item">
          <div class="detail-label">创建者：</div>
          <div class="detail-value">
            <a-space>
              <a-avatar
                :size="32"
                :src="appInfo?.user?.userAvatar"
              >
                {{ appInfo?.user?.userName?.[0] || 'U' }}
              </a-avatar>
              <span>{{ appInfo?.user?.userName || '未知用户' }}</span>
            </a-space>
          </div>
        </div>

        <!-- 生成类型 -->
        <div class="detail-item">
          <div class="detail-label">生成类型：</div>
          <div class="detail-value">
            <a-tag
              v-if="appInfo?.codeGenType"
              :color="getCodeGenTypeColor(appInfo.codeGenType)"
            >
              {{ getCodeGenTypeText(appInfo.codeGenType) }}
            </a-tag>
            <span v-else>-</span>
          </div>
        </div>

        <!-- 创建时间 -->
        <div class="detail-item">
          <div class="detail-label">创建时间：</div>
          <div class="detail-value">
            {{ appInfo?.createTime ? dayjs(appInfo.createTime).format('YYYY-MM-DD HH:mm:ss') : '-' }}
          </div>
        </div>

        <!-- 操作栏（仅本人或管理员可见） -->
        <div v-if="canManageApp" class="detail-actions">
          <a-space>
            <a-button type="primary" @click="handleEdit">
              <EditOutlined />
              修改
            </a-button>
            <a-popconfirm
              title="确定要删除此应用吗？"
              ok-text="确定"
              cancel-text="取消"
              @confirm="handleDeleteApp"
            >
              <a-button danger>
                <DeleteOutlined />
                删除
              </a-button>
            </a-popconfirm>
          </a-space>
        </div>
      </div>
    </a-modal>

    <!-- 核心内容区域 -->
    <div class="content-area">
      <!-- 左侧对话区 -->
      <div class="chat-section" :style="{ flex: `0 0 ${chatWidth}px` }">
        <!-- 消息区域 -->
        <div class="messages-area" ref="messagesContainer">
          <!-- 加载更多历史消息按钮 -->
          <div v-if="hasMoreHistory" class="load-more-section">
            <a-button
              @click="loadMoreHistory"
              :loading="loadingHistory"
              size="small"
              type="link"
            >
              加载更多历史消息
            </a-button>
          </div>

          <div
            v-for="(msg, index) in messages"
            :key="index"
            :class="['message-item', msg.role === 'user' ? 'user-message' : 'ai-message']"
          >
            <div class="message-avatar">
              <a-avatar
                v-if="msg.role === 'user'"
                :size="36"
                :src="loginUserStore.loginUser?.userAvatar"
              >
                {{ loginUserStore.loginUser?.userName?.[0] || 'U' }}
              </a-avatar>
              <a-avatar v-else :size="36" :style="{ background: '#52c41a' }">
                AI
              </a-avatar>
            </div>
             <div class="message-content">
               <div class="message-bubble">
                 <div v-if="msg.content && msg.role === 'ai'" v-html="renderMarkdown(msg.content)" class="markdown-content"></div>
                 <div v-else-if="msg.content" class="message-text">{{ msg.content }}</div>
                 <div v-if="msg.loading" class="loading-dots">
                   <span></span>
                   <span></span>
                   <span></span>
                 </div>
               </div>
               <div class="message-time">{{ msg.time }}</div>
             </div>
          </div>

          <!-- 流式输出中的消息 -->
          <div
            v-if="streamingMessage"
            class="message-item ai-message"
          >
            <div class="message-avatar">
              <a-avatar :size="36" :style="{ background: '#52c41a' }">
                AI
              </a-avatar>
            </div>
            <div class="message-content">
              <div class="message-bubble">
                <div v-html="renderStreamingMarkdown(streamingMessage)" class="markdown-content streaming"></div>
                <span class="streaming-cursor"></span>
              </div>
            </div>
          </div>
        </div>

        <!-- 用户消息输入框 -->
        <div class="input-area">
          <!-- 选中元素信息提示 -->
          <div v-if="selectedElement" class="selected-element-card">
            <div class="card-header">
              <div class="header-left">
                <span class="card-title">
                  <EditOutlined class="title-icon" />
                  已选中元素
                </span>
                <a-tag color="processing" class="element-tag">
                  {{ selectedElement.tagName }}
                </a-tag>
              </div>
              <a-button
                type="text"
                size="small"
                @click="clearSelectedElement"
                class="close-btn"
              >
                <CloseOutlined />
              </a-button>
            </div>

            <div class="card-body">
              <!-- 基本信息 -->
              <div class="info-section">
                <div v-if="selectedElement.id" class="info-row">
                  <span class="info-label">
                    <IdcardOutlined class="row-icon" />
                    元素ID:
                  </span>
                  <code class="info-value id-value">{{ selectedElement.id }}</code>
                </div>

                <div v-if="selectedElement.className" class="info-row">
                  <span class="info-label">
                    <TagOutlined class="row-icon" />
                    CSS类名:
                  </span>
                  <code class="info-value class-value">{{ selectedElement.className }}</code>
                </div>

                <div class="info-row">
                  <span class="info-label">
                    <AimOutlined class="row-icon" />
                    XPath选择器:
                  </span>
                  <code class="info-value xpath-value">{{ selectedElement.xpath }}</code>
                </div>
              </div>

              <!-- 内容预览 -->
              <div v-if="selectedElement.textContent" class="content-section">
                <div class="section-title">
                  <FileTextOutlined class="section-icon" />
                  元素内容:
                </div>
                <div class="content-preview">
                  {{ selectedElement.textContent }}
                </div>
              </div>

              <!-- HTML代码预览 -->
              <div class="html-section">
                <div class="section-title">
                  <CodeOutlined class="section-icon" />
                  HTML代码:
                </div>
                <pre class="html-preview"><code>{{ selectedElement.outerHTML }}</code></pre>
              </div>
            </div>
          </div>

          <a-tooltip :title="inputDisabledTip">
            <a-textarea
              v-model:value="userMessage"
              placeholder="请描述你想生成的网站，越详细效果越好哦（Ctrl+Enter 发送）"
              :rows="3"
              :maxlength="2000"
              show-count
              @keydown="handleKeyDown"
              :disabled="sending || !canEdit"
            />
          </a-tooltip>
          <div class="input-actions">
            <a-button
              type="primary"
              :loading="sending"
              @click="handleSend"
              :disabled="!userMessage.trim() || sending || !canEdit"
            >
              发送
            </a-button>
          </div>
        </div>
      </div>

      <!-- 可拖拽的分隔条 -->
      <div
        class="resizer"
        @mousedown="startResize"
      >
        <div class="resizer-line"></div>
      </div>

      <!-- 右侧网页展示区 -->
      <div class="preview-section" :style="{ flex: 1 }">
        <div class="preview-header">
          <span class="preview-title">生成后的网页展示</span>
          <a-space>
            <a-button
              v-if="previewUrl"
              size="small"
              :type="editMode ? 'primary' : 'default'"
              :class="{ 'edit-mode-button': !editMode, 'edit-mode-active': editMode }"
              @click="toggleEditMode"
            >
              <EditOutlined />
              {{ editMode ? '退出编辑' : '编辑模式' }}
            </a-button>
            <a-button
              v-if="deployedUrl"
              size="small"
              @click="openDeployedUrl"
            >
              <GlobalOutlined />
              打开部署网站
            </a-button>
            <a-button
              v-if="previewUrl"
              size="small"
              @click="handleRefresh"
            >
              <ReloadOutlined />
              刷新
            </a-button>
            <a-button
              v-if="previewUrl"
              size="small"
              type="primary"
              @click="openPreviewInNewWindow"
            >
              <GlobalOutlined />
              新窗口打开
            </a-button>
          </a-space>
        </div>
        <div class="preview-content">
          <iframe
            v-if="previewUrl"
            ref="previewIframe"
            :src="previewUrl"
            frameborder="0"
            class="preview-iframe"
            @load="handleIframeLoad"
          ></iframe>
          <a-empty
            v-else
            description="网站生成中，请稍候..."
            :image="Empty.PRESENTED_IMAGE_SIMPLE"
          >
            <a-spin size="large" />
          </a-empty>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message, Empty } from 'ant-design-vue'
import dayjs from 'dayjs'
import {
  AppstoreOutlined,
  RocketOutlined,
  UserOutlined,
  ReloadOutlined,
  LinkOutlined,
  FileTextOutlined,
  DeleteOutlined,
  EditOutlined,
  DownloadOutlined,
  GlobalOutlined,
  CloseOutlined,
  IdcardOutlined,
  TagOutlined,
  AimOutlined,
  CodeOutlined,
} from '@ant-design/icons-vue'
import { VisualEditor, type SelectedElement } from '@/utils/visualEditor'
import { getAppVoById, deployApp, deleteApp } from '@/api/appController'
import { listAppChatHistory } from '@/api/chatHistoryController'
import { useLoginUserStore } from '@/stores/LoginUser'
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'
// 导入需要支持的语言
import javascript from 'highlight.js/lib/languages/javascript'
import typescript from 'highlight.js/lib/languages/typescript'
import xml from 'highlight.js/lib/languages/xml' // HTML/XML/Vue模板
import css from 'highlight.js/lib/languages/css'
import json from 'highlight.js/lib/languages/json'
import python from 'highlight.js/lib/languages/python'
import java from 'highlight.js/lib/languages/java'
import { API_BASE_URL, PREVIEW_BASE_URL } from '@/config'
import { CodeGenType, getCodeGenTypeText, getCodeGenTypeColor } from '@/constants/codeGenType.ts'

const route = useRoute()
const router = useRouter()
const loginUserStore = useLoginUserStore()

// 注册 highlight.js 语言
hljs.registerLanguage('javascript', javascript)
hljs.registerLanguage('typescript', typescript)
hljs.registerLanguage('xml', xml)
hljs.registerLanguage('html', xml)
hljs.registerLanguage('vue', xml) // Vue 使用 XML 语法
hljs.registerLanguage('css', css)
hljs.registerLanguage('json', json)
hljs.registerLanguage('python', python)
hljs.registerLanguage('java', java)

// 配置 marked 的 renderer
const renderer = new marked.Renderer()

// 语言别名映射
const languageAliases: Record<string, string> = {
  'js': 'javascript',
  'ts': 'typescript',
  'html': 'xml',
  'htm': 'xml',
  'vue': 'xml',
  'xml': 'xml',
  'jsx': 'javascript',
  'tsx': 'typescript',
  'py': 'python',
}

renderer.code = function({ text, lang }: { text: string; lang?: string }) {
  // 处理语言别名和大小写
  const normalizedLang = lang ? languageAliases[lang.toLowerCase()] || lang.toLowerCase() : 'plaintext'
  const validLanguage = hljs.getLanguage(normalizedLang) ? normalizedLang : 'plaintext'
  const highlightedCode = hljs.highlight(text, { language: validLanguage }).value

  // 返回包含 hljs 类的 HTML，确保代码高亮样式能够应用
  return `<pre><code class="hljs language-${validLanguage}">${highlightedCode}</code></pre>`
}

// 配置 marked
marked.setOptions({
  breaks: true,
  gfm: true,
  renderer: renderer,
} as any)

// Markdown 渲染函数
const renderMarkdown = (content: string): string => {
  if (!content) return ''
  try {
    return marked.parse(content) as string
  } catch (e) {
    console.error('Markdown解析失败:', e)
    return content
  }
}

// 流式输出时的 Markdown 渲染函数（优化版）
const renderStreamingMarkdown = (content: string): string => {
  if (!content) return ''

  try {
    // 检测是否有未闭合的代码块
    const codeBlockPattern = /```/g
    const matches = content.match(codeBlockPattern)
    const hasUnclosedCodeBlock = matches && matches.length % 2 !== 0

    if (hasUnclosedCodeBlock) {
      // 如果有未闭合的代码块，临时闭合它
      const tempContent = content + '\n```'
      return marked.parse(tempContent) as string
    }

    // 没有未闭合的代码块，正常渲染
    return marked.parse(content) as string
  } catch (e) {
    // 如果渲染失败，直接返回原始内容（带基本格式）
    return content.replace(/\n/g, '<br>')
  }
}

// 应用信息
const appInfo = ref<API.AppVO>()

// 判断是否为应用的创建者
const isOwner = computed(() => {
  if (!appInfo.value || !loginUserStore.loginUser) return false
  return appInfo.value.userId === loginUserStore.loginUser.id
})

// 判断是否可以编辑
const canEdit = computed(() => {
  return isOwner.value
})

// 判断是否可以管理应用（本人或管理员）
const canManageApp = computed(() => {
  if (!appInfo.value || !loginUserStore.loginUser) return false
  // 是应用创建者
  if (appInfo.value.userId === loginUserStore.loginUser.id) return true
  // 是管理员
  if (loginUserStore.loginUser.userRole === 'admin') return true
  return false
})

// 输入框禁用提示
const inputDisabledTip = computed(() => {
  if (!canEdit.value) {
    return '无法在别人的作品下对话哦~'
  }
  return ''
})

// 消息列表
interface Message {
  role: 'user' | 'ai'
  content: string
  time: string
  loading?: boolean
}

const messages = ref<Message[]>([])
const streamingMessage = ref('')
const userMessage = ref('')
const sending = ref(false)
const messagesContainer = ref<HTMLDivElement>()

// 流式输出缓冲区（用于优化渲染性能）
let streamBuffer = ''
let rafId: number | null = null

// 历史消息加载相关
const loadingHistory = ref(false)
const hasMoreHistory = ref(false)
const lastCreateTime = ref<string>()
const historyLoaded = ref(false)

// 部署相关
const deploying = ref(false)
const deployedUrl = ref('')

// 下载相关
const downloading = ref(false)

// 预览相关
const previewUrl = ref('')
const codeGenerationCompleted = ref(false)

// 应用详情弹窗
const appDetailVisible = ref(false)

// 可调节大小相关
const chatWidth = ref(600) // 左侧对话区初始宽度
const isResizing = ref(false)

// 可视化编辑相关
const editMode = ref(false)
const selectedElement = ref<SelectedElement | null>(null)
const previewIframe = ref<HTMLIFrameElement>()
const visualEditor = new VisualEditor()

// 加载历史对话消息
const loadChatHistory = async (isLoadMore = false) => {
  if (!appInfo.value?.id) return

  loadingHistory.value = true

  try {
    const params: API.listAppChatHistoryParams = {
      appId: appInfo.value.id,
      pageSize: 10,
    }

    // 如果是加载更多，传入最后一条消息的创建时间
    if (isLoadMore && lastCreateTime.value) {
      params.lastCreateTime = lastCreateTime.value
    }

    const res = await listAppChatHistory(params)

    if (res.data.code === 200 && res.data.data) {
      const records = res.data.data.records || []

      // 将历史消息转换为 Message 格式（按时间升序）
      const historyMessages: Message[] = records
        .map((record: API.ChatHistory) => ({
          role: record.messageType === 'user' ? 'user' : 'ai',
          content: record.message || '',
          time: record.createTime ? dayjs(record.createTime).format('HH:mm') : '',
        }))
        .reverse() // 反转数组，使其按创建时间升序

      if (isLoadMore) {
        // 加载更多时，添加到消息列表开头
        messages.value = [...historyMessages, ...messages.value]
      } else {
        // 首次加载，直接设置
        messages.value = historyMessages
      }

      // 更新游标（最早的一条消息的创建时间）
      if (records.length > 0) {
        lastCreateTime.value = records[records.length - 1].createTime
      }

      // 判断是否还有更多历史消息
      hasMoreHistory.value = records.length >= 10

      historyLoaded.value = true

      // 首次加载时，自动滚动到最新消息
      if (!isLoadMore) {
        scrollToBottom()
      }
    } else {
      message.error('加载历史消息失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('加载历史消息失败')
    console.error(error)
  } finally {
    loadingHistory.value = false
  }
}

// 加载更多历史消息
const loadMoreHistory = async () => {
  await loadChatHistory(true)
}

// 获取应用信息
const loadAppInfo = async () => {
  const appId = route.query.id
  if (!appId) {
    message.error('应用ID不存在')
    router.push('/')
    return
  }

  try {
    const res = await getAppVoById({ id: appId })
    if (res.data.code === 200 && res.data.data) {
      appInfo.value = res.data.data

      // 加载历史对话消息
      await loadChatHistory()

      // 判断是否需要自动发送初始消息
      // 条件：是自己的 app，并且没有对话历史
      if (isOwner.value && appInfo.value.initPrompt && messages.value.length === 0) {
        // 添加用户消息
        messages.value.push({
          role: 'user',
          content: appInfo.value.initPrompt,
          time: dayjs().format('HH:mm'),
        })

        // 自动调用AI生成
        await callAIGenerate(appInfo.value.initPrompt)
      }

      // 判断是否需要展示网站
      // 条件：代码生成已完成 或 有至少 2 条对话记录
      if (codeGenerationCompleted.value || messages.value.length >= 2) {
        if (appInfo.value?.codeGenType && appInfo.value?.id) {
          const baseUrl = `${PREVIEW_BASE_URL}/static/${appInfo.value.codeGenType}_${appInfo.value.id}/`
          if(appInfo.value.codeGenType === CodeGenType.VUE_PROJECT){
            previewUrl.value = `${baseUrl}dist/index.html`
          } else {
            previewUrl.value = `${baseUrl}`
          }
        }
      }
    } else {
      message.error('获取应用信息失败: ' + (res.data.message || '未知错误'))
      router.push('/')
    }
  } catch (error) {
    message.error('获取应用信息失败')
    console.error(error)
    router.push('/')
  }
}

// 使用 requestAnimationFrame 优化流式输出渲染
const updateStreamingMessage = () => {
  if (streamBuffer !== streamingMessage.value) {
    streamingMessage.value = streamBuffer
    scrollToBottom()
  }
  rafId = null
}

// 添加流式内容到缓冲区
const appendStreamContent = (content: string) => {
  streamBuffer += content

  // 使用 requestAnimationFrame 节流更新，避免过于频繁的 DOM 操作
  if (rafId === null) {
    rafId = requestAnimationFrame(updateStreamingMessage)
  }
}

// 调用AI生成代码（SSE流式接口）
const callAIGenerate = async (msg: string) => {
  if (!appInfo.value?.id) return

  sending.value = true
  streamingMessage.value = ''
  streamBuffer = ''
  codeGenerationCompleted.value = false

  // 清理之前的 RAF
  if (rafId !== null) {
    cancelAnimationFrame(rafId)
    rafId = null
  }

  try {
    const appId = appInfo.value.id
    const url = `${API_BASE_URL}/app/chat/gen/code?appId=${appId}&message=${encodeURIComponent(msg)}`

    // 使用 fetch API 替代 EventSource，以支持携带认证 cookie
    const response = await fetch(url, {
      method: 'GET',
      credentials: 'include', // 重要：携带 cookie
      headers: {
        'Accept': 'text/event-stream',
      },
    })

    const reader = response.body?.getReader()
    const decoder = new TextDecoder()

    if (!reader) {
      throw new Error('无法读取响应流')
    }

    // 即使响应状态码不是200，也要尝试读取SSE流（可能包含错误信息）
    let hasError = !response.ok
    let hasBusinessError = false

    // 读取流式数据
    while (true) {
      const { done, value } = await reader.read()

      if (done) {
        // 确保最后的内容被更新
        if (rafId !== null) {
          cancelAnimationFrame(rafId)
          rafId = null
        }
        streamingMessage.value = streamBuffer

        // 如果有HTTP错误但没有被business-error处理，显示错误
        if (hasError && !hasBusinessError && !streamingMessage.value) {
          message.error(`请求失败，状态码: ${response.status}`)
          sending.value = false
          streamBuffer = ''
          streamingMessage.value = ''
          break
        }

        // 流结束
        if (streamingMessage.value) {
          messages.value.push({
            role: 'ai',
            content: streamingMessage.value,
            time: dayjs().format('HH:mm'),
          })
          streamingMessage.value = ''
          streamBuffer = ''
        }
        codeGenerationCompleted.value = true

        // 设置预览URL
        if (appInfo.value?.codeGenType && appInfo.value?.id) {
          const baseUrl = `${PREVIEW_BASE_URL}/static/${appInfo.value.codeGenType}_${appInfo.value.id}/`
          if(appInfo.value.codeGenType === CodeGenType.VUE_PROJECT){
            previewUrl.value = `${baseUrl}dist/index.html`
          } else {
            previewUrl.value = `${baseUrl}`
          }
        }

        sending.value = false
        break
      }

      // 解码数据块
      const chunk = decoder.decode(value, { stream: true })
      const lines = chunk.split('\n')

      let currentEvent = ''
      
      for (const line of lines) {
        // 检测事件类型
        if (line.startsWith('event:')) {
          currentEvent = line.substring(6).trim()
          console.log('SSE事件类型:', currentEvent)
          continue
        }

        if (line.startsWith('data:')) {
          const data = line.substring(5).trim()

          // 检查是否是结束事件
          if (currentEvent === 'done' || data === '') {
            continue
          }

          // 处理业务错误事件
          if (currentEvent === 'business-error') {
            console.log('收到业务错误事件:', data)
            try {
              const errorData = JSON.parse(data)
              if (errorData.error) {
                // 根据错误信息或错误码判断是否为请求频繁
                const errorMessage = errorData.message || '系统错误'
                console.log('错误信息:', errorMessage, '错误码:', errorData.code)
                
                // 检查是否为请求过于频繁的错误
                if (errorMessage.includes('请求过于频繁') || 
                    errorMessage.includes('请求频率') || 
                    errorMessage.includes('Too Many Requests') ||
                    errorData.code === 429) {
                  message.warning('AI请求对话过于频繁，请稍后再试')
                } else {
                  message.error(errorMessage)
                }
                
                hasBusinessError = true
              }
            } catch (e) {
              console.error('解析错误数据失败:', e, '原始数据:', data)
            }
            continue
          }

          try {
            // 解析 JSON 数据
            const json = JSON.parse(data)
            if (json.d) {
              appendStreamContent(json.d)
            }
          } catch (e) {
            // 如果不是 JSON，直接使用原始数据
            if (data && data !== '[DONE]') {
              appendStreamContent(data)
            }
          }
        }
      }
      
      // 如果有业务错误，提前结束
      if (hasBusinessError) {
        // 清理状态
        sending.value = false
        streamBuffer = ''
        streamingMessage.value = ''
        if (rafId !== null) {
          cancelAnimationFrame(rafId)
          rafId = null
        }
        break
      }
    }
  } catch (error) {
    const err = error as any
    message.error('AI生成失败: ' + (err.message || '请重试'))
    console.error('SSE Error:', error)
    sending.value = false
    streamBuffer = ''
    if (rafId !== null) {
      cancelAnimationFrame(rafId)
      rafId = null
    }
  }
}

// 切换编辑模式
const toggleEditMode = () => {
  editMode.value = !editMode.value

  if (editMode.value) {
    // 开启编辑模式
    if (previewIframe.value) {
      console.log('开启编辑模式，iframe:', previewIframe.value)
      console.log('previewUrl:', previewUrl.value)

      // 确保编辑器已初始化
      if (!visualEditor['iframe']) {
        console.log('编辑器未初始化，重新初始化...')
        visualEditor.init(previewIframe.value, handleElementSelected)
      }

      // 检查iframe是否可访问
      if (!visualEditor.checkIframeAccess()) {
        message.error('无法访问预览页面，可能是跨域问题。请确保预览地址与主站同域。')
        editMode.value = false
        return
      }

      // 延迟开启编辑模式，确保iframe完全加载
      setTimeout(() => {
        visualEditor.enableEditMode()
        message.success('编辑模式已开启，请悬浮并点击页面中的元素')
      }, 300)
    } else {
      message.warning('请等待网页加载完成')
      editMode.value = false
    }
  } else {
    // 关闭编辑模式
    visualEditor.disableEditMode()
    clearSelectedElement()
    message.info('已退出编辑模式')
  }
}

// 清除选中的元素
const clearSelectedElement = () => {
  selectedElement.value = null
}

// 处理元素选中事件
const handleElementSelected = (element: SelectedElement) => {
  selectedElement.value = element
  message.success('已选中元素')
}

// 处理键盘事件
const handleKeyDown = (e: KeyboardEvent) => {
  // Ctrl+Enter 或 Command+Enter（Mac）发送消息
  if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
    e.preventDefault()
    handleSend()
  }
}

// 发送消息
const handleSend = async (e?: Event) => {
  // 阻止默认的回车行为
  if (e) {
    e.preventDefault()
  }

  if (!userMessage.value.trim() || sending.value) return

  let msg = userMessage.value.trim()

  // 如果有选中的元素，将元素信息添加到提示词中
  if (selectedElement.value) {
    const elementInfo = `

【选中元素信息】
- 标签: ${selectedElement.value.tagName}
${selectedElement.value.id ? `- ID: ${selectedElement.value.id}` : ''}
${selectedElement.value.className ? `- Class: ${selectedElement.value.className}` : ''}
- XPath: ${selectedElement.value.xpath}
- 内容预览: ${selectedElement.value.textContent}

请针对上述选中的元素进行修改。`

    msg = msg + elementInfo
  }

  // 添加用户消息（显示原始消息，不包含元素信息）
  messages.value.push({
    role: 'user',
    content: userMessage.value.trim(),
    time: dayjs().format('HH:mm'),
  })

  // 立即清空输入框
  userMessage.value = ''

  // 清除选中元素并退出编辑模式
  if (selectedElement.value) {
    clearSelectedElement()
    if (editMode.value) {
      editMode.value = false
      visualEditor.disableEditMode()
    }
  }

  scrollToBottom()

  // 调用AI生成
  await callAIGenerate(msg)
}

// 下载应用代码
const handleDownload = async () => {
  if (!appInfo.value?.id) return

  // 如果代码未生成完成，且没有历史对话记录（说明从未生成过代码），则提示用户
  if (!codeGenerationCompleted.value && messages.value.length < 2) {
    message.warning('请先生成代码后再下载')
    return
  }

  downloading.value = true
  try {
    // 构建下载 URL
    const downloadUrl = `${API_BASE_URL}/app/download/${appInfo.value.id}`

    // 创建一个隐藏的 a 标签来触发下载
    const link = document.createElement('a')
    link.href = downloadUrl
    link.style.display = 'none'

    // 添加到 DOM 中
    document.body.appendChild(link)

    // 触发点击下载
    link.click()

    // 移除元素
    document.body.removeChild(link)

    message.success('开始下载代码')
  } catch (error) {
    message.error('下载失败')
    console.error(error)
  } finally {
    downloading.value = false
  }
}

// 部署应用
const handleDeploy = async () => {
  if (!appInfo.value?.id) return

  // 如果代码未生成完成，且没有历史对话记录（说明从未生成过代码），则提示用户
  if (!codeGenerationCompleted.value && messages.value.length < 2) {
    message.warning('请先生成代码后再部署')
    return
  }

  deploying.value = true
  try {
    const res = await deployApp({ appId: appInfo.value.id })
    if (res.data.code === 200 && res.data.data) {
      deployedUrl.value = res.data.data
      message.success('部署成功！')
      message.info('部署地址: ' + deployedUrl.value)
    } else {
      message.error('部署失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('部署失败')
    console.error(error)
  } finally {
    deploying.value = false
  }
}

// 刷新预览
const handleRefresh = () => {
  if (!previewUrl.value) {
    message.warning('预览页面未加载')
    return
  }

  // 方法1: 尝试使用 iframe 的 contentWindow.location.reload()
  if (previewIframe.value?.contentWindow) {
    try {
      previewIframe.value.contentWindow.location.reload()
      message.success('正在刷新预览...')
      console.log('使用 contentWindow.location.reload() 刷新')
      return
    } catch (error) {
      console.warn('contentWindow.location.reload() 失败（可能是跨域限制）:', error)
    }
  }

  // 方法2: 修改 src 属性添加时间戳
  try {
    // 移除原有的时间戳参数（如果存在）
    let baseUrl = previewUrl.value.split('?')[0].split('#')[0]
    const timestamp = Date.now()

    // 添加新的时间戳参数强制刷新
    const newUrl = `${baseUrl}?t=${timestamp}`
    previewUrl.value = newUrl

    message.success('正在刷新预览...')
    console.log('刷新预览URL:', newUrl)
  } catch (error) {
    console.error('刷新预览失败:', error)
    message.error('刷新失败，请稍后重试')
  }
}

// 打开部署地址
const openDeployedUrl = () => {
  if (deployedUrl.value) {
    window.open(deployedUrl.value, '_blank')
  }
}

// 在新窗口打开预览页面
const openPreviewInNewWindow = () => {
  if (previewUrl.value) {
    window.open(previewUrl.value, '_blank')
  }
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 开始拖拽调整大小
const startResize = (e: MouseEvent) => {
  isResizing.value = true
  document.addEventListener('mousemove', handleResize)
  document.addEventListener('mouseup', stopResize)
  e.preventDefault()
}

// 拖拽中
const handleResize = (e: MouseEvent) => {
  if (!isResizing.value) return

  // 计算新的宽度（相对于窗口左侧的距离）
  const newWidth = e.clientX

  // 设置最小和最大宽度
  const minWidth = 300
  const maxWidth = window.innerWidth - 300

  if (newWidth >= minWidth && newWidth <= maxWidth) {
    chatWidth.value = newWidth
  }
}

// 停止拖拽
const stopResize = () => {
  isResizing.value = false
  document.removeEventListener('mousemove', handleResize)
  document.removeEventListener('mouseup', stopResize)
}

// 显示应用详情弹窗
const showAppDetailModal = () => {
  appDetailVisible.value = true
}

// 编辑应用
const handleEdit = () => {
  if (!appInfo.value?.id) return
  appDetailVisible.value = false

  // 判断是否为管理员
  const isAdmin = loginUserStore.loginUser?.userRole === 'admin'

  router.push({
    path: '/app/update',
    query: {
      id: appInfo.value.id,
      ...(isAdmin ? { admin: 'true' } : {})
    }
  })
}

// 删除应用
const handleDeleteApp = async () => {
  if (!appInfo.value?.id) return

  try {
    const res = await deleteApp({ id: appInfo.value.id })
    if (res.data.code === 200) {
      message.success('删除成功')
      appDetailVisible.value = false
      // 跳转到首页
      router.push('/')
    } else {
      message.error('删除失败: ' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('删除失败')
    console.error(error)
  }
}

// 初始化可视化编辑器
const initVisualEditor = () => {
  if (previewIframe.value) {
    visualEditor.init(previewIframe.value, handleElementSelected)
  }
}

// 监听 iframe 加载完成
const handleIframeLoad = () => {
  console.log('iframe 加载完成')
  // 如果当前是编辑模式，重新注入脚本
  if (editMode.value) {
    nextTick(() => {
      visualEditor.enableEditMode()
    })
  }
}

// 页面加载时获取应用信息
onMounted(async () => {
  await loadAppInfo()

  // 初始化可视化编辑器（延迟确保 iframe 已渲染）
  setTimeout(() => {
    initVisualEditor()
  }, 500)
})

// 组件卸载时清理资源
onUnmounted(() => {
  visualEditor.destroy()
})
</script>

<style scoped>
.app-chat-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: transparent;
}

/* 顶部栏 */
.top-bar {
  height: 64px;
  background: white;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  flex-shrink: 0;
}

.app-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.app-icon {
  font-size: 24px;
  color: #1890ff;
}

.app-name {
  font-size: 18px;
  font-weight: 600;
  color: #262626;
}

.gen-type-tag {
  margin-left: 4px;
  font-size: 12px;
}

/* 核心内容区域 */
.content-area {
  flex: 1;
  display: flex;
  gap: 0;
  padding: 0;
  min-height: 0;
}

/* 左侧对话区 */
.chat-section {
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 0;
  overflow: hidden;
  box-shadow: none;
  border-right: 1px solid #e8e8e8;
  min-width: 300px;
  max-width: calc(100% - 300px);
}

/* 可拖拽的分隔条 */
.resizer {
  width: 8px;
  background: #f0f0f0;
  cursor: col-resize;
  position: relative;
  flex-shrink: 0;
  transition: background 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.resizer:hover {
  background: #d9d9d9;
}

.resizer:active {
  background: #1890ff;
}

.resizer-line {
  width: 2px;
  height: 40px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 1px;
  pointer-events: none;
}

.messages-area {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.load-more-section {
  text-align: center;
  padding: 8px 0;
  margin-bottom: 8px;
}

.message-item {
  display: flex;
  gap: 12px;
}

.user-message {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-message .message-content {
  align-items: flex-end;
}

.message-bubble {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 8px;
  word-break: break-word;
}

.user-message .message-bubble {
  background: #1890ff;
  color: white;
}

.ai-message .message-bubble {
  background: #f0f0f0;
  color: #262626;
}

.message-text {
  white-space: pre-wrap;
  line-height: 1.6;
}

/* Markdown 内容样式 */
.markdown-content {
  line-height: 1.6;
  word-wrap: break-word;
}

/* 流式输出时的样式优化 */
.markdown-content.streaming {
  /* 添加轻微的透明度过渡，让内容出现更自然 */
  animation: fadeIn 0.2s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0.8;
  }
  to {
    opacity: 1;
  }
}

/* 流式输出光标 */
.streaming-cursor {
  display: inline-block;
  width: 2px;
  height: 1em;
  background-color: #52c41a;
  margin-left: 2px;
  animation: blink 1s infinite;
  vertical-align: text-bottom;
}

@keyframes blink {
  0%, 49% {
    opacity: 1;
  }
  50%, 100% {
    opacity: 0;
  }
}

.markdown-content :deep(h1),
.markdown-content :deep(h2),
.markdown-content :deep(h3),
.markdown-content :deep(h4),
.markdown-content :deep(h5),
.markdown-content :deep(h6) {
  margin: 16px 0 8px 0;
  font-weight: 600;
  line-height: 1.4;
}

.markdown-content :deep(h1) { font-size: 24px; }
.markdown-content :deep(h2) { font-size: 20px; }
.markdown-content :deep(h3) { font-size: 18px; }
.markdown-content :deep(h4) { font-size: 16px; }
.markdown-content :deep(h5) { font-size: 14px; }
.markdown-content :deep(h6) { font-size: 14px; }

.markdown-content :deep(p) {
  margin: 8px 0;
}

.markdown-content :deep(code) {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 14px;
}

/* 行内代码 */
.markdown-content :deep(p code),
.markdown-content :deep(li code) {
  background: rgba(150, 150, 150, 0.1);
  color: #c7254e;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 13px;
}

/* 代码块 */
.markdown-content :deep(pre) {
  background: #f6f8fa;
  border: 1px solid #e1e4e8;
  border-radius: 6px;
  padding: 16px;
  margin: 12px 0;
  overflow-x: auto;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.markdown-content :deep(pre code) {
  background: transparent;
  padding: 0;
  border-radius: 0;
  font-size: 14px;
  line-height: 1.5;
}

/* 确保 highlight.js 的样式能正确应用 */
.markdown-content :deep(pre code.hljs) {
  display: block;
  overflow-x: auto;
}


/* 列表 */
.markdown-content :deep(ul),
.markdown-content :deep(ol) {
  margin: 8px 0;
  padding-left: 24px;
}

.markdown-content :deep(li) {
  margin: 4px 0;
}

/* 表格 */
.markdown-content :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 12px 0;
}

.markdown-content :deep(th),
.markdown-content :deep(td) {
  border: 1px solid #d9d9d9;
  padding: 8px 12px;
  text-align: left;
}

.markdown-content :deep(th) {
  background: #fafafa;
  font-weight: 600;
}

/* 引用块 */
.markdown-content :deep(blockquote) {
  border-left: 4px solid #1890ff;
  background: #f5f5f5;
  padding: 12px 16px;
  margin: 12px 0;
  color: #595959;
}

/* 链接 */
.markdown-content :deep(a) {
  color: #1890ff;
  text-decoration: none;
}

.markdown-content :deep(a:hover) {
  text-decoration: underline;
}

/* 图片 */
.markdown-content :deep(img) {
  max-width: 100%;
  border-radius: 4px;
  margin: 8px 0;
}

/* 水平分割线 */
.markdown-content :deep(hr) {
  border: none;
  border-top: 1px solid #d9d9d9;
  margin: 16px 0;
}

.message-time {
  font-size: 12px;
  color: #8c8c8c;
  padding: 0 8px;
}

.loading-dots {
  display: flex;
  gap: 4px;
  padding: 4px 0;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #595959;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

/* 输入区 */
.input-area {
  padding: 16px 24px;
  border-top: 1px solid #e8e8e8;
  background: #fafafa;
}

/* 选中元素信息卡片 */
.selected-element-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  margin-bottom: 16px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.95);
  border-bottom: 2px solid rgba(102, 126, 234, 0.2);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #667eea;
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-icon {
  font-size: 16px;
}

.element-tag {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  font-weight: 600;
  border-radius: 6px;
  padding: 2px 10px;
}

.close-btn {
  color: #8c8c8c;
  transition: all 0.2s;
}

.close-btn:hover {
  color: #ff4d4f;
  transform: rotate(90deg);
}

.card-body {
  padding: 16px;
  background: rgba(255, 255, 255, 0.98);
}

.info-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 12px;
}

.info-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 12px;
  background: #f8f9ff;
  border-radius: 8px;
  border-left: 3px solid #667eea;
  transition: all 0.2s;
}

.info-row:hover {
  background: #f0f2ff;
  transform: translateX(2px);
}

.info-label {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 110px;
  font-size: 13px;
  font-weight: 600;
  color: #595959;
  flex-shrink: 0;
}

.row-icon {
  color: #667eea;
  font-size: 14px;
}

.info-value {
  flex: 1;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 12px;
  background: #fff;
  padding: 4px 8px;
  border-radius: 4px;
  border: 1px solid #e8e8e8;
  color: #262626;
  word-break: break-all;
  line-height: 1.5;
}

.id-value {
  color: #1890ff;
  border-color: #91d5ff;
  background: #e6f7ff;
}

.class-value {
  color: #52c41a;
  border-color: #b7eb8f;
  background: #f6ffed;
}

.xpath-value {
  color: #fa8c16;
  border-color: #ffd591;
  background: #fff7e6;
  font-size: 11px;
}

.content-section,
.html-section {
  margin-top: 12px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #595959;
  margin-bottom: 8px;
  padding-left: 4px;
}

.section-icon {
  color: #667eea;
  font-size: 14px;
}

.content-preview {
  background: #f8f9ff;
  border: 1px solid #d6e4ff;
  border-radius: 6px;
  padding: 10px 12px;
  font-size: 13px;
  color: #262626;
  line-height: 1.6;
  max-height: 80px;
  overflow-y: auto;
  word-break: break-word;
}

.html-preview {
  background: #1e1e1e;
  border: 1px solid #3d3d3d;
  border-radius: 6px;
  padding: 10px 12px;
  margin: 0;
  max-height: 120px;
  overflow-y: auto;
}

.html-preview code {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 11px;
  color: #d4d4d4;
  line-height: 1.6;
  word-break: break-all;
  white-space: pre-wrap;
}

/* 自定义滚动条样式 */
.content-preview::-webkit-scrollbar,
.html-preview::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

.content-preview::-webkit-scrollbar-thumb,
.html-preview::-webkit-scrollbar-thumb {
  background: #bfbfbf;
  border-radius: 3px;
}

.content-preview::-webkit-scrollbar-thumb:hover,
.html-preview::-webkit-scrollbar-thumb:hover {
  background: #8c8c8c;
}

.content-preview::-webkit-scrollbar-track,
.html-preview::-webkit-scrollbar-track {
  background: transparent;
}

.input-actions {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}

/* 右侧网页展示区 */
.preview-section {
  display: flex;
  flex-direction: column;
  background: white;
  border-radius: 0;
  overflow: hidden;
  box-shadow: none;
  min-width: 300px;
}

.preview-header {
  height: 48px;
  padding: 0 16px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fafafa;
}

.preview-title {
  font-size: 14px;
  font-weight: 600;
  color: #262626;
}

/* 编辑模式按钮样式 */
.edit-mode-button {
  background: #fffbe6 !important;
  border-color: #ffe58f !important;
  color: #d48806 !important;
}

.edit-mode-button:hover {
  background: #fff1b8 !important;
  border-color: #ffd666 !important;
  color: #ad6800 !important;
}

.edit-mode-active {
  background: #1890ff !important;
  border-color: #1890ff !important;
  color: white !important;
}

.edit-mode-active:hover {
  background: #40a9ff !important;
  border-color: #40a9ff !important;
  color: white !important;
}

.preview-content {
  flex: 1;
  position: relative;
  overflow: hidden;
}

.preview-iframe {
  width: 100%;
  height: 100%;
  border: none;
}

/* 应用详情弹窗样式 */
.app-detail-content {
  padding: 12px 0;
}

.detail-item {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.detail-label {
  min-width: 100px;
  font-weight: 500;
  color: #595959;
}

.detail-value {
  flex: 1;
  color: #262626;
}

.detail-actions {
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .content-area {
    flex-direction: column;
  }

  .chat-section {
    height: 50vh;
    max-width: 100% !important;
    flex: 1 !important;
  }

  .resizer {
    display: none; /* 在小屏幕上隐藏拖拽条 */
  }

  .preview-section {
    width: 100%;
    height: 50vh;
  }
}

@media (max-width: 768px) {
  .top-bar {
    padding: 0 16px;
  }

  .app-name {
    font-size: 16px;
  }

  .content-area {
    padding: 12px;
  }

  .messages-area {
    padding: 16px;
  }

  .input-area {
    padding: 12px 16px;
  }

  .message-bubble {
    max-width: 85%;
  }
}
</style>

