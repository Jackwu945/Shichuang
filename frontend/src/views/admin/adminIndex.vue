<script setup>
import Sidebar from './Sidebar.vue'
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

</script>

<template>
  <div class="flex h-screen">
    <Sidebar />
    <main class="flex-1 overflow-y-auto p-6 bg-gray-50">
      <router-view />
    </main>
  </div>
</template>

<style scoped></style>
