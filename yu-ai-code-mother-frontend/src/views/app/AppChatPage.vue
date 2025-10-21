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
                 <div v-if="msg.content && msg.role === 'ai'" v-html="renderMarkdown(msg.content)" class="markdown-content" ref="markdownContent"></div>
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
            v-if="streamingMessage || aiThinking"
            class="message-item ai-message"
          >
            <div class="message-avatar">
              <a-avatar :size="36" :style="{ background: '#52c41a' }">
                AI
              </a-avatar>
            </div>
            <div class="message-content">
              <!-- AI思考/工具调用状态 -->
              <div v-if="aiThinking && !streamingMessage" class="thinking-indicator">
                <div class="thinking-content">
                  <div class="sparkle-icon">
                    <svg viewBox="0 0 24 24" fill="currentColor">
                      <path d="M12 .587l3.668 7.568L24 9.423l-6 5.847 1.416 8.143L12 18.896l-7.416 4.517L6 15.27 0 9.423l8.332-1.268z"/>
                    </svg>
                  </div>
                  <span class="thinking-text">{{ thinkingText }}</span>
                  <div class="thinking-dots">
                    <span></span>
                    <span></span>
                    <span></span>
                  </div>
                </div>
              </div>
              <!-- 正常内容输出 -->
              <div v-if="streamingMessage" class="message-bubble">
                <div v-html="renderStreamingMarkdown(streamingMessage)" class="markdown-content streaming" ref="streamingMarkdownContent"></div>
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

          <div class="message-input-wrapper">
            <a-tooltip :title="inputDisabledTip">
              <div class="message-input-container">
                <a-textarea
                  v-model:value="userMessage"
                  placeholder="请描述你想生成的网站，越详细效果越好哦✨（Ctrl+Enter 发送）"
                  :rows="3"
                  :maxlength="2000"
                  show-count
                  @keydown="handleKeyDown"
                  :disabled="sending || !canEdit"
                  class="message-textarea"
                />
              </div>
            </a-tooltip>
            <a-button
              type="primary"
              :loading="sending"
              @click="handleSend"
              :disabled="!userMessage.trim() || sending || !canEdit"
              class="send-rocket-button"
            >
              <RocketOutlined />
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
  let normalizedLang = lang ? languageAliases[lang.toLowerCase()] || lang.toLowerCase() : ''
  
  // 如果没有指定语言或语言不存在，尝试自动检测
  if (!normalizedLang || !hljs.getLanguage(normalizedLang)) {
    // 尝试自动检测语言
    try {
      const result = hljs.highlightAuto(text, ['javascript', 'typescript', 'xml', 'html', 'css', 'json', 'python', 'java'])
      normalizedLang = result.language || 'plaintext'
      const highlightedCode = result.value
      return `<pre><code class="hljs language-${normalizedLang}">${highlightedCode}</code></pre>`
    } catch (e) {
      // 如果自动检测失败，使用纯文本
      normalizedLang = 'plaintext'
    }
  }
  
  const validLanguage = hljs.getLanguage(normalizedLang) ? normalizedLang : 'plaintext'
  
  try {
    const highlightedCode = hljs.highlight(text, { language: validLanguage }).value
    return `<pre><code class="hljs language-${validLanguage}">${highlightedCode}</code></pre>`
  } catch (e) {
    // 如果高亮失败，返回转义后的纯文本
    const escapedText = text.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
    return `<pre><code class="hljs language-plaintext">${escapedText}</code></pre>`
  }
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
const aiThinking = ref(false)
const thinkingText = ref('AI正在思考中')
const markdownContent = ref<HTMLElement[]>([])
const streamingMarkdownContent = ref<HTMLElement>()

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
      
      // 为历史消息中的代码块添加复制按钮
      nextTick(() => {
        addCopyButtonToCodeBlocks()
      })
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
  aiThinking.value = true
  thinkingText.value = 'AI正在思考中'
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
          
          // 流式输出结束后，为新添加的代码块添加复制按钮
          nextTick(() => {
            addCopyButtonToCodeBlocks()
          })
        }
        codeGenerationCompleted.value = true

        // 设置预览URL
        if (appInfo.value?.codeGenType && appInfo.value?.id) {
          const baseUrl = `${PREVIEW_BASE_URL}/static/${appInfo.value.codeGenType}_${appInfo.value.id}/`
          if(appInfo.value.codeGenType === CodeGenType.VUE_PROJECT){
            previewUrl.value = `${baseUrl}dist/index.html`
            
            // Vue项目需要等待后端构建完成，自动轮询刷新
            autoRefreshForVueProject()
          } else {
            previewUrl.value = `${baseUrl}`
          }
        }

        aiThinking.value = false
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
              // 首次收到内容，关闭思考状态
              if (aiThinking.value) {
                aiThinking.value = false
              }
              appendStreamContent(json.d)
            }
          } catch (e) {
            // 如果不是 JSON，直接使用原始数据
            if (data && data !== '[DONE]') {
              // 首次收到内容，关闭思考状态
              if (aiThinking.value) {
                aiThinking.value = false
              }
              appendStreamContent(data)
            }
          }
        }
      }
      
      // 如果有业务错误，提前结束
      if (hasBusinessError) {
        // 清理状态
        aiThinking.value = false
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
    aiThinking.value = false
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

// Vue项目自动刷新（等待后端构建完成）
const autoRefreshForVueProject = () => {
  let refreshCount = 0
  const maxRefreshTimes = 6 // 最多刷新6次
  
  message.info('正在构建Vue项目，即将自动刷新预览...')
  
  // 定时刷新函数
  const refreshTimer = () => {
    refreshCount++
    console.log(`Vue项目自动刷新 - 第${refreshCount}次`)
    
    // 静默刷新（不显示成功消息）
    if (previewUrl.value) {
      try {
        // 移除原有的时间戳参数（如果存在）
        let baseUrl = previewUrl.value.split('?')[0].split('#')[0]
        const timestamp = Date.now()
        
        // 添加新的时间戳参数强制刷新
        const newUrl = `${baseUrl}?t=${timestamp}`
        previewUrl.value = newUrl
        
        console.log('自动刷新预览URL:', newUrl)
      } catch (error) {
        console.error('自动刷新预览失败:', error)
      }
    }
    
    // 如果还没达到最大次数，继续刷新
    if (refreshCount < maxRefreshTimes) {
      setTimeout(refreshTimer, 3000) // 每3秒刷新一次
    } else {
      message.success('Vue项目预览已就绪')
    }
  }
  
  // 5秒后开始第一次刷新（给后端构建一些时间）
  setTimeout(refreshTimer, 5000)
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
  
  // 为代码块添加复制按钮
  addCopyButtonToCodeBlocks()
  
  // 开始观察 DOM 变化
  observeMarkdownContent()
})

// 复制代码到剪贴板
const copyCode = (code: string) => {
  navigator.clipboard.writeText(code).then(() => {
    message.success('代码已复制到剪贴板')
  }).catch(() => {
    message.error('复制失败，请手动复制')
  })
}

// 语言名称映射表（用于显示）
const languageDisplayNames: Record<string, string> = {
  'javascript': 'JavaScript',
  'typescript': 'TypeScript',
  'python': 'Python',
  'java': 'Java',
  'cpp': 'C++',
  'c': 'C',
  'csharp': 'C#',
  'php': 'PHP',
  'ruby': 'Ruby',
  'go': 'Go',
  'rust': 'Rust',
  'swift': 'Swift',
  'kotlin': 'Kotlin',
  'xml': 'HTML',
  'html': 'HTML',
  'css': 'CSS',
  'scss': 'SCSS',
  'less': 'LESS',
  'json': 'JSON',
  'yaml': 'YAML',
  'markdown': 'Markdown',
  'sql': 'SQL',
  'bash': 'Bash',
  'shell': 'Shell',
  'powershell': 'PowerShell',
  'dockerfile': 'Dockerfile',
  'vue': 'Vue',
  'react': 'React',
  'plaintext': 'Text',
}

// 为代码块添加复制按钮
const addCopyButtonToCodeBlocks = () => {
  nextTick(() => {
    // 处理历史消息中的代码块
    const allCodeBlocks = document.querySelectorAll('.markdown-content pre')
    allCodeBlocks.forEach((pre) => {
      // 如果已经添加过复制按钮，跳过
      if (pre.querySelector('.code-block-header')) return
      
      const codeElement = pre.querySelector('code')
      if (!codeElement) return
      
      // 获取语言类型
      let language = 'plaintext'
      const classNames = codeElement.className.split(' ')
      for (const className of classNames) {
        if (className.startsWith('language-')) {
          language = className.replace('language-', '')
          break
        } else if (className.startsWith('hljs-')) {
          // 某些情况下可能只有 hljs- 前缀
          continue
        } else if (className === 'hljs') {
          // 只有 hljs 类，尝试从其他类中找
          continue
        }
      }
      
      // 如果还是没找到语言，尝试从 hljs 检测结果中获取
      if (language === 'plaintext') {
        // 检查是否有其他语言相关的类
        for (const className of classNames) {
          if (className !== 'hljs' && !className.startsWith('hljs-')) {
            language = className
            break
          }
        }
      }
      
      // 获取友好的语言显示名称
      const displayLanguage = languageDisplayNames[language.toLowerCase()] || language.toUpperCase()
      
      // 创建头部容器
      const header = document.createElement('div')
      header.className = 'code-block-header'
      
      // 创建语言标签
      const langTag = document.createElement('span')
      langTag.className = 'code-language'
      langTag.textContent = displayLanguage
      
      // 创建复制按钮
      const copyBtn = document.createElement('button')
      copyBtn.className = 'code-copy-btn'
      copyBtn.innerHTML = `
        <svg viewBox="0 0 24 24" width="14" height="14" stroke="currentColor" stroke-width="2" fill="none">
          <rect x="9" y="9" width="13" height="13" rx="2" ry="2"></rect>
          <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path>
        </svg>
        <span>复制</span>
      `
      copyBtn.onclick = (e) => {
        e.stopPropagation()
        const code = codeElement.textContent || ''
        copyCode(code)
        copyBtn.classList.add('copied')
        copyBtn.innerHTML = `
          <svg viewBox="0 0 24 24" width="14" height="14" stroke="currentColor" stroke-width="2" fill="none">
            <polyline points="20 6 9 17 4 12"></polyline>
          </svg>
          <span>已复制</span>
        `
        setTimeout(() => {
          copyBtn.classList.remove('copied')
          copyBtn.innerHTML = `
            <svg viewBox="0 0 24 24" width="14" height="14" stroke="currentColor" stroke-width="2" fill="none">
              <rect x="9" y="9" width="13" height="13" rx="2" ry="2"></rect>
              <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path>
            </svg>
            <span>复制</span>
          `
        }, 2000)
      }
      
      header.appendChild(langTag)
      header.appendChild(copyBtn)
      pre.insertBefore(header, codeElement)
      pre.classList.add('code-block-enhanced')
    })
  })
}

// 监听消息变化，为新的代码块添加复制按钮
const observeMarkdownContent = () => {
  // 使用 watch 监听消息变化
  const observer = new MutationObserver(() => {
    addCopyButtonToCodeBlocks()
  })
  
  // 观察消息容器的变化
  if (messagesContainer.value) {
    observer.observe(messagesContainer.value, {
      childList: true,
      subtree: true,
    })
  }
}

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
  scroll-behavior: smooth;
}

/* 美化消息区域滚动条 */
.messages-area::-webkit-scrollbar {
  width: 8px;
}

.messages-area::-webkit-scrollbar-track {
  background: #f5f5f5;
  border-radius: 4px;
}

.messages-area::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px;
  transition: all 0.3s ease;
}

.messages-area::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  box-shadow: 0 0 8px rgba(102, 126, 234, 0.5);
}

.load-more-section {
  text-align: center;
  padding: 8px 0;
  margin-bottom: 8px;
}

.message-item {
  display: flex;
  gap: 12px;
  animation: messageSlideIn 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  opacity: 0;
  animation-fill-mode: forwards;
}

@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.user-message {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
  animation: avatarScale 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.message-avatar :deep(.ant-avatar) {
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message-avatar :deep(.ant-avatar:hover) {
  transform: scale(1.1) rotate(5deg);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

@keyframes avatarScale {
  from {
    opacity: 0;
    transform: scale(0);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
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
  border-radius: 12px;
  word-break: break-word;
  transition: all 0.3s ease;
  position: relative;
}

.message-bubble:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.user-message .message-bubble {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(24, 144, 255, 0.3);
}

.user-message .message-bubble:hover {
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.4);
}

.ai-message .message-bubble {
  background: linear-gradient(135deg, #f8f9ff 0%, #f0f0f5 100%);
  color: #262626;
  border: 1px solid rgba(102, 126, 234, 0.1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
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
  animation: fadeIn 0.3s ease-in;
  position: relative;
}

.markdown-content.streaming::after {
  content: '';
  position: absolute;
  bottom: 0;
  right: 0;
  width: 3px;
  height: 1em;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  animation: streamingBlink 1s infinite;
}

@keyframes fadeIn {
  from {
    opacity: 0.8;
  }
  to {
    opacity: 1;
  }
}

@keyframes streamingBlink {
  0%, 49% {
    opacity: 1;
  }
  50%, 100% {
    opacity: 0;
  }
}

/* 流式输出光标 */
.streaming-cursor {
  display: inline-block;
  width: 3px;
  height: 1.2em;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  margin-left: 4px;
  animation: cursorBlink 1s infinite, cursorPulse 2s ease-in-out infinite;
  vertical-align: text-bottom;
  border-radius: 2px;
  box-shadow: 0 0 8px rgba(102, 126, 234, 0.5);
}

@keyframes cursorBlink {
  0%, 49% {
    opacity: 1;
  }
  50%, 100% {
    opacity: 0.3;
  }
}

@keyframes cursorPulse {
  0%, 100% {
    transform: scaleY(1);
  }
  50% {
    transform: scaleY(0.8);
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
  border-radius: 8px;
  padding: 0;
  margin: 12px 0;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.markdown-content :deep(pre:hover) {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #d0d7de;
}

/* 增强的代码块 */
.markdown-content :deep(pre.code-block-enhanced) {
  background: #f0f4f8;
  border-color: #d0dae5;
}

/* 代码块头部 */
.markdown-content :deep(.code-block-header) {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

/* 语言标签 */
.markdown-content :deep(.code-language) {
  font-size: 12px;
  font-weight: 600;
  color: #ffffff;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
}

/* 复制按钮 */
.markdown-content :deep(.code-copy-btn) {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.25);
  border-radius: 6px;
  color: #ffffff;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  backdrop-filter: blur(10px);
}

.markdown-content :deep(.code-copy-btn:hover) {
  background: rgba(255, 255, 255, 0.25);
  border-color: rgba(255, 255, 255, 0.4);
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.markdown-content :deep(.code-copy-btn:active) {
  transform: translateY(0);
}

.markdown-content :deep(.code-copy-btn.copied) {
  background: rgba(82, 196, 26, 0.3);
  border-color: rgba(82, 196, 26, 0.5);
}

.markdown-content :deep(.code-copy-btn svg) {
  flex-shrink: 0;
}

.markdown-content :deep(pre code) {
  background: transparent;
  padding: 16px;
  border-radius: 0;
  font-size: 14px;
  line-height: 1.6;
  display: block;
  overflow-x: auto;
  color: #24292f;
}

/* 确保 highlight.js 的样式能正确应用 */
.markdown-content :deep(pre code.hljs) {
  display: block;
  overflow-x: auto;
  padding: 16px;
  background: transparent !important;
}

/* 优化语法高亮颜色以适配浅色背景 */
.markdown-content :deep(pre code .hljs-keyword) {
  color: #d73a49;
  font-weight: 600;
}

.markdown-content :deep(pre code .hljs-string) {
  color: #032f62;
}

.markdown-content :deep(pre code .hljs-comment) {
  color: #6a737d;
  font-style: italic;
}

.markdown-content :deep(pre code .hljs-function) {
  color: #6f42c1;
}

.markdown-content :deep(pre code .hljs-number) {
  color: #005cc5;
}

.markdown-content :deep(pre code .hljs-title) {
  color: #6f42c1;
  font-weight: 600;
}

.markdown-content :deep(pre code .hljs-variable) {
  color: #e36209;
}

.markdown-content :deep(pre code .hljs-tag) {
  color: #22863a;
}

.markdown-content :deep(pre code .hljs-attr) {
  color: #6f42c1;
}

.markdown-content :deep(pre code .hljs-name) {
  color: #22863a;
  font-weight: 600;
}

.markdown-content :deep(pre code .hljs-built_in) {
  color: #005cc5;
}

.markdown-content :deep(pre code .hljs-literal) {
  color: #005cc5;
}

.markdown-content :deep(pre code .hljs-params) {
  color: #24292f;
}

.markdown-content :deep(pre code .hljs-meta) {
  color: #005cc5;
}

.markdown-content :deep(pre code .hljs-selector-tag),
.markdown-content :deep(pre code .hljs-selector-class),
.markdown-content :deep(pre code .hljs-selector-id) {
  color: #6f42c1;
}

/* 确保plaintext代码块也有正确的样式 */
.markdown-content :deep(pre code.language-plaintext) {
  color: #24292f !important;
}

/* 自定义代码块滚动条 */
.markdown-content :deep(pre code::-webkit-scrollbar) {
  height: 8px;
}

.markdown-content :deep(pre code::-webkit-scrollbar-thumb) {
  background: rgba(102, 126, 234, 0.3);
  border-radius: 4px;
}

.markdown-content :deep(pre code::-webkit-scrollbar-thumb:hover) {
  background: rgba(102, 126, 234, 0.5);
}

.markdown-content :deep(pre code::-webkit-scrollbar-track) {
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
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
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.markdown-content :deep(th),
.markdown-content :deep(td) {
  border: 1px solid #e8e8e8;
  padding: 10px 14px;
  text-align: left;
  transition: background 0.2s ease;
}

.markdown-content :deep(tbody tr:hover) {
  background: #f8f9ff;
}

.markdown-content :deep(th) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

/* 引用块 */
.markdown-content :deep(blockquote) {
  border-left: 4px solid transparent;
  border-image: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-image-slice: 1;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  padding: 14px 18px;
  margin: 12px 0;
  color: #595959;
  border-radius: 0 8px 8px 0;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04);
  position: relative;
  transition: all 0.3s ease;
}

.markdown-content :deep(blockquote:hover) {
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.markdown-content :deep(blockquote::before) {
  content: '"';
  position: absolute;
  left: 12px;
  top: 8px;
  font-size: 32px;
  font-weight: bold;
  color: rgba(102, 126, 234, 0.2);
  line-height: 1;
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

/* AI思考状态指示器 */
.thinking-indicator {
  padding: 16px 20px;
  background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
  border-radius: 12px;
  border: 1px solid rgba(102, 126, 234, 0.2);
  backdrop-filter: blur(10px);
  animation: thinkingPulse 2s ease-in-out infinite;
}

@keyframes thinkingPulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(102, 126, 234, 0.4);
  }
  50% {
    box-shadow: 0 0 0 8px rgba(102, 126, 234, 0);
  }
}

.thinking-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.sparkle-icon {
  width: 20px;
  height: 20px;
  color: #667eea;
  animation: sparkleRotate 3s linear infinite, sparkleScale 1.5s ease-in-out infinite;
  filter: drop-shadow(0 2px 4px rgba(102, 126, 234, 0.3));
}

.sparkle-icon svg {
  width: 100%;
  height: 100%;
}

@keyframes sparkleRotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes sparkleScale {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.2);
  }
}

.thinking-text {
  font-size: 14px;
  font-weight: 500;
  color: #667eea;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.thinking-dots {
  display: flex;
  gap: 4px;
  align-items: center;
}

.thinking-dots span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  animation: thinkingBounce 1.4s infinite ease-in-out both;
}

.thinking-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.thinking-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

.thinking-dots span:nth-child(3) {
  animation-delay: 0s;
}

@keyframes thinkingBounce {
  0%, 80%, 100% {
    transform: scale(0.6);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 输入区 */
.input-area {
  padding: 20px 24px;
  border-top: none;
  background: linear-gradient(to bottom, #f5f7fa 0%, #ffffff 100%);
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.02);
}

.message-input-wrapper {
  display: flex;
  gap: 16px;
  align-items: flex-end;
}

.message-input-container {
  flex: 1;
  background: rgba(255, 255, 255, 0.98);
  border-radius: 20px;
  padding: 16px 20px;
  box-shadow: 0 4px 16px rgba(99, 102, 241, 0.08),
              0 1px 4px rgba(0, 0, 0, 0.04);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.message-input-container::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 20px;
  padding: 1.5px;
  background: linear-gradient(135deg, 
    rgba(102, 126, 234, 0.25), 
    rgba(118, 75, 162, 0.25), 
    rgba(240, 147, 251, 0.25));
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  opacity: 0;
  transition: opacity 0.4s;
}

.message-input-container:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(99, 102, 241, 0.15),
              0 2px 8px rgba(0, 0, 0, 0.06);
  border-color: rgba(255, 255, 255, 1);
}

.message-input-container:hover::before {
  opacity: 1;
}

.message-textarea {
  border: none !important;
  box-shadow: none !important;
  background: transparent !important;
  outline: none !important;
  padding: 0;
  resize: none;
}

.message-textarea:focus,
.message-textarea:hover {
  border: none !important;
  box-shadow: none !important;
  outline: none !important;
}

.message-textarea::placeholder {
  color: #a0a5b8;
}

.send-rocket-button {
  flex-shrink: 0;
  height: 52px;
  width: 52px;
  min-width: 52px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  padding: 0;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: 2px solid rgba(255, 255, 255, 0.9);
  position: relative;
  overflow: hidden;
  animation: sendRocketPulse 2s ease-in-out infinite;
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.35),
              0 3px 10px rgba(0, 0, 0, 0.1);
  margin-bottom: 4px;
}

.send-rocket-button::before {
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

.send-rocket-button::after {
  content: '';
  position: absolute;
  inset: -2px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  z-index: -1;
  opacity: 0;
  transition: opacity 0.3s;
}

@keyframes sendRocketPulse {
  0%, 100% {
    box-shadow: 0 6px 20px rgba(102, 126, 234, 0.35),
                0 3px 10px rgba(0, 0, 0, 0.1),
                0 0 0 0 rgba(102, 126, 234, 0.4);
  }
  50% {
    box-shadow: 0 8px 24px rgba(102, 126, 234, 0.45),
                0 4px 12px rgba(0, 0, 0, 0.15),
                0 0 0 8px rgba(102, 126, 234, 0);
  }
}

@keyframes sendRocketShake {
  0%, 100% { transform: scale(1.15) rotate(-6deg); }
  25% { transform: scale(1.2) rotate(-10deg) translateY(-2px); }
  50% { transform: scale(1.15) rotate(-4deg) translateY(-4px); }
  75% { transform: scale(1.2) rotate(-10deg) translateY(-2px); }
}

.send-rocket-button:hover:not(:disabled) {
  animation: sendRocketShake 0.5s ease-in-out infinite;
  background: linear-gradient(135deg, #764ba2 0%, #f093fb 100%);
  border-color: rgba(255, 255, 255, 1);
  box-shadow: 0 10px 28px rgba(102, 126, 234, 0.5),
              0 5px 16px rgba(240, 147, 251, 0.35),
              0 0 0 3px rgba(255, 255, 255, 0.25);
}

.send-rocket-button:hover:not(:disabled)::before {
  transform: translate(-50%, -50%) scale(2);
  opacity: 0;
}

.send-rocket-button:hover:not(:disabled)::after {
  opacity: 1;
}

.send-rocket-button:active:not(:disabled) {
  transform: scale(1.05) rotate(-12deg) translateY(-6px);
  animation: none;
  box-shadow: 0 12px 32px rgba(102, 126, 234, 0.5),
              0 6px 20px rgba(240, 147, 251, 0.3);
}

.send-rocket-button:disabled {
  opacity: 0.5;
  animation: none;
  cursor: not-allowed;
}

.send-rocket-button :deep(.anticon) {
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
  animation: sendRocketFloat 3s ease-in-out infinite;
}

@keyframes sendRocketFloat {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-2px) rotate(-2deg); }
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
    padding: 16px;
  }

  .message-input-wrapper {
    gap: 12px;
  }

  .message-input-container {
    padding: 14px 18px;
  }

  .send-rocket-button {
    height: 48px;
    width: 48px;
    min-width: 48px;
    font-size: 20px;
  }

  .message-bubble {
    max-width: 85%;
  }
}
</style>

