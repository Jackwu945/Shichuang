<template>
  <div class="announcement-management p-6">
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-900">公告管理</h1>
      <p class="mt-2 text-sm text-gray-600">创建和管理您的公告，提交审核后等待管理员审批</p>
    </div>

    <!-- 新增公告按钮 -->
    <div class="mb-6">
      <button @click="showCreateForm = true"
              class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-md text-sm font-medium">
        新增公告
      </button>
    </div>

    <!-- 创建/编辑公告表单 -->
    <div v-if="showCreateForm || editingAnnouncement" class="mb-8 bg-white shadow rounded-lg p-6">
      <h2 class="text-lg font-medium text-gray-900 mb-4">
        {{ editingAnnouncement ? '编辑公告' : '新增公告' }}
      </h2>

      <form @submit.prevent="saveAnnouncement" class="space-y-4">
        <div>
          <label for="title" class="block text-sm font-medium text-gray-700">标题</label>
          <input id="title" v-model="form.title" type="text" required
                 class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                 placeholder="请输入公告标题" />
        </div>

        <div>
          <label for="category" class="block text-sm font-medium text-gray-700">分类</label>
          <select id="category" v-model="form.category" required
                  class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500">
            <option value="">请选择分类</option>
            <option value="java">Java</option>
            <option value="frontend">前端</option>
            <option value="backend">后端</option>
            <option value="python">Python</option>
          </select>
        </div>

        <div>
          <label for="content" class="block text-sm font-medium text-gray-700">内容</label>
          <textarea id="content" v-model="form.content" rows="6" required
                    class="mt-1 block w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                    placeholder="请输入公告内容"></textarea>
        </div>

        <div class="flex justify-end space-x-3">
          <button type="button" @click="cancelForm"
                  class="bg-gray-300 hover:bg-gray-400 text-gray-700 px-4 py-2 rounded-md text-sm font-medium">
            取消
          </button>
          <button type="submit"
                  class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-md text-sm font-medium">
            {{ editingAnnouncement ? '更新' : '保存' }}
          </button>
        </div>
      </form>
    </div>

    <!-- 公告列表 -->
    <div class="bg-white shadow rounded-lg">
      <div class="px-6 py-4 border-b border-gray-200">
        <h2 class="text-lg font-medium text-gray-900">我的公告</h2>
      </div>

      <div v-if="loading" class="p-6 text-center">
        <div class="text-gray-500">加载中...</div>
      </div>

      <div v-else-if="error" class="p-6 text-center">
        <div class="text-red-500">{{ error }}</div>
      </div>

      <div v-else-if="announcements.length === 0" class="p-6 text-center">
        <div class="text-gray-500">暂无公告</div>
      </div>

      <div v-else class="divide-y divide-gray-200">
        <div v-for="announcement in announcements" :key="announcement.id" class="p-6 hover:bg-gray-50">
          <div class="flex items-start justify-between">
            <div class="flex-1">
              <div class="flex items-center space-x-2 mb-2">
                <h3 class="text-lg font-medium text-gray-900">{{ announcement.title }}</h3>
                <span :class="getStatusClass(announcement.status)" class="px-2 py-1 text-xs font-medium rounded-full">
                  {{ getStatusText(announcement.status) }}
                </span>
                <span class="px-2 py-1 text-xs font-medium bg-gray-100 text-gray-800 rounded-full">
                  {{ getCategoryText(announcement.category) }}
                </span>
              </div>

              <p class="text-gray-600 mb-2 line-clamp-2">{{ announcement.content }}</p>

              <div class="text-sm text-gray-500">
                创建时间: {{ formatDate(announcement.createdTime) }}
                <span v-if="announcement.reviewTime" class="ml-4">
                  审核时间: {{ formatDate(announcement.reviewTime) }}
                </span>
              </div>

              <div v-if="announcement.reviewComment && announcement.status === 2" class="mt-2 p-2 bg-red-50 rounded">
                <p class="text-sm text-red-600">
                  <strong>拒绝原因:</strong> {{ announcement.reviewComment }}
                </p>
              </div>
            </div>

            <div class="ml-4 flex space-x-2">
              <!-- 编辑按钮 - 只有草稿和被拒绝的可以编辑 -->
              <button v-if="announcement.status === -1 || announcement.status === 2"
                      @click="editAnnouncement(announcement)" class="text-blue-600 hover:text-blue-800 text-sm font-medium">
                编辑
              </button>

              <!-- 提交审核按钮 - 只有草稿状态可以提交 -->
              <button v-if="announcement.status === -1" @click="submitForReview(announcement.id)"
                      class="text-green-600 hover:text-green-800 text-sm font-medium">
                提交审核
              </button>

              <!-- 删除按钮 - 只有草稿和被拒绝的可以删除 -->
              <button v-if="announcement.status === -1 || announcement.status === 2"
                      @click="deleteAnnouncement(announcement.id)"
                      class="text-red-600 hover:text-red-800 text-sm font-medium">
                删除
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { announcementApi } from '@/api/announcement'

const announcements = ref([])
const loading = ref(true)
const error = ref(null)
const showCreateForm = ref(false)
const editingAnnouncement = ref(null)

const form = ref({
  title: '',
  content: '',
  category: ''
})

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

const fetchAnnouncements = async () => {
  try {
    loading.value = true
    error.value = null
    const response = await announcementApi.student.getMyAnnouncements()
    announcements.value = response.data.data
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

const saveAnnouncement = async () => {
  console.log('=== saveAnnouncement 方法被调用 ===');
  console.log('form.value:', form.value);
  console.log('editingAnnouncement.value:', editingAnnouncement.value);

  try {
    error.value = null
    if (editingAnnouncement.value) {
      console.log('执行更新操作');
      await announcementApi.student.updateAnnouncement(editingAnnouncement.value.id, form.value)
    } else {
      console.log('执行创建操作，发送数据:', form.value);
      console.log('调用 announcementApi.student.createAnnouncement');
      const result = await announcementApi.student.createAnnouncement(form.value);
      console.log('创建结果:', result);
    }
    cancelForm()
    fetchAnnouncements()
  } catch (err) {
    console.error('saveAnnouncement 错误:', err);
    error.value = err.message
  }
}

const editAnnouncement = (announcement) => {
  form.value = {
    title: announcement.title,
    content: announcement.content,
    category: announcement.category
  }
  editingAnnouncement.value = announcement
  showCreateForm.value = false
}

const cancelForm = () => {
  form.value = {
    title: '',
    content: '',
    category: ''
  }
  showCreateForm.value = false
  editingAnnouncement.value = null
}

const submitForReview = async (id) => {
  if (!confirm('确定要提交审核吗？提交后将无法修改。')) {
    return
  }

  try {
    error.value = null
    await announcementApi.student.submitForReview(id)
    fetchAnnouncements()
  } catch (err) {
    error.value = err.message
  }
}

const deleteAnnouncement = async (id) => {
  if (!confirm('确定要删除这个公告吗？')) {
    return
  }

  try {
    error.value = null
    await announcementApi.student.deleteAnnouncement(id)
    fetchAnnouncements()
  } catch (err) {
    error.value = err.message
  }
}

onMounted(() => {
  fetchAnnouncements()
})
</script>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>