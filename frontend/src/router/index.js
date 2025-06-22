import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import AnnouncementList from '../views/AnnouncementList.vue'
import AnnouncementDetail from '../views/AnnouncementDetail.vue'
import AnnouncementManagement from '../views/admin/AnnouncementManagement.vue'
import Register from "../views/register.vue";
import UserManagement from "../views/admin/UserManagement.vue";
import BookDetail from "../views/BookDetail.vue";
import studentIndex from "../views/student/studentIndex.vue";
import adminIndex from "../views/admin/adminIndex.vue";
import myInfoAdmin from "../views/admin/myInfo.vue";
import myInfoSt from "../views/student/myInfo.vue";
import CenterHomePage from "../views/admin/CenterHome.vue";
import CenterHomePageSt from "../views/student/CenterHome.vue";
import Courses_teacher from "../views/admin/courses.vue";
import CourseDetail from "../views/course/CourseDetail.vue";
import myCoursesSt from "../views/student/courses.vue";
import NotFound from "../views/NotFound.vue";
import CoursesCenter from "../views/course/CoursesCenter.vue";
import ticket from "../views/admin/ticket.vue";
import ticketSt from "../views/student/ticketSt.vue";
import filelib from "../views/admin/filelib.vue";
import CodeEditor from "../views/CodeEditor.vue";
import codeInsight from "../views/admin/codeInsight.vue";
import addProblem from "../views/admin/addProblem.vue";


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
    path: '/admin/announcements',
    name: 'AnnouncementManagement',
    component: AnnouncementManagement,
  },
  // {
  //   path: '/admin/announcement-review',
  //   name: 'AnnouncementReview',
  //   component: () => import('../views/admin/AnnouncementReview.vue'),
  //   meta: { requiresAdmin: true }
  // },
  {
    path: '/admin/center',
    name: 'admincenter',
    component: adminIndex,
    children: [
      {
        path: '/admin/books',
        name: 'BookManagement',
        component: () => import('../views/admin/BookManagement.vue'),
      },
      {
        path: '/admin/categories',
        name: 'CategoryManagement',
        component: () => import('../views/admin/Categories.vue'),
      },
      {
        path: '',              // 空路径，匹配 /admin/center
        component: CenterHomePage,  // 概览页组件
      },
      {
        path: 'myinfo',
        name: 'adminInfo',
        component: myInfoAdmin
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
        path: '/admin/center/changePassword',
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
    path: '/admin/UserManagement',
    name: 'UserManagement',
    component: UserManagement,
    meta: { requiresAdmin: true }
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
//   if (to.meta.requiresAdmin && (!token || userRole !== 'admin')) {
//     next('/login')
//   } else {
//     next()
//   }
// })

export default router