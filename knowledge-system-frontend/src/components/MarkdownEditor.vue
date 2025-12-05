<template>
  <div class="markdown-editor">
    <div class="editor-toolbar">
      <el-button-group>
        <el-button :type="mode === 'edit' ? 'primary' : ''" @click="mode = 'edit'">
          编辑
        </el-button>
        <el-button :type="mode === 'preview' ? 'primary' : ''" @click="mode = 'preview'">
          预览
        </el-button>
        <el-button :type="mode === 'both' ? 'primary' : ''" @click="mode = 'both'">
          分屏
        </el-button>
      </el-button-group>

      <div class="toolbar-right">
        <el-button @click="handleSave" :loading="saving" type="success">
          {{ saving ? '保存中...' : '保存文档' }}
        </el-button>
      </div>
    </div>

    <div class="editor-container" :class="mode">
      <!-- 编辑模式 -->
      <div v-show="mode === 'edit' || mode === 'both'" class="editor-area">
        <el-input
            v-model="title"
            placeholder="文档标题"
            class="title-input"
            @input="handleTitleChange"
        />
        <textarea
            ref="textareaRef"
            v-model="content"
            class="markdown-textarea"
            placeholder="# 开始编写你的文档...

支持Markdown语法：
- **加粗文本**
- *斜体文本*
- ```代码块```
- > 引用
- 1. 有序列表
- [ ] 任务列表"
            @input="handleContentChange"
        ></textarea>
      </div>

      <!-- 预览模式 -->
      <div v-show="mode === 'preview' || mode === 'both'" class="preview-area">
        <h1 class="preview-title">{{ title || '无标题文档' }}</h1>
        <div class="markdown-preview" v-html="compiledMarkdown"></div>
      </div>
    </div>

    <!-- 标签管理 -->
    <div class="tag-section">
      <div class="tag-input">
        <el-tag
            v-for="tag in tags"
            :key="tag"
            closable
            @close="removeTag(tag)"
            :type="getTagType(tag)"
        >
          {{ tag }}
        </el-tag>
        <el-input
            v-if="inputVisible"
            ref="tagInputRef"
            v-model="inputValue"
            size="small"
            @keyup.enter="handleTagInputConfirm"
            @blur="handleTagInputConfirm"
        />
        <el-button v-else size="small" @click="showTagInput">
          + 添加标签
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

// Props
const props = defineProps({
  initialTitle: {
    type: String,
    default: ''
  },
  initialContent: {
    type: String,
    default: ''
  },
  initialTags: {
    type: Array,
    default: () => []
  },
  repoId: {
    type: Number,
    required: true
  }
})

// Emits
const emit = defineEmits(['save', 'title-change', 'content-change'])

// 状态
const mode = ref('both') // edit, preview, both
const title = ref(props.initialTitle)
const content = ref(props.initialContent)
const tags = ref([...props.initialTags])
const saving = ref(false)

// 标签相关
const inputVisible = ref(false)
const inputValue = ref('')
const tagInputRef = ref()

// Markdown解析器
const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight: function (str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return hljs.highlight(str, { language: lang }).value
      } catch (__) {}
    }
    return ''
  }
})

// 计算属性：编译Markdown
const compiledMarkdown = computed(() => {
  return md.render(content.value || '*文档内容为空*')
})

// 方法
const handleSave = async () => {
  if (!title.value.trim()) {
    ElMessage.warning('请输入文档标题')
    return
  }

  saving.value = true
  try {
    const documentData = {
      repoId: props.repoId,
      title: title.value,
      content: content.value,
      tags: tags.value
    }

    emit('save', documentData)

    // 模拟保存
    await new Promise(resolve => setTimeout(resolve, 500))
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败：' + error.message)
  } finally {
    saving.value = false
  }
}

const handleTitleChange = () => {
  emit('title-change', title.value)
}

const handleContentChange = () => {
  emit('content-change', content.value)
}

// 标签方法
const showTagInput = () => {
  inputVisible.value = true
  nextTick(() => {
    tagInputRef.value?.focus()
  })
}

const handleTagInputConfirm = () => {
  if (inputValue.value) {
    const tag = inputValue.value.trim()
    if (tag && !tags.value.includes(tag)) {
      tags.value.push(tag)
    }
  }
  inputVisible.value = false
  inputValue.value = ''
}

const removeTag = (tag) => {
  tags.value = tags.value.filter(t => t !== tag)
}

const getTagType = (tag) => {
  const colors = ['', 'success', 'info', 'warning', 'danger']
  const index = tag.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0)
  return colors[index % colors.length]
}

// 监听初始值变化
watch(() => props.initialTitle, (newVal) => {
  title.value = newVal
})

watch(() => props.initialContent, (newVal) => {
  content.value = newVal
})

watch(() => props.initialTags, (newVal) => {
  tags.value = [...newVal]
})
</script>

<style scoped>
.markdown-editor {
  height: 100%;
  display: flex;
  flex-direction: column;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.editor-toolbar {
  padding: 10px;
  background: #f5f7fa;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.editor-container {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.editor-container.edit {
  flex-direction: column;
}

.editor-container.preview {
  flex-direction: column;
}

.editor-container.both {
  flex-direction: row;
}

.editor-area, .preview-area {
  flex: 1;
  overflow: auto;
  padding: 20px;
}

.editor-container.both .editor-area,
.editor-container.both .preview-area {
  width: 50%;
  border-right: 1px solid #dcdfe6;
}

.title-input {
  margin-bottom: 20px;
}

.title-input :deep(.el-input__inner) {
  font-size: 24px;
  font-weight: bold;
  border: none;
  border-bottom: 2px solid #e4e7ed;
  border-radius: 0;
  padding: 0 0 10px 0;
}

.title-input :deep(.el-input__inner):focus {
  border-bottom-color: #409eff;
  box-shadow: none;
}

.markdown-textarea {
  width: 100%;
  height: calc(100% - 60px);
  border: none;
  resize: none;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 14px;
  line-height: 1.6;
  padding: 0;
}

.markdown-textarea:focus {
  outline: none;
}

.preview-title {
  margin-top: 0;
  margin-bottom: 20px;
  color: #303133;
  border-bottom: 2px solid #409eff;
  padding-bottom: 10px;
}

.markdown-preview {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
  line-height: 1.6;
}

.markdown-preview h1 {
  color: #303133;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

.markdown-preview h2 {
  color: #303133;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 0.3em;
}

.markdown-preview code {
  background-color: #f6f8fa;
  padding: 0.2em 0.4em;
  border-radius: 3px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 85%;
}

.markdown-preview pre {
  background-color: #f6f8fa;
  border-radius: 6px;
  padding: 16px;
  overflow: auto;
}

.markdown-preview pre code {
  background-color: transparent;
  padding: 0;
}

.markdown-preview blockquote {
  border-left: 4px solid #dfe2e5;
  color: #6a737d;
  margin: 0;
  padding-left: 16px;
}

.markdown-preview table {
  border-collapse: collapse;
  width: 100%;
  margin: 1em 0;
}

.markdown-preview table th,
.markdown-preview table td {
  border: 1px solid #dfe2e5;
  padding: 6px 13px;
}

.markdown-preview table th {
  background-color: #f6f8fa;
  font-weight: 600;
}

.tag-section {
  padding: 15px;
  border-top: 1px solid #dcdfe6;
  background: #fafafa;
}

.tag-input {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}
</style>