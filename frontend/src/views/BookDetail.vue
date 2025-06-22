<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const books = ref([]);
const loading = ref(true);
const error = ref(null);
const showModal = ref(false);
const selectedBook = ref(null);

// 添加图片URL生成方法
const getBookImageUrl = (fileName) => {
  return `http://localhost:8080/uploads/${fileName}`;
};

const fetchBooks = async () => {
  try {
    loading.value = true;
    const response = await axios.get('http://localhost:8080/api/books/all');
    if (response.data.success) {
      books.value = response.data.data;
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

const viewDetails = (book) => {
  selectedBook.value = book;
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
  selectedBook.value = null;
};

onMounted(() => {
  fetchBooks();
});
</script>

<template>
  <div class="container mx-auto px-4 py-8">
    <h1 class="text-3xl font-bold text-gray-800 mb-8 text-center">实训书籍库</h1>

    <!-- Loading state -->
    <div v-if="loading" class="flex justify-center my-12">
      <div class="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-blue-500"></div>
    </div>

    <!-- Error state -->
    <div v-else-if="error" class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6" role="alert">
      <p>{{ error }}</p>
    </div>

    <!-- Empty state -->
    <div v-else-if="books.length === 0" class="text-center py-12">
      <svg class="mx-auto h-16 w-16 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"></path>
      </svg>
      <p class="mt-2 text-gray-600">暂无书籍数据</p>
    </div>

    <!-- Books grid -->
    <div v-else class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
      <div v-for="book in books" :key="book.id" class="bg-white rounded-lg overflow-hidden shadow-lg transition-transform duration-300 hover:shadow-xl hover:-translate-y-1 flex flex-col h-full">
        <!-- Book cover -->
        <div class="bg-gradient-to-r from-blue-100 to-indigo-100 h-48 flex items-center justify-center">
          <img v-if="book.imageUrl" :src="getBookImageUrl(book.imageUrl)" class="h-full w-full object-cover" />
          <svg v-else class="h-20 w-20 text-blue-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"></path>
          </svg>
        </div>

        <!-- Book details -->
        <div class="p-4 flex-grow flex flex-col">
          <!-- 标题部分 -->
          <div class="mb-4">
            <h3 class="text-xl font-semibold text-gray-800 line-clamp-2">{{ book.title }}</h3>
          </div>
          
          <!-- 详细信息部分 -->
          <div class="mt-auto pt-4 border-t border-gray-100">
            <div class="text-gray-600 text-sm space-y-1">
              <p class="text-gray-600 mt-1"><span class="font-medium">作者:</span> {{ book.author }}</p>
              <p class="line-clamp-1"><span class="font-medium">出版社:</span> {{ book.publisher }}</p>
              <p class="line-clamp-1"><span class="font-medium">ISBN:</span> {{ book.isbn }}</p>
            </div>

            <div class="mt-4 flex justify-end">
              <button
                class="px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition-colors duration-300"
                @click="viewDetails(book)">
                查看详情
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Book count -->
    <div class="mt-8 text-center text-gray-600">
      共 {{ books.length }} 本书籍
    </div>

    <!-- Modal -->
    <div v-if="showModal" class="fixed inset-0 flex items-center justify-center z-50" style="background: rgba(0, 0, 0, 0.5);">
      <div class="bg-white rounded-lg shadow-lg p-6 w-full max-w-md">
        <h2 class="text-2xl font-bold mb-4">{{ selectedBook.title }}</h2>
        <p class="text-gray-600 mb-2"><span class="font-medium">作者:</span> {{ selectedBook.author }}</p>
        <p class="text-gray-600 mb-2"><span class="font-medium">出版社:</span> {{ selectedBook.publisher }}</p>
        <p class="text-gray-600 mb-2"><span class="font-medium">ISBN:</span> {{ selectedBook.isbn }}</p>
        <!-- 在详情模态框中添加图片显示 -->
        <div v-if="selectedBook.imageUrl" class="my-4 flex justify-center">
          <img :src="getBookImageUrl(selectedBook.imageUrl)" class="h-48 object-cover rounded-md" />
        </div>
        <div class="mt-4 flex justify-end">
          <button
              class="px-4 py-2 bg-red-500 text-white rounded-md hover:bg-red-600 transition-colors duration-300"
              @click="closeModal">
            关闭
          </button>
        </div>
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

.line-clamp-1 {
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.flex-grow {
  flex-grow: 1;
}

.h-full {
  height: 100%;
}
</style>