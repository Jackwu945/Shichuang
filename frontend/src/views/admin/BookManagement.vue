<template>
  <div class="container mx-auto px-4 py-8">
    <div class="flex justify-between items-center mb-6">
      <h1 class="text-2xl font-bold">图书管理</h1>
      <button @click="showAddModal = true" class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
        添加图书
      </button>
    </div>

    <!-- 搜索和条件查询 -->
    <div class="mb-6 bg-white p-4 rounded-lg shadow">
      <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
        <input v-model="searchParams.title" placeholder="书名" class="border rounded-md px-3 py-2">
        <input v-model="searchParams.author" placeholder="作者" class="border rounded-md px-3 py-2">
        <input v-model="searchParams.categoryId" placeholder="分类ID" type="number" class="border rounded-md px-3 py-2">
        <button @click="fetchBooks" class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
          搜索
        </button>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="flex justify-center my-8">
      <div class="animate-spin rounded-full h-8 w-8 border-t-2 border-b-2 border-blue-500"></div>
    </div>

    <!-- 错误提示 -->
    <div v-else-if="error" class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6">
      {{ error }}
    </div>

    <!-- 图书表格 -->
    <div v-else class="bg-white rounded-lg shadow overflow-hidden">
      <table class="min-w-full divide-y divide-gray-200">
        <thead class="bg-gray-50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">封面</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">书名</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">作者</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">出版社</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ISBN</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-200">
          <tr v-for="book in books" :key="book.id"><!-- 在表格中修改图片显示 -->
            <!-- 在表格中修改图片显示 -->
            <td class="px-6 py-4 whitespace-nowrap">
              <div class="h-16 w-16 rounded-md overflow-hidden">
                <img v-if="book.imageUrl" :src="getBookImageUrl(book.imageUrl)" class="h-full w-full object-cover"
                  alt="封面" />
                <div v-else class="h-full w-full bg-gray-200 flex items-center justify-center rounded-md">
                  <!-- 默认占位符 -->
                </div>
              </div>
            </td>

            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ book.title }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ book.author }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ book.publisher }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ book.isbn }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
              <button @click="editBook(book)" class="mr-2 text-blue-600 hover:text-blue-900">
                编辑
              </button>
              <button @click="deleteBook(book.id)" class="text-red-600 hover:text-red-900">
                删除
              </button>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 分页 -->
      <div class="px-6 py-4 flex items-center justify-between border-t border-gray-200">
        <div class="flex-1 flex justify-between items-center">
          <span class="text-sm text-gray-700">
            显示 {{ (currentPage - 1) * pageSize + 1 }} 到 {{ Math.min(currentPage * pageSize, total) }} 条，共 {{ total }} 条
          </span>
          <div class="flex space-x-2">
            <button @click="prevPage" :disabled="currentPage === 1" class="px-3 py-1 border rounded-md text-sm"
              :class="{ 'cursor-not-allowed opacity-50': currentPage === 1 }">
              上一页
            </button>
            <button @click="nextPage" :disabled="currentPage * pageSize >= total"
              class="px-3 py-1 border rounded-md text-sm"
              :class="{ 'cursor-not-allowed opacity-50': currentPage * pageSize >= total }">
              下一页
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加/编辑模态框 -->
    <div v-if="showAddModal || showEditModal"
      class="fixed inset-0 bg-gray-600 bg-opacity-50 flex items-center justify-center p-4">
      <div class="bg-white rounded-lg shadow-xl max-w-md w-full p-6">
        <h2 class="text-lg font-medium mb-4">{{ showAddModal ? '添加图书' : '编辑图书' }}</h2>

        <form @submit.prevent="submitForm">
          <div class="mb-4">
            <label class="block text-gray-700 text-sm font-bold mb-2">书名</label>
            <input v-model="currentBook.title" required
              class="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline">
          </div>

          <div class="mb-4">
            <label class="block text-gray-700 text-sm font-bold mb-2">作者</label>
            <input v-model="currentBook.author" required
              class="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline">
          </div>

          <div class="mb-4">
            <label class="block text-gray-700 text-sm font-bold mb-2">出版社</label>
            <input v-model="currentBook.publisher"
              class="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline">
          </div>

          <div class="mb-4">
            <label class="block text-gray-700 text-sm font-bold mb-2">ISBN</label>
            <input v-model="currentBook.isbn" required
              class="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline">
          </div>

          <div class="mb-4">
            <label class="block text-gray-700 text-sm font-bold mb-2">分类ID</label>
            <input v-model="currentBook.categoryId" type="number" required
              class="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline">
          </div>

          <!-- 新增图片上传组件 -->
          <div class="mb-4">
            <label class="block text-gray-700 text-sm font-bold mb-2">封面图片</label>
            <div class="flex items-center">
              <input type="file" ref="fileInput" accept="image/*" @change="handleFileChange" class="hidden">
              <button type="button" @click="$refs.fileInput.click()"
                class="px-4 py-2 bg-gray-200 text-gray-700 rounded-md hover:bg-gray-300">
                选择图片
              </button>
              <div v-if="previewImage" class="ml-4">
                <img :src="previewImage" class="h-20 w-20 object-cover rounded-md">
              </div>
              <div v-else-if="currentBook.imageUrl" class="ml-4">
                <img
                    :src="getBookImageUrl(currentBook.imageUrl)"
                    class="h-20 w-20 object-cover rounded-md"
                />
              </div>
            </div>
          </div>

          <div class="flex justify-end space-x-3">
            <button type="button" @click="closeModal"
              class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50">
              取消
            </button>
            <button type="submit" class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
              保存
            </button>
          </div>
        </form>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const books = ref([]);
const loading = ref(false);
const error = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const getBookImageUrl = (fileName) => {
  return `http://localhost:8080/uploads/${fileName}`;
};

const showAddModal = ref(false);
const showEditModal = ref(false);
const currentBook = ref({
  title: '',
  author: '',
  publisher: '',
  isbn: '',
  categoryId: '',
  imageUrl: ''
});

const searchParams = ref({
  title: '',
  author: '',
  categoryId: null
});

// 获取图书列表
const fetchBooks = async () => {
  try {
    loading.value = true;
    error.value = '';

    const response = await axios.get('http://localhost:8080/api/books', {
      params: {
        title: searchParams.value.title,
        author: searchParams.value.author,
        categoryId: searchParams.value.categoryId,
        pageNum: currentPage.value,
        pageSize: pageSize.value
      }
    });

    if (response.data.success) {
      books.value = response.data.data.list;
      total.value = response.data.data.total;
    } else {
      error.value = response.data.message || '获取图书失败';
    }
  } catch (err) {
    error.value = '获取图书列表时发生错误';
    console.error(err);
  } finally {
    loading.value = false;
  }
};

// 添加图书
const addBook = async () => {
  try {
    const formData = new FormData();
    formData.append('title', currentBook.value.title);
    formData.append('author', currentBook.value.author);
    formData.append('publisher', currentBook.value.publisher || '');
    formData.append('isbn', currentBook.value.isbn);
    formData.append('categoryId', currentBook.value.categoryId);

    if (imageFile.value) {
      formData.append('image', imageFile.value);
    }

    const response = await axios.post(
      'http://localhost:8080/api/books/add',
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
    );

    if (response.data.success) {
      fetchBooks();
      closeModal();
    } else {
      error.value = response.data.message || '添加图书失败';
    }
  } catch (err) {
    error.value = '添加图书时发生错误';
    console.error(err);
  }
};

// 编辑图书
const updateBook = async () => {
  try {
    const formData = new FormData();
    formData.append('id', currentBook.value.id);
    formData.append('title', currentBook.value.title);
    formData.append('author', currentBook.value.author);
    formData.append('publisher', currentBook.value.publisher || '');
    formData.append('isbn', currentBook.value.isbn);
    formData.append('categoryId', currentBook.value.categoryId);

    if (imageFile.value) {
      formData.append('image', imageFile.value);
    }

    const response = await axios.post(
      'http://localhost:8080/api/books/update',
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }
    );

    if (response.data.success) {
      fetchBooks();
      closeModal();
    } else {
      error.value = response.data.message || '更新图书失败';
    }
  } catch (err) {
    error.value = '更新图书时发生错误';
    console.error(err);
  }
};

// 修改submitForm方法
const submitForm = async () => {
  if (showAddModal.value) {
    await addBook();
  } else {
    await updateBook();
  }
};

const editBook = (book) => {
  currentBook.value = {
    id: book.id,
    title: book.title,
    author: book.author,
    publisher: book.publisher || '',
    isbn: book.isbn,
    categoryId: book.categoryId || '',
    imageUrl: book.imageUrl || ''
  };
  // 重置imageFile和previewImage
  imageFile.value = null;
  previewImage.value = '';
  showEditModal.value = true;
};

// 删除图书
const deleteBook = async (id) => {
  if (!confirm('确定要删除这本图书吗？')) return;

  try {
    const response = await axios.delete(`http://localhost:8080/api/books?id=${id}`);
    if (response.data.success) {
      fetchBooks();
    } else {
      error.value = response.data.message || '删除图书失败';
    }
  } catch (err) {
    error.value = '删除图书时发生错误';
    console.error(err);
  }
};

// 分页
const prevPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--;
    fetchBooks();
  }
};

// 修改下一页按钮的条件判断
const nextPage = () => {
  if (currentPage.value * pageSize.value < total.value) {
    currentPage.value++;
    fetchBooks();
  }
};


// 模态框控制
const closeModal = () => {
  showAddModal.value = false;
  showEditModal.value = false;
  currentBook.value = {
    id: null,
    title: '',
    author: '',
    publisher: '',
    isbn: '',
    categoryId: '',
    imageUrl: ''
  };
  previewImage.value = '';
};
onMounted(() => {
  fetchBooks();
});

const handleImageUpload = async (id) => {
  const fileInput = document.createElement('input');
  fileInput.type = 'file';
  fileInput.accept = 'image/*';

  fileInput.onchange = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    const formData = new FormData();
    formData.append('file', file);

    try {
      const response = await axios.post(`http://localhost:8080/api/books/upload-image/${id}`, formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      });

      if (response.data.success) {
        fetchBooks();
      }
    } catch (error) {
      console.error('图片上传失败', error);
    }
  };

  fileInput.click();
};

const previewImage = ref('');
const imageFile = ref(null);

const handleFileChange = (e) => {
  const file = e.target.files[0];
  if (file) {
    imageFile.value = file;
    previewImage.value = URL.createObjectURL(file);
  }
};



</script>

<style scoped>
.container {
  max-width: 1200px;
  margin: 0 auto;
}

/* 表格样式 */
table {
  width: 100%;
  border-collapse: collapse;
}

thead {
  background-color: #f8fafc;
}

th {
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  color: #64748b;
  border-bottom: 1px solid #e2e8f0;
}

td {
  padding: 12px 16px;
  border-bottom: 1px solid #e2e8f0;
}

tr:hover {
  background-color: #f8fafc;
}

/* 按钮样式 */
button {
  transition: all 0.2s ease;
}

.btn-primary {
  background-color: #3b82f6;
  color: white;
  padding: 8px 16px;
  border-radius: 6px;
  font-weight: 500;
}

.btn-primary:hover {
  background-color: #2563eb;
}

/* 输入框样式 */
input {
  border: 1px solid #e2e8f0;
  padding: 8px 12px;
  border-radius: 4px;
  width: 100%;
}

input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
}

/* 模态框样式 */
.modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 50;
}

.modal-content {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  width: 100%;
  max-width: 500px;
  padding: 24px;
}

/* 加载动画 */
.loading-spinner {
  border: 2px solid rgba(59, 130, 246, 0.2);
  border-radius: 50%;
  border-top-color: #3b82f6;
  animation: spin 1s ease-in-out infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* 错误提示 */
.error-message {
  background-color: #fee2e2;
  border-left: 4px solid #ef4444;
  color: #b91c1c;
  padding: 12px;
  margin-bottom: 16px;
}

/* 分页按钮 */
.pagination-btn {
  padding: 6px 12px;
  border: 1px solid #e2e8f0;
  background-color: white;
  color: #334155;
}

.pagination-btn:hover:not(:disabled) {
  background-color: #f1f5f9;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

/* 表格样式 */
table {
  width: 100%;
  border-collapse: collapse;
}

thead {
  background-color: #f8fafc;
}

th {
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  color: #64748b;
  border-bottom: 1px solid #e2e8f0;
}

td {
  padding: 12px 16px;
  border-bottom: 1px solid #e2e8f0;
}

tr:hover {
  background-color: #f8fafc;
}

/* 按钮样式 */
button {
  transition: all 0.2s ease;
}

.btn-primary {
  background-color: #3b82f6;
  color: white;
  padding: 8px 16px;
  border-radius: 6px;
  font-weight: 500;
}

.btn-primary:hover {
  background-color: #2563eb;
}

/* 输入框样式 */
input {
  border: 1px solid #e2e8f0;
  padding: 8px 12px;
  border-radius: 4px;
  width: 100%;
}

input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.2);
}

/* 模态框样式 */
.modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 50;
}

.modal-content {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  width: 100%;
  max-width: 500px;
  padding: 24px;
}

/* 加载动画 */
.loading-spinner {
  border: 2px solid rgba(59, 130, 246, 0.2);
  border-radius: 50%;
  border-top-color: #3b82f6;
  animation: spin 1s ease-in-out infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* 错误提示 */
.error-message {
  background-color: #fee2e2;
  border-left: 4px solid #ef4444;
  color: #b91c1c;
  padding: 12px;
  margin-bottom: 16px;
}

/* 分页按钮 */
.pagination-btn {
  padding: 6px 12px;
  border: 1px solid #e2e8f0;
  background-color: white;
  color: #334155;
}

.pagination-btn:hover:not(:disabled) {
  background-color: #f1f5f9;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>