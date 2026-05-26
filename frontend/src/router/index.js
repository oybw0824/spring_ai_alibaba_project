import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'agents',
        name: 'Agents',
        component: () => import('@/views/agent/AgentList.vue'),
        meta: { title: '智能体管理' }
      },
      {
        path: 'agents/create',
        name: 'AgentCreate',
        component: () => import('@/views/agent/AgentCreate.vue'),
        meta: { title: '创建智能体' }
      },
      {
        path: 'skills',
        name: 'Skills',
        component: () => import('@/views/skill/SkillList.vue'),
        meta: { title: 'Skill管理' }
      },
      {
        path: 'tools',
        name: 'Tools',
        component: () => import('@/views/tool/ToolList.vue'),
        meta: { title: 'Tool管理' }
      },
      {
        path: 'rag',
        name: 'Rag',
        component: () => import('@/views/rag/RagList.vue'),
        meta: { title: '知识库管理' }
      },
      {
        path: 'models',
        name: 'Models',
        component: () => import('@/views/model/ModelList.vue'),
        meta: { title: '模型管理' }
      },
      {
        path: 'chat',
        name: 'Chat',
        component: () => import('@/views/chat/ChatHome.vue'),
        meta: { title: '对话管理' }
      },
      {
        path: 'deploy',
        name: 'Deploy',
        component: () => import('@/views/deploy/DeployList.vue'),
        meta: { title: 'API部署' }
      },
      {
        path: 'monitor',
        name: 'Monitor',
        component: () => import('@/views/monitor/MonitorIndex.vue'),
        meta: { title: '监控运维' }
      },
      {
        path: 'system',
        name: 'System',
        component: () => import('@/views/system/SystemIndex.vue'),
        meta: { title: '系统设置' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  if (to.path !== '/login' && !localStorage.getItem('token')) {
    next('/login')
  } else {
    next()
  }
})

export default router
