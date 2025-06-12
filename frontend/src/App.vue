<template>
  <div class="h-16">
    <nav class="bg-white shadow-md px-6 py-4">
      <div class="container mx-auto flex flex-wrap items-center justify-between">
        <div class="flex items-center">
          <span class="text-xl font-bold text-blue-600">实创星途</span>
        </div>

        <div class="hidden md:flex space-x-6">
          <router-link to="/"
                       class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium"
                       active-class="text-blue-600 font-bold border-b-2 border-blue-600">首页</router-link>
          <router-link to="/course"
                       class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium"
                       active-class="text-blue-600 font-bold border-b-2 border-blue-600">课程中心</router-link>
          <router-link to="/books"
                       class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium"
                       active-class="text-blue-600 font-bold border-b-2 border-blue-600">图书库</router-link>
          <router-link to="/code-editor"
                       class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium"
                       active-class="text-blue-600 font-bold border-b-2 border-blue-600">代码编辑器</router-link>
          <!-- Welcome message for logged in users -->
          <div v-if="isLoggedIn && userName" class="px-3 py-2 text-blue-600 font-medium">
            {{ getTimeBasedGreeting() }}！{{ userName }}
          </div>

          <template v-if="!isLoggedIn">
            <router-link to="/login"
                         class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium"
                         active-class="text-blue-600 font-bold border-b-2 border-blue-600">登录</router-link>
          </template>

          <template v-else-if="userRole === 'admin'">
            <router-link to="/admin/announcements"
                         class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">公告管理</router-link>
            <router-link to="/admin/center/courses"
                         class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium"
                         active-class="text-blue-600 font-bold border-b-2 border-blue-600">课程管理</router-link>
            <router-link to="/admin/books"
                         class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium"
                         active-class="text-blue-600 font-bold border-b-2 border-blue-600">图书管理</router-link>
            <router-link to="/admin/center"
                         class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium"
                         >管理员中心</router-link>
          </template>

          <template v-else-if="userRole === 'student'">
            <router-link to="/student/center"
                         class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium">个人中心</router-link>
            <router-link to="/announcements"
                         class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">查看公告</router-link>
          </template>
        </div>

        <template v-if="isLoggedIn">
          <button @click="logout"
                  class="px-3 py-2 text-gray-700 hover:text-red-600 transition-colors duration-300 font-medium">
            退出登录
          </button>
        </template>
      </div>

      <div class="md:hidden">
        <button @click="mobileMenuOpen = !mobileMenuOpen" class="text-gray-500 hover:text-gray-700 focus:outline-none">
          <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path v-if="!mobileMenuOpen" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M4 6h16M4 12h16M4 18h16" />
            <path v-else stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>

      <!-- Mobile menu -->
      <div v-show="mobileMenuOpen" class="md:hidden mt-2 px-2 pt-2 pb-4 space-y-1">
        <div v-if="isLoggedIn && userName" class="px-3 py-2 text-blue-600 font-medium">
          {{ getTimeBasedGreeting() }}！{{ userName }}
        </div>
        <router-link to="/"
                     class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">首页</router-link>
        <router-link to="/announcements"
                     class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">公告</router-link>
        <router-link to="/books"
                     class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">图书库</router-link>
        <router-link to="/code-editor"
                     class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">代码编辑器</router-link>

        <template v-if="!isLoggedIn">
          <router-link to="/login"
                       class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">登录</router-link>
        </template>

        <template v-else-if="userRole === 'admin'">
          <router-link to="/admin/announcements"
                       class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">公告管理</router-link>
          <router-link to="/admin/books"
                       class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">图书管理</router-link>
          <router-link to="/admin/center"
                       class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">管理员中心</router-link>
        </template>

        <template v-else-if="userRole === 'student'">
          <router-link to="/student/center"
                       class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">个人中心</router-link>
          <router-link to="/announcements"
                       class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">查看公告</router-link>
          <template v-if="isLoggedIn">
            <button @click="logout"
                    class="block w-full text-left px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-red-600 hover:bg-gray-50">
              退出登录
            </button>
          </template>
        </template>
      </div>
    </nav>
    <router-view />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import router from "./router/index.js";

const mobileMenuOpen = ref(false);
const isLoggedIn = ref(false);
const userRole = ref(null);
const userName = ref('');

// Get time-based greeting
const getTimeBasedGreeting = () => {
  const hour = new Date().getHours();
  if (hour < 12) {
    return "早上好";
  } else if (hour < 18) {
    return "中午好";
  } else {
    return "晚上好";
  }
};

const checkLoginStatus = async () => {
  try {
    const token = getCookie('token');

    if (!token) {
      isLoggedIn.value = false;
      return;
    }

    // Get user role
    const roleRes = await axios.get('http://localhost:8080/api/users/role', {
      headers: {
        Authorization: `${token}`
      }
    });

    // Get user info including name
    const userInfoRes = await axios.get('http://localhost:8080/api/users/info', {
      headers: {
        Authorization: `${token}`
      }
    });

    if (roleRes.data.success && userInfoRes.data.success) {
      isLoggedIn.value = true;
      userRole.value = roleRes.data.data;
      userName.value = userInfoRes.data.data.name || userInfoRes.data.data.username || '';
    } else {
      isLoggedIn.value = false;
    }
  } catch (err) {
    console.error('获取用户信息失败', err);
    isLoggedIn.value = false;
  }
};
const getCookie = (name) => {
  const value = `; ${document.cookie}`;
  const parts = value.split(`; ${name}=`);
  if (parts.length === 2) return parts.pop().split(';').shift();
  return null;
};

const deleteAllCookies = () => {
  const cookies = document.cookie.split(";");

  for (let i = 0; i < cookies.length; i++) {
    const cookie = cookies[i];
    const eqPos = cookie.indexOf("=");
    const name = eqPos > -1 ? cookie.substr(0, eqPos).trim() : cookie.trim();
    document.cookie = name + "=;expires=Thu, 01 Jan 1970 00:00:00 GMT;path=/";
  }
};
const logout = () => {
  deleteAllCookies();
  isLoggedIn.value = false;
  userRole.value = null;
  router.push('/');
  window.location.reload();
};

onMounted(() => {
  checkLoginStatus();
});
</script>