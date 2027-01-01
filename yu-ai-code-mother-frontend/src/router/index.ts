import { createRouter, createWebHistory } from 'vue-router'
import HomePage from '@/views/HomePage.vue'
import UserLoginPage from '@/views/user/UserLoginPage.vue'
import UserRegisterPage from '@/views/user/UserRegisterPage.vue'
import UserEditPage from '@/views/user/UserEditPage.vue'
import UserManagePage from '@/views/admin/UserManagePage.vue'
import AppChatPage from '@/views/app/AppChatPage.vue'
import AppUpdatePage from '@/views/app/AppUpdatePage.vue'
import AppManagePage from '@/views/admin/AppManagePage.vue'
import ChatHistoryManagePage from '@/views/admin/ChatHistoryManagePage.vue'
import MyAppsPage from '@/views/app/MyAppsPage.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: '主页',
      component: HomePage,
    },
    {
      path: '/user/login',
      name: '用户登录',
      component: UserLoginPage,
    },
    {
      path: '/user/register',
      name: '用户注册',
      component: UserRegisterPage,
    },
    {
      path: '/user/edit',
      name: '编辑资料',
      component: UserEditPage,
    },
    {
      path: '/admin/userManage',
      name: '用户管理',
      component: UserManagePage,
    },
    {
      path: '/admin/appManage',
      name: '应用管理',
      component: AppManagePage,
    },
    {
      path: '/admin/chatHistoryManage',
      name: '对话管理',
      component: ChatHistoryManagePage,
    },
    {
      path: '/app/chat',
      name: '应用对话',
      component: AppChatPage,
    },
    {
      path: '/app/update',
      name: '编辑应用',
      component: AppUpdatePage,
    },
    {
      path: '/app/my',
      name: '我的应用',
      component: MyAppsPage,
    },
  ],
})

export default router
