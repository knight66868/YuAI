import { ref } from 'vue'
import { defineStore } from 'pinia'
import { getLoginUser } from '@/api/userController'

/**
 * 用户登入信息
 */
export const useLoginUserStore = defineStore('loginUser', () => {
  //默认值
  const loginUser = ref<API.LoginUserVO>({
    userName: '未登入',
  })

  async function fetchLoginUser() {
    const res = await getLoginUser()
    if (res.data.code === 200 && res.data.data) {
      loginUser.value = res.data.data
    }
  }
  function setLoginUser(newLoginUser: any) {
    loginUser.value = newLoginUser
  }


  return { loginUser, fetchLoginUser, setLoginUser }
})
