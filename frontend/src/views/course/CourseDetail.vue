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
      'px-6 py-2 rounded font-semibold relative',
      isEnrolled
        ? 'bg-gray-300 text-gray-600 cursor-not-allowed'
        : 'bg-green-500 hover:bg-green-600 text-white'
    ]"
              :title="isEnrolled ? '如需退课，请前往我的课程' : '选课后才能查看课程资料'"
          >
          {{ isEnrolled ? '已选课' : '选课' }}
          <!-- Tooltip that appears on hover when enrolled -->
          <span
              v-if="isEnrolled"
              class="absolute bottom-full left-1/2 transform -translate-x-1/2 mb-2 px-3 py-1 bg-gray-800 text-white text-xs rounded whitespace-nowrap opacity-0 group-hover:opacity-100 transition-opacity"
              style="opacity: 0; pointer-events: none;"
          >
        如需退课，请前往"我的课程"
    </span>
          </button>

          <button
              @click="toggleFavorite"
              class="px-6 py-2 rounded font-semibold"
              :class="isFavorite ? 'bg-yellow-500 hover:bg-yellow-600 text-white' : 'bg-gray-200 hover:bg-gray-300 text-gray-800'"
          >
            {{ isFavorite ? '取消收藏' : '收藏' }}
          </button>
        </div>

        <div v-else-if="userRole === 'teacher'" class="flex justify-center">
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
        <h2 class="text-xl font-bold text-gray-800 mb-4">课程内容</h2>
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

          <div v-if="activeTab === 'exercises'" class="course-exercises">
            <h3 class="text-lg font-semibold text-gray-800 mb-4">课程练习</h3>

            <!-- Not logged in -->
            <div v-if="!isLoggedIn" class="py-8 text-center">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-gray-400 mx-auto mb-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
              </svg>
              <p class="text-gray-600 mb-3">请登录后查看课程练习</p>
              <router-link to="/login" class="inline-block bg-blue-500 hover:bg-blue-600 text-white font-semibold px-4 py-2 rounded">
                登录
              </router-link>
            </div>

            <!-- Student not enrolled -->
            <div v-else-if="userRole === 'student' && !isEnrolled" class="py-8 text-center">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-gray-400 mx-auto mb-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
              </svg>
              <p class="text-gray-600 mb-3">选课后才能查看课程练习</p>
              <button
                  @click="enrollCourse"
                  class="inline-block bg-green-500 hover:bg-green-600 text-white font-semibold px-4 py-2 rounded"
              >
                立即选课
              </button>
            </div>

            <!-- Enrolled student or teacher can see exercises -->
            <div v-else class="py-4">
              <div class="mb-6">
                <router-link
                    :to="`/code-editor?courseid=${course.id}`"
                    class="inline-flex items-center px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 mr-2" viewBox="0 0 20 20" fill="currentColor">
                    <path fill-rule="evenodd" d="M12.316 3.051a1 1 0 01.633 1.265l-4 12a1 1 0 11-1.898-.632l4-12a1 1 0 011.265-.633zM5.707 6.293a1 1 0 010 1.414L3.414 10l2.293 2.293a1 1 0 11-1.414 1.414l-3-3a1 1 0 010-1.414l3-3a1 1 0 011.414 0zm8.586 0a1 1 0 011.414 0l3 3a1 1 0 010 1.414l-3 3a1 1 0 11-1.414-1.414L16.586 10l-2.293-2.293a1 1 0 010-1.414z" clip-rule="evenodd" />
                  </svg>
                  进入编程实验室
                </router-link>
              </div>

              <div class="bg-blue-50 rounded-lg p-4 mb-4">
                <div class="flex items-start">
                  <div class="flex-shrink-0">
                    <svg class="h-5 w-5 text-blue-600" fill="currentColor" viewBox="0 0 20 20">
                      <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7-4a1 1 0 11-2 0 1 1 0 012 0zM9 9a1 1 0 000 2v3a1 1 0 001 1h1a1 1 0 100-2v-3a1 1 0 00-1-1H9z" clip-rule="evenodd"></path>
                    </svg>
                  </div>
                  <div class="ml-3">
                    <h3 class="text-sm font-medium text-blue-800">关于课程练习</h3>
                    <div class="mt-2 text-sm text-blue-700">
                      <p>
                        在编程实验室中，您可以进行编程练习，提交代码并获取即时反馈。点击上方按钮进入编程环境。
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div v-if="activeTab === 'materials'" class="course-materials">
            <h3 class="text-lg font-semibold text-gray-800 mb-4">课程资料</h3>

            <!-- Not logged in -->
            <div v-if="!isLoggedIn" class="py-8 text-center">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-gray-400 mx-auto mb-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
              </svg>
              <p class="text-gray-600 mb-3">请登录后查看课程资料</p>
              <router-link to="/login" class="inline-block bg-blue-500 hover:bg-blue-600 text-white font-semibold px-4 py-2 rounded">
                登录
              </router-link>
            </div>

            <!-- Student not enrolled -->
            <div v-else-if="userRole === 'student' && !isEnrolled" class="py-8 text-center">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-gray-400 mx-auto mb-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
              </svg>
              <p class="text-gray-600 mb-3">选课后才能查看课程资料</p>
              <button
                  @click="enrollCourse"
                  class="inline-block bg-green-500 hover:bg-green-600 text-white font-semibold px-4 py-2 rounded"
              >
                立即选课
              </button>
            </div>

            <!-- Loading materials -->
            <div v-else-if="materialsLoading" class="text-center py-8">
              <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mx-auto"></div>
              <p class="mt-2 text-gray-500">加载中...</p>
            </div>

            <!-- No materials -->
            <div v-else-if="!materialsLoading && materials.length === 0" class="text-center py-8 bg-gray-50 rounded">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-12 w-12 text-gray-400 mx-auto mb-3" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 13h6m-3-3v6m-9 1V7a2 2 0 012-2h6l2 2h6a2 2 0 012 2v8a2 2 0 01-2 2H5a2 2 0 01-2-2z" />
              </svg>
              <p class="text-gray-500">此课程还没有上传资料</p>

              <!-- Add option for teachers to upload materials -->
              <button
                  v-if="userRole === 'teacher' && isTeacherOfCourse"
                  @click="showUploadMaterialModal = true"
                  class="mt-3 inline-block bg-blue-500 hover:bg-blue-600 text-white font-semibold px-4 py-2 rounded flex items-center mx-auto"
              >
                <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                </svg>
                上传资料
              </button>
            </div>

            <!-- Materials list -->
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
                  <th scope="col" class="px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                    操作
                  </th>
                </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                <tr v-for="material in materials" :key="material.id">
                  <td class="px-6 py-4">
                    <div class="flex items-center">
                      <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-gray-400 mr-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 21h10a2 2 0 002-2V9.414a1 1 0 00-.293-.707l-5.414-5.414A1 1 0 0012.586 3H7a2 2 0 00-2 2v14a2 2 0 002 2z" />
                      </svg>
                      <div class="text-sm font-medium text-gray-900">{{ material.title }}</div>
                    </div>
                  </td>
                  <td class="px-6 py-4">
                    <div class="text-sm text-gray-500">{{ material.description || '无描述' }}</div>
                  </td>
                  <td class="px-6 py-4">
                    <div class="text-sm text-gray-500">{{ new Date(material.uploadTime).toLocaleString() }}</div>
                  </td>
                  <td class="px-6 py-4 text-right text-sm font-medium">
                    <button @click="downloadMaterial(material)" class="text-blue-600 hover:text-blue-900 mr-3">
                      下载
                    </button>
                    <!-- Teacher/teacher actions -->
                    <template v-if="userRole === 'teacher' && isTeacherOfCourse || userRole === 'teacher'">
                      <button @click="deleteMaterial(material.id)" class="text-red-600 hover:text-red-900">
                        删除
                      </button>
                    </template>
                  </td>
                </tr>
                </tbody>
              </table>

              <!-- Upload button for teachers -->
              <div v-if="userRole === 'teacher' && isTeacherOfCourse || userRole === 'teacher'" class="mt-4 flex justify-end">
                <button
                    @click="showUploadMaterialModal = true"
                    class="bg-blue-500 hover:bg-blue-600 text-white font-semibold px-4 py-2 rounded flex items-center"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-1" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
                  </svg>
                  上传资料
                </button>
              </div>
            </div>
          </div>

          <div v-if="activeTab === 'outline'">
            <h3 class="text-lg font-semibold text-gray-800 mb-2">课程大纲</h3>
            <div v-if="course.outline && course.outline.length > 0">
              <ul class="list-disc pl-6">
                <li v-for="(item, index) in course.outline" :key="index" class="text-gray-700 mb-2">
                  {{ item }}
                </li>
              </ul>
            </div>
            <div v-else class="text-center py-8 bg-gray-50 rounded">
              <p class="text-gray-500">暂无课程大纲</p>
            </div>
          </div>

          <!-- Add more tabs as needed -->
        </div>
      </div>
    </div>
  </div>
  <!-- Upload Material Modal -->
  <div v-if="showUploadMaterialModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-lg shadow-lg w-full max-w-md mx-4">
      <div class="p-6">
        <h3 class="text-lg font-medium text-gray-900 mb-4">上传课程资料</h3>

        <div class="mb-4">
          <label class="block text-sm font-medium text-gray-700 mb-2">选择文件 <span class="text-red-500">*</span></label>

          <!-- Custom file input with better UX -->
          <div class="relative">
            <input
              type="file"
              @change="handleFileChange"
              ref="fileInput"
              class="hidden"
              id="material-file-input"
            />

            <label
              for="material-file-input"
              class="flex items-center justify-center w-full px-4 py-3 border-2 border-dashed border-gray-300 rounded-lg cursor-pointer hover:border-blue-400 hover:bg-blue-50 transition-colors"
              :class="{ 'border-blue-500 bg-blue-50': materialFile }"
            >
              <div class="text-center">
                <svg v-if="!materialFile" xmlns="http://www.w3.org/2000/svg" class="h-10 w-10 text-gray-400 mx-auto mb-2" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
                </svg>

                <div v-if="materialFile" class="flex items-center justify-center mb-2">
                  <svg xmlns="http://www.w3.org/2000/svg" class="h-10 w-10 text-blue-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                  </svg>
                </div>

                <p v-if="!materialFile" class="text-sm text-gray-500">
                  <span class="text-blue-600 font-medium">点击选择文件</span> 或拖拽文件到此处
                </p>
                <p v-else class="text-sm font-medium text-blue-600">
                  {{ materialFile.name }}
                </p>
                <p v-if="materialFile" class="text-xs text-gray-500 mt-1">
                  {{ formatFileSize(materialFile.size) }}
                </p>
                <p v-if="!materialFile" class="text-xs text-gray-400 mt-1">
                  支持常见文档格式（PDF、Word、Excel、PPT等）
                </p>
              </div>
            </label>

            <!-- Remove file button -->
            <button
              v-if="materialFile"
              @click="clearFile"
              type="button"
              class="absolute top-2 right-2 p-1 bg-white rounded-full shadow-md hover:bg-red-50 transition-colors"
              title="移除文件"
            >
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
              </svg>
            </button>
          </div>
        </div>

        <div class="mb-4">
          <label class="block text-sm font-medium text-gray-700 mb-1">资料标题 <span class="text-red-500">*</span></label>
          <input
            v-model="newMaterial.title"
            type="text"
            placeholder="请输入资料标题"
            class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all"
          />
        </div>

        <div class="mb-4">
          <label class="block text-sm font-medium text-gray-700 mb-1">资料描述</label>
          <textarea
            v-model="newMaterial.description"
            placeholder="选填：简要描述资料内容"
            class="w-full border border-gray-300 rounded-lg p-2.5 focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all resize-none"
            rows="3"
          ></textarea>
        </div>

        <div v-if="materialError" class="mb-4 p-3 bg-red-50 border border-red-200 rounded-lg flex items-start">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5 text-red-500 mr-2 flex-shrink-0 mt-0.5" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd" />
          </svg>
          <span class="text-sm text-red-700">{{ materialError }}</span>
        </div>

        <div class="flex justify-end gap-3">
          <button
              @click="closeUploadModal"
              type="button"
              class="px-4 py-2 border border-gray-300 rounded-lg shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50 transition-colors"
          >
            取消
          </button>
          <button
              @click="uploadCourseMaterial"
              type="button"
              :disabled="!materialFile || uploadingMaterial"
              class="px-4 py-2 border border-transparent rounded-lg shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:bg-gray-400 disabled:cursor-not-allowed transition-colors flex items-center"
          >
            <svg v-if="uploadingMaterial" class="animate-spin -ml-1 mr-2 h-4 w-4 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            {{ uploadingMaterial ? '上传中...' : '确认上传' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch} from 'vue';
import { useRoute } from 'vue-router';
import axios from 'axios';
import router from "../../router/index.js";

// At the top of your script setup, add this line to properly import and define route
const route = useRoute();

// Add these missing reactive references
const isLoggedIn = ref(false);
const userRole = ref(null);
const isEnrolled = ref(false);
const isFavorite = ref(false);
const materials = ref([]);
const materialsLoading = ref(false);
const showUploadMaterialModal = ref(false);
const materialFile = ref(null);
const newMaterial = ref({ title: '', description: '' });
const materialError = ref('');
const isTeacherOfCourse = ref(false);
const uploadingMaterial = ref(false);

const course = ref({
  id:'',
  imageUrl: '',
  name: 'Loading...',
  teacherName: '',
  description: '',
  enrolledCount: 0,
  favoriteCount: 0,
  recommendedBooks: [],
  outline: [],
});

// File input handler
const handleFileChange = (event) => {
  const file = event.target.files[0];
  if (!file) return;

  materialFile.value = file;
  materialError.value = '';

  // Auto-fill title with filename if empty
  if (!newMaterial.value.title) {
    // Remove extension from filename
    const fileName = file.name.split('.').slice(0, -1).join('.');
    newMaterial.value.title = fileName;
  }
};

// Clear selected file
const clearFile = () => {
  materialFile.value = null;
  if (fileInput.value) {
    fileInput.value.value = '';
  }
  materialError.value = '';
};

// Format file size for display
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 Bytes';
  const k = 1024;
  const sizes = ['Bytes', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
};

// Upload material function
const uploadCourseMaterial = async () => {
  if (!materialFile.value) {
    materialError.value = '请选择要上传的文件';
    return;
  }

  if (!newMaterial.value.title.trim()) {
    materialError.value = '请输入资料标题';
    return;
  }

  materialError.value = '';
  uploadingMaterial.value = true;

  try {
    // Step 1: Upload the file to get a file path
    const formData = new FormData();
    formData.append('file', materialFile.value);

    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const uploadResponse = await axios.post('/api/files/upload', formData, {
      headers: {
        'Authorization': token,
        'Content-Type': 'multipart/form-data'
      }
    });

    if (!uploadResponse.data || !uploadResponse.data.success) {
      throw new Error('文件上传失败');
    }

    const filePath = uploadResponse.data.data || uploadResponse.data;

    // Step 2: Create material record with the file path
    const materialData = new FormData();
    materialData.append('courseId', course.value.id);
    materialData.append('title', newMaterial.value.title);
    materialData.append('description', newMaterial.value.description || '');
    materialData.append('filePath', filePath);
    materialData.append('fileName', materialFile.value.name);
    materialData.append('fileType', materialFile.value.type);
    materialData.append('fileSize', materialFile.value.size);

    const materialResponse = await axios.post('/api/course-materials/upload',
        materialData,
        {
          headers: {
            'Authorization': token
          }
        }
    );

    if (!materialResponse.data || !materialResponse.data.success) {
      throw new Error(materialResponse.data.message || '创建课程资料失败');
    }

    // Refresh materials list
    await fetchCourseMaterials();

    // Reset form and close modal
    closeUploadModal();

    alert('上传成功！');

  } catch (err) {
    console.error('Error uploading course material:', err);
    materialError.value = err.response?.data?.message || err.message || '上传课程资料失败';
  } finally {
    uploadingMaterial.value = false;
  }
};

// Close upload modal
const closeUploadModal = () => {
  showUploadMaterialModal.value = false;
  materialFile.value = null;
  if (fileInput.value) {
    fileInput.value.value = '';
  }
  newMaterial.value = { title: '', description: '' };
  materialError.value = '';
  uploadingMaterial.value = false;
};

// Check if current user is the teacher of this course
const checkIfTeacherOfCourse = async () => {
  try {
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    if (!token) {
      isTeacherOfCourse.value = false;
      return;
    }

    // Get user role from the role endpoint
    const response = await axios.get("/api/users/role", {
      headers: { Authorization: token }
    });

    if (response.data.success) {
      const userRole = response.data.data;

      // Check if user is a teacher
      if (userRole === 'teacher') {
        // For teachers, we need to verify they're teaching this specific course
        const courseTeacherResponse = await axios.get(`/api/courses/is-teacher/${course.value.id}`, {
          headers: { Authorization: token }
        });

        isTeacherOfCourse.value = courseTeacherResponse.data.data === true;
      } else {
        isTeacherOfCourse.value = false;
      }
    } else {
      isTeacherOfCourse.value = false;
    }
  } catch (err) {
    console.error('Error checking teacher status:', err);
    isTeacherOfCourse.value = false;
  }
};

// Fetch course materials
const fetchCourseMaterials = async () => {
  if (!course.value.id || (!isEnrolled.value && userRole.value === 'student') || !isLoggedIn.value) {
    return;
  }

  materialsLoading.value = true;
  try {
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    const response = await axios.get(`/api/course-materials/list/${course.value.id}`, {
      headers: { Authorization: token }
    });

    if (response.data.success) {
      materials.value = response.data.data;
    }
  } catch (err) {
    console.error('Error fetching course materials:', err);
  } finally {
    materialsLoading.value = false;
  }
};

// Download material
const downloadMaterial = async (material) => {
  try {
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");

    // Request to download and increment count
    await axios.get(`/api/course-materials/download/${material.id}`, {}, {
      headers: { Authorization: token }
    });

    // Trigger file download
    window.open(`/uploads/${material.filePath}`, '_blank');
  } catch (err) {
    console.error('Error downloading material:', err);
    alert('下载失败: ' + (err.response?.data?.message || err.message));
  }
};

// Delete material (for teachers)
const deleteMaterial = async (materialId) => {
  if (!confirm('确定要删除这个资料吗？')) return;

  try {
    const token = document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
    await axios.delete(`/api/course-materials/${materialId}`, {
      headers: { Authorization: token }
    });

    // Refresh materials list
    await fetchCourseMaterials();
    alert('删除成功');
  } catch (err) {
    console.error('Error deleting material:', err);
    alert('删除失败: ' + (err.response?.data?.message || err.message));
  }
};

// Extend the onMounted function to include these new functions
onMounted(() => {
  fetchCourse();
  checkAuthStatus();

  // After fetching course and checking auth status
  const loadData = async () => {
    if (course.value.id) {
      await checkIfTeacherOfCourse();
      await fetchCourseMaterials();
    }
  };

  // Watch for changes in isLoggedIn and isEnrolled
  watch([() => isLoggedIn.value, () => isEnrolled.value, () => course.value.id],
      ([newIsLoggedIn, newIsEnrolled, newCourseId]) => {
        if (newCourseId && (newIsLoggedIn && (newIsEnrolled || userRole.value !== 'student'))) {
          fetchCourseMaterials();
        }
      }
  );

  setTimeout(loadData, 500); // Add a small delay to ensure course.value is populated
});

const tabs = ref([
  { id: 'materials', name: '课程资料' },
  { id: 'exercises', name: '课程练习' },
  { id: 'outline', name: '课程大纲' },
  // Add more tabs as needed
]);

const activeTab = ref('materials');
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

    const res = await axios.get('/api/users/role', {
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
    const response = await axios.get(`/api/books/detail/${bookId}`, {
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
    const res = await axios.get(`/api/enrollments/student/status/${courseId}`, {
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
    const res = await axios.get(`/api/enrollments/student/fav/status/${courseId}`, {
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
    await axios.post(`/api/enrollments/enroll/${course.value.id}`, {}, {
      headers: { Authorization: token }
    });
    isEnrolled.value = true;
    course.value.enrolledCount++;
    alert('选课成功！如需其他课程操作，请移步课程中心！');
  } catch (err) {
    alert('选课失败: ' + (err.response?.data?.message || err.message));
  }
};

// Toggle favorite status function
const toggleFavorite = async () => {
  try {
    const token = document.cookie.split('; ').find(row => row.startsWith('token=')).split('=')[1];
    if (isFavorite.value) {
      await axios.delete(`/api/enrollments/student/fav/${course.value.id}`, {
        headers: { Authorization: token }
      });
      isFavorite.value = false;
      course.value.favoriteCount--;
    } else {
      await axios.post(`/api/enrollments/student/fav/add/${course.value.id}`, {}, {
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

    const response = await axios.get(`/api/courses/detail/${courseCode}`);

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
        imageUrl: courseData.imageUrl ? `/uploads/${courseData.imageUrl}` : 'https://http.cat/404',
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