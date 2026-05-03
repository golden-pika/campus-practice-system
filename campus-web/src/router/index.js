import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
      meta: { title: '用户登录' }
    },
    {
      path: '/student/apply',
      name: 'StudentApply',
      component: () => import('../views/student/Apply.vue'),
      meta: { title: '学生报名', requireAuth: true }
    },
    {
      path: '/student/credit-records',
      name: 'StudentCreditRecords',
      component: () => import('../views/student/CreditRecords.vue'),
      meta: { title: '我的学分记录', requireAuth: true }
    },
    {
      path: '/admin/audit',
      name: 'AdminAudit',
      component: () => import('../views/AdminAudit.vue'),
      meta: { title: '管理员审核', requireAuth: true }
    },
    {
      path: '/enterprise/project',
      name: 'EnterpriseProject',
      component: () => import('../views/enterprise/ProjectManagement.vue'),
      meta: { title: '企业项目管理', requireAuth: true }
    },

    
  ],
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title || '校园实践报名系统';
  
  // 检查是否需要认证
  if (to.meta.requireAuth) {
    const userRole = localStorage.getItem('userRole');
    
    // 根据不同角色检查对应的ID
    let isLoggedIn = false;
    if (userRole === 'student') {
      isLoggedIn = !!localStorage.getItem('studentId');
    } else if (userRole === 'enterprise') {
      isLoggedIn = !!localStorage.getItem('enterpriseId');
    } else if (userRole === 'admin') {
      isLoggedIn = !!localStorage.getItem('adminId');
    }
    
    if (!isLoggedIn) {
      // 未登录，跳转到登录页
      next('/login');
    } else {
      // 已登录，允许访问
      next();
    }
  } else {
    next();
  }
});

export default router
