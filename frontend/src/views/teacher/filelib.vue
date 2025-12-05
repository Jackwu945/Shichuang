<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

// State variables
const files = ref([]);
const loading = ref(true);
const error = ref(null);
const searchQuery = ref('');
const sortBy = ref('uploadDate');
const sortDirection = ref('desc');

// Get auth token
const getToken = () => {
  return document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
};

// Fetch teacher's uploaded files
const fetchFiles = async () => {
  loading.value = true;
  error.value = null;

  try {
    const token = getToken();
    if (!token) {
      error.value = '未授权，请先登录';
      return;
    }

    const response = await axios.get('/api/course-materials/teacher/materials', {
      headers: { Authorization: token }
    });

    if (response.data.success) {
      files.value = response.data.data;
    } else {
      error.value = response.data.message || '获取文件列表失败';
    }
  } catch (err) {
    console.error('Error fetching files:', err);
    error.value = '获取文件时发生错误';
  } finally {
    loading.value = false;
  }
};

// Format file size for display
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 Bytes';

  const k = 1024;
  const sizes = ['Bytes', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));

  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
};

// Format date for display
const formatDate = (dateString) => {
  const date = new Date(dateString);
  return date.toLocaleString();
};

// Download file
const downloadFile = async (fileId, fileName) => {
  try {
    const token = getToken();

    // 首先获取文件信息以获得实际存储的文件路径
    const fileInfo = files.value.find(f => f.id === fileId);
    if (!fileInfo) {
      alert('文件信息不存在');
      return;
    }

    // 使用后端的 /uploads/{filename} 接口
    // 假设 fileInfo 中有 filePath 字段存储了文件路径
    const filePath = fileInfo.filePath || fileName;
    const downloadUrl = `/uploads/${filePath}`;

    const response = await axios.get(downloadUrl, {
      headers: { Authorization: token },
      responseType: 'blob'
    });

    // Create download link
    const url = window.URL.createObjectURL(new Blob([response.data]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', fileName);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  } catch (err) {
    console.error('Error downloading file:', err);
    alert('下载文件失败: ' + (err.response?.data?.message || err.message));
  }
};

// Delete file
const deleteFile = async (fileId) => {
  if (!confirm('确定要删除此文件吗？此操作不可撤销。')) {
    return;
  }

  try {
    const token = getToken();
    const response = await axios.delete(`/api/course-materials/${fileId}`, {
      headers: { Authorization: token }
    });

    if (response.data.success) {
      files.value = files.value.filter(file => file.id !== fileId);
      alert('文件已成功删除');
    } else {
      alert(response.data.message || '删除文件失败');
    }
  } catch (err) {
    console.error('Error deleting file:', err);
    alert('删除文件时发生错误');
  }
};

// Sort files
const sort = (key) => {
  if (sortBy.value === key) {
    sortDirection.value = sortDirection.value === 'asc' ? 'desc' : 'asc';
  } else {
    sortBy.value = key;
    sortDirection.value = 'asc';
  }
};

// Computed for filtered and sorted files
const filteredAndSortedFiles = () => {
  let result = [...files.value];

  // Filter by search query
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase();
    result = result.filter(file =>
      file.fileName.toLowerCase().includes(query) ||
      (file.description && file.description.toLowerCase().includes(query))
    );
  }

  // Sort
  result.sort((a, b) => {
    let aValue = a[sortBy.value];
    let bValue = b[sortBy.value];

    // Handle date comparison
    if (sortBy.value === 'uploadDate') {
      aValue = new Date(aValue);
      bValue = new Date(bValue);
    }

    if (aValue < bValue) {
      return sortDirection.value === 'asc' ? -1 : 1;
    }
    if (aValue > bValue) {
      return sortDirection.value === 'asc' ? 1 : -1;
    }
    return 0;
  });

  return result;
};

// Fetch files on component mount
onMounted(fetchFiles);
</script>

<template>
  <div class="p-6">
    <h1 class="text-2xl font-bold mb-6">我的文件库</h1>
    <!-- Upload files prompt -->
    <div class="mb-6 p-3 bg-blue-50 text-blue-700 rounded-md">
      <p class="flex items-center">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-2" viewBox="0 0 20 20" fill="currentColor">
          <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clip-rule="evenodd" />
        </svg>
        <span>如需上传文件，请前往<router-link to="./courses" class="font-bold underline">我的课程管理</router-link></span>
      </p>
    </div>
    <!-- Search and filters -->
    <div class="mb-6">
      <input
        v-model="searchQuery"
        type="text"
        placeholder="搜索文件..."
        class="w-full md:w-1/3 px-4 py-2 border border-gray-300 rounded-md"
      />
    </div>

    <!-- Loading & Error states -->
    <div v-if="loading" class="flex justify-center my-8">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-500"></div>
    </div>

    <div v-else-if="error" class="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
      {{ error }}
    </div>

    <!-- Files table -->
    <div v-else-if="files.length > 0" class="overflow-x-auto">
      <table class="min-w-full bg-white border border-gray-200">
        <thead>
          <tr class="bg-gray-100">
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider cursor-pointer" @click="sort('fileName')">
              文件名
              <span v-if="sortBy === 'fileName'">&nbsp;{{ sortDirection === 'asc' ? '↑' : '↓' }}</span>
            </th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider cursor-pointer" @click="sort('fileType')">
              类型
              <span v-if="sortBy === 'fileType'">&nbsp;{{ sortDirection === 'asc' ? '↑' : '↓' }}</span>
            </th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider cursor-pointer" @click="sort('fileSize')">
              大小
              <span v-if="sortBy === 'fileSize'">&nbsp;{{ sortDirection === 'asc' ? '↑' : '↓' }}</span>
            </th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider cursor-pointer" @click="sort('uploadDate')">
              上传时间
              <span v-if="sortBy === 'uploadDate'">&nbsp;{{ sortDirection === 'asc' ? '↑' : '↓' }}</span>
            </th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              相关课程
            </th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
              操作
            </th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-200">
          <tr v-for="file in filteredAndSortedFiles()" :key="file.id" class="hover:bg-gray-50">
            <td class="px-6 py-4 whitespace-nowrap">
              <div class="flex items-center">
                <!-- File type icon based on extension -->
                <div v-if="file.fileType.includes('image')" class="flex-shrink-0 h-10 w-10 flex items-center justify-center bg-blue-100 rounded-md">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                  </svg>
                </div>
                <div v-else-if="file.fileType.includes('pdf')" class="flex-shrink-0 h-10 w-10 flex items-center justify-center bg-red-100 rounded-md">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-red-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 21h10a2 2 0 002-2V9.414a1 1 0 00-.293-.707l-5.414-5.414A1 1 0 0012.586 3H7a2 2 0 00-2 2v14a2 2 0 002 2z" />
                  </svg>
                </div>
                <div v-else class="flex-shrink-0 h-10 w-10 flex items-center justify-center bg-gray-100 rounded-md">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-gray-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                  </svg>
                </div>

                <div class="ml-4">
                  <div class="text-sm font-medium text-gray-900">
                    {{ file.fileName }}
                  </div>
                  <div v-if="file.description" class="text-sm text-gray-500 line-clamp-2">
                    {{ file.description }}
                  </div>
                </div>
              </div>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
              {{ file.fileType }}
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
              {{ formatFileSize(file.fileSize) }}
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
              {{ formatDate(file.uploadDate) }}
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
              {{ file.courseName || '未关联课程' }}
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
              <div class="flex space-x-3">
                <button @click="downloadFile(file.id, file.fileName)" class="text-blue-600 hover:text-blue-900">
                  下载
                </button>
                <button @click="deleteFile(file.id)" class="text-red-600 hover:text-red-900">
                  删除
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Empty state -->
    <div v-else class="bg-white p-8 text-center rounded-lg border border-gray-200">
      <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 mx-auto text-gray-400 mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 8h14M5 8a2 2 0 110-4h14a2 2 0 110 4M5 8v10a2 2 0 002 2h10a2 2 0 002-2V8m-9 4h4" />
      </svg>
      <h3 class="text-lg font-medium text-gray-900 mb-1">没有找到文件</h3>
      <p class="text-gray-500 mb-4">您尚未上传任何文件，或没有与搜索条件匹配的文件</p>
      <div class="mt-4 p-3 bg-blue-50 text-blue-700 rounded-md">
        <p class="flex items-center justify-center">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-2" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clip-rule="evenodd" />
          </svg>
          <span>如需上传文件，请前往<router-link to="./courses" class="font-bold underline">我的课程管理</router-link></span>
        </p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>