<script setup>
    import { ref, onMounted } from 'vue';
    import axios from 'axios';
    import router from "../../router/index.js";

    // Data
    const enrolledCourses = ref([]);
    const favoriteCourses = ref([]);
    const loading = ref(true);
    const error = ref('');
    const activeTab = ref('enrolled'); // 'enrolled' or 'favorites'

    // Navigate to course detail
    const navigateToCourseDetail = (courseId) => {
      router.push(`/course/detail/${courseId}`);
    };

    // Toggle course favorite status
    const toggleFavorite = async (course) => {
      try {
        const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");

        if (course.favorite) {
          // Remove from favorites
          await axios.delete(`http://localhost:8080/api/enrollments/student/fav/${course.id}`, {
            headers: { Authorization: token }
          });
          course.favorite = false;
          // Remove from favorites list if we're on the favorites tab
          if (activeTab.value === 'favorites') {
            favoriteCourses.value = favoriteCourses.value.filter(c => c.id !== course.id);
          }
        } else {
          // Add to favorites
          await axios.post(`http://localhost:8080/api/enrollments/student/fav/add/${course.id}`, {}, {
            headers: { Authorization: token }
          });
          course.favorite = true;
          // Add to favorites list if not already there
          if (!favoriteCourses.value.some(c => c.id === course.id)) {
            favoriteCourses.value.push(course);
          }
        }
      } catch (err) {
        console.error('Error toggling favorite status:', err);
        alert('操作失败: ' + (err.response?.data?.message || err.message));
      }
    };

    const unenrollFromCourse = async (course) => {
      try {
        if (!confirm(`确定要退出课程"${course.courseName}"吗？`)) {
          return;
        }

        const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");

        // Call the API endpoint to unenroll
        await axios.delete(`http://localhost:8080/api/enrollments/unenroll/${course.id}`, {
          headers: { Authorization: token }
        });

        // Remove the course from enrolledCourses list
        enrolledCourses.value = enrolledCourses.value.filter(c => c.id !== course.id);

        // If the course is also in favorites, update its enrolled status
        const favoriteIndex = favoriteCourses.value.findIndex(c => c.id === course.id);
        if (favoriteIndex !== -1) {
          favoriteCourses.value[favoriteIndex].enrolled = false;
        }

        alert('退课成功');
      } catch (err) {
        console.error('Error unenrolling from course:', err);
        alert('退课失败: ' + (err.response?.data?.message || err.message));
      }
    };

    // Fetch enrolled courses
    const fetchEnrolledCourses = async () => {
      try {
        loading.value = true;
        const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
        const response = await axios.get('http://localhost:8080/api/enrollments/student/courses', {
          headers: {
            'Authorization': token
          }
        });
        enrolledCourses.value = response.data.data;
      } catch (err) {
        console.error('Error fetching enrolled courses:', err);
        error.value = '获取课程列表失败';
      } finally {
        loading.value = false;
      }
    };

    // Fetch favorite courses
    const fetchFavoriteCourses = async () => {
      try {
        const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
        const response = await axios.get('http://localhost:8080/api/enrollments/student/fav', {
          headers: {
            'Authorization': token
          }
        });
        favoriteCourses.value = response.data.data;

        // Update favorite status in enrolled courses
        if (enrolledCourses.value.length > 0) {
          enrolledCourses.value.forEach(course => {
            course.favorite = favoriteCourses.value.some(fc => fc.id === course.id);
          });
        }
      } catch (err) {
        console.error('Error fetching favorite courses:', err);
        // Don't show error for favorites as it's secondary content
      }
    };

    // Switch tabs
    const switchTab = (tab) => {
      activeTab.value = tab;
    };

    // Load data when component mounts
    onMounted(() => {
      fetchEnrolledCourses();
      fetchFavoriteCourses();
    });
    </script>

    <template>
      <div class="container mx-auto px-4 py-8">
        <div class="mb-6">
          <h1 class="text-2xl font-bold text-gray-800">我的课程</h1>
        </div>

        <!-- Tab navigation -->
        <div class="border-b border-gray-200 mb-6">
          <nav class="flex -mb-px">
            <button
              @click="switchTab('enrolled')"
              :class="[
                activeTab === 'enrolled'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300',
                'py-4 px-6 border-b-2 font-medium text-sm flex items-center'
              ]"
            >
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" />
              </svg>
              已加入课程
            </button>
            <button
              @click="switchTab('favorites')"
              :class="[
                activeTab === 'favorites'
                  ? 'border-blue-500 text-blue-600'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300',
                'py-4 px-6 border-b-2 font-medium text-sm flex items-center'
              ]"
            >
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z" />
              </svg>
              收藏课程
            </button>
          </nav>
        </div>

        <!-- Loading state -->
        <div v-if="loading" class="text-center py-8">
          <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
          <p class="mt-4 text-gray-600">加载中...</p>
        </div>

        <!-- Error state -->
        <div v-else-if="error" class="text-center py-8 text-red-600">
          {{ error }}
        </div>

        <!-- Enrolled Courses Tab -->
        <div v-else-if="activeTab === 'enrolled'">
          <!-- Empty state for enrolled courses -->
          <div v-if="enrolledCourses.length === 0" class="text-center py-12 bg-gray-50 rounded-lg">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-16 w-16 text-gray-400 mx-auto mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" />
            </svg>
            <p class="text-gray-600">您还没有加入任何课程</p>
            <button @click="router.push('/')" class="mt-4 bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-md">
              去浏览课程
            </button>
          </div>

          <!-- Enrolled courses grid -->
          <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <div
              v-for="course in enrolledCourses"
              :key="course.id"
              class="bg-white rounded-lg shadow-md overflow-hidden border border-gray-200 hover:shadow-lg transition-shadow duration-300"
            >
              <!-- 课程图片 -->
              <div class="w-full h-40 overflow-hidden relative">
                <img
                    :src="course.imageUrl ? `http://localhost:8080/uploads/${course.imageUrl}` : '/images/default-course.png'"
                    alt="课程封面"
                    class="w-full h-full object-cover"
                >
                <button
                  @click.stop="toggleFavorite(course)"
                  class="absolute top-2 right-2 p-2 bg-white bg-opacity-70 rounded-full"
                  :class="{'text-red-500': course.favorite, 'text-gray-500': !course.favorite}"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" :fill="course.favorite ? 'currentColor' : 'none'" viewBox="0 0 24 24" stroke="currentColor" :stroke-width="course.favorite ? '0' : '2'">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z" />
                  </svg>
                </button>
              </div>

              <div class="bg-blue-50 p-4 border-b border-gray-200">
                <h3 class="text-lg font-semibold text-gray-800 truncate">{{ course.courseName }}</h3>
              </div>

              <div class="p-4">
                <p class="text-gray-600 mb-4 line-clamp-2 h-12">{{ course.description }}</p>

                <div class="grid grid-cols-2 gap-2 text-sm mb-4">
                  <div class="text-gray-500">授课教师</div>
                  <div>{{ course.teacherName || '未知' }}</div>

                  <div class="text-gray-500">学生人数</div>
                  <div>{{ course.currentStudents || 0 }}/{{ course.maxStudents }}</div>
                </div>

                <div class="mt-4 pt-4 border-t border-gray-100 flex justify-between">
                  <button
                      @click.stop="unenrollFromCourse(course)"
                      class="py-2 px-3 bg-red-50 hover:bg-red-100 text-red-600 border border-red-200 rounded-md text-sm"
                  >
                    退课
                  </button>
                  <button
                      @click="navigateToCourseDetail(course.id)"
                      class="py-2 px-4 bg-blue-600 hover:bg-blue-700 text-white rounded-md text-center"
                  >
                    学习课程
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Favorites Tab -->
        <div v-else-if="activeTab === 'favorites'">
          <!-- Empty state for favorites -->
          <div v-if="favoriteCourses.length === 0" class="text-center py-12 bg-gray-50 rounded-lg">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-16 w-16 text-gray-400 mx-auto mb-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z" />
            </svg>
            <p class="text-gray-600">您还没有收藏任何课程</p>
            <p class="text-gray-500 mt-2">在课程卡片右上角点击星标可收藏课程</p>
          </div>

          <!-- Favorites grid -->
          <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <div
                v-for="course in favoriteCourses"
                :key="course.id"
                class="bg-white rounded-lg shadow-md overflow-hidden border border-gray-200 hover:shadow-lg transition-shadow duration-300"
            >
              <!-- 课程图片 -->
              <div class="w-full h-40 overflow-hidden relative">
                <img
                    :src="course.imageUrl ? `http://localhost:8080/uploads/${course.imageUrl}` : '/images/default-course.png'"
                    alt="课程封面"
                    class="w-full h-full object-cover"
                >
                <button
                    @click.stop="toggleFavorite(course)"
                    class="absolute top-2 right-2 p-2 bg-white bg-opacity-70 rounded-full text-red-500"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="currentColor" viewBox="0 0 24 24" stroke="currentColor" stroke-width="0">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z" />
                  </svg>
                </button>
              </div>

              <div class="bg-blue-50 p-4 border-b border-gray-200">
                <h3 class="text-lg font-semibold text-gray-800 truncate">{{ course.courseName }}</h3>
              </div>

              <div class="p-4">
                <p class="text-gray-600 mb-4 line-clamp-2 h-12">{{ course.description }}</p>

                <div class="grid grid-cols-2 gap-2 text-sm mb-4">
                  <div class="text-gray-500">授课教师</div>
                  <div>{{ course.teacherName || '未知' }}</div>

                  <div class="text-gray-500">学生人数</div>
                  <div>{{ course.currentStudents || 0 }}/{{ course.maxStudents }}</div>
                </div>

                <div class="flex justify-between items-center mt-4 pt-4 border-t border-gray-100">
                  <span v-if="course.enrolled" class="text-green-600 font-medium text-sm">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 inline mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
                    </svg>
                    已加入
                  </span>
                  <span v-else class="text-gray-500 text-sm">未加入</span>

                  <button
                      @click="navigateToCourseDetail(course.id)"
                      class="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-md text-center"
                  >
                    查看详情
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>

<style scoped>
/* Animation for loading spinner */
@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.animate-spin {
  animation: spin 1s linear infinite;
}

/* Line clamp for course descriptions */
.line-clamp-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>