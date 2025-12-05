<template>
  <!-- 这是路由出口，会根据当前URL显示不同的页面组件 -->
  <router-view />
</template>

<script setup>
// 这个文件现在非常简单，只提供路由容器
// 所有页面逻辑都在 views/ 目录下的组件中
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

onMounted(() => {
  console.log('App初始化，加载用户状态')
  userStore.initFromStorage()
})
</script>

<style>
/* 全局基础样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

#app {
  min-height: 100vh;
}
</style>