<script>
import AdminLayout from './AdminLayout.vue'
</script>

<template>
  <div class="flex h-screen">
    <AdminLayout />
    <div class="flex-1 p-8">
      <h1 class="text-3xl font-bold text-gray-900">Welcome to Admin's space</h1>
      <p class="mt-4 text-gray-600">This is the home page for admin.</p>
    </div>
  </div>
</template>

<style scoped></style>

<script setup>
/*
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const isAdmin = ref(false);
const router = useRouter();

onMounted(async () => {
  try {
    // 从 cookie 中获取 token
    const getCookie = (name) => {
      const value = `; ${document.cookie}`;
      const parts = value.split(`; ${name}=`);
      if (parts.length === 2) return parts.pop().split(';').shift();
    };
    const token = getCookie('token');
    const res = await axios.get('http://localhost:8080/api/users/role', {
      headers: {
        Authorization: `${token}`
      }
    });

    if (res.data.success === true && res.data.data === "admin") {
      isAdmin.value = true;
    } else {
      alert("您没有权限访问此页面");
      await router.push('/');
    }
  } catch (err) {
    alert(err)
    console.error('权限校验失败', err);
    router.push('/');
  }
});
*/
</script>