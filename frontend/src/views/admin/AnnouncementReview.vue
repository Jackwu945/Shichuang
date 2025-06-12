<template>
  <div class="announcement-review p-6">
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-900">公告审核</h1>
      <p class="mt-2 text-sm text-gray-600">审核学生提交的公告，决定是否通过并发布</p>
    </div>

    <!-- 标签页切换 -->
    <div class="mb-6">
      <nav class="flex space-x-8" aria-label="Tabs">
        <button @click="activeTab = 'pending'" :class="[
          activeTab === 'pending'
            ? 'border-blue-500 text-blue-600'
            : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300',
          'whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm'
        ]">
          待审核 ({{ pendingCount }})
        </button>
        <button @click="activeTab = 'reviewed'" :class="[
          activeTab === 'reviewed'
            ? 'border-blue-500 text-blue-600'
            : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300',
          'whitespace-nowrap py-2 px-1 border-b-2 font-medium text-sm'
        ]">
          已审核
        </button>
      </nav>
    </div>

    <!-- 待审核列表 -->
    <div v-if="activeTab === 'pending'" class="space-y-4">
      <div v-if="pendingLoading" class="text-center py-8">
        <div class="text-gray-500">加载中...</div>
      </div>

      <div v-else-if="pendingError" class="text-center py-8">
        <div class="text-red-500">{{ pendingError }}</div>
      </div>

      <div v-else-if="pendingAnnouncements.length === 0" class="text-center py-8">
        <div class="text-gray-500">暂无待审核的公告</div>
      </div>

      <div v-else class="space-y-4">
        <div v-for="announcement in pendingAnnouncements" :key="announcement.id" class="bg-white shadow rounded-lg p-6">
          <div class="flex justify-between items-start mb-4">
            <div class="flex-1">
              <div class="flex items-center space-x-2 mb-2">
                <h3 class="text-lg font-semibold text-gray-900">{{ announcement.title }}</h3>
                <span class="px-2 py-1 text-xs font-medium bg-yellow-100 text-yellow-800 rounded-full">
                  待审核
                </span>
                <span class="px-2 py-1 text-xs font-medium bg-gray-100 text-gray-800 rounded-full">
                  {{ getCategoryText(announcement.category) }}
                </span>
              </div>

              <div class="text-sm text-gray-500 mb-3">
                创建者: {{ announcement.creatorName }} |
                提交时间: {{ formatDate(announcement.updatedTime) }}
              </div>

              <div class="prose max-w-none">
                <p class="text-gray-700 whitespace-pre-wrap">{{ announcement.content }}</p>
              </div>
            </div>
          </div>

          <div class="flex justify-end space-x-3 pt-4 border-t border-gray-200">
            <button @click="openReviewModal(announcement, false)"
                    class="bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-md text-sm font-medium">
              拒绝
            </button>
            <button @click="openReviewModal(announcement, true)"
                    class="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-md text-sm font-medium">
              通过
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 已审核列表 -->
    <div v-if="activeTab === 'reviewed'" class="space-y-4">
      <div v-if="reviewedLoading" class="text-center py-8">
        <div class="text-gray-500">加载中...</div>
      </div>

      <div v-else-if="reviewedError" class="text-center py-8">
        <div class="text-red-500">{{ reviewedError }}</div>
      </div>

      <div v-else-if="reviewedAnnouncements.length === 0" class="text-center py-8">
        <div class="text-gray-500">暂无已审核的公告</div>
      </div>

      <div v-else class="space-y-4">
        <div v-for="announcement in reviewedAnnouncements" :key="announcement.id"
             class="bg-white shadow rounded-lg p-6">
          <div class="flex justify-between items-start mb-4">
            <div class="flex-1">
              <div class="flex items-center space-x-2 mb-2">
                <h3 class="text-lg font-semibold text-gray-900">{{ announcement.title }}</h3>
                <span :class="getStatusClass(announcement.status)" class="px-2 py-1 text-xs font-medium rounded-full">
                  {{ getStatusText(announcement.status) }}
                </span>
                <span class="px-2 py-1 text-xs font-medium bg-gray-100 text-gray-800 rounded-full">
                  {{ getCategoryText(announcement.category) }}
                </span>
                <span v-if="announcement.status === 1 && announcement.active"
                      class="px-2 py-1 text-xs font-medium bg-blue-100 text-blue-800 rounded-full">
                  已发布
                </span>
                <span v-else-if="announcement.status === 1 && !announcement.active"
                      class="px-2 py-1 text-xs font-medium bg-gray-100 text-gray-800 rounded-full">
                  未发布
                </span>
              </div>

              <div class="text-sm text-gray-500 mb-3">
                创建者: {{ announcement.creatorName }} |
                审核者: {{ announcement.reviewerName }} |
                审核时间: {{ formatDate(announcement.reviewTime) }}
              </div>

              <div v-if="announcement.reviewComment" class="mb-3 p-2 bg-gray-50 rounded">
                <p class="text-sm text-gray-600">
                  <strong>审核备注:</strong> {{ announcement.reviewComment }}
                </p>
              </div>

              <div class="prose max-w-none">
                <p class="text-gray-700 whitespace-pre-wrap line-clamp-3">{{ announcement.content }}</p>
              </div>
            </div>
          </div>

          <div v-if="announcement.status === 1" class="flex justify-end space-x-3 pt-4 border-t border-gray-200">
            <button v-if="!announcement.active" @click="publishAnnouncement(announcement.id)"
                    class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-md text-sm font-medium">
              发布
            </button>
            <button v-else @click="unpublishAnnouncement(announcement.id)"
                    class="bg-gray-600 hover:bg-gray-700 text-white px-4 py-2 rounded-md text-sm font-medium">
              取消发布
            </button>
            <button @click="deleteAnnouncement(announcement.id)"
                    class="bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-md text-sm font-medium">
              删除
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 审核模态框 -->
    <div v-if="showReviewModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
      <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
        <div class="mt-3">
          <h3 class="text-lg font-medium text-gray-900 mb-4">
            {{ reviewForm.approved ? '通过审核' : '拒绝审核' }}
          </h3>

          <div class="mb-4">
            <label for="reviewComment" class="block text-sm font-medium text-gray-700 mb-2">
              {{ reviewForm.approved ? '审核备注（可选）' : '拒绝原因' }}
            </label>
            <textarea id="reviewComment" v-model="reviewForm.reviewComment" rows="4" :required="!reviewForm.approved"
                      class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                      :placeholder="reviewForm.approved ? '请输入审核备注...' : '请输入拒绝原因...'"></textarea>
          </div>

          <div v-if="reviewForm.approved" class="mb-4">
            <label class="flex items-center">
              <input type="checkbox" v-model="reviewForm.publishImmediately"
                     class="rounded border-gray-300 text-blue-600 shadow-sm focus:border-blue-300 focus:ring focus:ring-blue-200 focus:ring-opacity-50" />
              <span class="ml-2 text-sm text-gray-700">立即发布</span>
            </label>
          </div>

          <div class="flex justify-end space-x-3">
            <button @click="closeReviewModal"
                    class="bg-gray-300 hover:bg-gray-400 text-gray-700 px-4 py-2 rounded-md text-sm font-medium">
              取消
            </button>
            <button @click="submitReview" :class="[
              reviewForm.approved
                ? 'bg-green-600 hover:bg-green-700'
                : 'bg-red-600 hover:bg-red-700',
              'text-white px-4 py-2 rounded-md text-sm font-medium'
            ]">
              确认{{ reviewForm.approved ? '通过' : '拒绝' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { api } from '@/utils/request'

const activeTab = ref('pending')
const pendingAnnouncements = ref([])
const reviewedAnnouncements = ref([])
const pendingLoading = ref(true)
const reviewedLoading = ref(false)
const pendingError = ref(null)
const reviewedError = ref(null)

const showReviewModal = ref(false)
const currentAnnouncement = ref(null)
const reviewForm = ref({
  approved: false,
  reviewComment: '',
  publishImmediately: false
})

const pendingCount = computed(() => pendingAnnouncements.value.length)

const statusMap = {
  '-1': { text: '草稿', class: 'bg-gray-100 text-gray-800' },
  0: { text: '待审核', class: 'bg-yellow-100 text-yellow-800' },
  1: { text: '已通过', class: 'bg-green-100 text-green-800' },
  2: { text: '已拒绝', class: 'bg-red-100 text-red-800' }
}

const categoryMap = {
  'java': 'Java',
  'frontend': '前端',
  'backend': '后端',
  'python': 'Python'
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusClass = (status) => statusMap[status]?.class || 'bg-gray-100 text-gray-800'
const getCategoryText = (category) => categoryMap[category] || category

const formatDate = (dateString) => {
  return new Date(dateString).toLocaleString('zh-CN')
}

const fetchPendingAnnouncements = async () => {
  try {
    pendingLoading.value = true
    pendingError.value = null
    const response = await api.get('/announcements/admin/pending')

    if (response.data.success) {
      pendingAnnouncements.value = response.data.data
    } else {
      pendingError.value = response.data.message || '获取待审核公告失败'
    }
  } catch (err) {
    pendingError.value = err.message || '网络错误'
  } finally {
    pendingLoading.value = false
  }
}

const fetchReviewedAnnouncements = async () => {
  try {
    reviewedLoading.value = true
    reviewedError.value = null
    const response = await api.get('/announcements/admin/reviewed')

    if (response.data.success) {
      reviewedAnnouncements.value = response.data.data
    } else {
      reviewedError.value = response.data.message || '获取已审核公告失败'
    }
  } catch (err) {
    reviewedError.value = err.message || '网络错误'
  } finally {
    reviewedLoading.value = false
  }
}

const openReviewModal = (announcement, approved) => {
  currentAnnouncement.value = announcement
  reviewForm.value = {
    approved,
    reviewComment: '',
    publishImmediately: approved
  }
  showReviewModal.value = true
}

const closeReviewModal = () => {
  showReviewModal.value = false
  currentAnnouncement.value = null
  reviewForm.value = {
    approved: false,
    reviewComment: '',
    publishImmediately: false
  }
}

const submitReview = async () => {
  if (!reviewForm.value.approved && !reviewForm.value.reviewComment.trim()) {
    alert('请输入拒绝原因')
    return
  }

  try {
    await api.post(`/announcements/admin/${currentAnnouncement.value.id}/review`, reviewForm.value)

    closeReviewModal()
    fetchPendingAnnouncements()
    if (activeTab.value === 'reviewed') {
      fetchReviewedAnnouncements()
    }
  } catch (err) {
    alert(err.message || '审核失败')
  }
}

const publishAnnouncement = async (id) => {
  try {
    await api.post(`/announcements/admin/${id}/publish`, {})

    fetchReviewedAnnouncements()
  } catch (err) {
    alert(err.message || '发布失败')
  }
}

const unpublishAnnouncement = async (id) => {
  if (!confirm('确定要取消发布这个公告吗？')) {
    return
  }

  try {
    await api.post(`/announcements/admin/${id}/unpublish`, {})

    fetchReviewedAnnouncements()
  } catch (err) {
    alert(err.message || '取消发布失败')
  }
}

const deleteAnnouncement = async (id) => {
  if (!confirm('确定要删除这个公告吗？此操作不可恢复。')) {
    return
  }

  try {
    await api.delete(`/announcements/admin/${id}`)

    fetchReviewedAnnouncements()
  } catch (err) {
    alert(err.message || '删除失败')
  }
}

// 监听标签页切换
const handleTabChange = () => {
  if (activeTab.value === 'reviewed' && reviewedAnnouncements.value.length === 0) {
    fetchReviewedAnnouncements()
  }
}

// 使用 watch 监听 activeTab 变化
import { watch } from 'vue'
watch(activeTab, handleTabChange)

onMounted(() => {
  fetchPendingAnnouncements()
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