import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/login.vue'
import AnnouncementList from '../views/AnnouncementList.vue'
import AnnouncementDetail from '../views/AnnouncementDetail.vue'
import AnnouncementManagement from '../views/teacher/AnnouncementManagement.vue'
import Register from "../views/register.vue";
import UserManagement from "../views/teacher/UserManagement.vue";
import BookDetail from "../views/BookDetail.vue";
import studentIndex from "../views/student/studentIndex.vue";
import teacherIndex from "../views/teacher/teacherIndex.vue";
import myInfoteacher from "../views/teacher/myInfo.vue";
import myInfoSt from "../views/student/myInfo.vue";
import CenterHomePage from "../views/teacher/CenterHome.vue";
import CenterHomePageSt from "../views/student/CenterHome.vue";
import Courses_teacher from "../views/teacher/courses.vue";
import CourseDetail from "../views/course/CourseDetail.vue";
import myCoursesSt from "../views/student/courses.vue";
import NotFound from "../views/NotFound.vue";
import CoursesCenter from "../views/course/CoursesCenter.vue";
import ticket from "../views/teacher/ticket.vue";
import ticketSt from "../views/student/ticketSt.vue";
import filelib from "../views/teacher/filelib.vue";
import CodeEditor from "../views/CodeEditor.vue";
import codeInsight from "../views/teacher/codeInsight.vue";
import addProblem from "../views/teacher/addProblem.vue";


const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/announcements',
    name: 'AnnouncementList',
    component: AnnouncementList
  },
  {
    path: '/announcements/:id',
    name: 'AnnouncementDetail',
    component: AnnouncementDetail,
    props: true
  },
  {
    path: '/teacher/announcements',
    name: 'AnnouncementManagement',
    component: AnnouncementManagement,
  },
  // {
  //   path: '/teacher/announcement-review',
  //   name: 'AnnouncementReview',
  //   component: () => import('../views/teacher/AnnouncementReview.vue'),
  //   meta: { requiresteacher: true }
  // },
  {
    path: '/teacher/center',
    name: 'teachercenter',
    component: teacherIndex,
    children: [
      {
        path: '/teacher/books',
        name: 'BookManagement',
        component: () => import('../views/teacher/BookManagement.vue'),
      },
      {
        path: '/teacher/categories',
        name: 'CategoryManagement',
        component: () => import('../views/teacher/Categories.vue'),
      },
      {
        path: '',              // 空路径，匹配 /teacher/center
        component: CenterHomePage,  // 概览页组件
      },
      {
        path: 'myinfo',
        name: 'teacherInfo',
        component: myInfoteacher
      },
      {
        path: 'courses',
        name: 'teacher_courses',
        component: Courses_teacher
      },
      {
        path:"qa",
        name:"ticket",
        component: ticket
      },
      {
        path:"filelib",
        name:"filelib",
        component: filelib
      },
      {
        path: '/teacher/center/changePassword',
        name: 'ChangePassword',
        component: () => import('../views/ChangePassword.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'codeInsight',
        name: 'CodeInsight',
        component: codeInsight
      },
      {
        path:"addProblem",
        name:"addProblem",
        component: addProblem
      }
    ]
  },
  {
    path: '/teacher/UserManagement',
    name: 'UserManagement',
    component: UserManagement,
    meta: { requiresteacher: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register

  },
  {
    path: '/books',
    name: 'BookDetail',
    component: BookDetail
  },
  {
    path: '/student/center',
    name: 'studentcenter',
    component: studentIndex,
    children: [
      {
        path: '',              // 空路径，匹配 /student/center
        component: CenterHomePageSt,  // 概览页组件
      },
      {
        path: 'myinfo',
        name: 'StudentInfo',
        component: myInfoSt
      },
      {
        path: 'courses',
        name: 'StudentCourses',
        component: myCoursesSt
      },
      {
        path:"qa",
        name:"ticketst",
        component: ticketSt
      },
      {
        path: 'changePassword',
        name: 'ChangePasswords',
        component: () => import('../views/ChangePassword.vue'),
        meta: { requiresAuth: true }
      },
    ]
  },
  // 404 页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: NotFound
  },
  {
    path: '/student/center/myinfo',
    name: 'studentInfo',
    component: myInfoSt
  },
  {
    path:"/course/detail/:courseId",
    name:"CourseDetail",
    component: CourseDetail
  },
  {
    path:"/course",
    name:"CoursesCenter",
    component: CoursesCenter
  },
  {
    path: '/code-editor',
    name: 'CodeEditor',
    component: CodeEditor
  },
  // StarLink 短链接系统路由
  {
    path: '/starlink',
    redirect: '/starlink/dashboard',
    meta: { requiresAuth: true }
  },
  {
    path: '/starlink/dashboard',
    name: 'StarLinkDashboard',
    component: () => import('../views/slk/Dashboard.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/starlink/cards',
    name: 'CardList',
    component: () => import('../views/slk/CardList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/starlink/cards/create',
    name: 'CardCreate',
    component: () => import('../views/slk/CardCreate.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/starlink/qrcode',
    name: 'QRCodeGenerator',
    component: () => import('../views/slk/QRCodeGenerator.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/starlink/stats/:shortCode',
    name: 'Statistics',
    component: () => import('../views/slk/Statistics.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/starlink/error',
    name: 'StarLinkError',
    component: () => import('../views/slk/Error.vue')
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 暂不启用导航守卫
// // Navigation guard for protected routes
// router.beforeEach((to, from, next) => {
//   const token = localStorage.getItem('token')
//   const userRole = localStorage.getItem('userRole')
//   if (to.meta.requiresteacher && (!token || userRole !== 'teacher')) {
//     next('/login')
//   } else {
//     next()
//   }
// })

// Navigation guard for protected routes
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token') || getCookie('token')
  const userRole = localStorage.getItem('userRole')

  // 检查 StarLink 相关路由的认证
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }

  if (to.meta.requiresteacher && (!token || userRole !== 'teacher')) {
    next('/login')
  } else {
    next()
  }
})

// Helper function to get cookie
function getCookie(name) {
  const value = `; ${document.cookie}`
  const parts = value.split(`; ${name}=`)
  if (parts.length === 2) return parts.pop().split(';').shift()
  return null
}

export default router