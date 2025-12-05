<template>
  <div class="document-editor-container">
    <!-- 顶部导航栏 -->
    <el-header class="editor-header">
      <div class="header-left">
        <el-button :icon="ArrowLeft" @click="handleBack">
          返回列表
        </el-button>

        <el-input
            v-if="!isEditingTitle"
            :model-value="documentTitle"
            readonly
            class="title-display"
            @click="startEditingTitle"
        >
          <template #suffix>
            <el-icon class="edit-icon"><Edit /></el-icon>
          </template>
        </el-input>

        <el-input
            v-else
            ref="titleInputRef"
            v-model="documentTitle"
            class="title-input"
            placeholder="输入文档标题"
            @blur="finishEditingTitle"
            @keyup.enter="finishEditingTitle"
        />
      </div>

      <div class="header-right">
        <!-- 状态选择 -->
        <el-select
            v-model="documentStatus"
            placeholder="文档状态"
            size="default"
            style="width: 120px; margin-right: 10px;"
        >
          <el-option label="草稿" :value="1" />
          <el-option label="发布" :value="2" />
          <el-option label="归档" :value="3" />
        </el-select>

        <!-- 操作按钮 -->
        <el-button-group>
          <el-button
              :type="hasChanges ? 'warning' : 'info'"
              @click="handleSave"
              :loading="saving"
              :icon="hasChanges ? Warning : Check"
          >
            {{ saving ? '保存中...' : hasChanges ? '保存更改' : '已保存' }}
          </el-button>

          <el-button
              type="primary"
              @click="handlePublish"
              v-if="documentStatus === 1"
              :icon="Promotion"
          >
            发布
          </el-button>

          <el-button
              type="success"
              @click="handleExport"
              :icon="Download"
          >
            导出
          </el-button>

          <el-button
              type="danger"
              @click="showDeleteConfirm"
              :icon="Delete"
          >
            删除
          </el-button>
        </el-button-group>
      </div>
    </el-header>

    <!-- 主内容区 -->
    <el-main class="editor-main">
      <div class="editor-wrapper">
        <!-- Markdown编辑器 -->
        <MarkdownEditor
            ref="editorRef"
            :initial-title="documentTitle"
            :initial-content="documentContent"
            :initial-tags="documentTags"
            :repo-id="repositoryId"
            @save="handleEditorSave"
            @title-change="handleTitleChange"
            @content-change="handleContentChange"
            class="markdown-editor-component"
        />

        <!-- 侧边栏 -->
        <div class="editor-sidebar">
          <!-- 文档信息 -->
          <el-card class="info-card">
            <template #header>
              <div class="card-header">
                <el-icon><InfoFilled /></el-icon>
                  <span>文档信息</span>
              </div>
            </template>

            <div class="info-item">
              <span class="label">创建者:</span>
              <span class="value">{{ documentInfo.creatorName || '未知' }}</span>
            </div>

            <div class="info-item">
              <span class="label">创建时间:</span>
              <span class="value">{{ formatTime(documentInfo.createTime) }}</span>
            </div>

            <div class="info-item">
              <span class="label">最后修改:</span>
              <span class="value">{{ formatTime(documentInfo.updateTime) }}</span>
            </div>

            <div class="info-item">
              <span class="label">最后编辑者:</span>
              <span class="value">{{ documentInfo.lastEditorName || '未知' }}</span>
            </div>

            <div class="info-item">
              <span class="label">字数统计:</span>
              <span class="value">{{ wordCount }} 字</span>
            </div>
          </el-card>

          <!-- 大纲导航 -->
          <el-card class="outline-card">
            <template #header>
              <div class="card-header">
                <el-icon><Menu /></el-icon>
                  <span>文档大纲</span>
              </div>
            </template>

            <div v-if="outline.length === 0" class="empty-outline">
              暂无标题
            </div>

            <div v-else class="outline-list">
              <div
                  v-for="item in outline"
                  :key="item.id"
                  class="outline-item"
                  :style="{ paddingLeft: (item.level - 1) * 20 + 'px' }"
                  @click="scrollToHeading(item.id)"
              >
                <span class="outline-text">{{ item.text }}</span>
              </div>
            </div>
          </el-card>

          <!-- 版本历史 -->
          <el-card class="history-card">
            <template #header>
              <div class="card-header">
                <el-icon><Clock /></el-icon>
                  <span>版本历史</span>
              </div>
            </template>

            <div class="history-list">
              <div class="history-item" v-for="i in 3" :key="i">
                <div class="history-time">
                  {{ formatTime(new Date(Date.now() - i * 3600000)) }}
                </div>
                <div class="history-action">
                  由 {{ ['用户A', '用户B', '用户C'][i-1] }} 修改
                </div>
                <el-button size="small" type="text">查看</el-button>
              </div>
            </div>

            <div class="history-more">
              <el-button type="text" size="small">查看更多历史</el-button>
            </div>
          </el-card>
        </div>
      </div>
    </el-main>

    <!-- 底部状态栏 -->
    <el-footer class="editor-footer">
      <div class="footer-left">
        <span v-if="lastSavedTime" class="save-info">
          最后保存: {{ formatTime(lastSavedTime) }}
        </span>
        <span v-else class="save-info">
          未保存
        </span>
      </div>

      <div class="footer-right">
        <el-tag size="small" :type="connectionStatus.type">
          <el-icon><Connection /></el-icon>
            {{ connectionStatus.text }}
        </el-tag>
      </div>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Edit,
  Check,
  Warning,
  Promotion,
  Download,
  Delete,
  InfoFilled,
  Menu,
  Clock,
  Connection
} from '@element-plus/icons-vue'
import MarkdownEditor from '@/components/MarkdownEditor.vue'
import axios from 'axios'

const route = useRoute()
const router = useRouter()

// 组件引用
const editorRef = ref()
const titleInputRef = ref()

// 文档数据
const documentId = ref(route.params.id)
const isNewDocument = ref(route.name === 'NewDocument')
const repositoryId = ref(route.query.repoId || 1)

const documentInfo = ref({
  title: '',
  content: '',
  creatorName: '',
  lastEditorName: '',
  createTime: null,
  updateTime: null,
  status: 1,
  tags: []
})

// 编辑状态
const documentTitle = ref('')
const documentContent = ref('')
const documentTags = ref([])
const documentStatus = ref(1)
const isEditingTitle = ref(false)

// 状态管理
const saving = ref(false)
const hasChanges = ref(false)
const lastSavedTime = ref(null)
const connectionStatus = ref({ type: 'success', text: '已连接' })

// 计算属性
const wordCount = computed(() => {
  if (!documentContent.value) return 0
  return documentContent.value.replace(/[^\u4e00-\u9fa5\w]/g, '').length
})

const outline = computed(() => {
  const headings = []
  const regex = /^(#{1,6})\s+(.+)$/gm
  let match
  let id = 1

  while ((match = regex.exec(documentContent.value)) !== null) {
    const level = match[1].length
    const text = match[2].trim()
    headings.push({
      id: id++,
      level,
      text
    })
  }

  return headings
})

// 生命周期
onMounted(async () => {
  if (isNewDocument.value) {
    initializeNewDocument()
  } else {
    await loadDocument()
  }

  // 设置自动保存
  startAutoSave()

  // 监听页面离开提示
  window.addEventListener('beforeunload', handleBeforeUnload)
})

onBeforeUnmount(() => {
  window.removeEventListener('beforeunload', handleBeforeUnload)
})

// 方法
const initializeNewDocument = () => {
  documentTitle.value = '未命名文档'
  documentContent.value = '# 新文档\n\n开始编写你的内容...'
  documentStatus.value = 1
  documentTags.value = []
  hasChanges.value = true
}

const loadDocument = async () => {
  try {
    const response = await axios.get(`http://localhost:8080/api/document/${documentId.value}`)

    if (response.data.success) {
      const doc = response.data.data
      documentInfo.value = doc
      documentTitle.value = doc.title
      documentContent.value = doc.content || ''
      documentStatus.value = doc.status || 1
      documentTags.value = doc.tags ? doc.tags.map(t => t.name) : []
      lastSavedTime.value = doc.updateTime
      hasChanges.value = false
    } else {
      ElMessage.error('加载文档失败: ' + response.data.message)
      router.back()
    }
  } catch (error) {
    console.error('加载文档错误:', error)
    ElMessage.error('网络错误，无法加载文档')
    router.back()
  }
}

const handleEditorSave = async (documentData) => {
  await saveDocument(documentData)
}

const handleTitleChange = (title) => {
  documentTitle.value = title
  hasChanges.value = true
}

const handleContentChange = (content) => {
  documentContent.value = content
  hasChanges.value = true
}

const startEditingTitle = () => {
  isEditingTitle.value = true
  nextTick(() => {
    titleInputRef.value?.focus()
  })
}

const finishEditingTitle = () => {
  isEditingTitle.value = false
  hasChanges.value = true
}

const handleSave = async () => {
  if (!hasChanges.value) {
    ElMessage.info('文档没有更改')
    return
  }

  const documentData = {
    title: documentTitle.value,
    content: documentContent.value,
    tags: documentTags.value,
    editorId: 1, // 应该从用户状态获取
    status: documentStatus.value
  }

  await saveDocument(documentData)
}

const saveDocument = async (documentData) => {
  saving.value = true

  try {
    let response

    if (isNewDocument.value) {
      // 创建新文档
      response = await axios.post('http://localhost:8080/api/document/create', {
        ...documentData,
        repoId: repositoryId.value,
        creatorId: 1 // 应该从用户状态获取
      })

      if (response.data.success) {
        documentId.value = response.data.data.id
        isNewDocument.value = false
        ElMessage.success('文档创建成功')
      }
    } else {
      // 更新现有文档
      response = await axios.put(`http://localhost:8080/api/document/update/${documentId.value}`, documentData)

      if (response.data.success) {
        ElMessage.success('文档保存成功')
      }
    }

    if (response.data.success) {
      hasChanges.value = false
      lastSavedTime.value = new Date().toISOString()
      documentInfo.value = response.data.data
    } else {
      ElMessage.error('保存失败: ' + response.data.message)
    }
  } catch (error) {
    console.error('保存文档错误:', error)
    ElMessage.error('网络错误，保存失败')
  } finally {
    saving.value = false
  }
}

const handlePublish = async () => {
  try {
    const response = await axios.put(`http://localhost:8080/api/document/status/${documentId.value}`, null, {
      params: { status: 2 }
    })

    if (response.data.success) {
      documentStatus.value = 2
      ElMessage.success('文档已发布')
    }
  } catch (error) {
    console.error('发布文档错误:', error)
    ElMessage.error('发布失败')
  }
}

const handleExport = () => {
  // 导出功能
  const blob = new Blob([documentContent.value], { type: 'text/markdown' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${documentTitle.value}.md`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)

  ElMessage.success('文档导出成功')
}

const showDeleteConfirm = async () => {
  try {
    await ElMessageBox.confirm(
        '确定要删除这个文档吗？删除后无法恢复。',
        '删除确认',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    const response = await axios.delete(`http://localhost:8080/api/document/delete/${documentId.value}`)

    if (response.data.success) {
      ElMessage.success('文档删除成功')
      router.push(`/repository/${repositoryId.value}/documents`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文档错误:', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleBack = () => {
  if (hasChanges.value) {
    ElMessageBox.confirm(
        '文档有未保存的更改，确定要离开吗？',
        '确认离开',
        {
          confirmButtonText: '离开',
          cancelButtonText: '取消',
          type: 'warning'
        }
    ).then(() => {
      router.push(`/repository/${repositoryId.value}/documents`)
    })
  } else {
    router.push(`/repository/${repositoryId.value}/documents`)
  }
}

const scrollToHeading = (id) => {
  // 这里可以实现在编辑器中滚动到对应标题
  console.log('滚动到标题:', id)
}

const formatTime = (timeString) => {
  if (!timeString) return '未知'

  const date = new Date(timeString)
  const now = new Date()
  const diffMs = now - date

  // 如果是今天，显示时间
  if (diffMs < 86400000 && date.getDate() === now.getDate()) {
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  }

  // 如果是今年，显示月日
  if (date.getFullYear() === now.getFullYear()) {
    return `${date.getMonth() + 1}月${date.getDate()}日`
  }

  // 否则显示完整日期
  return date.toLocaleDateString()
}

const handleBeforeUnload = (event) => {
  if (hasChanges.value) {
    event.preventDefault()
    event.returnValue = '文档有未保存的更改，确定要离开吗？'
    return event.returnValue
  }
}

const startAutoSave = () => {
  // 每30秒自动保存一次
  setInterval(() => {
    if (hasChanges.value && !saving.value) {
      console.log('自动保存...')
      handleSave()
    }
  }, 30000)
}
</script>

<style scoped>
.document-editor-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.editor-header {
  background: white;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
  flex: 1;
}

.title-display {
  width: 300px;
  cursor: pointer;
}

.title-display :deep(.el-input__inner) {
  cursor: pointer;
  font-size: 18px;
  font-weight: bold;
  border: none;
  background: transparent;
  padding-left: 0;
}

.edit-icon {
  color: #909399;
  transition: color 0.3s;
}

.title-display:hover .edit-icon {
  color: #409eff;
}

.title-input {
  width: 300px;
}

.title-input :deep(.el-input__inner) {
  font-size: 18px;
  font-weight: bold;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.editor-main {
  flex: 1;
  padding: 20px;
  overflow: hidden;
}

.editor-wrapper {
  display: flex;
  height: 100%;
  gap: 20px;
}

.markdown-editor-component {
  flex: 1;
  min-width: 0;
  height: 100%;
}

.editor-sidebar {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card,
.outline-card,
.history-card {
  border-radius: 8px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
  color: #303133;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item .label {
  color: #909399;
}

.info-item .value {
  color: #303133;
  font-weight: 500;
}

.empty-outline {
  color: #909399;
  text-align: center;
  padding: 20px;
  font-size: 14px;
}

.outline-list {
  max-height: 300px;
  overflow-y: auto;
}

.outline-item {
  padding: 6px 0;
  cursor: pointer;
  transition: all 0.3s;
  border-left: 2px solid transparent;
}

.outline-item:hover {
  background: #f5f7fa;
  border-left-color: #409eff;
  padding-left: 10px;
}

.outline-text {
  font-size: 14px;
  color: #606266;
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.history-list {
  max-height: 200px;
  overflow-y: auto;
}

.history-item {
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-item:last-child {
  border-bottom: none;
}

.history-time {
  font-size: 12px;
  color: #909399;
}

.history-action {
  font-size: 13px;
  color: #606266;
  flex: 1;
  margin: 0 10px;
}

.history-more {
  text-align: center;
  margin-top: 10px;
}

.editor-footer {
  background: white;
  border-top: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 40px;
  flex-shrink: 0;
}

.footer-left .save-info {
  font-size: 12px;
  color: #909399;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>