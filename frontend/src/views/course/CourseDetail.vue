<template>
  <div class="max-w-7xl mx-auto p-6">
    <!-- Loading and Error States -->
    <div v-if="loading" class="bg-white shadow rounded-lg p-6 mb-6 text-center">
      <p class="text-gray-700">加载中</p>
    </div>

    <div v-else>
      <!-- Course Header -->
      <div class="bg-white shadow rounded-lg overflow-hidden mb-6">
        <div class="flex">
          <!-- Course Image -->
          <div class="w-1/3">
            <img :src="course.imageUrl" alt="Course Image" class="w-full h-full object-cover">
          </div>
          <!-- Course Info -->
          <div class="w-2/3 p-6">
            <h1 class="text-2xl font-bold text-gray-800 mb-2">{{ course.name }}</h1>
            <p class="text-gray-600 mb-4">By <span class="font-semibold">{{ course.teacherName }}</span></p>
            <p class="text-gray-700 mb-4">{{ course.description }}</p>
            <div class="flex items-center gap-6">
              <div>
                <span class="text-lg font-semibold text-gray-800">{{ course.enrolledCount }}</span>
                <span class="text-gray-600"> 个学生选课</span>
              </div>
              <div>
                <span class="text-lg font-semibold text-gray-800">{{ course.favoriteCount }}</span>
                <span class="text-gray-600"> 个学生收藏</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <!-- User Actions Section -->
      <div class="bg-white shadow rounded-lg p-6 mb-6">
        <div v-if="!isLoggedIn" class="text-center">
          <p class="text-lg text-gray-700 mb-3">登录后可以选课和收藏课程</p>
          <router-link to="/login" class="inline-block bg-blue-500 hover:bg-blue-600 text-white font-semibold px-4 py-2 rounded">
            登录
          </router-link>
        </div>

        <div v-else-if="userRole === 'student'" class="flex justify-center space-x-4">
          <button
              @click="enrollCourse"
              :disabled="isEnrolled"
              :class="[
        'px-6 py-2 rounded font-semibold',
        isEnrolled
          ? 'bg-gray-300 text-gray-600 cursor-not-allowed'
          : 'bg-green-500 hover:bg-green-600 text-white'
      ]"
          >
            {{ isEnrolled ? '已选课' : '选课' }}
          </button>

          <button
              @click="toggleFavorite"
              class="px-6 py-2 rounded font-semibold"
              :class="isFavorite ? 'bg-yellow-500 hover:bg-yellow-600 text-white' : 'bg-gray-200 hover:bg-gray-300 text-gray-800'"
          >
            {{ isFavorite ? '取消收藏' : '收藏' }}
          </button>
        </div>

        <div v-else-if="userRole === 'admin'" class="flex justify-center">
          <p class="text-lg text-gray-700">您是教师，可以查看课程详情</p>
          <!-- Teacher-specific actions can be added here in the future -->
        </div>
      </div>
      <!-- Recommended Books -->
      <div class="bg-white shadow rounded-lg p-6 mb-6" v-if="course.book">
        <h2 class="text-xl font-bold text-gray-800 mb-4">课程实训书籍</h2>
        <div class="flex items-start">
          <div class="mr-4">
            <img v-if="course.book.coverUrl" :src="course.book.coverUrl" alt="Book cover"
                 class="w-32 h-auto shadow-lg rounded">
            <div v-else class="w-32 h-48 bg-gray-200 flex items-center justify-center rounded">
              <span class="text-gray-500">无封面</span>
            </div>
          </div>
          <div>
            <h3 class="text-lg font-semibold text-gray-800">{{ course.book.title }}</h3>
            <p class="text-gray-700">作者: {{ course.book.author || '未知' }}</p>
            <p class="text-gray-700">出版社: {{ course.book.publisher || '未知' }}</p>
            <p class="text-gray-700 mt-2">{{ course.book.description || '暂无描述' }}</p>
          </div>
        </div>
      </div>

      <!-- Tabs Section -->
      <div class="bg-white shadow rounded-lg p-6">
        <h2 class="text-xl font-bold text-gray-800 mb-4">课程描述</h2>
        <div>
          <ul class="flex border-b mb-4">
            <li
              v-for="tab in tabs"
              :key="tab.id"
              @click="activeTab = tab.id"
              :class="{'border-blue-500 text-blue-500': activeTab === tab.id}"
              class="cursor-pointer px-4 py-2 border-b-2"
            >
              {{ tab.name }}
            </li>
          </ul>
          <div v-if="activeTab === '课程大纲'">
            <h3 class="text-lg font-semibold text-gray-800 mb-2">课程大纲</h3>
            <ul class="list-disc pl-6">
              <li v-for="(item, index) in course.outline" :key="index" class="text-gray-700">
                {{ item }}
              </li>
            </ul>
          </div>
          <!-- Add more tabs as needed -->
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';
import router from "../../router/index.js";


const route = useRoute();
const userRole = ref(null);
const isLoggedIn = ref(false);
const isEnrolled = ref(false);
const isFavorite = ref(false);

const course = ref({
  imageUrl: '',
  name: 'Loading...',
  teacherName: '',
  description: '',
  enrolledCount: 0,
  favoriteCount: 0,
  recommendedBooks: [],
  outline: [],
});

const tabs = ref([
  { id: 'outline', name: '课程大纲' },
  { id: 'files', name: '课程资料' },
  // Add more tabs as needed
]);

const activeTab = ref('outline');
const loading = ref(true);
const error = ref(null);

// Add this function to check auth status
const checkAuthStatus = async () => {
  try {
    const getCookie = (name) => {
      const value = `; ${document.cookie}`;
      const parts = value.split(`; ${name}=`);
      if (parts.length === 2) return parts.pop().split(';').shift();
    };

    const token = getCookie('token');
    if (!token) {
      isLoggedIn.value = false;
      userRole.value = null;
      return;
    }

    const res = await axios.get('http://localhost:8080/api/users/role', {
      headers: {
        Authorization: `${token}`
      }
    });

    if (res.data.success === true) {
      isLoggedIn.value = true;
      userRole.value = res.data.data;

      // If user is student, check enrollment and favorites
      if (userRole.value === 'student' && course.value.id) {
        await checkEnrollmentStatus(course.value.id, token);
        await checkFavoriteStatus(course.value.id, token);
      }
    }
  } catch (err) {
    console.error('Failed to check authentication status', err);
    isLoggedIn.value = false;
    userRole.value = null;
  }
};

const fetchBookDetails = async (bookId) => {
  try {
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.get(`http://localhost:8080/api/books/detail/${bookId}`, {
      headers: { Authorization: token }
    });

    if (response.data.success) {
      course.value.book = response.data.data;
    }
  } catch (err) {
    console.error('Error fetching book details:', err);
  }
};

// Function to check if student is enrolled
const checkEnrollmentStatus = async (courseId, token) => {
  try {
    const res = await axios.get(`http://localhost:8080/api/enrollments/student/status/${courseId}`, {
      headers: { Authorization: token }
    });
    isEnrolled.value = res.data.data;
  } catch (err) {
    console.error('Failed to check enrollment status', err);
  }
};

// Function to check if student has favorited the course
const checkFavoriteStatus = async (courseId, token) => {
  try {
    const res = await axios.get(`http://localhost:8080/api/enrollments/student/fav/status/${courseId}`, {
      headers: { Authorization: token }
    });
    isFavorite.value = res.data.data;
  } catch (err) {
    console.error('Failed to check favorite status', err);
  }
};

// Enroll in course function
const enrollCourse = async () => {
  try {
    const token = document.cookie.split('; ').find(row => row.startsWith('token=')).split('=')[1];
    await axios.post(`http://localhost:8080/api/enrollments/enroll/${course.value.id}`, {}, {
      headers: { Authorization: token }
    });
    isEnrolled.value = true;
    course.value.enrolledCount++;
    alert('选课成功！');
  } catch (err) {
    alert('选课失败: ' + (err.response?.data?.message || err.message));
  }
};

// Toggle favorite status function
const toggleFavorite = async () => {
  try {
    const token = document.cookie.split('; ').find(row => row.startsWith('token=')).split('=')[1];
    if (isFavorite.value) {
      await axios.delete(`http://localhost:8080/api/enrollments/student/fav/${course.value.id}`, {
        headers: { Authorization: token }
      });
      isFavorite.value = false;
      course.value.favoriteCount--;
    } else {
      await axios.post(`http://localhost:8080/api/enrollments/student/fav/add/${course.value.id}`, {}, {
        headers: { Authorization: token }
      });
      isFavorite.value = true;
      course.value.favoriteCount++;
    }
  } catch (err) {
    alert('操作失败: ' + (err.response?.data?.message || err.message));
  }
};

const fetchCourse = async () => {
  loading.value = true;
  error.value = null;

  try {
    const courseCode = route.params.courseId;
    if (!courseCode) {
      alert("调试信息：错误的课程代码");
      await router.push('/course');
      return;
    }

    const response = await axios.get(`http://localhost:8080/api/courses/detail/${courseCode}`);

    if (response.data.success && response.data.data) {
      const courseData = response.data.data;

      // Add book information to the course object
      course.value = {
        id: courseData.id,
        courseCode: courseData.courseCode,
        name: courseData.courseName,
        teacherName: courseData.teacherName,
        credit: courseData.credit,
        capacity: courseData.capacity,
        schedule: courseData.schedule,
        location: courseData.location,
        semester: courseData.semester,
        description: courseData.description,
        enrolledCount: courseData.enrolledCount,
        favoriteCount: courseData.favoriteCount,
        imageUrl: courseData.imageUrl ? `http://localhost:8080/uploads/${courseData.imageUrl}` : 'https://http.cat/404',
        book: null, // Include the book field
        recommendedBooks: [],
        outline: []
      };
      if (courseData.book) {
        await fetchBookDetails(courseData.book);
      }
    } else {
      throw new Error(response.data.message || 'Failed to load course details');
    }
  } catch (err) {
    console.error('Error loading course:', err);
    await router.push('/course');
  } finally {
    loading.value = false;
  }
};

// Call checkAuthStatus in onMounted
onMounted(() => {
  fetchCourse();
  checkAuthStatus();
});

</script>

<style scoped>
/* Add custom styles if needed */
</style>