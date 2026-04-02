<template>
  <div style="height: 100vh; display: flex; justify-content: center; align-items: center; background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);">
    <div style="width: 400px; padding: 30px; background: white; border-radius: 8px; box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);">
      <h2 style="text-align: center; margin-bottom: 20px; color: #1e3c72;">注册账号</h2>
      <form @submit.prevent="register">
        <div style="margin-bottom: 15px;">
          <label style="display: block; margin-bottom: 5px; font-weight: bold;">用户名</label>
          <input type="text" v-model="username" style="width: 100%; padding: 10px; border: 1px solid #dcdfe6; border-radius: 4px;" placeholder="请输入用户名">
        </div>
        <div style="margin-bottom: 15px;">
          <label style="display: block; margin-bottom: 5px; font-weight: bold;">密码</label>
          <input type="password" v-model="password" style="width: 100%; padding: 10px; border: 1px solid #dcdfe6; border-radius: 4px;" placeholder="请输入密码">
        </div>
        <div style="margin-bottom: 15px;">
          <label style="display: block; margin-bottom: 5px; font-weight: bold;">确认密码</label>
          <input type="password" v-model="confirmPassword" style="width: 100%; padding: 10px; border: 1px solid #dcdfe6; border-radius: 4px;" placeholder="请确认密码">
        </div>
        <div style="display: flex; justify-content: space-between;">
          <button type="submit" style="padding: 10px 20px; background: #409eff; color: white; border: none; border-radius: 4px; cursor: pointer;">注册</button>
          <button type="button" @click="goToLogin" style="padding: 10px 20px; background: #606266; color: white; border: none; border-radius: 4px; cursor: pointer;">返回登录</button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

export default {
  name: 'RegisterNew',
  setup() {
    const router = useRouter()
    const username = ref('')
    const password = ref('')
    const confirmPassword = ref('')

    const register = async () => {
      if (password.value !== confirmPassword.value) {
        alert('两次输入的密码不一致')
        return
      }

      try {
        const response = await axios.post('/auth/register', {
          username: username.value,
          password: password.value
        })
        if (response.data.code === 200) {
          alert('注册成功，请登录')
          router.push('/login')
        } else {
          alert(response.data.message)
        }
      } catch (error) {
        alert('注册失败，请检查网络连接')
      }
    }

    const goToLogin = () => {
      router.push('/login')
    }

    return {
      username,
      password,
      confirmPassword,
      register,
      goToLogin
    }
  }
}
</script>