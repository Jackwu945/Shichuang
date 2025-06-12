<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-100">
    <div class="announcement-list bg-white p-6 sm:p-8 rounded-2xl shadow-md w-full max-w-3xl">
  <div class="announcement-list bg-white p-6 sm:p-8 rounded-2xl shadow-md">
    <div class="flex items-center mb-6 gap-2">
      <svg class="w-6 h-6 text-blue-600" fill="none" stroke="currentColor" stroke-width="2"
           viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round"
              d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
      </svg>
      <h1 class="text-2xl font-semibold text-gray-800">最新公告</h1>
    </div>

    <div class="bg-white border rounded-xl shadow-sm p-6 space-y-6">
      <div v-if="loading" class="text-center py-10 text-gray-500">
        <svg class="animate-spin mx-auto h-8 w-8 text-blue-600" viewBox="0 0 24 24">
          <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4" fill="none" />
          <path class="opacity-75" fill="currentColor"
                d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
        </svg>
        <p class="mt-3">正在加载公告...</p>
      </div>

      <div v-else-if="error" class="p-4 bg-red-100 text-red-700 rounded-md">
        {{ error }}
      </div>

      <div v-else-if="announcements.length === 0" class="text-center text-gray-500 py-6">
        暂无公告
      </div>

      <div v-else class="grid gap-6">
        <div v-for="announcement in announcements" :key="announcement.id"
             class="bg-gray-50 border border-gray-200 rounded-xl p-5 hover:shadow-lg transition-shadow duration-300">
          <div class="flex justify-between items-start gap-4">
            <h2 class="text-lg sm:text-xl font-semibold text-gray-900">
              {{ announcement.title }}
            </h2>
            <span
                class="inline-flex items-center gap-1 px-3 py-1 text-xs font-medium rounded-full"
                :class="announcement.active
                  ? 'bg-green-100 text-green-700'
                  : 'bg-gray-200 text-gray-700'"
            >
              <svg v-if="announcement.active" class="w-3.5 h-3.5" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8.414 8.414a1 1 0 01-1.414 0L3.293 11.12a1 1 0 011.414-1.414l3.586 3.586L15.293 5.293a1 1 0 011.414 0z" clip-rule="evenodd" />
              </svg>
              {{ announcement.active ? '已发布' : '草稿' }}
            </span>
          </div>

          <div class="mt-2 text-gray-700 whitespace-pre-line leading-relaxed">
            {{ announcement.content }}
          </div>

          <div class="mt-4 text-sm text-gray-500 flex flex-col sm:flex-row sm:justify-between sm:items-center gap-1">
            <span>发布人：{{ announcement.creator_name }}</span>
            <span>时间：{{ formatDate(announcement.created_time) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
    </div>
  </div>
</template>


<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const announcements = ref([]);
const loading = ref(true);
const error = ref(null);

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

// Helper function to get cookie by name
const getCookie = (name) => {
  const value = `; ${document.cookie}`;
  const parts = value.split(`; ${name}=`);
  if (parts.length === 2) return parts.pop().split(';').shift();
  return null;
};

const fetchAnnouncements = async () => {
  try {
    loading.value = true;
    const token = getCookie('token');
    const response = await axios.get('http://localhost:8080/api/announcements', {
      headers: { Authorization: `${token}` }
    });

    if (response.data.success) {
      // Filter to only show active announcements for regular users
      announcements.value = response.data.data.filter(a => a.active);
    } else {
      error.value = response.data.message || '获取公告失败';
    }
  } catch (err) {
    error.value = err.message || '获取数据时发生错误';
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchAnnouncements();
});
</script>

<style scoped>
.announcement-list {
  max-width: 1000px;
  margin: 0 auto;
}
</style>