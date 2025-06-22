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
        <input v-model.trim="searchParams.title" placeholder="书名" class="border rounded-md px-3 py-2"
          @keyup.enter="resetPageAndFetch">
        <input v-model.trim="searchParams.author" placeholder="作者" class="border rounded-md px-3 py-2"
          @keyup.enter="resetPageAndFetch">
        <div class="relative">
          <select v-model="searchParams.categoryId"
            class="w-full border rounded-md px-3 py-2 appearance-none bg-white text-gray-700 focus:outline-none">
            <option value="" disabled selected hidden>请选择类别</option>
            <option value="">全部类别</option>
            <option v-for="category in categories" :key="category.id" :value="category.id">
              {{ category.name }}
            </option>
          </select>
          <div class="absolute inset-y-0 right-0 flex items-center pr-2 pointer-events-none">
            <svg class="h-5 w-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path>
            </svg>
          </div>
        </div>
        <button @click="resetPageAndFetch" class="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700">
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
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider w-16">封面</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider w-1/4">书名</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider w-1/6">类别</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider w-1/6">作者</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider w-1/6">出版社</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider w-1/6">ISBN</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider w-24">操作</th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-200">
          <tr v-for="book in books" :key="book.id">
            <td class="px-6 py-4 whitespace-nowrap">
              <div class="h-16 w-16 rounded-md overflow-hidden flex items-center justify-center bg-gray-100">
                <img v-if="book.imageUrl" :src="getBookImageUrl(book.imageUrl)" class="h-full w-full object-cover"
                  alt="封面" />
                <svg v-else class="h-10 w-10 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                    d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253">
                  </path>
                </svg>
              </div>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ book.title }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ book.categoryName || '无' }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ book.author }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ book.publisher }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ book.isbn }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
              <button @click="editBook(book)" class="mr-2 text-blue-600 hover:text-blue-900">
                编辑
              </button>
              <button @click="confirmDeleteBook(book.id)" class="text-red-600 hover:text-red-900">
                删除
              </button>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- 分页组件 -->
      <div class="px-6 py-4 flex items-center justify-between border-t border-gray-200">
        <div class="flex-1 flex justify-between items-center">
          <div class="text-sm text-gray-700">
            显示 {{ (currentPage - 1) * pageSize + 1 }} 到 {{ Math.min(currentPage * pageSize, total) }} 条，共 {{ total }} 条
          </div>

          <div class="flex items-center space-x-2">
            <select v-model.number="pageSize" @change="handlePageSizeChange"
              class="border rounded-md px-2 py-1 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500">
              <option value="5">5条/页</option>
              <option value="10">10条/页</option>
              <option value="20">20条/页</option>
              <option value="50">50条/页</option>
            </select>

            <div class="flex border divide-x rounded-md overflow-hidden">
              <button @click="goToFirstPage" :disabled="currentPage === 1" class="px-3 py-1 text-sm" :class="{
                'text-gray-400 cursor-not-allowed': currentPage === 1,
                'text-gray-700 hover:bg-gray-100': currentPage > 1
              }">
                首页
              </button>

              <button @click="prevPage" :disabled="currentPage === 1" class="px-3 py-1 text-sm" :class="{
                'text-gray-400 cursor-not-allowed': currentPage === 1,
                'text-gray-700 hover:bg-gray-100': currentPage > 1
              }">
                上一页
              </button>

              <div class="px-4 py-1 text-sm text-gray-700 flex items-center">
                {{ currentPage }} / {{ totalPages }}
              </div>

              <button @click="nextPage" :disabled="currentPage >= totalPages" class="px-3 py-1 text-sm" :class="{
                'text-gray-400 cursor-not-allowed': currentPage >= totalPages,
                'text-gray-700 hover:bg-gray-100': currentPage < totalPages
              }">
                下一页
              </button>

              <button @click="goToLastPage" :disabled="currentPage >= totalPages" class="px-3 py-1 text-sm" :class="{
                'text-gray-400 cursor-not-allowed': currentPage >= totalPages,
                'text-gray-700 hover:bg-gray-100': currentPage < totalPages
              }">
                末页
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 添加/编辑模态框 -->
    <div v-if="showAddModal || showEditModal"
      class="fixed inset-0 bg-gray-600 bg-opacity-50 flex items-center justify-center p-4 z-50">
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
            <label class="block text-gray-700 text-sm font-bold mb-2">分类</label>
            <select v-model="currentBook.categoryId" required
              class="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline">
              <option value="" disabled selected>请选择类别</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
              </option>
            </select>
          </div>

          <!-- 图片上传组件 -->
          <div class="mb-4">
            <label class="block text-gray-700 text-sm font-bold mb-2">封面图片</label>
            <div class="flex items-center">
              <input type="file" ref="fileInput" accept="image/*" @change="handleFileChange" class="hidden">
              <button type="button" @click="$refs.fileInput.click()"
                class="px-4 py-2 bg-gray-200 text-gray-700 rounded-md hover:bg-gray-300">
                选择图片
              </button>
              <div class="ml-4 h-20 w-20 rounded-md overflow-hidden flex items-center justify-center bg-gray-100">
                <img v-if="previewImage" :src="previewImage" class="h-full w-full object-cover">
                <img v-else-if="currentBook.imageUrl" :src="getBookImageUrl(currentBook.imageUrl)"
                  class="h-full w-full object-cover">
                <svg v-else class="h-10 w-10 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                    d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253">
                  </path>
                </svg>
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

    <!-- 删除确认对话框 -->
    <div v-if="showDeleteConfirm"
      class="fixed inset-0 bg-gray-600 bg-opacity-50 flex items-center justify-center p-4 z-50">
      <div class="bg-white rounded-lg shadow-xl max-w-md w-full p-6">
        <h2 class="text-lg font-medium mb-4">确认删除</h2>
        <p class="mb-6">确定要删除这本图书吗？此操作不可撤销。</p>
        <div class="flex justify-end space-x-3">
          <button @click="showDeleteConfirm = false"
            class="px-4 py-2 border border-gray-300 rounded-md text-gray-700 hover:bg-gray-50">
            取消
          </button>
          <button @click="deleteBook" class="px-4 py-2 bg-red-600 text-white rounded-md hover:bg-red-700">
            确认删除
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import axios from 'axios';

const books = ref([]);
const loading = ref(false);
const error = ref('');
const currentPage = ref(1);
const pageSize = ref(5);
const total = ref(0);
const allBooks = ref([]); // 新增：存储所有图书数据

// 获取所有图书数据（用于计算总记录数）
const fetchAllBooks = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/books/all');
    if (response.data.success) {
      allBooks.value = response.data.data;
      total.value = allBooks.value.length; // 设置总记录数为所有图书的数量
    }
  } catch (err) {
    console.error('获取所有图书时出错:', err);
  }
};

// 获取当前页图书数据（分页查询）
const fetchTotalCount = async () => {
  try {
    const params = {};
    if (searchParams.value.title) params.title = searchParams.value.title;
    if (searchParams.value.author) params.author = searchParams.value.author;
    if (searchParams.value.categoryId) params.categoryId = searchParams.value.categoryId;

    const response = await axios.get('http://localhost:8080/api/books/count', { params });

    if (response.data.success) {
      total.value = response.data.data;
    }
  } catch (err) {
    console.error('获取记录总数时出错:', err);
  }
};

const fetchBooks = async () => {
  try {
    loading.value = true;
    error.value = '';

    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    };

    if (searchParams.value.title) params.title = searchParams.value.title;
    if (searchParams.value.author) params.author = searchParams.value.author;
    if (searchParams.value.categoryId) params.categoryId = searchParams.value.categoryId;

    const response = await axios.get('http://localhost:8080/api/books', { params });

    if (response.data.success) {
      // 获取图书数据后，为每条记录获取类别名称
      const booksWithCategories = await Promise.all(response.data.data.list.map(async book => {
        if (book.categoryId) {
          try {
            const categoryResponse = await axios.get(`http://localhost:8080/api/category/${book.categoryId}`);
            if (categoryResponse.data.success) {
              book.categoryName = categoryResponse.data.data.name;
            }
          } catch (err) {
            console.error('获取类别信息失败:', err);
            book.categoryName = '未知类别';
          }
        } else {
          book.categoryName = '无类别';
        }
        return book;
      }));

      books.value = booksWithCategories;
      await fetchTotalCount();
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

// 初始化加载
const categories = ref([]);

const fetchCategories = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/category');
    if (response.data.success) {
      categories.value = response.data.data;
    }
  } catch (err) {
    console.error('获取类别列表失败:', err);
  }
};

onMounted(async () => {
  await fetchCategories();
  await fetchAllBooks();
  await fetchBooks();
});

// 搜索时重置页码
const resetPageAndFetch = async () => {
  if (searchParams.value.title === '') searchParams.value.title = null;
  if (searchParams.value.author === '') searchParams.value.author = null;
  if (searchParams.value.categoryId === '') searchParams.value.categoryId = null;

  currentPage.value = 1;
  await fetchAllBooks(); // 搜索时也重新获取总记录数
  await fetchBooks();
};

const getBookImageUrl = (fileName) => {
  return `http://localhost:8080/uploads/${fileName}`;
};

const showAddModal = ref(false);
const showEditModal = ref(false);
const showDeleteConfirm = ref(false);
const currentBook = ref({
  id: null,
  title: '',
  author: '',
  publisher: '',
  isbn: '',
  categoryId: '',
  imageUrl: ''
});

const searchParams = ref({
  title: null,
  author: null,
  categoryId: null
});

const previewImage = ref('');
const imageFile = ref(null);
const bookToDeleteId = ref(null);

// 计算总页数
const totalPages = computed(() => Math.ceil(total.value / pageSize.value));


// 分页方法
const goToFirstPage = () => {
  if (currentPage.value !== 1) {
    currentPage.value = 1;
    fetchBooks();
  }
};

const goToLastPage = () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value = totalPages.value;
    fetchBooks();
  }
};

const prevPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--;
    fetchBooks();
  }
};

const nextPage = () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value++;
    fetchBooks();
  }
};

const handlePageSizeChange = () => {
  currentPage.value = 1;
  fetchBooks();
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
      // 添加成功后重置到第一页并刷新数据
      currentPage.value = 1;
      await fetchBooks();
      closeModal();
    } else {
      error.value = response.data.message || '添加图书失败';
    }
  } catch (err) {
    error.value = '添加图书时发生错误';
    console.error(err);
  }
  fetchBook();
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
  imageFile.value = null;
  previewImage.value = '';
  showEditModal.value = true;
};

// 删除确认
const confirmDeleteBook = (id) => {
  bookToDeleteId.value = id;
  showDeleteConfirm.value = true;
};

// 删除图书
const deleteBook = async () => {
  try {
    const response = await axios.delete(
      `http://localhost:8080/api/books?id=${bookToDeleteId.value}`
    );
    if (response.data.success) {
      // 检查是否需要回到上一页
      if (books.value.length === 1 && currentPage.value > 1) {
        currentPage.value--;
      }
      await fetchBooks(); // 删除成功后刷新数据
      showDeleteConfirm.value = false;
    } else {
      error.value = response.data.message || '删除图书失败';
    }
  } catch (err) {
    error.value = '删除图书时发生错误';
    console.error(err);
  }
    fetchBook();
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
  imageFile.value = null;
};

const handleFileChange = (e) => {
  const file = e.target.files[0];
  if (file) {
    imageFile.value = file;
    previewImage.value = URL.createObjectURL(file);
  }
};

onMounted(() => {
  fetchBooks();
});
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
</style>