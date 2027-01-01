import { useLoginUserStore } from './stores/LoginUser.ts'
import { message } from 'ant-design-vue'
import router from '@/router'

// 是否为首次获取登录用户
let firstFetchLoginUser = true

/**
 * 全局权限校验
 */
router.beforeEach(async (to, from, next) => {
  const loginUserStore = useLoginUserStore()
  let loginUser = loginUserStore.loginUser
  
  // 确保页面刷新，首次加载时，能够等后端返回用户信息后再校验权限
  if (firstFetchLoginUser) {
    try {
      await loginUserStore.fetchLoginUser()
    } catch (error) {
      console.error('获取登录用户失败', error)
    }
    loginUser = loginUserStore.loginUser
    firstFetchLoginUser = false
  }
  
  const toUrl = to.fullPath
  
  // 编辑个人资料必须已登录
  if (to.path === '/user/edit') {
    if (!loginUser || !loginUser.id) {
      message.warning('请先登录')
      next(`/user/login?redirect=${to.fullPath}`)
      return
    }
  }

  // 只有访问管理员页面时才需要登录且需要管理员权限
  if (toUrl.startsWith('/admin')) {
    if (!loginUser || !loginUser.id || loginUser.userRole !== 'admin') {
      message.error('没有权限，请先登录管理员账号')
      next(`/user/login?redirect=${to.fullPath}`)
      return
    }
  }
  
  // 其他页面允许未登录用户访问
  next()
})
