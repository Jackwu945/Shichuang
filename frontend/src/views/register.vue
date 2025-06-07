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
  <link href="../output.css" rel="stylesheet" />
  <main class="animated-bg flex items-center justify-center min-h-screen px-4">
    <section class="w-full max-w-md bg-white/90 backdrop-blur-sm rounded-2xl shadow-lg p-8 space-y-6">
      <h1 class="text-3xl font-bold text-center text-gray-800">实训平台账号注册</h1>

      <form @submit.prevent="register" class="space-y-5">
        <div>
          <label for="username" class="block mb-1 text-sm font-medium text-gray-700">姓名</label>
          <input
              id="username"
              type="text"
              v-model="form.username"
              placeholder="输入真实姓名"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition"
              required
          />
        </div>

        <div>
          <label for="password" class="block mb-1 text-sm font-medium text-gray-700">密码</label>
          <input
              id="password"
              type="password"
              v-model="form.password"
              placeholder="请输入高强度的密码"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition"
              required
          />
        </div>

        <div>
          <label for="identityCard" class="block mb-1 text-sm font-medium text-gray-700">学生号/工号</label>
          <input
              id="identityCard"
              type="text"
              v-model="form.identityCard"
              placeholder="请输入您的学生号或工号"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition"
              required
          />
        </div>

        <div>
          <label for="phone" class="block mb-1 text-sm font-medium text-gray-700">手机号码</label>
          <input
              id="phone"
              type="text"
              v-model="form.phone"
              placeholder="手机号"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition"
              required
          />
        </div>

        <div v-if="error" class="p-3 bg-red-50 border border-red-200 rounded-lg text-sm text-red-600">{{ error }}</div>

        <button
            type="submit"
            class="w-full py-2.5 text-white bg-blue-600 rounded-xl shadow hover:bg-blue-700 transition duration-200 active:scale-95"
        >
          注册
        </button>
      </form>

      <p class="text-sm text-center text-gray-600">
        已有账号?
        <router-link to="/login" class="text-blue-500 hover:underline">登录</router-link>
      </p>
    </section>
  </main>
</template>

<script setup>
  import { ref } from 'vue';
  import axios from 'axios';
  import { useRouter } from 'vue-router';

  const form = ref({
    username: '',
    password: '',
    identityCard: '',
    phone: ''
  });

  const error = ref('');
  const router = useRouter();

  const register = async () => {
    try {
      const response = await axios.post('http://localhost:8080/api/users/register', form.value);
      if (response.data.code === 200 || response.data.success) {
        alert('注册成功！请登录。');
        router.push('/login');
      } else {
        error.value = response.data.message || '注册失败，请重试';
      }
    } catch (err) {
      if (err.response && err.response.status === 400) {
        const validationErrors = err.response.data;
        error.value = Object.values(validationErrors).join(', ');
      } else {
        error.value = err.response?.data?.message || '注册失败，请联系管理员';
      }
    }
  };
</script>