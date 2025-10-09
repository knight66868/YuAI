/**
 * 应用配置文件
 */

// API 基础地址
export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8123/api'

// 应用部署域名（已部署的应用访问地址）
export const DEPLOY_BASE_URL = import.meta.env.VITE_DEPLOY_BASE_URL || 'http://localhost'

// 应用生成预览域名（生成阶段的预览地址）
export const PREVIEW_BASE_URL = import.meta.env.VITE_PREVIEW_BASE_URL || 'http://localhost:8123/api'

// 导出默认配置
export default {
  API_BASE_URL,
  DEPLOY_BASE_URL,
  PREVIEW_BASE_URL,
}

