import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
    baseURL: 'http://localhost:8080/api',
    timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
    config => {
        const token = localStorage.getItem('accessToken')
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// 响应拦截器
service.interceptors.response.use(
    response => {
        const res = response.data

        // token过期，尝试刷新
        if (res.code === 401) {
            return refreshTokenAndRetry(response.config)
        }

        if (!res.success) {
            ElMessage.error(res.message || '请求失败')
            return Promise.reject(new Error(res.message || 'Error'))
        }

        return res
    },
    async error => {
        if (error.response?.status === 401) {
            // 尝试刷新token
            try {
                const newToken = await refreshToken()
                if (newToken) {
                    error.config.headers['Authorization'] = `Bearer ${newToken}`
                    return service(error.config)
                }
            } catch (refreshError) {
                // 刷新失败，跳转到登录页
                localStorage.clear()
                router.push('/login')
                ElMessage.error('登录已过期，请重新登录')
            }
        }

        return Promise.reject(error)
    }
)

// 刷新token的函数
async function refreshToken() {
    const refreshToken = localStorage.getItem('refreshToken')
    if (!refreshToken) {
        throw new Error('没有刷新令牌')
    }

    try {
        const response = await axios.post('http://localhost:8080/api/user/refresh-token', {
            refreshToken
        })

        if (response.data.success) {
            const newAccessToken = response.data.data.accessToken
            localStorage.setItem('accessToken', newAccessToken)
            return newAccessToken
        }
    } catch (error) {
        console.error('刷新token失败:', error)
        throw error
    }
}

export default service