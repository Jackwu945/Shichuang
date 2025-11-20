<template>
  <div v-if="isteacher" class="p-8">
    <h1 class="text-2xl font-bold text-gray-800 mb-4">👑 用户管理示例区域</h1>
    <p class="text-gray-600">只有管理员可以看到这个内容。</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const isteacher = ref(false);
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
    const res = await axios.get('/api/users/role', {
      headers: {
        Authorization: `${token}`
      }
    });

    if (res.data.success === true && res.data.data === "teacher") {
      isteacher.value = true;
    } else {
      await router.push('/');
    }
  } catch (err) {
    alert(err)
    console.error('权限校验失败', err);
    router.push('/');
  }
});
</script>
