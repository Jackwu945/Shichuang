<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import router from "../../router/index.js";

// Data
const courses = ref([]);
const loading = ref(true);
const error = ref('');
const showModal = ref(false);
const books = ref([]);
const selectedBook = ref(null);
const showMaterialsModal = ref(false);
const currentCourseId = ref(null);
const currentCourseName = ref('');
const courseMaterials = ref([]);
const materialLoading = ref(false);
const materialError = ref('');
const materialFile = ref(null);
const showDeleteModal = ref(false);
const courseToDelete = ref(null);
const newMaterial = ref({
  title: '',
  description: '',
  isVisible: true,
  sortOrder: 0
});

// Function to open materials modal
const navigateToCourseMaterials = (courseId) => {
  currentCourseId.value = courseId;
  // Find the course to display its name
  const course = courses.value.find(c => c.id === courseId);
  if (course) {
    currentCourseName.value = course.courseName;
  }
  showMaterialsModal.value = true;
  fetchCourseMaterials(courseId);
};

// Function to close materials modal
const closeMaterialsModal = () => {
  showMaterialsModal.value = false;
  courseMaterials.value = [];
  materialFile.value = null;
  newMaterial.value = {
    title: '',
    description: '',
    isVisible: true,
    sortOrder: 0
  };
  materialError.value = '';
};

// Fetch course materials
const fetchCourseMaterials = async (courseId) => {
  try {
    materialLoading.value = true;
    materialError.value = '';
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.get(`http://localhost:8080/api/course-materials/admin/list/${courseId}`, {
      headers: {
        'Authorization': token
      }
    });
    courseMaterials.value = response.data.data;
  } catch (err) {
    console.error('Error fetching course materials:', err);
    materialError.value = '获取课程资料失败';
  } finally {
    materialLoading.value = false;
  }
};

// Handle material file selection
const handleMaterialFileChange = (event) => {
  const file = event.target.files[0];
  if (!file) return;
  materialFile.value = file;
};

// Upload course material
const uploadCourseMaterial = async () => {
  if (!materialFile.value) {
    materialError.value = '请选择文件';
    return;
  }

  if (!newMaterial.value.title.trim()) {
    materialError.value = '请输入标题';
    return;
  }

  try {
    materialError.value = '';

    // Step 1: Upload the file and get the file path
    const formData = new FormData();
    formData.append('file', materialFile.value);

    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const uploadResponse = await axios.post('http://localhost:8080/api/files/upload/file', formData, {
      headers: {
        'Authorization': token,
        'Content-Type': 'multipart/form-data'
      }
    });

    const filePath = uploadResponse.data.data || uploadResponse.data;

    // Step 2: Add a new endpoint in your controller - since there's no create endpoint yet
    // For now, you need to implement this endpoint in your CourseMaterialController
    const materialData = new FormData();
    materialData.append('courseId', currentCourseId.value);
    materialData.append('title', newMaterial.value.title);
    materialData.append('description', newMaterial.value.description || '');
    materialData.append('filePath', filePath);
    materialData.append('fileName', materialFile.value.name);
    materialData.append('fileType', materialFile.value.type);
    materialData.append('fileSize', materialFile.value.size);
    materialData.append('isVisible', newMaterial.value.isVisible);
    materialData.append('sortOrder', newMaterial.value.sortOrder || 0);

    // This endpoint needs to be created in your CourseMaterialController
    const materialResponse = await axios.post('http://localhost:8080/api/course-materials/upload',
        materialData,
        {
          headers: {
            'Authorization': token
          }
        }
    );

    // Refresh materials list
    await fetchCourseMaterials(currentCourseId.value);

    // Reset form
    materialFile.value = null;
    newMaterial.value = {
      title: '',
      description: '',
      isVisible: true,
      sortOrder: 0
    };

    // Close upload form
    showUploadForm.value = false;

  } catch (err) {
    console.error('Error uploading course material:', err);
    materialError.value = err.message || '上传课程资料失败';
  }
};

// Toggle material visibility
const toggleMaterialVisibility = async (material) => {
  try {
    materialError.value = '';
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    await axios.put(`http://localhost:8080/api/course-materials/${material.id}`, {
      title: material.title,
      description: material.description,
      isVisible: !material.isVisible,
      sortOrder: material.sortOrder
    }, {
      headers: {
        'Authorization': token,
        'Content-Type': 'application/json'
      }
    });

    // Refresh materials list
    await fetchCourseMaterials(currentCourseId.value);
  } catch (err) {
    console.error('Error updating material visibility:', err);
    materialError.value = '更新课程资料失败';
  }
};

// Delete course material
const deleteMaterial = async (materialId) => {
  try {
    materialError.value = '';
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    await axios.delete(`http://localhost:8080/api/course-materials/${materialId}`, {
      headers: {
        'Authorization': token
      }
    });

    // Refresh materials list
    await fetchCourseMaterials(currentCourseId.value);
  } catch (err) {
    console.error('Error deleting course material:', err);
    materialError.value = '删除课程资料失败';
  }
};

// Download course material
const downloadMaterial = (material) => {
  window.open(`http://localhost:8080/api/course-materials/download/${material.id}`, '_blank');
};

// Toggle upload form visibility
const showUploadForm = ref(false);
const toggleUploadForm = () => {
  showUploadForm.value = !showUploadForm.value;
};

// File upload related refs
const courseImageFile = ref(null);
const courseImagePreview = ref(null);

// New course form
const newCourse = ref({
  courseName: '',
  description: '',
  startDate: '',
  endDate: '',
  capacity: 30,
  imageUrl: '', // To store the image filename after upload
});

const showEditModal = ref(false);
const editingCourse = ref(null);
const selectedBookForEdit = ref(null);
const courseImageFileEdit = ref(null);
const courseImagePreviewEdit = ref(null);

// Add this function to handle navigation
const navigateToCourseDetail = (courseCode) => {
  router.push(`/course/detail/${courseCode}`);
};

const openEditModal = async (course) => {
  try {
    // Fetch full course details if needed
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.get(`http://localhost:8080/api/courses/detail/${course.id}`, {
      headers: {
        'Authorization': token
      }
    });

    const courseDetails = response.data.data;
    editingCourse.value = {...courseDetails};

    selectedBookForEdit.value = courseDetails.book;
    console.log(selectedBookForEdit.value);

    // Set image preview if available
    if (courseDetails.imageUrl) {
      courseImagePreviewEdit.value = `http://localhost:8080/uploads/${courseDetails.imageUrl}`;
    } else {
      courseImagePreviewEdit.value = null;
    }

    showEditModal.value = true;
  } catch (err) {
    console.error('Error fetching course details:', err);
    error.value = '获取课程详情失败';
  }
};

// Function to close edit modal
const closeEditModal = () => {
  showEditModal.value = false;
  editingCourse.value = null;
  courseImageFileEdit.value = null;
  courseImagePreviewEdit.value = null;
};

// Handle image change for edit modal
const handleEditImageChange = (event) => {
  const file = event.target.files[0];
  if (!file) return;

  // Validate file type and size
  if (!file.type.match('image.*')) {
    error.value = '请选择图片文件';
    return;
  }

  if (file.size > 1024 * 1024) { // 1MB limit
    error.value = '图片大小不能超过1MB';
    return;
  }

  courseImageFileEdit.value = file;

  // Create preview
  const reader = new FileReader();
  reader.onload = (e) => {
    courseImagePreviewEdit.value = e.target.result;
  };
  reader.readAsDataURL(file);
};

// Function to update course
const updateCourse = async () => {
  try {
    error.value = ''; // Clear any previous errors

    // Upload new image if selected
    if (courseImageFileEdit.value) {
      const formData = new FormData();
      formData.append('file', courseImageFileEdit.value);

      const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
      const response = await axios.post('http://localhost:8080/api/files/upload/image', formData, {
        headers: {
          'Authorization': token,
          'Content-Type': 'multipart/form-data'
        }
      });

      // Update the image URL in the course data
      if (response.data) {
        editingCourse.value.imageUrl = response.data;
      }
    }

    // Update the book selection
    editingCourse.value.book = selectedBookForEdit.value;

    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.post('http://localhost:8080/api/courses/update', editingCourse.value, {
      headers: {
        'Authorization': token,
        'Content-Type': 'application/json'
      }
    });

    if (response.data && response.data.success) {
      // Refresh course list
      await fetchCourses();
      closeEditModal();
    } else {
      error.value = response.data?.message || '更新课程失败';
    }
  } catch (err) {
    console.error('Error updating course:', err);
    error.value = err.response?.data?.message || '更新课程失败';
  }
};

// Fetch books from the library
const fetchBooks = async () => {
  try {
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.get('http://localhost:8080/api/books', {
      headers: {
        'Authorization': token
      }
    });
    books.value = response.data.data.list;
  } catch (err) {
    console.error('Error fetching books:', err);
  }
};

// Add this new function to handle delete course
const deleteCourse = async () => {
  try {
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.post('http://localhost:8080/api/courses/delete', null, {
      headers: {
        'Authorization': token
      },
      params: {
        token: token, // The API seems to expect the token as a parameter
        id: courseToDelete.value.id // Pass the course ID to delete
      }
    });

    if (response.data && response.data.success) {
      // Refresh course list
      await fetchCourses();
      // Show success message (optional)
      error.value = ''; // Clear any previous errors
      // Close delete modal
      closeDeleteModal();
    } else {
      error.value = response.data?.message || '删除课程失败';
    }
  } catch (err) {
    console.error('Error deleting course:', err);
    error.value = '删除课程失败';
  }
};

// Add this function to open delete confirmation modal
const openDeleteModal = (course) => {
  courseToDelete.value = course;
  showDeleteModal.value = true;
};

// Add this function to close delete confirmation modal
const closeDeleteModal = () => {
  showDeleteModal.value = false;
  courseToDelete.value = null;
};

// Fetch courses from backend
const fetchCourses = async () => {
  try {
    loading.value = true;
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.get('http://localhost:8080/api/courses/taught', {
      headers: {
        'Authorization': token
      }
    });
    courses.value = response.data.data;
  } catch (err) {
    console.error('Error fetching courses:', err);
    error.value = '获取课程列表失败';
  } finally {
    loading.value = false;
  }
};

// Handle image file selection
const handleImageChange = (event) => {
  const file = event.target.files[0];
  if (!file) return;

  // Validate file type and size
  if (!file.type.match('image.*')) {
    error.value = '请选择图片文件';
    return;
  }

  if (file.size > 1024 * 1024) { // 1MB limit
    error.value = '图片大小不能超过1MB';
    return;
  }

  courseImageFile.value = file;

  // Create preview
  const reader = new FileReader();
  reader.onload = (e) => {
    courseImagePreview.value = e.target.result;
  };
  reader.readAsDataURL(file);
};

// Upload image and return the image URL
const uploadCourseImage = async () => {
  if (!courseImageFile.value) return null;

  try {
    const formData = new FormData();
    formData.append('file', courseImageFile.value);

    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.post('http://localhost:8080/api/files/upload/image', formData, {
      headers: {
        'Authorization': token,
        'Content-Type': 'multipart/form-data'
      }
    });
    return response.data; // The filename returned from server
  } catch (err) {
    console.error('Error uploading image:', err);
    throw new Error('上传课程图片失败');
  }
};

// Handle form submission
const submitCourse = async () => {
  try {
    // Upload image first if selected
    if (courseImageFile.value) {
      const imageFileName = await uploadCourseImage();
      if (imageFileName) {
        newCourse.value.imageUrl = imageFileName;
      }
    }

    newCourse.value.book = selectedBook.value;

    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.post('http://localhost:8080/api/courses/add-by-teacher', newCourse.value, {
      headers: {
        'Authorization': token,
        'Content-Type': 'application/json'
      }
    });

    if (response.data && response.data.success) {
      // Refresh course list and close modal
      await fetchCourses();
      closeModal();

      // Reset form
      newCourse.value = {
        courseName: '',
        description: '',
        startDate: '',
        endDate: '',
        maxStudents: 30,
        imageUrl: '',
        book: null,
      };
      courseImageFile.value = null;
      courseImagePreview.value = null;
    } else {
      error.value = response.data?.message || '创建课程失败';
    }
  } catch (err) {
    console.error('Error creating course:', err);
    error.value = '创建课程失败';
  }
};

// Modal functions
const openModal = () => {
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
  courseImagePreview.value = null;
  courseImageFile.value = null;
};

// Load data when component mounts
onMounted(() => {
  fetchCourses();
  fetchBooks();
});
</script>

<template>
  <div class="container mx-auto px-4 py-8">
    <div class="flex justify-between items-center mb-6">
      <h1 class="text-2xl font-bold text-gray-800">我教的课程</h1>
      <button
          @click="openModal"
          class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-md flex items-center"
      >
        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-2" viewBox="0 0 20 20" fill="currentColor">
          <path fill-rule="evenodd"
                d="M10 5a1 1 0 011 1v3h3a1 1 0 110 2h-3v3a1 1 0 11-2 0v-3H6a1 1 0 110-2h3V6a1 1 0 011-1z"
                clip-rule="evenodd"/>
        </svg>
        添加课程
      </button>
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

    <!-- Empty state -->
    <div v-else-if="courses.length === 0" class="text-center py-12 bg-gray-50 rounded-lg">
      <svg xmlns="http://www.w3.org/2000/svg" class="h-16 w-16 text-gray-400 mx-auto mb-4" fill="none"
           viewBox="0 0 24 24" stroke="currentColor">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1"
              d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/>
      </svg>
      <p class="text-gray-600">您还没有创建任何课程</p>
      <button @click="openModal" class="mt-4 bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-md">
        创建第一个课程
      </button>
    </div>

    <!-- 课程grid -->
    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div
          v-for="course in courses"
          :key="course.id"
          class="bg-white rounded-lg shadow-md overflow-hidden border border-gray-200 hover:shadow-lg transition-shadow duration-300"
      >
        <!-- 课程图片 -->
        <div class="w-full h-40 overflow-hidden">
          <img
              :src="course.imageUrl ? `http://localhost:8080/uploads/${course.imageUrl}` : '/images/default-course.png'"
              alt="课程封面"
              class="w-full h-full object-cover"
          >
        </div>

        <div class="bg-blue-50 p-4 border-b border-gray-200">
          <h3 class="text-lg font-semibold text-gray-800 truncate">{{ course.courseName }}</h3>
        </div>

        <div class="p-4">
          <p class="text-gray-600 mb-4 line-clamp-2 h-12">{{ course.description }}</p>

          <div class="grid grid-cols-2 gap-2 text-sm mb-4">
            <!--            <div class="text-gray-500">开始日期</div>-->
            <!--            <div>{{ new Date(course.startDate).toLocaleDateString() }}</div>-->

            <!--            <div class="text-gray-500">结束日期</div>-->
            <!--            <div>{{ new Date(course.endDate).toLocaleDateString() }}</div>-->

            <div class="text-gray-500">学生数量</div>
            <div>{{ course.capacity || 0 }}/{{ course.maxStudents }}</div>
          </div>

          <div class="flex justify-end space-x-3">
            <button @click.stop="navigateToCourseDetail(course.id)"
                    class="text-blue-600 hover:text-blue-800 flex items-center">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-1" fill="none" viewBox="0 0 24 24"
                   stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"/>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"/>
              </svg>
              <span>查看详情</span>
            </button>
            <button @click.stop="navigateToCourseMaterials(course.id)"
                    class="text-green-600 hover:text-green-800 flex items-center">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-1" fill="none" viewBox="0 0 24 24"
                   stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
              </svg>
              <span>资料</span>
            </button>
            <button @click.stop="openEditModal(course)" class="text-gray-600 hover:text-gray-800 flex items-center">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-1" fill="none" viewBox="0 0 24 24"
                   stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z"/>
              </svg>
              <span>编辑</span>
            </button>
            <button @click.stop="openDeleteModal(course)" class="text-red-600 hover:text-red-800 flex items-center">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-1" fill="none" viewBox="0 0 24 24"
                   stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
              </svg>
              <span>删除</span>
            </button>
          </div>
        </div>
      </div>
    </div>
    <!-- Add Course Modal -->
    <div v-if="showModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white rounded-lg shadow-lg w-full max-w-md mx-4">
        <div class="flex justify-between items-center border-b p-4">
          <h3 class="text-lg font-medium">添加新课程</h3>
          <button @click="closeModal" class="text-gray-400 hover:text-gray-600">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24"
                 stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
            </svg>
          </button>
        </div>
        <form @submit.prevent="submitCourse" class="p-4">
          <div class="mb-4">
            <label class="block text-sm font-medium text-gray-700 mb-2">课程封面图片</label>
            <div class="flex flex-col items-center">
              <div
                  class="w-full h-40 bg-gray-100 border-2 border-dashed border-gray-300 rounded-lg mb-2 flex items-center justify-center overflow-hidden">
                <img v-if="courseImagePreview" :src="courseImagePreview" alt="课程图片预览"
                     class="w-full h-full object-cover"/>
                <div v-else class="text-center p-4 text-gray-400">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 mx-auto mb-2" fill="none" viewBox="0 0 24 24"
                       stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                          d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"/>
                  </svg>
                  <p>点击上传课程图片</p>
                </div>
              </div>
              <input
                  type="file"
                  accept="image/*"
                  @change="handleImageChange"
                  class="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:border-0 file:text-sm file:font-semibold file:bg-blue-50 file:text-blue-700 hover:file:bg-blue-100"
              />
              <p class="text-xs text-gray-500 mt-1">支持 JPG, PNG 格式，最大 1MB</p>
            </div>
          </div>

          <div class="mb-4">
            <label for="name" class="block text-sm font-medium text-gray-700 mb-1">课程名称</label>
            <input
                type="text"
                id="courseName"
                v-model="newCourse.courseName"
                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                required
            >
          </div>

          <div class="mb-4">
            <label for="description" class="block text-sm font-medium text-gray-700 mb-1">课程描述</label>
            <textarea
                id="description"
                v-model="newCourse.description"
                rows="3"
                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
            ></textarea>

          </div>

          <!--          <div class="grid grid-cols-2 gap-4 mb-4">-->
          <!--            <div>-->
          <!--              <label for="startDate" class="block text-sm font-medium text-gray-700 mb-1">开始日期</label>-->
          <!--              <input-->
          <!--                type="date"-->
          <!--                id="startDate"-->
          <!--                v-model="newCourse.startDate"-->
          <!--                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"-->
          <!--                required-->
          <!--              >-->
          <!--            </div>-->

          <!--            <div>-->
          <!--              <label for="endDate" class="block text-sm font-medium text-gray-700 mb-1">结束日期</label>-->
          <!--              <input-->
          <!--                type="date"-->
          <!--                id="endDate"-->
          <!--                v-model="newCourse.endDate"-->
          <!--                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"-->
          <!--                required-->
          <!--              >-->
          <!--            </div>-->
          <!--          </div>-->

          <div class="mb-4">
            <label for="capacity" class="block text-sm font-medium text-gray-700 mb-1">最大学生数量</label>
            <input
                type="number"
                id="maxStudents"
                v-model="newCourse.capacity"
                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                min="1"
            >
          </div>
          <div class="mb-4">
            <label for="book" class="block text-sm font-medium text-gray-700 mb-1">选择实训书籍</label>
            <select
                id="trainingBook"
                v-model="selectedBook"
                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
            >
              <option v-for="book in books" :key="book.id" :value="book.id">
                {{ book.title }}
              </option>
            </select>
          </div>
          <div class="flex justify-end gap-3 pt-4 border-t">
            <button
                type="button"
                @click="closeModal"
                class="px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
            >
              取消
            </button>
            <button
                type="submit"
                class="px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
            >
              创建课程
            </button>
          </div>
        </form>
      </div>
    </div>
    <div v-if="showEditModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white rounded-lg shadow-lg w-full max-w-md mx-4">
        <div class="flex justify-between items-center border-b p-4">
          <h3 class="text-lg font-medium">编辑课程</h3>
          <button @click="closeEditModal" class="text-gray-400 hover:text-gray-600">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24"
                 stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
            </svg>
          </button>
        </div>
        <form @submit.prevent="updateCourse" class="p-4">
          <div class="mb-4">
            <label class="block text-sm font-medium text-gray-700 mb-2">课程封面图片</label>
            <div class="flex flex-col items-center">
              <div
                  class="w-full h-40 bg-gray-100 border-2 border-dashed border-gray-300 rounded-lg mb-2 flex items-center justify-center overflow-hidden">
                <img v-if="courseImagePreviewEdit" :src="courseImagePreviewEdit" alt="课程图片预览"
                     class="w-full h-full object-cover"/>
                <div v-else class="text-center p-4 text-gray-400">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 mx-auto mb-2" fill="none" viewBox="0 0 24 24"
                       stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                          d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"/>
                  </svg>
                  <p>点击上传课程图片</p>
                </div>
              </div>
              <input
                  type="file"
                  accept="image/*"
                  @change="handleEditImageChange"
                  class="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:border-0 file:text-sm file:font-semibold file:bg-blue-50 file:text-blue-700 hover:file:bg-blue-100"
              />
              <p class="text-xs text-gray-500 mt-1">支持 JPG, PNG 格式，最大 1MB</p>
            </div>
          </div>

          <div class="mb-4">
            <label for="editCourseName" class="block text-sm font-medium text-gray-700 mb-1">课程名称</label>
            <input
                type="text"
                id="editCourseName"
                v-model="editingCourse.courseName"
                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                required
            >
          </div>

          <div class="mb-4">
            <label for="editDescription" class="block text-sm font-medium text-gray-700 mb-1">课程描述</label>
            <textarea
                id="editDescription"
                v-model="editingCourse.description"
                rows="3"
                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
            ></textarea>
          </div>

          <div class="mb-4">
            <label for="editMaxStudents" class="block text-sm font-medium text-gray-700 mb-1">最大学生数量</label>
            <input
                type="number"
                id="editMaxStudents"
                v-model="editingCourse.maxStudents"
                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                min="1"
            >
          </div>

          <div class="mb-4">
            <label for="editBook" class="block text-sm font-medium text-gray-700 mb-1">选择实训书籍</label>
            <select
                id="editTrainingBook"
                v-model="selectedBookForEdit"
                class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
            >
              <option v-for="book in books" :key="book.id" :value="book.id">
                {{ book.title }}
              </option>
            </select>
          </div>

          <div class="flex justify-end gap-3 pt-4 border-t">
            <button
                type="button"
                @click="closeEditModal"
                class="px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
            >
              取消
            </button>
            <button
                type="submit"
                class="px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
            >
              保存修改
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
  <!-- Course Materials Modal -->
  <div v-if="showMaterialsModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-lg shadow-lg w-full max-w-4xl mx-4 max-h-[90vh] flex flex-col">
      <div class="flex justify-between items-center border-b p-4">
        <h3 class="text-lg font-medium">{{ currentCourseName }} - 课程资料管理</h3>
        <button @click="closeMaterialsModal" class="text-gray-400 hover:text-gray-600">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
          </svg>
        </button>
      </div>

      <div class="p-4 flex-grow overflow-auto">
        <!-- Error message -->
        <div v-if="materialError" class="mb-4 p-3 bg-red-100 text-red-700 rounded">
          {{ materialError }}
        </div>

        <!-- Upload button -->
        <div class="mb-4">
          <button
              @click="toggleUploadForm"
              class="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-md flex items-center"
          >
            <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-2" viewBox="0 0 20 20" fill="currentColor">
              <path fill-rule="evenodd"
                    d="M3 17a1 1 0 011-1h12a1 1 0 110 2H4a1 1 0 01-1-1zM6.293 6.707a1 1 0 010-1.414l3-3a1 1 0 011.414 0l3 3a1 1 0 01-1.414 1.414L11 5.414V13a1 1 0 11-2 0V5.414L7.707 6.707a1 1 0 01-1.414 0z"
                    clip-rule="evenodd"/>
            </svg>
            上传新资料
          </button>
        </div>

        <!-- Upload form -->
        <div v-if="showUploadForm" class="mb-6 p-4 bg-gray-50 rounded-lg border border-gray-200">
          <h4 class="font-medium mb-3">上传课程资料</h4>
          <form @submit.prevent="uploadCourseMaterial">
            <div class="grid grid-cols-1 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">标题 <span
                    class="text-red-500">*</span></label>
                <input
                    type="text"
                    v-model="newMaterial.title"
                    class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                    required
                >
              </div>

              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">描述</label>
                <textarea
                    v-model="newMaterial.description"
                    rows="2"
                    class="w-full border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
                ></textarea>
              </div>

              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">文件 <span
                    class="text-red-500">*</span></label>
                <input
                    type="file"
                    @change="handleMaterialFileChange"
                    class="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:border-0 file:text-sm file:font-semibold file:bg-blue-50 file:text-blue-700 hover:file:bg-blue-100"
                    required
                />
              </div>

              <div class="flex items-center">
                <input
                    type="checkbox"
                    id="materialVisibility"
                    v-model="newMaterial.isVisible"
                    class="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                />
                <label for="materialVisibility" class="ml-2 block text-sm text-gray-700">对学生可见</label>
              </div>

              <div class="flex justify-end space-x-3">
                <button
                    type="button"
                    @click="toggleUploadForm"
                    class="px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
                >
                  取消
                </button>
                <button
                    type="submit"
                    class="px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-green-600 hover:bg-green-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-green-500"
                >
                  上传
                </button>
              </div>
            </div>
          </form>
        </div>

        <!-- Loading state -->
        <div v-if="materialLoading" class="text-center py-8">
          <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
          <p class="mt-2 text-gray-500">加载中...</p>
        </div>

        <!-- Empty state -->
        <div v-else-if="!materialLoading && courseMaterials.length === 0" class="text-center py-8 bg-gray-50 rounded">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-gray-400 mx-auto mb-3" fill="none"
               viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                  d="M9 13h6m-3-3v6m-9 1V7a2 2 0 012-2h6l2 2h6a2 2 0 012 2v8a2 2 0 01-2 2H5a2 2 0 01-2-2z"/>
          </svg>
          <p class="text-gray-500">此课程还没有上传资料</p>
        </div>

        <!-- Materials table -->
        <div v-else class="overflow-x-auto">
          <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
            <tr>
              <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                文件名
              </th>
              <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                描述
              </th>
              <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                上传日期
              </th>
              <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                状态
              </th>
              <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                下载次数
              </th>
              <th scope="col" class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                操作
              </th>
            </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
            <tr v-for="material in courseMaterials" :key="material.id">
              <td class="px-6 py-4 whitespace-nowrap">
                <div class="flex items-center">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-gray-400 mr-2" fill="none"
                       viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M7 21h10a2 2 0 002-2V9.414a1 1 0 00-.293-.707l-5.414-5.414A1 1 0 0012.586 3H7a2 2 0 00-2 2v14a2 2 0 002 2z"/>
                  </svg>
                  <div class="text-sm font-medium text-gray-900">
                    {{ material.title }}
                  </div>
                </div>
              </td>
              <td class="px-6 py-4 whitespace-nowrap">
                <div class="text-sm text-gray-500">
                  {{ material.description || '无描述' }}
                </div>
              </td>
              <td class="px-6 py-4 whitespace-nowrap">
                <div class="text-sm text-gray-500">
                  {{ new Date(material.uploadTime).toLocaleString() }}
                </div>
              </td>
              <td class="px-6 py-4 whitespace-nowrap">
                <span :class="[
                  'px-2 inline-flex text-xs leading-5 font-semibold rounded-full',
                  material.isVisible ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-800'
                ]">
                  {{ material.isVisible ? '可见' : '隐藏' }}
                </span>
              </td>
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {{ material.downloadCount || 0 }}
              </td>
              <td class="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                <div class="flex justify-end space-x-2">
                  <button @click="downloadMaterial(material)" class="text-blue-600 hover:text-blue-900">
                    下载
                  </button>
                  <button @click="toggleMaterialVisibility(material)" class="text-gray-600 hover:text-gray-900">
                    {{ material.isVisible ? '隐藏' : '显示' }}
                  </button>
                  <button @click="deleteMaterial(material.id)" class="text-red-600 hover:text-red-900">
                    删除
                  </button>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div class="bg-gray-50 p-4 border-t">
        <div class="flex justify-end">
          <button @click="closeMaterialsModal" class="px-4 py-2 bg-gray-200 text-gray-800 rounded-md hover:bg-gray-300">
            关闭
          </button>
        </div>
      </div>
    </div>
  </div>
  <!-- Add Delete Confirmation Modal -->
  <div v-if="showDeleteModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-lg shadow-lg w-full max-w-md mx-4">
      <div class="p-6">
        <h3 class="text-lg font-medium text-gray-900 mb-4">确认删除课程</h3>
        <p class="text-gray-600 mb-6">
          您确定要删除课程 <span class="font-semibold">{{ courseToDelete?.name }}</span> 吗？此操作无法撤销。
        </p>
        <div class="flex justify-end gap-3">
          <button
              @click="closeDeleteModal"
              class="px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
          >
            取消
          </button>
          <button
              @click="deleteCourse"
              class="px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-red-600 hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500"
          >
            删除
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
</style>