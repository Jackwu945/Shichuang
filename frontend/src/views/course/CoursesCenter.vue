<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const courses = ref([]);
const searchQuery = ref('');
const loading = ref(true);
const fetchCourses = async () => {
  loading.value = true;
  try {
    // Using axios directly instead of the missing request utility
    const response = await axios.get('http://localhost:8080/api/courses/all');
    if (response.data.success === true) {
      courses.value = response.data.data || [];
    }
  } catch (error) {
    console.error('Failed to fetch courses:', error);
  } finally {
    loading.value = false;
  }
};

const filteredCourses = computed(() => {
  if (!searchQuery.value) return courses.value;

  const query = searchQuery.value.toLowerCase();
  return courses.value.filter(course =>
      course.courseName?.toLowerCase().includes(query) ||
      course.description?.toLowerCase().includes(query) ||
      course.teacherName?.toLowerCase().includes(query)
  );
});
const getImageUrl = (imageUrl) => {
  if (!imageUrl) return '/images/default-course.jpg';
  return `http://localhost:8080/uploads/${imageUrl}`;
};

const viewCourseDetails = (courseId) => {
  router.push(`/course/detail/${courseId}`);
};

onMounted(() => {
  fetchCourses();
});
</script>

<template>
  <div class="course-center">
    <div class="search-container">
      <input
        v-model="searchQuery"
        type="text"
        placeholder="搜索课程名称、描述或教师..."
        class="search-input"
      />
    </div>

    <div v-if="loading" class="loading">
      <div class="spinner"></div>
      <p>加载课程中...</p>
    </div>

    <div v-else-if="filteredCourses.length === 0" class="no-courses">
      <p>没有找到符合条件的课程</p>
    </div>

    <div v-else class="course-grid">
      <div v-for="course in filteredCourses" :key="course.id" class="course-card">
        <div class="course-image">
          <img :src="getImageUrl(course.imageUrl) || '/images/default-course.jpg'" alt="课程图片" />
        </div>
        <div class="course-info">
          <h3 class="course-title">{{ course.courseName }}</h3>
          <div class="course-teacher">
            <span class="teacher-icon">👨‍🏫</span>
            <span class="teacher-name">{{ course.teacherName || '未分配教师' }}</span>
          </div>
          <p class="course-description">{{ course.description }}</p>
          <div class="course-footer">
            <span class="course-students">
              学生数: {{ course.currentStudents || 0 }}/{{ course.maxStudents || 0 }}
            </span>
            <!-- Replace your current view-button with this one -->
            <button @click="viewCourseDetails(course.id)" class="view-button">查看详情</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.course-center {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.search-container {
  margin-bottom: 20px;
}

.search-input {
  width: 100%;
  padding: 12px;
  font-size: 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.course-card {
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  transition: transform 0.3s, box-shadow 0.3s;
  background-color: white;
}

.course-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
}

.course-image {
  height: 180px;
  overflow: hidden;
}

.course-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.course-card:hover .course-image img {
  transform: scale(1.05);
}

.course-info {
  padding: 15px;
}

.course-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #333;
}

.course-teacher {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  color: #666;
}

.teacher-icon {
  margin-right: 5px;
}

.teacher-name {
  font-size: 14px;
}

.course-description {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.course-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.course-students {
  font-size: 14px;
  color: #666;
}

.view-button {
  background-color: #4CAF50;
  color: white;
  border: none;
  padding: 8px 15px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.view-button:hover {
  background-color: #3e8e41;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
}

.spinner {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin-bottom: 15px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.no-courses {
  text-align: center;
  padding: 40px 0;
  color: #666;
  font-size: 18px;
}
</style>