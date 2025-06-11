<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { PlusIcon, AcademicCapIcon, ClockIcon, CheckCircleIcon, XCircleIcon } from '@heroicons/vue/24/outline';

const tickets = ref([]);
const loading = ref(false);
const courses = ref([]);
const showNewTicketForm = ref(false);

// Helper function to get a specific cookie value
const getCookie = (name) => {
  const value = `; ${document.cookie}`;
  const parts = value.split(`; ${name}=`);
  if (parts.length === 2) return parts.pop().split(';').shift();
  return null;
};

// Get user info from cookies
const getUserInfo = () => {
  const token = getCookie('token');
  const userId = getCookie('userId');
  return {
    userId,
    token
  };
};

// Form data
const title = ref('');
const content = ref('');
const selectedCourseId = ref('');
const selectedTeacher = ref('');

// Status display mapping
const statusMap = {
  0: { text: '未解决', class: 'bg-yellow-100 text-yellow-800', icon: ClockIcon },
  1: { text: '已解决', class: 'bg-green-100 text-green-800', icon: CheckCircleIcon },
  2: { text: '无法解决', class: 'bg-red-100 text-red-800', icon: XCircleIcon },
  3: { text: '已关闭', class: 'bg-gray-100 text-gray-800', icon: XCircleIcon }
};

// Format date
const formatDate = (dateString) => {
  if (!dateString) return '未知时间';
  const date = new Date(dateString);
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

const fetchReplies = async (ticketId) => {
  try {
    const userInfo = getUserInfo();

    if (!userInfo.token) {
      return;
    }

    const response = await axios.get(`http://localhost:8080/api/tickets/${ticketId}/replies`, {
      headers: { 'Authorization': userInfo.token }
    });

    if (response.data.success === true) {
      return response.data.data; // Return replies
    } else {
      return [];
    }
  } catch (error) {
    alert('获取回复失败: ' + error.message);
    return [];
  }
};

// Fetch student's tickets and courses
onMounted(async () => {
  await Promise.all([fetchTickets(), fetchCourses()]);
});

const fetchTickets = async () => {
  try {
    loading.value = true;
    const userInfo = getUserInfo();

    if (!userInfo.token || !userInfo.userId) {
      alert('请先登录');
      return;
    }

    const response = await axios.get('http://localhost:8080/api/tickets', {
      headers: { 'Authorization': userInfo.token },
      params: { studentId: userInfo.userId }
    });

    if (response.data.success === true) {
      const ticketsWithReplies = await Promise.all(
          response.data.data.map(async (ticket) => {
            const replies = await fetchReplies(ticket.id);
            return { ...ticket, replies };
          })
      );
      tickets.value = ticketsWithReplies;
    } else {
      alert('获取问题记录失败: ' + response.data.message);
    }
  } catch (error) {
    alert('获取问题记录失败: ' + error.message);
  } finally {
    loading.value = false;
  }
};

const fetchCourses = async () => {
  try {
    const userInfo = getUserInfo();

    if (!userInfo.token) {
      return;
    }

    const response = await axios.get('http://localhost:8080/api/enrollments/student/courses', {
      headers: { 'Authorization': userInfo.token }
    });

    if (response.data.success === true) {
      courses.value = response.data.data;
    } else {
      alert('获取课程列表失败: ' + response.data.message);
    }
  } catch (error) {
    alert('获取课程列表失败: ' + error.message);
  }
};

const handleCourseChange = () => {
  const course = courses.value.find(c => c.id === selectedCourseId.value);
  selectedTeacher.value = course ? course.teacherName : '';
};

const toggleNewTicketForm = () => {
  showNewTicketForm.value = !showNewTicketForm.value;
  if (!showNewTicketForm.value) {
    // Reset form
    title.value = '';
    content.value = '';
    selectedCourseId.value = '';
    selectedTeacher.value = '';
  }
};

const submitTicket = async () => {
  // Validation
  if (!title.value.trim()) {
    alert('请输入标题');
    return;
  }

  if (content.value.length < 10) {
    alert('问题描述至少需要10个字符');
    return;
  }

  if (!selectedCourseId.value) {
    alert('请选择课程');
    return;
  }

  try {
    loading.value = true;
    const userInfo = getUserInfo();

    if (!userInfo.token || !userInfo.userId) {
      alert('请先登录');
      return;
    }

    const response = await axios.post('http://localhost:8080/api/tickets', {
      title: title.value,
      content: content.value,
      courseId: selectedCourseId.value,
      studentId: userInfo.userId
    }, {
      headers: { 'Authorization': userInfo.token }
    });

    if (response.data.code === 0) {
      alert('工单提交成功');
      toggleNewTicketForm();
      await fetchTickets();
    } else {
      alert(response.data.message || '工单提交失败');
    }
  } catch (error) {
    alert('提交失败: ' + error.message);
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <div class="px-4 sm:px-6 lg:px-8 py-8">
    <!-- Header -->
    <div class="sm:flex sm:items-center mb-8">
      <div class="sm:flex-auto">
        <h1 class="text-xl font-semibold text-gray-900">我的问题记录</h1>
        <p class="mt-2 text-sm text-gray-700">查看您所有的问题及解答状态，也可以提交新的问题。</p>
      </div>
      <div class="mt-4 sm:mt-0 sm:ml-16 sm:flex-none">
        <button
          @click="toggleNewTicketForm"
          type="button"
          class="inline-flex items-center rounded-md bg-indigo-600 px-3 py-2 text-sm font-semibold text-white shadow-sm hover:bg-indigo-500 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-600"
        >
          <PlusIcon class="-ml-0.5 mr-1.5 h-5 w-5" aria-hidden="true" />
          提交新问题
        </button>
      </div>
    </div>

    <!-- New Ticket Form -->
    <div v-if="showNewTicketForm" class="bg-white shadow sm:rounded-lg mb-8">
      <div class="px-4 py-5 sm:p-6">
        <h3 class="text-lg font-medium leading-6 text-gray-900">提交新问题</h3>

        <div class="mt-5">
          <div class="mb-4">
            <label for="title" class="block text-sm font-medium text-gray-700">标题</label>
            <input
              type="text"
              id="title"
              v-model="title"
              class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
              placeholder="请输入标题（不超过50字）"
              maxlength="50"
            />
            <p class="mt-1 text-sm text-gray-500">{{ title.length }}/50</p>
          </div>

          <div class="mb-4">
            <label for="content" class="block text-sm font-medium text-gray-700">问题描述</label>
            <textarea
              id="content"
              v-model="content"
              rows="6"
              class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
              placeholder="请详细描述您的问题（至少10个字符）"
              maxlength="500"
            ></textarea>
            <p class="mt-1 text-sm text-gray-500">{{ content.length }}/500</p>
          </div>

          <div class="mb-4">
            <label for="course" class="block text-sm font-medium text-gray-700">选择课程</label>
            <div class="flex items-center space-x-4">
              <select
                id="course"
                v-model="selectedCourseId"
                @change="handleCourseChange"
                class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
              >
                <option value="" disabled selected>请选择课程</option>
                <option v-for="course in courses" :key="course.id" :value="course.id">
                  {{ course.courseName }}
                </option>
              </select>

              <div v-if="selectedTeacher" class="flex items-center px-3 py-1.5 rounded-md bg-green-50 text-green-700">
                <AcademicCapIcon class="h-4 w-4 mr-1" />
                <span class="text-sm">{{ selectedTeacher }}</span>
              </div>
            </div>
          </div>

          <div class="flex justify-end space-x-3">
            <button
              type="button"
              @click="toggleNewTicketForm"
              class="rounded-md border border-gray-300 bg-white py-2 px-4 text-sm font-medium text-gray-700 shadow-sm hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2"
            >
              取消
            </button>
            <button
              type="submit"
              @click="submitTicket"
              :disabled="loading"
              class="inline-flex items-center rounded-md border border-transparent bg-indigo-600 py-2 px-4 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2 disabled:bg-indigo-300"
            >
              {{ loading ? '提交中...' : '提交问题' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Ticket List -->
    <div v-if="loading" class="flex justify-center py-12">
      <div class="inline-block h-8 w-8 animate-spin rounded-full border-4 border-solid border-indigo-500 border-r-transparent"></div>
    </div>

    <div v-else-if="tickets.length === 0" class="bg-white rounded-lg shadow px-5 py-6 sm:px-6">
      <div class="text-center py-12">
        <AcademicCapIcon class="mx-auto h-12 w-12 text-gray-400" />
        <h3 class="mt-2 text-sm font-medium text-gray-900">暂无问题记录</h3>
        <p class="mt-1 text-sm text-gray-500">开始提交您的第一个问题吧</p>
        <div class="mt-6">
          <button
            @click="toggleNewTicketForm"
            type="button"
            class="inline-flex items-center rounded-md bg-indigo-600 px-3 py-2 text-sm font-semibold text-white shadow-sm hover:bg-indigo-500"
          >
            <PlusIcon class="-ml-0.5 mr-1.5 h-5 w-5" aria-hidden="true" />
            提交新问题
          </button>
        </div>
      </div>
    </div>

    <div v-if="tickets.length > 0" class="bg-white shadow overflow-hidden sm:rounded-md">
      <ul role="list" class="divide-y divide-gray-200">
        <li v-for="ticket in tickets" :key="ticket.id" class="px-4 py-4 sm:px-6 hover:bg-gray-50">
          <div class="flex items-center justify-between">
            <div class="flex items-center">
              <div class="flex-shrink-0">
                <div class="h-10 w-10 rounded-full bg-indigo-100 flex items-center justify-center">
                  <component :is="statusMap[ticket.status]?.icon || ClockIcon" class="h-6 w-6 text-indigo-600" />
                </div>
              </div>
              <div class="ml-4">
                <h4 class="text-lg font-medium text-gray-900">{{ ticket.title }}</h4>
                <div class="mt-1 flex items-center">
                <span
                    :class="[
                    'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium',
                    statusMap[ticket.status]?.class || 'bg-gray-100 text-gray-800'
                  ]"
                >
                  {{ statusMap[ticket.status]?.text || '状态未知' }}
                </span>
                  <span class="ml-2 text-sm text-gray-500">课程: {{ ticket.courseName || '未知课程' }}</span>
                </div>
              </div>
            </div>
            <div class="ml-2 flex flex-col text-right">
              <div class="text-sm text-gray-900">
                创建于: {{ formatDate(ticket.createTime) }}
              </div>
              <div v-if="ticket.updateTime && ticket.updateTime !== ticket.createTime" class="text-sm text-gray-500">
                更新: {{ formatDate(ticket.updateTime) }}
              </div>
            </div>
          </div>
          <div class="mt-4">
            <p class="text-sm text-gray-600 line-clamp-2">{{ ticket.content }}</p>
          </div>

          <!-- Replies Section -->
          <div v-if="ticket.replies && ticket.replies.length > 0" class="mt-4 border-t border-gray-200 pt-4">
            <h5 class="text-sm font-medium text-gray-900">教师回复:</h5>
            <ul class="mt-2 space-y-2">
              <li v-for="reply in ticket.replies" :key="reply.id" class="text-sm text-gray-600">
                <div class="flex items-center">
                  <span class="font-medium text-gray-800">{{ reply.teacherName || '未知教师' }}:</span>
                  <span class="ml-2">{{ reply.content }}</span>
                </div>
                <div class="text-xs text-gray-500">{{ formatDate(reply.createTime) }}</div>
              </li>
            </ul>
          </div>
        </li>
      </ul>
    </div>
  </div>
</template>