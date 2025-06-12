<template>
  <div class="max-w-md mx-auto p-6 bg-white rounded-lg shadow-md">
    <h1 class="text-2xl font-bold mb-6">修改密码</h1>
    
    <form @submit.prevent="changePassword" class="space-y-4">
      <div>
        <label for="currentPassword" class="block text-sm font-medium text-gray-700">当前密码</label>
        <input
          id="currentPassword"
          v-model="form.oldPassword"
          type="password"
          required
          class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
        />
      </div>
      
      <div>
        <label for="newPassword" class="block text-sm font-medium text-gray-700">新密码</label>
        <input
          id="newPassword"
          v-model="form.newPassword"
          type="password"
          required
          class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
        />
      </div>
      
      <div>
        <label for="confirmPassword" class="block text-sm font-medium text-gray-700">确认新密码</label>
        <input
          id="confirmPassword"
          v-model="form.confirmPassword"
          type="password"
          required
          class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-blue-500 focus:border-blue-500"
        />
      </div>
      
      <div v-if="error" class="text-sm text-red-600">{{ error }}</div>
      
      <button
        type="submit"
        class="w-full py-2 px-4 bg-blue-600 text-white rounded-md hover:bg-blue-700 transition"
        :disabled="loading"
      >
        <span v-if="loading">处理中...</span>
        <span v-else>确认修改</span>
      </button>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const form = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
});

const error = ref('');
const loading = ref(false);
const router = useRouter();

const changePassword = async () => {
  if (form.value.newPassword !== form.value.confirmPassword) {
    error.value = '两次输入的新密码不一致';
    return;
  }

  try {
    loading.value = true;
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    
    const response = await axios.post('http://localhost:8080/api/users/changePassword', {
      oldPassword: form.value.oldPassword,  
      newPassword: form.value.newPassword
    }, {
      headers: {
        'Authorization': token
      }
    });
    
    if (response.data.success) {
      alert('密码修改成功');
      router.push('/');
    } else {
      error.value = response.data.message || '密码修改失败';
    }
  } catch (err) {
    error.value = err.response?.data?.message || '网络错误，请稍后再试';
  } finally {
    loading.value = false;
  }
};

</script>