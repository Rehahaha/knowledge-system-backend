// stores/user.js
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
    // 状态
    const userInfo = ref(null)
    const token = ref('')

    // 从localStorage初始化
    const initFromStorage = () => {
        console.log('从localStorage初始化用户状态')

        // 获取token - 注意这里是accessToken
        const storedToken = localStorage.getItem('accessToken')
        console.log('获取到的accessToken:', storedToken)

        if (storedToken) {
            token.value = storedToken
        }

        // 获取用户信息
        const storedUserInfo = localStorage.getItem('userInfo')
        console.log('获取到的userInfo:', storedUserInfo)

        if (storedUserInfo) {
            try {
                userInfo.value = JSON.parse(storedUserInfo)
                console.log('解析后的用户信息:', userInfo.value)
            } catch (error) {
                console.error('解析用户信息失败:', error)
                userInfo.value = null
            }
        }
    }

    // 计算属性
    const isLoggedIn = computed(() => !!token.value)
    const username = computed(() => userInfo.value?.username || '')
    const userId = computed(() => userInfo.value?.id || null)

    // 设置用户信息
    const setUser = (userData) => {
        console.log('设置用户信息:', userData)
        userInfo.value = userData
        localStorage.setItem('userInfo', JSON.stringify(userData))
    }

    // 设置token
    const setToken = (newToken) => {
        console.log('设置token:', newToken)
        token.value = newToken
        localStorage.setItem('accessToken', newToken)
    }

    // 清除用户信息
    const clearUser = () => {
        console.log('清除用户信息')
        userInfo.value = null
        token.value = ''
        localStorage.removeItem('accessToken')
        localStorage.removeItem('refreshToken')
        localStorage.removeItem('userInfo')
    }

    return {
        userInfo,
        token,
        isLoggedIn,
        username,
        userId,
        initFromStorage,
        setUser,
        setToken,
        clearUser
    }
})