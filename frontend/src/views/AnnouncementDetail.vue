<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import axios from 'axios';

const route = useRoute();
const router = useRouter();
const id = route.params.id;

const announcement = ref(null);
const loading = ref(true);
const error = ref(null);

const getCookie = (name) => {
  const value = `; ${document.cookie}`;
  const parts = value.split(`; ${name}=`);
  if (parts.length === 2) return parts.pop().split(';').shift();
  return null;
};

const fetchAnnouncement = async () => {
  try {
    loading.value = true;
    const token = getCookie('token');
    const res = await axios.get(`/api/announcements/${id}`, {
      headers: { Authorization: `${token}` }
    });
    if (res.data.success) {
      announcement.value = res.data.data;
    } else {
      error.value = res.data.message || '获取公告失败';
    }
  } catch (err) {
    error.value = err.message || '获取公告失败';
  } finally {
    loading.value = false;
  }
};

onMounted(fetchAnnouncement);

const formatDate = (dateString) => {
  if (!dateString) return '';
  return new Date(dateString).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

const goBack = () => {
  router.back();
};
</script>

<template>
  <div class="page-wrapper bg-sky-50 min-h-screen py-12">
    <div class="max-w-3xl mx-auto px-4">
      <div class="bg-white rounded-2xl shadow-lg p-8">
        <div v-if="loading" class="flex flex-col items-center justify-center py-16 text-gray-500">
          <div class="inline-block animate-spin rounded-full h-10 w-10 border-4 border-gray-300 border-t-blue-600 mb-4"></div>
          正在加载公告...
        </div>

        <div v-else-if="error" class="p-6 bg-red-50 text-red-700 rounded-md">{{ error }}</div>

        <div v-else-if="announcement">
          <div class="flex items-start justify-between gap-4">
            <div>
              <h1 class="text-3xl font-bold text-gray-900">{{ announcement.title }}</h1>
              <div class="mt-2 text-sm text-gray-500">
                <span class="mr-3">发布者：<span class="font-medium text-gray-700">{{ announcement.creator_name || '系统' }}</span></span>
                <span>时间：{{ formatDate(announcement.created_time) }}</span>
              </div>
            </div>
            <div class="text-right">
              <span
                :class="announcement.active ? 'bg-emerald-100 text-emerald-700' : 'bg-gray-100 text-gray-700'"
                class="px-3 py-1 rounded-full text-sm font-medium"
              >
                {{ announcement.active ? '已发布' : '草稿' }}
              </span>
            </div>
          </div>

          <div class="mt-6 prose max-w-none text-gray-700">
            <pre class="whitespace-pre-wrap">{{ announcement.content }}</pre>
          </div>

          <div class="mt-8 flex items-center justify-between">
            <button @click="goBack" class="px-4 py-2 rounded-md bg-gray-100 hover:bg-gray-200">返回</button>
            <div class="text-sm text-gray-500">公告 ID: {{ announcement.id }}</div>
          </div>
        </div>

        <div v-else class="py-8 text-center text-gray-500">未找到该公告或已被删除。</div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 保持简单样式，主要由 Tailwind 控制 */
</style>