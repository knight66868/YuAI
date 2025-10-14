/**
 * 代码生成类型常量和映射
 */

// 生成类型枚举
export enum CodeGenType {
  HTML = 'html',
  MULTI_FILE = 'multi_file',
  FILES = 'files', // 兼容旧数据
  VUE_PROJECT = 'vue_project',
}

// 生成类型配置
interface CodeGenTypeConfig {
  text: string
  color: string
}

// 生成类型映射表
export const CODE_GEN_TYPE_MAP: Record<string, CodeGenTypeConfig> = {
  [CodeGenType.HTML]: {
    text: '原生HTML模式',
    color: 'blue',
  },
  [CodeGenType.MULTI_FILE]: {
    text: '原生多文件模式',
    color: 'green',
  },
  [CodeGenType.FILES]: {
    text: '原生多文件模式',
    color: 'green',
  },
  [CodeGenType.VUE_PROJECT]: {
    text: 'Vue项目模式',
    color: 'orange',
  },
}

// 获取生成类型的文本
export const getCodeGenTypeText = (type?: string): string => {
  if (!type) return '未知'
  return CODE_GEN_TYPE_MAP[type]?.text || type
}

// 获取生成类型的颜色
export const getCodeGenTypeColor = (type?: string): string => {
  if (!type) return 'default'
  return CODE_GEN_TYPE_MAP[type]?.color || 'default'
}

// 生成类型选项（用于下拉框）
export const CODE_GEN_TYPE_OPTIONS = [
  { value: CodeGenType.HTML, label: '原生HTML模式' },
  { value: CodeGenType.MULTI_FILE, label: '原生多文件模式' },
  { value: CodeGenType.VUE_PROJECT, label: 'Vue项目模式' },
]

