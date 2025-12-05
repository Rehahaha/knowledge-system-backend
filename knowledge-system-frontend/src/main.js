import { createApp } from 'vue'
import { createPinia } from 'pinia'  // 导入Pinia状态管理
import ElementPlus from 'element-plus'  // 导入Element Plus UI库
import 'element-plus/dist/index.css'  // 导入Element Plus样式
import * as ElementPlusIconsVue from '@element-plus/icons-vue'  // 导入图标

import App from './App.vue'
import router from './router'  // 导入路由配置
import './style.css'

// 创建Vue应用实例
const app = createApp(App)

// 注册所有Element Plus图标（让图标组件可用）
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// 使用插件
app.use(createPinia())  // 启用状态管理
app.use(router)         // 启用路由
app.use(ElementPlus)    // 启用Element Plus UI组件

// 挂载应用
app.mount('#app')