<script setup>
import { ref, onMounted, computed } from 'vue';
import {
  CheckCircleIcon,
  ClockIcon,
  XCircleIcon,
  AcademicCapIcon,
  ChatBubbleBottomCenterTextIcon
} from '@heroicons/vue/24/outline';
import axios from 'axios';

const tickets = ref([]);
const loading = ref(true);
const selectedTicket = ref(null);
const replyContent = ref('');
const replyLoading = ref(false);
const modalOpen = ref(false);

// Status mapping for visual representation
const statusMap = {
  0: { text: '待处理', class: 'bg-yellow-100 text-yellow-800', icon: ClockIcon },
  1: { text: '已回复', class: 'bg-blue-100 text-blue-800', icon: ChatBubbleBottomCenterTextIcon },
  2: { text: '已解决', class: 'bg-green-100 text-green-800', icon: CheckCircleIcon },
  3: { text: '已关闭', class: 'bg-red-100 text-red-800', icon: XCircleIcon },
};

// Filter options
const statusFilter = ref('');
const courseFilter = ref('');
const courses = ref([]);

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

// Computed filtered tickets
const filteredTickets = computed(() => {
  return tickets.value.filter(ticket => {
    const statusMatch = statusFilter.value === '' || ticket.status === parseInt(statusFilter.value);
    const courseMatch = courseFilter.value === '' || ticket.courseId === parseInt(courseFilter.value);
    return statusMatch && courseMatch;
  });
});

// Fetch all tickets that teacher can access
const fetchTickets = async () => {
  loading.value = true;
  try {
    const userInfo = getUserInfo();
    if (!userInfo.token) {
      console.error('Authentication token not found');
      return;
    }

    const response = await axios.get('http://localhost:8080/api/tickets/teacher', {
      headers: {
        Authorization: userInfo.token
      }
    });
    tickets.value = response.data.data;
  } catch (error) {
    console.error('Failed to fetch tickets:', error);
  } finally {
    loading.value = false;
  }
};

// Fetch courses for filtering
const fetchCourses = async () => {
  try {
    const userInfo = getUserInfo();
    if (!userInfo.token) {
      console.error('Authentication token not found');
      return;
    }

    const response = await axios.get('http://localhost:8080/api/courses/taught', {
      headers: {
        Authorization: userInfo.token
      }
    });
    courses.value = response.data.data;
  } catch (error) {
    console.error('Failed to fetch courses:', error);
  }
};

// View ticket details
const viewTicket = (ticket) => {
  selectedTicket.value = ticket;
  modalOpen.value = true;
};

// Close modal
const closeModal = () => {
  modalOpen.value = false;
  selectedTicket.value = null;
  replyContent.value = '';
};

// Submit reply to ticket
const submitReply = async () => {
  if (!replyContent.value.trim()) {
    return;
  }

  replyLoading.value = true;
  try {
    const userInfo = getUserInfo();
    if (!userInfo.token) {
      console.error('Authentication token not found');
      return;
    }

    const response = await axios.post(`http://localhost:8080/api/tickets/${selectedTicket.value.id}/reply`, {
      content: replyContent.value,
      status: 1 // Set status to replied
    }, {
      headers: {
        Authorization: userInfo.token
      }
    });
    // Update ticket in the list
    if (await response.data.success){
      const index = tickets.value.findIndex(t => t.id === selectedTicket.value.id);
      if (index !== -1) {
        tickets.value[index].status = 1;
        tickets.value[index].updateTime = new Date().toISOString();
      }
      closeModal();
      // Refresh tickets after reply
      fetchTickets();
    }
    else{
      alert("回复失败，请稍后再试");
    }
  } catch (error) {
    console.error('Failed to submit reply:', error);
  } finally {
    replyLoading.value = false;
  }
};

// Mark ticket as resolved
const resolveTicket = async () => {
  try {
    const userInfo = getUserInfo();
    if (!userInfo.token) {
      console.error('Authentication token not found');
      return;
    }

    await axios.patch(`http://localhost:8080/api/tickets/${selectedTicket.value.id}/status`, null, {
      params: { status: '2' }, // Set status to resolved
      headers: {
        Authorization: userInfo.token
      }
    });
    // Update ticket in the list
    const index = tickets.value.findIndex(t => t.id === selectedTicket.value.id);
    if (index !== -1) {
      tickets.value[index].status = 2;
      tickets.value[index].updateTime = new Date().toISOString();
    }
    closeModal();
    // Refresh tickets
    fetchTickets();
  } catch (error) {
    console.error('Failed to resolve ticket:', error);
  }
};

// Close ticket
const closeTicket = async () => {
  try {
    const userInfo = getUserInfo();
    if (!userInfo.token) {
      console.error('Authentication token not found');
      return;
    }

    await axios.patch(`http://localhost:8080/api/tickets/${selectedTicket.value.id}/status`, null, {
      params: { status: '3' }, // Set status to closed
      headers: {
        Authorization: userInfo.token
      }
    });
    // Update ticket in the list
    const index = tickets.value.findIndex(t => t.id === selectedTicket.value.id);
    if (index !== -1) {
      tickets.value[index].status = 3;
      tickets.value[index].updateTime = new Date().toISOString();
    }
    closeModal();
    // Refresh tickets
    fetchTickets();
  } catch (error) {
    console.error('Failed to close ticket:', error);
  }
};

// Format date for display
const formatDate = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleString();
};

onMounted(() => {
  fetchTickets();
  fetchCourses();
});
</script>

              <template>
                <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                  <div class="md:flex md:items-center md:justify-between mb-6">
                    <div class="flex-1 min-w-0">
                      <h2 class="text-2xl font-bold leading-7 text-gray-900 sm:text-3xl sm:truncate">学生问题管理</h2>
                      <p class="mt-1 text-sm text-gray-500">查看并回复学生提交的问题和疑问</p>
                    </div>
                  </div>

                  <!-- Filters -->
                  <div class="bg-white shadow sm:rounded-lg mb-8">
                    <div class="px-4 py-5 sm:p-6">
                      <h3 class="text-lg font-medium leading-6 text-gray-900 mb-4">筛选条件</h3>
                      <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
                        <div>
                          <label for="status-filter" class="block text-sm font-medium text-gray-700">状态</label>
                          <select
                            id="status-filter"
                            v-model="statusFilter"
                            class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                          >
                            <option value="">全部状态</option>
                            <option value="0">待处理</option>
                            <option value="1">已回复</option>
                            <option value="2">已解决</option>
                            <option value="3">已关闭</option>
                          </select>
                        </div>
                        <div>
                          <label for="course-filter" class="block text-sm font-medium text-gray-700">课程</label>
                          <select
                            id="course-filter"
                            v-model="courseFilter"
                            class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                          >
                            <option value="">全部课程</option>
                            <option v-for="course in courses" :key="course.id" :value="course.id">
                              {{ course.courseName }}
                            </option>
                          </select>
                        </div>
                        <div class="flex items-end">
                          <button
                            @click="fetchTickets"
                            type="button"
                            class="inline-flex items-center rounded-md border border-transparent bg-indigo-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2"
                          >
                            刷新列表
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>

                  <!-- Ticket List -->
                  <div v-if="loading" class="flex justify-center py-12">
                    <div class="inline-block h-8 w-8 animate-spin rounded-full border-4 border-solid border-indigo-500 border-r-transparent"></div>
                  </div>

                  <div v-else-if="filteredTickets.length === 0" class="bg-white rounded-lg shadow px-5 py-6 sm:px-6">
                    <div class="text-center py-12">
                      <AcademicCapIcon class="mx-auto h-12 w-12 text-gray-400" />
                      <h3 class="mt-2 text-sm font-medium text-gray-900">暂无问题记录</h3>
                      <p class="mt-1 text-sm text-gray-500">学生尚未提交任何问题</p>
                    </div>
                  </div>

                  <div v-else class="bg-white shadow overflow-hidden sm:rounded-md">
                    <ul role="list" class="divide-y divide-gray-200">
                      <li
                        v-for="ticket in filteredTickets"
                        :key="ticket.id"
                        class="px-4 py-4 sm:px-6 hover:bg-gray-50 cursor-pointer"
                        @click="viewTicket(ticket)"
                      >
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
                                <span class="ml-2 text-sm text-gray-500">
                                  学生: {{ ticket.studentName || '未知学生' }} |
                                  课程: {{ ticket.courseName || '未知课程' }}
                                </span>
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
                        <div class="mt-2">
                          <p class="text-sm text-gray-600 line-clamp-2">{{ ticket.content }}</p>
                        </div>
                      </li>
                    </ul>
                  </div>

                  <!-- Ticket Detail Modal -->
                  <div v-if="modalOpen" class="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity flex items-center justify-center z-50">
                    <div class="bg-white rounded-lg shadow-xl max-w-3xl w-full mx-4 max-h-[90vh] overflow-y-auto">
                      <div class="px-4 py-5 sm:px-6 border-b border-gray-200">
                        <div class="flex justify-between items-center">
                          <h3 class="text-lg leading-6 font-medium text-gray-900">问题详情</h3>
                          <button @click="closeModal" class="text-gray-400 hover:text-gray-500">
                            <span class="sr-only">关闭</span>
                            <XCircleIcon class="h-6 w-6" />
                          </button>
                        </div>
                        <div class="mt-1 flex items-center">
        <span
            :class="[
            'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium',
            statusMap[selectedTicket.status]?.class || 'bg-gray-100 text-gray-800'
          ]"
        >
          {{ statusMap[selectedTicket.status]?.text || '状态未知' }}
        </span>
                          <span class="ml-2 text-sm text-gray-500">
          学生: {{ selectedTicket.studentName || '未知学生' }} |
          课程: {{ selectedTicket.courseName || '未知课程' }}
        </span>
                        </div>
                      </div>

                      <!-- Content section -->
                      <div class="px-4 py-5 sm:p-6">
                        <h4 class="text-lg font-semibold">{{ selectedTicket.title }}</h4>
                        <p class="mt-2 text-sm text-gray-600 whitespace-pre-line">{{ selectedTicket.content }}</p>

                        <!-- Reply section -->
                        <div class="mt-6">
                          <label for="reply" class="block text-sm font-medium text-gray-700">回复内容</label>
                          <textarea
                              id="reply"
                              v-model="replyContent"
                              rows="4"
                              class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-indigo-500 focus:ring-indigo-500 sm:text-sm"
                              placeholder="输入您的回复..."
                              :disabled="selectedTicket.status > 1"
                          ></textarea>
                        </div>
                      </div>

                      <!-- Action buttons -->
                      <div class="px-4 py-3 bg-gray-50 text-right sm:px-6 flex justify-end space-x-3">
                        <button
                            type="button"
                            @click="closeModal"
                            class="inline-flex justify-center rounded-md border border-gray-300 bg-white px-4 py-2 text-sm font-medium text-gray-700 shadow-sm hover:bg-gray-50"
                        >
                          关闭
                        </button>

                        <button
                            v-if="selectedTicket.status <= 1"
                            type="button"
                            @click="submitReply"
                            :disabled="!replyContent.trim() || replyLoading"
                            class="inline-flex justify-center rounded-md border border-transparent bg-blue-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-blue-700 disabled:bg-blue-300"
                        >
                          {{ replyLoading ? '提交中...' : '回复问题' }}
                        </button>

                        <button
                            v-if="selectedTicket.status <= 1"
                            type="button"
                            @click="resolveTicket"
                            class="inline-flex justify-center rounded-md border border-transparent bg-green-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-green-700"
                        >
                          标记为已解决
                        </button>

                        <button
                            v-if="selectedTicket.status < 3"
                            type="button"
                            @click="closeTicket"
                            class="inline-flex justify-center rounded-md border border-transparent bg-red-600 px-4 py-2 text-sm font-medium text-white shadow-sm hover:bg-red-700"
                        >
                          关闭问题
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              </template>