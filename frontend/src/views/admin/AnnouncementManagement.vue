<template>
  <div class="announcement-management bg-white p-8 rounded-lg shadow">
    <h1 class="text-2xl font-bold mb-6 text-gray-800">公告管理</h1>

    <!-- Form Card -->
    <div class="bg-white border rounded-lg shadow-sm p-6 mb-8">
      <h2 class="text-lg font-semibold mb-4 flex items-center">
        <span v-if="isEditing" class="text-blue-600">编辑公告</span>
        <span v-else class="text-green-600">创建新公告</span>
      </h2>

      <form @submit.prevent="saveAnnouncement" class="space-y-4">
        <div class="space-y-2">
          <label for="title" class="block text-sm font-medium text-gray-700">标题:</label>
          <input
              id="title"
              v-model="form.title"
              class="block w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500"
              required
          />
        </div>

        <div class="space-y-2">
          <label for="content" class="block text-sm font-medium text-gray-700">内容:</label>
          <textarea
              id="content"
              v-model="form.content"
              rows="5"
              class="block w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500"
              required
          ></textarea>
        </div>

        <div class="flex items-center">
          <label class="inline-flex items-center">
            <input type="checkbox" v-model="form.active" class="rounded border-gray-300 text-blue-600 focus:ring-blue-500" />
            <span class="ml-2 text-sm text-gray-700">公开展示</span>
          </label>
        </div>

        <div class="flex space-x-3 pt-3">
          <button
              type="submit"
              class="inline-flex justify-center py-2 px-4 border border-transparent shadow-sm text-sm font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
          >
            {{ isEditing ? '更新公告' : '创建公告' }}
          </button>
          <button
              v-if="isEditing"
              type="button"
              @click="cancelEdit"
              class="inline-flex justify-center py-2 px-4 border border-gray-300 shadow-sm text-sm font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
          >
            取消
          </button>
        </div>
      </form>
    </div>

    <!-- Announcements List -->
    <div class="bg-white border rounded-lg shadow-sm p-6">
      <h2 class="text-lg font-semibold mb-4">所有公告</h2>

      <div v-if="loading" class="py-4 text-center text-gray-500">
        <div class="inline-block animate-spin rounded-full h-8 w-8 border-4 border-gray-300 border-t-blue-600 mb-2"></div>
        <p>加载中...</p>
      </div>

      <div v-else-if="error" class="p-4 bg-red-100 text-red-700 rounded-md">{{ error }}</div>

      <div v-else-if="announcements.length === 0" class="py-6 text-center text-gray-500">
        暂无公告数据
      </div>

      <div v-else class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
          <thead class="bg-gray-50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">标题</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">创建时间</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">创建者</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
          </tr>
          </thead>
          <tbody class="bg-white divide-y divide-gray-200">
          <tr v-for="announcement in announcements" :key="announcement.id" class="hover:bg-gray-50">
            <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{{ announcement.title }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ formatDate(announcement.createdTime) }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ announcement.creatorName }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm">
                        <span :class="announcement.active ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'" class="px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full">
                          {{ announcement.active ? '已发布' : '草稿' }}
                        </span>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm font-medium space-x-2">
              <button
                  @click="editAnnouncement(announcement)"
                  class="text-blue-600 hover:text-blue-900"
              >
                编辑
              </button>
              <button
                  @click="deleteAnnouncement(announcement.id)"
                  class="text-red-600 hover:text-red-900"
              >
                删除
              </button>
            </td>
          </tr>
          </tbody>
        </table>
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
const isEditing = ref(false);
const editingId = ref(null);

const form = ref({
  title: '',
  content: '',
  active: true
});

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
      announcements.value = response.data.data;
    } else {
      error.value = response.data.message || '获取公告失败';
    }
  } catch (err) {
    error.value = err.message || '获取数据时发生错误';
  } finally {
    loading.value = false;
  }
};

const saveAnnouncement = async () => {
  try {
    const token = getCookie('token');
    const headers = { Authorization: `${token}` };
    let response;

    if (isEditing.value) {
      response = await axios.put(`http://localhost:8080/api/announcements/${editingId.value}`, form.value, { headers });
    } else {
      response = await axios.post('http://localhost:8080/api/announcements', form.value, { headers });
    }

    if (response.data.success) {
      resetForm();
      fetchAnnouncements();
    } else {
      error.value = response.data.message || '保存公告失败';
    }
  } catch (err) {
    error.value = err.message || '保存公告失败';
  }
};

const resetForm = () => {
  form.value = {
    title: '',
    content: '',
    active: true
  };
  isEditing.value = false;
  editingId.value = null;
  error.value = null;
};

const editAnnouncement = (announcement) => {
  form.value = {
    title: announcement.title,
    content: announcement.content,
    active: announcement.active
  };
  isEditing.value = true;
  editingId.value = announcement.id;
};

const cancelEdit = () => {
  resetForm();
};

const deleteAnnouncement = async (id) => {
  if (!confirm('确定要删除这条公告吗？')) {
    return;
  }

  try {
    const token = getCookie('token');
    const response = await axios.delete(`http://localhost:8080/api/announcements/${id}`, {
      headers: { Authorization: `${token}` }
    });

    if (response.data.success) {
      fetchAnnouncements();
    } else {
      error.value = response.data.message || '删除公告失败';
    }
  } catch (err) {
    error.value = err.message || '删除公告失败';
  }};

onMounted(() => {
  fetchAnnouncements();
});
</script>