<template>
  <nav class="bg-white shadow-md px-6 py-4">
    <div class="container mx-auto flex flex-wrap items-center justify-between">
      <div class="flex items-center">
        <span class="text-xl font-bold text-blue-600">实训管理系统</span>
      </div>

      <div class="hidden md:flex space-x-6">
        <router-link to="/" class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium">
          首页
        </router-link>
        <router-link to="/announcements" class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium">
          公告
        </router-link>
        <router-link to="/books" class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium">
          图书库
        </router-link>
        <router-link v-if="isAdmin" to="/admin/announcements" class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium">
          公告管理
        </router-link>
        <router-link v-if="isAdmin" to="/admin/books" class="px-3 py-2 text-gray-700 hover:text-blue-600 transition-colors duration-300 font-medium">
          图书管理
        </router-link>
      </div>

      <div class="md:hidden">
        <button @click="mobileMenuOpen = !mobileMenuOpen" class="text-gray-500 hover:text-gray-700 focus:outline-none">
          <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path v-if="!mobileMenuOpen" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
            <path v-else stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
      </div>
    </div>

    <!-- Mobile menu -->
    <div v-show="mobileMenuOpen" class="md:hidden mt-2 px-2 pt-2 pb-4 space-y-1">
      <router-link to="/" class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">
        首页
      </router-link>
      <router-link to="/announcements" class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">
        公告
      </router-link>
      <router-link to="/books" class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">
        图书库
      </router-link>
      <router-link v-if="isAdmin" to="/admin/announcements" class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">
        公告管理
      </router-link>
      <router-link v-if="isAdmin" to="/admin/books" class="block px-3 py-2 rounded-md text-base font-medium text-gray-700 hover:text-blue-600 hover:bg-gray-50">
        图书管理
      </router-link>
    </div>
  </nav>
    <router-view />
  </template>

  <script setup>
  import { ref, onMounted } from 'vue';

  const mobileMenuOpen = ref(false);

  onMounted(() => {

  });
  </script>
