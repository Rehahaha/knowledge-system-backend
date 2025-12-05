<template>
  <div class="dashboard-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <h2>我的知识库</h2>
      </div>
      <div class="header-right">
        <el-button
            size="small"
            @click="debugUserInfo"
            type="info"
            style="margin-right: 10px"
        >
          调试
        </el-button>

        <span class="welcome">欢迎，{{ currentUsername }}</span>

        <el-button type="primary" @click="showCreateDialog = true">
          <el-icon><Plus></Plus></el-icon>
          新建知识库
        </el-button>
        <el-button @click="handleLogout">退出</el-button>
      </div>
    </el-header>

    <!-- 主要内容 -->
    <el-main>
      <!-- 知识库网格 -->
      <div v-if="loading" class="loading">
        <el-icon class="is-loading"><Loading></Loading></el-icon>
        加载中...
      </div>

      <div v-else-if="repositories.length === 0" class="empty-state">
        <el-icon :size="60"><FolderOpened></FolderOpened></el-icon>
        <h3>还没有知识库</h3>
        <p>创建一个知识库来整理你的知识吧</p>
        <el-button type="primary" @click="showCreateDialog = true">
          创建第一个知识库
        </el-button>
      </div>

      <div v-else class="repository-grid">
        <el-card
            v-for="repo in repositories"
            :key="repo.id"
            class="repository-card"
            @click="openRepository(repo)"
        >
          <template #header>
            <div class="card-header">
              <el-icon><Folder></Folder></el-icon>
              <span class="repo-name">{{ repo.name }}</span>
              <el-tag v-if="repo.isPublic" size="small" type="success">公开</el-tag>
              <el-tag v-else size="small" type="info">私有</el-tag>
            </div>
          </template>

          <div class="repo-description">
            {{ repo.description || '暂无描述' }}
          </div>

          <div class="repo-footer">
            <span class="create-time">
              {{ formatDate(repo.createTime) }}
            </span>
            <el-button-group>
              <el-button size="small" @click.stop="editRepository(repo)">编辑</el-button>
              <el-button size="small" type="danger" @click.stop="deleteRepository(repo.id)">
                删除
              </el-button>
            </el-button-group>
          </div>
        </el-card>
      </div>
    </el-main>

    <!-- 创建知识库对话框 -->
    <el-dialog v-model="showCreateDialog" title="新建知识库" width="500px">
      <el-form :model="newRepository" label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="newRepository.name" placeholder="请输入知识库名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
              v-model="newRepository.description"
              type="textarea"
              :rows="3"
              placeholder="请输入知识库描述"
          />
        </el-form-item>
        <el-form-item label="公开">
          <el-switch v-model="newRepository.isPublic" />
          <span class="switch-label">{{ newRepository.isPublic ? '公开' : '私有' }}</span>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCreateDialog = false">取消</el-button>
          <el-button type="primary" @click="createRepository" :loading="creating">
            创建
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, Folder, FolderOpened, Loading
} from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const userStore = useUserStore()

// 计算属性
const currentUsername = computed(() => {
  // 尝试多种方式获取用户名
  if (userStore.username) {
    return userStore.username
  }

  // 直接从store的userInfo获取
  if (userStore.userInfo?.username) {
    return userStore.userInfo.username
  }

  // 从localStorage直接获取
  try {
    const userInfoStr = localStorage.getItem('userInfo')
    if (userInfoStr) {
      const user = JSON.parse(userInfoStr)
      return user.username || '用户'
    }
  } catch (error) {
    console.error('解析用户信息失败:', error)
  }

  return '用户'
})

const currentUserId = computed(() => {
  // 尝试多种方式获取用户ID
  if (userStore.userId) {
    return userStore.userId
  }

  if (userStore.userInfo?.id) {
    return userStore.userInfo.id
  }

  try {
    const userInfoStr = localStorage.getItem('userInfo')
    if (userInfoStr) {
      const user = JSON.parse(userInfoStr)
      return user.id || null
    }
  } catch (error) {
    console.error('解析用户ID失败:', error)
  }

  return null
})

// 状态
const repositories = ref([])
const loading = ref(true)
const showCreateDialog = ref(false)
const creating = ref(false)

const newRepository = ref({
  name: '',
  description: '',
  isPublic: false,
  userId: null
})

// 调试函数
const debugUserInfo = () => {
  console.log('=== 用户信息调试 ===')
  console.log('1. localStorage数据:')
  console.log('   accessToken:', localStorage.getItem('accessToken'))
  console.log('   refreshToken:', localStorage.getItem('refreshToken'))
  console.log('   userInfo:', localStorage.getItem('userInfo'))

  console.log('2. Pinia Store状态:')
  console.log('   username:', userStore.username)
  console.log('   userId:', userStore.userId)
  console.log('   userInfo:', userStore.userInfo)
  console.log('   token:', userStore.token)
  console.log('   isLoggedIn:', userStore.isLoggedIn)

  console.log('3. 计算属性:')
  console.log('   currentUsername:', currentUsername.value)
  console.log('   currentUserId:', currentUserId.value)

  console.log('4. localStorage所有内容:')
  for (let i = 0; i < localStorage.length; i++) {
    const key = localStorage.key(i)
    console.log(`     ${key}:`, localStorage.getItem(key))
  }
  console.log('========================')
}

// 初始化用户信息
const initUserFromStorage = () => {
  console.log('从localStorage初始化用户信息')

  // 从localStorage获取token
  const token = localStorage.getItem('accessToken')
  if (token) {
    userStore.token = token
    console.log('设置token:', token)
  }

  // 从localStorage获取用户信息
  const userInfoStr = localStorage.getItem('userInfo')
  if (userInfoStr) {
    try {
      const userData = JSON.parse(userInfoStr)
      userStore.userInfo = userData
      console.log('设置用户信息:', userData)
    } catch (error) {
      console.error('解析用户信息失败:', error)
    }
  }
}

// 生命周期
onMounted(() => {
  console.log('Dashboard组件挂载')

  // 初始化用户信息
  initUserFromStorage()

  // 设置用户ID到表单
  newRepository.value.userId = currentUserId.value

  console.log('初始化完成:', {
    username: currentUsername.value,
    userId: currentUserId.value,
    newRepoUserId: newRepository.value.userId
  })

  // 检查登录状态
  if (!userStore.isLoggedIn && !localStorage.getItem('accessToken')) {
    console.log('未检测到登录状态，跳转到登录页')
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  // 获取知识库
  fetchRepositories()
})

// 方法
const fetchRepositories = async () => {
  loading.value = true

  try {
    // 获取用户ID
    const userId = currentUserId.value

    if (!userId) {
      console.error('用户ID为空，无法获取知识库')
      ElMessage.warning('用户信息不完整，请重新登录')
      router.push('/login')
      return
    }

    console.log('获取用户知识库，用户ID:', userId)

    // 设置请求头（确保有token）
    const token = localStorage.getItem('accessToken')
    if (token) {
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
    }

    const response = await axios.get('http://localhost:8080/api/repository/my', {
      params: { userId }
    })

    console.log('知识库响应:', response.data)

    if (response.data.success) {
      repositories.value = response.data.data || []
      console.log(`获取到 ${repositories.value.length} 个知识库`)
    } else {
      ElMessage.error('加载失败：' + (response.data.message || '未知错误'))
    }
  } catch (error) {
    console.error('加载知识库错误：', error)

    if (error.response) {
      console.error('错误响应:', error.response.status, error.response.data)

      if (error.response.status === 401) {
        ElMessage.error('登录已过期，请重新登录')
        handleLogout()
      } else if (error.response.status === 404) {
        // API可能不存在，显示空状态
        repositories.value = []
        console.log('API不存在，显示空状态')
      } else {
        ElMessage.error(`服务器错误: ${error.response.status}`)
      }
    } else if (error.request) {
      console.error('请求失败:', error.request)
      ElMessage.error('无法连接到服务器，请检查网络')
    } else {
      console.error('请求配置错误:', error.message)
      ElMessage.error('请求错误: ' + error.message)
    }
  } finally {
    loading.value = false
  }
}

const createRepository = async () => {
  if (!newRepository.value.name.trim()) {
    ElMessage.warning('请输入知识库名称')
    return
  }

  creating.value = true

  try {
    // 确保用户ID是最新的
    newRepository.value.userId = currentUserId.value

    if (!newRepository.value.userId) {
      ElMessage.error('用户信息异常，请重新登录')
      router.push('/login')
      return
    }

    console.log('创建知识库参数:', newRepository.value)

    // 设置请求头
    const token = localStorage.getItem('accessToken')
    if (token) {
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
    }

    const response = await axios.post('http://localhost:8080/api/repository/create', newRepository.value)

    console.log('创建响应:', response.data)

    if (response.data.success) {
      ElMessage.success('创建成功！')
      showCreateDialog.value = false

      // 重置表单
      newRepository.value.name = ''
      newRepository.value.description = ''
      newRepository.value.isPublic = false

      // 刷新列表
      fetchRepositories()
    } else {
      ElMessage.error('创建失败：' + response.data.message)
    }
  } catch (error) {
    console.error('创建错误：', error)

    if (error.response) {
      ElMessage.error(`创建失败: ${error.response.status} - ${error.response.data?.message || '未知错误'}`)
    } else if (error.request) {
      ElMessage.error('网络错误，无法连接到服务器')
    } else {
      ElMessage.error('请求错误: ' + error.message)
    }
  } finally {
    creating.value = false
  }
}

const openRepository = (repo) => {
  console.log('打开知识库:', repo)
  // 跳转到文档列表页
  router.push(`/repository/${repo.id}/documents`)
}

const editRepository = (repo) => {
  // 稍后实现编辑功能
  ElMessage.info(`编辑功能待开发: ${repo.name}`)
}

const deleteRepository = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个知识库吗？删除后无法恢复。', '警告', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // 调用删除API
    // await axios.delete(`http://localhost:8080/api/repository/${id}`)
    ElMessage.success('删除成功（功能待实现）')
    fetchRepositories()
  } catch {
    // 用户取消删除
    console.log('用户取消删除')
  }
}

const formatDate = (dateString) => {
  if (!dateString) return ''

  try {
    const date = new Date(dateString)
    return date.toLocaleDateString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit'
    })
  } catch (error) {
    console.error('日期格式化错误:', error)
    return dateString
  }
}

const handleLogout = () => {
  console.log('用户退出登录')

  // 清除store
  userStore.clearUser()

  // 清除localStorage
  localStorage.removeItem('accessToken')
  localStorage.removeItem('refreshToken')
  localStorage.removeItem('userInfo')

  // 清除axios默认请求头
  delete axios.defaults.headers.common['Authorization']

  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.dashboard-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-left h2 {
  margin: 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.welcome {
  color: #606266;
  font-size: 14px;
  font-weight: 500;
  padding: 0 10px;
}

.repository-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  padding: 10px;
}

.repository-card {
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.repository-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  border-color: #409EFF;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 15px 20px;
}

.repo-name {
  font-weight: 600;
  font-size: 16px;
  flex: 1;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.repo-description {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0 20px 15px;
  min-height: 42px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.repo-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 15px 20px 0;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.create-time {
  font-size: 12px;
  color: #909399;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #909399;
}

.empty-state .el-icon {
  color: #c0c4cc;
  margin-bottom: 20px;
  opacity: 0.5;
}

.empty-state h3 {
  margin: 10px 0;
  color: #606266;
  font-size: 18px;
  font-weight: 500;
}

.empty-state p {
  margin: 5px 0 25px;
  color: #909399;
  font-size: 14px;
}

.loading {
  text-align: center;
  padding: 60px;
  color: #909399;
}

.loading .el-icon {
  margin-right: 10px;
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.switch-label {
  margin-left: 10px;
  font-size: 14px;
  color: #606266;
}

.el-main {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}

.el-card {
  border-radius: 8px;
}

.el-card :deep(.el-card__header) {
  padding: 0;
  border-bottom: 1px solid #f0f0f0;
}
</style>