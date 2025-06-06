<template>
  <link href="../output.css" rel="stylesheet" />
  <main class="flex items-center justify-center min-h-screen bg-gradient-to-br from-blue-50 to-blue-100 px-4">
    <section class="w-full max-w-md bg-white rounded-2xl shadow-lg p-8 space-y-6">
      <h1 class="text-3xl font-bold text-center text-gray-800">实训平台学生注册</h1>

      <form @submit.prevent="register" class="space-y-5">
        <div>
          <label for="username" class="block mb-1 text-sm font-medium text-gray-700">Username</label>
          <input
              id="姓名"
              type="text"
              v-model="form.username"
              placeholder="输入真实姓名"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition"
              required
          />
        </div>

        <div>
          <label for="password" class="block mb-1 text-sm font-medium text-gray-700">Password</label>
          <input
              id="密码"
              type="password"
              v-model="form.password"
              placeholder="请输入高强度的密码"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition"
              required
          />
        </div>

        <div>
          <label for="email" class="block mb-1 text-sm font-medium text-gray-700">Email</label>
          <input
              id="电子邮箱"
              type="email"
              v-model="form.email"
              placeholder="如需个人验证，请使用学校邮箱"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition"
              required
          />
        </div>

        <div>
          <label for="phone" class="block mb-1 text-sm font-medium text-gray-700">Phone</label>
          <input
              id="手机号码"
              type="text"
              v-model="form.phone"
              placeholder="手机号"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-400 focus:outline-none transition"
              required
          />
        </div>

        <div v-if="error" class="text-sm text-red-500">{{ error }}</div>

        <button
            type="submit"
            class="w-full py-2.5 text-white bg-blue-600 rounded-xl shadow hover:bg-blue-700 transition duration-200 active:scale-95"
        >
          Register
        </button>
      </form>

      <p class="text-sm text-center text-gray-600">
        Already have an account?
        <router-link to="/login" class="text-blue-500 hover:underline">Log in</router-link>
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
  email: '',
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
      error.value = response.data.message || 'Registration failed';
    }
  } catch (err) {
    if (err.response && err.response.status === 400) {
      const validationErrors = err.response.data;
      error.value = Object.values(validationErrors).join(', ');
    } else {
      error.value = err.response?.data?.message || 'Registration failed';
    }
  }
};
</script>
