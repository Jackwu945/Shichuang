<style>
.animated-bg {
  background: linear-gradient(-45deg, #1e3a8a, #3b82f6, #06b6d4, #9333ea);
  background-size: 400% 400%;
  animation: gradientBG 10s ease infinite;
}
@keyframes gradientBG {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}
</style>
<template>
  <main class="animated-bg flex items-center justify-center min-h-screen px-4">
    <div class="w-full max-w-md p-8 space-y-6 bg-white/90 backdrop-blur-sm rounded-xl shadow-lg">
      <h1 class="text-3xl font-bold text-center text-gray-800">登录</h1>
      <div class="space-y-4">
        <div>
          <label for="username" class="block text-sm font-medium text-gray-700">用户名</label>
          <input
              id="username"
              v-model="username"
              type="text"
              placeholder="请输入用户名"
              class="w-full mt-1 px-4 py-2 text-sm border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none"
          />
        </div>
        <div>
          <label for="password" class="block text-sm font-medium text-gray-700">密码</label>
          <input
              id="password"
              v-model="password"
              type="password"
              placeholder="请输入密码"
              class="w-full mt-1 px-4 py-2 text-sm border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:outline-none"
          />
        </div>
        <div v-if="error" class="text-sm text-red-600">{{ error }}</div>
        <button
            @click="login"
            class="w-full py-2 text-sm font-medium text-white bg-blue-600 rounded-md hover:bg-blue-700 transition"
        >
          登录
        </button>
      </div>

      <div class="text-center text-sm text-gray-600">
        还没有实训平台账号？
        <router-link to="/register" class="text-blue-600 hover:underline">立即注册</router-link>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const username = ref('');
const password = ref('');
const error = ref('');
const router = useRouter();

const login = async () => {
  try {
    const response = await axios.post('http://localhost:8080/api/users/login', {
      loginName: username.value,
      password: password.value
    });

    if (response.data.code === 200 || response.data.success) {
      const {token, user} = response.data.data;
      document.cookie = `token=${token}; path=/; max-age=86400;`;
      document.cookie = `userId=${user.id}; path=/; max-age=86400;`;
      document.cookie = `username=${user.username}; path=/; max-age=86400;`;
      document.cookie = `userRole=${user.role}; path=/; max-age=86400;`;

      await router.push('/');
      location.reload();
    } else {
      error.value = response.data.message || '登陆失败';
    }
  } catch (err) {
    alert(err)
    error.value = err.response?.data?.message || '网络故障，请稍后再试';
  }
};
</script>
