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

      <!-- Recommended Books -->
      <div class="bg-white shadow rounded-lg p-6 mb-6">
        <h2 class="text-xl font-bold text-gray-800 mb-4">课程实训书籍</h2>
        <ul class="list-disc pl-6">
          <li v-for="book in course.recommendedBooks" :key="book.id" class="text-gray-700">
            {{ book.title }} by {{ book.author }}
          </li>
        </ul>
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

const fetchCourse = async () => {
  loading.value = true;
  error.value = null;

  try {
    const courseCode = route.params.courseId; // Changed from courseId to courseCode
    if (!courseCode) {
      alert("调试信息：错误的课程代码");
      router.push('/404');
      return;
    }

    const response = await axios.get(`http://localhost:8080/api/courses/detail/${courseCode}`);

    // Handle the nested response structure
    if (response.data.success && response.data.data) {
      const courseData = response.data.data;
      course.value = {
        id: courseData.id,
        courseCode: courseData.courseCode,
        name: courseData.courseName, // Map courseName to name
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
        recommendedBooks: [], // This field isn't in the API response
        outline: [] // This field isn't in the API response
      };
    } else {
      throw new Error(response.data.message || 'Failed to load course details');
    }
  } catch (err) {
    console.error('Error loading course:', err);
    router.push('/404');
  } finally {
    loading.value = false;
  }
};

onMounted(fetchCourse);
</script>

<style scoped>
/* Add custom styles if needed */
</style>