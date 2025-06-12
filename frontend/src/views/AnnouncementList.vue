<template>
  <div class="announcement-list p-6">
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-900">公告中心</h1>
      <p class="mt-2 text-sm text-gray-600">查看最新的公告信息</p>
    </div>

    <!-- 分类筛选 -->
    <div class="mb-6">
      <div class="flex flex-wrap gap-2">
        <button @click="selectedCategory = ''" :class="[
          selectedCategory === ''
            ? 'bg-blue-600 text-white'
            : 'bg-gray-200 text-gray-700 hover:bg-gray-300',
          'px-4 py-2 rounded-md text-sm font-medium'
        ]">
          全部
        </button>
        <button v-for="category in categories" :key="category.code" @click="selectedCategory = category.code" :class="[
          selectedCategory === category.code
            ? 'bg-blue-600 text-white'
            : 'bg-gray-200 text-gray-700 hover:bg-gray-300',
          'px-4 py-2 rounded-md text-sm font-medium'
        ]">
          {{ category.name }}
        </button>
      </div>
    </div>

    <!-- 公告列表 -->
    <div v-if="loading" class="text-center py-8">
      <div class="text-gray-500">加载中...</div>
    </div>

    <div v-else-if="error" class="text-center py-8">
      <div class="text-red-500">{{ error }}</div>
    </div>

    <div v-else-if="announcements.length === 0" class="text-center py-8">
      <div class="text-gray-500">暂无公告</div>
    </div>

    <div v-else class="space-y-4">
      <div v-for="announcement in announcements" :key="announcement.id"
           class="bg-white shadow rounded-lg p-6 hover:shadow-md transition-shadow cursor-pointer"
           @click="goToDetail(announcement.id)">
        <div class="flex items-start justify-between mb-4">
          <div class="flex-1">
            <div class="flex items-center space-x-2 mb-2">
              <h3 class="text-lg font-semibold text-gray-900">{{ announcement.title }}</h3>
              <span class="px-2 py-1 text-xs font-medium bg-blue-100 text-blue-800 rounded-full">
                {{ getCategoryText(announcement.category) }}
              </span>
            </div>

            <div class="text-sm text-gray-500 mb-3">
              发布者: {{ announcement.creatorName }} |
              发布时间: {{ formatDate(announcement.createdTime) }}
            </div>

            <div class="prose max-w-none">
              <p class="text-gray-700 line-clamp-3">{{ announcement.content }}</p>
            </div>
          </div>
        </div>

        <div class="flex justify-end">
          <span class="text-blue-600 text-sm font-medium hover:text-blue-800">
            查看详情 →
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { announcementApi } from '@/api/announcement'

const router = useRouter()

const announcements = ref([])
const loading = ref(true)
const error = ref(null)
const selectedCategory = ref('')

const categories = [
  { code: 'java', name: 'Java' },
  { code: 'frontend', name: '前端' },
  { code: 'backend', name: '后端' },
  { code: 'python', name: 'Python' }
]

const categoryMap = {
  'java': 'Java',
  'frontend': '前端',
  'backend': '后端',
  'python': 'Python'
}

const getCategoryText = (category) => categoryMap[category] || category

const formatDate = (dateString) => {
  return new Date(dateString).toLocaleString('zh-CN')
}

const fetchAnnouncements = async () => {
  try {
    loading.value = true
    error.value = null

    let response
    if (selectedCategory.value) {
      response = await announcementApi.getAnnouncementsByCategory(selectedCategory.value)
    } else {
      response = await announcementApi.getActiveAnnouncements()
    }

    announcements.value = response.data.data
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/announcements/${id}`)
}

// 监听分类变化
watch(selectedCategory, () => {
  fetchAnnouncements()
})

onMounted(() => {
  fetchAnnouncements()
})
</script>

<style scoped>
.line-clamp-3 {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.prose {
  max-width: none;
}
</style>