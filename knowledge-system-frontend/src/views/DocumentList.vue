<template>
  <div class="document-list-container">
    <!-- 顶部操作栏 -->
    <div class="action-bar">
      <div class="left-actions">
        <el-button type="primary" @click="handleCreateDocument" :icon="Plus">
          新建文档
        </el-button>
        <el-button :icon="Refresh" @click="fetchDocuments" :loading="loading">
          刷新
        </el-button>
      </div>

      <div class="right-actions">
        <el-input
            v-model="searchKeyword"
            placeholder="搜索文档标题或内容..."
            class="search-input"
            :prefix-icon="Search"
            @keyup.enter="handleSearch"
            clearable
        />

        <el-select v-model="statusFilter" placeholder="状态筛选" @change="filterDocuments">
          <el-option label="全部" :value="null" />
          <el-option label="草稿" :value="1" />
          <el-option label="已发布" :value="2" />
          <el-option label="已归档" :value="3" />
        </el-select>

        <el-button type="info" @click="goBack" :icon="ArrowLeft">
          返回知识库
        </el-button>
      </div>
    </div>

    <!-- 面包屑导航 -->
    <div class="breadcrumb">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/dashboard' }">知识库</el-breadcrumb-item>
        <el-breadcrumb-item>{{ repositoryName }}</el-breadcrumb-item>
        <el-breadcrumb-item>文档列表</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 文档列表 -->
    <div v-if="loading" class="loading-state">
      <el-icon class="loading-icon" :size="30"><Loading/></el-icon>
        <p>加载文档中...</p>
    </div>

    <div v-else-if="filteredDocuments.length === 0" class="empty-state">
      <el-icon :size="80" color="#C0C4CC"><Document /></el-icon>
        <h3>暂无文档</h3>
        <p>创建你的第一个文档，开始知识整理之旅</p>
        <el-button type="primary" @click="handleCreateDocument" :icon="Plus">
          新建文档
        </el-button>
    </div>

    <div v-else class="documents-grid">
      <el-card
          v-for="doc in filteredDocuments"
          :key="doc.id"
          class="document-card"
          @click="openDocument(doc)"
      >
        <template #header>
          <div class="document-header">
            <div class="document-title">
              <el-icon class="doc-icon"><Document /></el-icon>
                <span class="title-text">{{ doc.title }}</span>
            </div>
            <div class="document-status">
              <el-tag :type="getStatusType(doc.status)" size="small">
                {{ getStatusText(doc.status) }}
              </el-tag>
            </div>
          </div>
        </template>

        <div class="document-content">
          <div class="content-preview">
            {{ getContentPreview(doc.content) }}
          </div>

          <div v-if="doc.tags && doc.tags.length > 0" class="document-tags">
            <el-tag
                v-for="tag in doc.tags.slice(0, 3)"
                :key="tag.id"
                size="small"
                :color="tag.color"
                effect="plain"
            >
              {{ tag.name }}
            </el-tag>
            <span v-if="doc.tags.length > 3" class="more-tags">
              +{{ doc.tags.length - 3 }}
            </span>
          </div>
        </div>

        <template #footer>
          <div class="document-footer">
            <div class="document-info">
              <span class="creator">
                <el-icon><User /></el-icon>
                  {{ doc.creatorName || '匿名用户' }}
              </span>
              <span class="time">
                <el-icon><Clock/></el-icon>
                  {{ formatTime(doc.updateTime) }}
              </span>
            </div>

            <div class="document-actions">
              <el-button-group>
                <el-button
                    size="small"
                    @click.stop="editDocument(doc)"
                    :icon="Edit"
                >
                  编辑
                </el-button>
                <el-button
                    size="small"
                    type="danger"
                    @click.stop="deleteDocument(doc.id)"
                    :icon="Delete"
                >
                  删除
                </el-button>
              </el-button-group>
            </div>
          </div>
        </template>
      </el-card>
    </div>

    <!-- 分页 -->
    <div v-if="filteredDocuments.length > 0" class="pagination">
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredDocuments.length"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      />
    </div>

    <!-- 创建文档对话框 -->
    <el-dialog
        v-model="createDialogVisible"
        title="新建文档"
        width="500px"
        @close="resetNewDocument"
    >
      <el-form :model="newDocument" label-width="80px">
        <el-form-item label="文档标题" required>
          <el-input
              v-model="newDocument.title"
              placeholder="请输入文档标题"
              @keyup.enter="confirmCreateDocument"
          />
        </el-form-item>
        <el-form-item label="初始标签">
          <el-select
              v-model="newDocument.tags"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="选择或输入标签"
              style="width: 100%"
          >
            <el-option
                v-for="tag in availableTags"
                :key="tag"
                :label="tag"
                :value="tag"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="createDialogVisible = false">取消</el-button>
          <el-button
              type="primary"
              @click="confirmCreateDocument"
              :loading="creating"
          >
            创建
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Refresh,
  Search,
  ArrowLeft,
  Document,
  Loading,
  User,
  Clock,
  Edit,
  Delete
} from '@element-plus/icons-vue'
import axios from 'axios'

const route = useRoute()
const router = useRouter()

// 状态
const repositoryId = ref(route.params.repoId)
const repositoryName = ref('知识库')
const documents = ref([])
const loading = ref(false)
const creating = ref(false)

// 筛选和分页
const searchKeyword = ref('')
const statusFilter = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)

// 创建文档
const createDialogVisible = ref(false)
const newDocument = ref({
  title: '',
  tags: []
})
const availableTags = ref(['教程', '笔记', '总结', '代码', '设计', '思考'])

// 计算属性：筛选后的文档
const filteredDocuments = computed(() => {
  let result = [...documents.value]

  // 状态筛选
  if (statusFilter.value !== null) {
    result = result.filter(doc => doc.status === statusFilter.value)
  }

  // 关键字搜索
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(doc =>
        doc.title.toLowerCase().includes(keyword) ||
        (doc.content && doc.content.toLowerCase().includes(keyword))
    )
  }

  return result
})

// 计算属性：分页后的文档
const paginatedDocuments = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredDocuments.value.slice(start, end)
})

// 生命周期
onMounted(() => {
  fetchDocuments()
  fetchRepositoryInfo()
})

// 方法
const fetchDocuments = async () => {
  loading.value = true
  try {
    const response = await axios.get(`http://localhost:8080/api/document/list/${repositoryId.value}`)
    if (response.data.success) {
      documents.value = response.data.data
    } else {
      ElMessage.error('加载失败：' + response.data.message)
    }
  } catch (error) {
    console.error('加载文档错误：', error)
    ElMessage.error('网络错误')
  } finally {
    loading.value = false
  }
}

const fetchRepositoryInfo = async () => {
  try {
    // 这里应该调用获取知识库详情的API
    // 暂时使用默认名称
    repositoryName.value = `知识库 ${repositoryId.value}`
  } catch (error) {
    console.error('加载知识库信息错误：', error)
  }
}

const handleCreateDocument = () => {
  createDialogVisible.value = true
}

const confirmCreateDocument = async () => {
  if (!newDocument.value.title.trim()) {
    ElMessage.warning('请输入文档标题')
    return
  }

  creating.value = true
  try {
    const response = await axios.post('http://localhost:8080/api/document/create', {
      repoId: repositoryId.value,
      title: newDocument.value.title,
      content: '# 新文档\n\n开始编写你的内容...',
      creatorId: 1, // 应该从用户状态获取
      tags: newDocument.value.tags
    })

    if (response.data.success) {
      ElMessage.success('文档创建成功')
      createDialogVisible.value = false
      resetNewDocument()

      // 跳转到编辑页面
      router.push(`/document/${response.data.data.id}/edit`)
    } else {
      ElMessage.error('创建失败：' + response.data.message)
    }
  } catch (error) {
    console.error('创建文档错误：', error)
    ElMessage.error('网络错误')
  } finally {
    creating.value = false
  }
}

const openDocument = (doc) => {
  router.push(`/document/${doc.id}/edit`)
}

const editDocument = (doc) => {
  router.push(`/document/${doc.id}/edit`)
}

const deleteDocument = async (docId) => {
  try {
    await ElMessageBox.confirm(
        '确定要删除这个文档吗？删除后无法恢复。',
        '警告',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    const response = await axios.delete(`http://localhost:8080/api/document/delete/${docId}`)

    if (response.data.success) {
      ElMessage.success('删除成功')
      fetchDocuments() // 刷新列表
    } else {
      ElMessage.error('删除失败：' + response.data.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文档错误：', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleSearch = () => {
  currentPage.value = 1 // 搜索时回到第一页
}

const filterDocuments = () => {
  currentPage.value = 1
}

const goBack = () => {
  router.push('/dashboard')
}

const resetNewDocument = () => {
  newDocument.value = {
    title: '',
    tags: []
  }
}

const getContentPreview = (content) => {
  if (!content) return '暂无内容'

  // 移除Markdown标记
  const text = content
      .replace(/[#*`\[\]]/g, '')
      .replace(/\n+/g, ' ')
      .trim()

  return text.length > 100 ? text.substring(0, 100) + '...' : text
}

const getStatusText = (status) => {
  const statusMap = { 1: '草稿', 2: '已发布', 3: '已归档' }
  return statusMap[status] || '未知'
}

const getStatusType = (status) => {
  const typeMap = { 1: 'info', 2: 'success', 3: 'warning' }
  return typeMap[status] || 'info'
}

const formatTime = (timeString) => {
  if (!timeString) return ''

  const date = new Date(timeString)
  const now = new Date()
  const diffMs = now - date
  const diffMins = Math.floor(diffMs / 60000)
  const diffHours = Math.floor(diffMs / 3600000)
  const diffDays = Math.floor(diffMs / 86400000)

  if (diffMins < 1) return '刚刚'
  if (diffMins < 60) return `${diffMins}分钟前`
  if (diffHours < 24) return `${diffHours}小时前`
  if (diffDays < 7) return `${diffDays}天前`

  return date.toLocaleDateString()
}

const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}
</script>

<style scoped>
.document-list-container {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 15px;
}

.left-actions {
  display: flex;
  gap: 10px;
}

.right-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.search-input {
  width: 250px;
}

.breadcrumb {
  margin-bottom: 20px;
  padding: 10px 0;
  border-bottom: 1px solid #e4e7ed;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
  color: #909399;
}

.loading-icon {
  animation: rotate 2s linear infinite;
  margin-bottom: 15px;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #909399;
  background: #fafafa;
  border-radius: 8px;
  margin: 20px 0;
}

.empty-state h3 {
  margin: 20px 0 10px;
  color: #606266;
}

.documents-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  margin: 20px 0;
}

.document-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 250px;
  display: flex;
  flex-direction: column;
}

.document-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

.document-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.document-title {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.doc-icon {
  color: #409eff;
  flex-shrink: 0;
}

.title-text {
  font-weight: 600;
  font-size: 16px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.document-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
  overflow: hidden;
}

.content-preview {
  flex: 1;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.document-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  align-items: center;
}

.more-tags {
  font-size: 12px;
  color: #909399;
  margin-left: 5px;
}

.document-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}

.document-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 12px;
  color: #909399;
}

.document-info span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.document-actions {
  display: flex;
  gap: 5px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}
</style>