<template>
  <div class="announcement-detail min-h-screen bg-gray-50 py-8">
    <div class="max-w-4xl mx-auto px-4">
      <!-- 返回按钮 -->
      <div class="mb-6">
        <button @click="goBack" class="flex items-center text-blue-600 hover:text-blue-800 transition-colors">
          <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path>
          </svg>
          返回公告列表
        </button>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="text-center py-12">
        <div class="text-gray-500 text-lg">加载中...</div>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="error" class="text-center py-12">
        <div class="text-red-500 text-lg">{{ error }}</div>
      </div>

      <!-- 公告内容 -->
      <div v-else-if="announcement" class="bg-white rounded-lg shadow-lg p-8">
        <!-- 公告标题 -->
        <div class="text-center mb-8">
          <h1 class="text-3xl font-bold text-gray-900 mb-4">{{ announcement.title }}</h1>
          <div class="flex justify-center items-center space-x-4 text-sm text-gray-500">
            <span class="px-3 py-1 bg-blue-100 text-blue-800 rounded-full font-medium">
              {{ getCategoryText(announcement.category) }}
            </span>
            <span>发布者: {{ announcement.creatorName }}</span>
            <span>发布时间: {{ formatDate(announcement.createdTime) }}</span>
          </div>
        </div>

        <!-- 分割线 -->
        <hr class="border-gray-200 mb-8">

        <!-- 公告正文 -->
        <div class="prose max-w-none mx-auto">
          <div class="text-gray-700 text-lg leading-relaxed whitespace-pre-wrap text-center">
            {{ announcement.content }}
          </div>
        </div>

        <!-- 底部信息 -->
        <div class="mt-12 pt-6 border-t border-gray-200 text-center text-sm text-gray-500">
          <p v-if="announcement.updatedTime && announcement.updatedTime !== announcement.createdTime">
            最后更新: {{ formatDate(announcement.updatedTime) }}
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { announcementApi } from '@/api/announcement'

const router = useRouter()
const route = useRoute()

const announcement = ref(null)
const loading = ref(true)
const error = ref(null)

const categoryMap = {
  'java': 'Java',
  'frontend': '前端',
  'backend': '后端',
  'python': 'Python'
}

const getCategoryText = (category) => categoryMap[category] || category

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const fetchAnnouncementDetail = async () => {
  try {
    loading.value = true
    error.value = null

    const id = route.params.id
    const response = await announcementApi.getAnnouncementDetail(id)
    announcement.value = response.data.data
  } catch (err) {
    error.value = err.message || '获取公告详情失败'
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.push('/announcements')
}

onMounted(() => {
  fetchAnnouncementDetail()
})
</script>

<style scoped>
.prose {
  max-width: none;
}

.whitespace-pre-wrap {
  white-space: pre-wrap;
}
</style>