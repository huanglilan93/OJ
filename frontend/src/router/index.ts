import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: Array<RouteRecordRaw> = [
    {
        path: '/',
        component: () => import('@/layout/index.vue'),
        redirect: '/home',
        children: [
            {
                path: 'home',
                name: 'Home',
                component: () => import('@/views/Home.vue'),
                meta: { title: '首页大盘', requiresAuth: true }
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// === 基础路由前置鉴权守卫 ===
router.beforeEach((to, from, next) => {
    console.log(`[Router Guard] Navigating from ${from.path} to ${to.path}`)
    // TODO: 后续接入 Pinia auth 检测逻辑，阻止未登陆用户访问业务面板
    next()
})

export default router
