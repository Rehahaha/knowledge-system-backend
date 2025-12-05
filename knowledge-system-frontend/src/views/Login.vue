<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="card-header">
          <h2>登录知识管理系统</h2>
          <p class="subtitle">管理你的知识，让学习更有条理</p>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" @submit.prevent="handleLogin">
        <el-form-item prop="username">
          <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
              clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              size="large"
              @click="handleLogin"
              :loading="loading"
              class="login-btn"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="footer-links">
        <el-link type="primary" @click="goToRegister">还没有账号？立即注册</el-link>
        <el-link type="info" @click="goToForgotPassword" class="forgot-link">忘记密码？</el-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import axios from 'axios'
import { useUserStore } from '@/stores/user' // 我们将创建这个状态管理

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

// Login.vue中的handleLogin方法
const handleLogin = async () => {
  await formRef.value.validate()

  loading.value = true
  try {
    const response = await axios.post('http://localhost:8080/api/user/login', {
      username: form.username,
      password: form.password
    })

    console.log('登录响应:', response.data)

    if (response.data.success) {
      const userData = response.data.data
      console.log('用户数据:', userData)

      // 保存到Pinia store
      userStore.setUser(userData.user)  // 保存用户信息
      userStore.setToken(userData.accessToken)  // 保存token

      // 保存刷新token
      localStorage.setItem('refreshToken', userData.refreshToken)

      // 验证保存结果
      console.log('保存后检查:')
      console.log('localStorage accessToken:', localStorage.getItem('accessToken'))
      console.log('localStorage userInfo:', localStorage.getItem('userInfo'))
      console.log('store username:', userStore.username)
      console.log('store userId:', userStore.userId)

      ElMessage.success('登录成功！')

      // 跳转前稍等片刻
      setTimeout(() => {
        router.push('/dashboard')
      }, 300)
    } else {
      ElMessage.error('登录失败：' + response.data.message)
    }
  } catch (error) {
    console.error('登录错误：', error)
    ElMessage.error('网络错误')
  } finally {
    loading.value = false
  }
}

const goToRegister = () => {
  router.push('/register')
}

const goToForgotPassword = () => {
  ElMessage.info('忘记密码功能待开发')
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-card {
  width: 100%;
  max-width: 420px;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.card-header {
  text-align: center;
  padding: 10px 0;
}

.card-header h2 {
  margin: 0;
  color: #2c3e50;
  font-size: 24px;
}

.card-header .subtitle {
  margin: 8px 0 0;
  color: #7f8c8d;
  font-size: 14px;
}

.login-btn {
  width: 100%;
  margin-top: 10px;
  font-weight: bold;
  letter-spacing: 2px;
}

.footer-links {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.forgot-link {
  font-size: 13px;
}
</style>