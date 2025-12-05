import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    {
        path: '/',
        redirect: '/login'
    },
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/Login.vue')
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('@/views/Register.vue')
    },
    {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'), // 稍后创建
        meta: { requiresAuth: true } // 需要登录才能访问
    },
    {
        path: '/repository/:repoId/documents',
        name: 'DocumentList',
        component: () => import('@/views/DocumentList.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/document/:id/edit',
        name: 'DocumentEditor',
        component: () => import('@/views/DocumentEditor.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/document/new',
        name: 'NewDocument',
        component: () => import('@/views/DocumentEditor.vue'),
        meta: { requiresAuth: true },
        props: route => ({ isNew: true, repoId: route.query.repoId })
    },
    {
        path: '/repository/:repoId/documents',
        name: 'DocumentList',
        component: () => import('@/views/DocumentList.vue'),
        meta: { requiresAuth: true }
    },
    {
        path: '/document/:id/edit',
        name: 'DocumentEditor',
        component: () => import('@/views/DocumentEditor.vue'),
        meta: { requiresAuth: true },
        props: true
    },
    {
        path: '/document/new',
        name: 'NewDocument',
        component: () => import('@/views/DocumentEditor.vue'),
        meta: { requiresAuth: true },
        props: route => ({
            isNew: true,
            repoId: route.query.repoId
        })
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫：检查登录状态
router.beforeEach((to, from, next) => {
    // 检查需要认证的路由
    if (to.meta.requiresAuth) {
        const token = localStorage.getItem('accessToken')
// 关键修改：accessToken不是token
        if (!token || token === '') {
            // 未登录，重定向到登录页
            next('/login')
        } else {
            // 已登录，允许访问
            next()
        }
    } else {
        // 不需要认证的路由，直接放行
        next()
    }
})

export default router