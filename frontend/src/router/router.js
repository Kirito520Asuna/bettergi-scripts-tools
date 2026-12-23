// src/router.js
import {createRouter, createWebHistory} from 'vue-router'
import {getLocalToken} from "@api/web/web.js";

const routes = [
    {
        path: '/',
        name: 'home',
        component: () => import('@views/HomeView.vue'),
        meta: {
            isHome: true, // 首页
            excludeInMenu: true,
            title: '首页',
            icon: 'icon-home'
        }
    },
    {
        path: '/login',
        name: 'login',
        component: () => import('@views/Login.vue'),
        meta: {
            isLogin: true, // 登录页
            excludeInMenu: true,
            title: '登录',
            icon: 'icon-home'
        }
    },
    // ========== 系统 ==========
    {
        path: '/settings',
        name: 'settings',
        component: () => import('@views/SettingsView.vue'),
        meta: {
            group: '系统',
            title: '设置',
            icon: 'Settings'
        }
    },
    {
        path: '/logs',
        name: 'Logs',
        component: () => import('@views/LogView.vue'),
        meta: {
            group: '系统',
            title: '日志',
            icon: 'Logs'
        }
    },
    // ========== 演示 ==========
    {
        path: '/test/capabilities',
        name: 'capabilities',
        component: () => import('@views/CapabilitiesView.vue'),
        meta: {
            group: '演示',
            title: '程序功能演示'
        }
    },
    {
        path: '/Markdown',
        name: 'Markdown',
        component: () => import('@views/MarkdownView.vue'),
        meta: {
            group: '演示',
            title: 'Markdown渲染',
            icon: 'Markdown'
        }
    },
    // ========== JS扩展功能 ==========
    {
        path: '/AutoPlan/Config',
        name: 'AutoPlanConfig',
        component: () => import('@views/AutoPlanConfigView.vue'),
        meta: {
            group: 'JS扩展功能',
            title: '自动体力计划',
            icon: 'Domain'
        }
    },
    {
        path: '/ws-proxy',
        name: 'WsProxy',
        component: () => import('@views/WsProxyView.vue'),
        meta: {
            group: 'JS扩展功能',
            title: 'WebSocket代理授权管理',
            icon: 'Websocket-Proxy'
        }
    },
    {
        path: '/uid-manager',
        name: 'UidManager',
        component: () => import('@views/UidManagerView.vue'),
        meta: {
            group: 'JS扩展功能',
            title: 'UID 映射管理',
            icon: 'UidMapping'
        }
    },
    {
        path: '/JavaScript/Api',
        name: 'JavaScriptApi',
        component: () => import('@views/JavaScriptApiView.vue'),
        meta: {
            group: 'JS扩展功能',
            title: 'JavaScript API 文档',
            icon: 'JavaScript'
        }
    },
    // ========== 配置分析 ==========
    {
        path: '/SyntaxKey',
        name: 'SyntaxKey',
        component: () => import('@views/SyntaxKeyView.vue'),
        meta: {
            group: '配置分析',
            title: '语法配置',
            icon: 'SyntaxKey',
            isPublic: true
        }
    },
    {
        path: '/Constants',
        name: 'Constants',
        component: () => import('@views/ConstantsView.vue'),
        meta: {
            group: '配置分析',
            title: '常量配置',
            icon: 'SyntaxKey'
        }
    },
    {
        path: '/bgi/logs',
        name: 'BgiLogs',
        component: () => import('@views/BgiLogView.vue'),
        meta: {
            group: '配置分析',
            title: 'BGI日志解析',
            icon: 'Logs',
            isPublic: true
        }
    },
    {
        path: '/Generate',
        name: 'Generate',
        component: () => import('@views/GenerateUI.vue'),
        meta: {
            group: '配置分析',
            title: '生成器',
            icon: 'Generate',
            isPublic: true
        }
    }
]

const VITE_BASE_PATH = (import.meta.env.VITE_BASE_PATH || '/bgi/ui/');
const router = createRouter({
    history: createWebHistory(VITE_BASE_PATH),
    routes: routes,
})

// 登录页与首页路径（模块级常量，避免每次导航重复查找）
const login_path = routes.find(route => route.meta.isLogin).path
const home_path = routes.find(route => route.meta.isHome).path

router.beforeEach(async (to, from, next) => {
    // 公开页面无需令牌校验
    if (to.meta?.isPublic) {
        return next()
    }

    let token
    try {
        token = await getLocalToken();
    } catch {
        token = null
    }
    const isAuthenticated = !!token;

    // 登录页特殊处理：已登录用户访问登录页自动跳转首页
    if (to.path === login_path) {
        return isAuthenticated ? next(home_path) : next();
    }

    // 已登录 → 放行，否则跳转登录页
    return isAuthenticated ? next() : next(login_path);
})

export default router