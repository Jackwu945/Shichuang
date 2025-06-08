<script setup>
  import { ref, onMounted } from 'vue';
  import axios from 'axios';

  const userInfo = ref({
    id: null,
    username: '',
    name: '',
    email: '',
    phone: '',
    role: '',
    department: '',
    createdTime: '',
    identityCard: ''
  });

  // Create a copy of userInfo for editing to preserve original data
  const editingInfo = ref({});

  const isEditing = ref(false);
  const isLoading = ref(true);
  const error = ref('');
  const success = ref('');

  // Get token from cookies
  const getCookie = (name) => {
    const value = `; ${document.cookie}`;
    const parts = value.split(`; ${name}=`);
    if (parts.length === 2) return parts.pop().split(';').shift();
  };

  const fetchUserInfo = async () => {
    isLoading.value = true;
    error.value = '';
    try {
      const token = getCookie('token');
      const response = await axios.get('http://localhost:8080/api/users/my', {
        headers: {
          Authorization: token
        }
      });
      if (response.data.success) {
        userInfo.value = response.data.data;
      } else {
        error.value = response.data.message || '获取个人信息失败';
      }
    } catch (err) {
      error.value = '获取个人信息失败，请稍后再试';
      console.error('Failed to fetch user profile:', err);
    } finally {
      isLoading.value = false;
    }
  };

  const startEditing = () => {
    // Make a deep copy of the user data to edit
    editingInfo.value = JSON.parse(JSON.stringify(userInfo.value));
    isEditing.value = true;
  };

  const updateProfile = async () => {
    error.value = '';
    success.value = '';
    try {
      const token = getCookie('token');
      const response = await axios.post('http://localhost:8080/api/users/update', editingInfo.value, {
        headers: {
          Authorization: token
        }
      });
      if (response.data.success) {
        success.value = '个人信息更新成功';
        isEditing.value = false;
        await fetchUserInfo();
      } else {
        error.value = response.data.message || '更新个人信息失败';
      }
    } catch (err) {
      error.value = '更新个人信息失败，请稍后再试';
      console.error('Failed to update user profile:', err);
    }
  };

  const cancelEdit = () => {
    isEditing.value = false;
  };

  onMounted(() => {
    fetchUserInfo();
  });
  </script>

  <template>
    <div class="p-6 max-w-4xl mx-auto">
      <div class="bg-white rounded-lg shadow-md">
        <!-- Header section -->
        <div class="bg-gray-50 px-6 py-4 rounded-t-lg border-b border-gray-200">
          <h1 class="text-2xl font-bold text-gray-800">个人信息</h1>
        </div>

        <!-- Loading state -->
        <div v-if="isLoading" class="p-8 flex justify-center">
          <div class="animate-spin rounded-full h-12 w-12 border-t-2 border-b-2 border-blue-500"></div>
        </div>

        <!-- Error message -->
        <div v-if="error" class="mx-6 my-4 p-3 bg-red-100 text-red-700 rounded-md">
          {{ error }}
        </div>

        <!-- Success message -->
        <div v-if="success" class="mx-6 my-4 p-3 bg-green-100 text-green-700 rounded-md">
          {{ success }}
        </div>

        <!-- User info form -->
        <div v-if="!isLoading" class="p-6">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <!-- Username field (editable) -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
              <input
                v-if="isEditing"
                v-model="editingInfo.username"
                type="text"
                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <div v-else class="px-3 py-2 bg-gray-50 rounded-md text-gray-700 border border-gray-200">
                {{ userInfo.username }}
              </div>
            </div>

            <!-- Role field (read-only) -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">角色</label>
              <div class="px-3 py-2 bg-gray-100 rounded-md text-gray-700">
                {{ userInfo.role }}
              </div>
            </div>

            <!-- Identity Card (read-only) -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">工号</label>
              <div class="px-3 py-2 bg-gray-100 rounded-md text-gray-700">
                {{ userInfo.identityCard || '未设置' }}
              </div>
            </div>

            <!-- Email field (editable) -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">邮箱</label>
              <input
                v-if="isEditing"
                v-model="editingInfo.email"
                type="email"
                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <div v-else class="px-3 py-2 bg-gray-50 rounded-md text-gray-700 border border-gray-200">
                {{ userInfo.email || '未设置' }}
              </div>
            </div>

            <!-- Phone field (editable) -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">电话</label>
              <input
                v-if="isEditing"
                v-model="editingInfo.phone"
                type="text"
                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <div v-else class="px-3 py-2 bg-gray-50 rounded-md text-gray-700 border border-gray-200">
                {{ userInfo.phone || '未设置' }}
              </div>
            </div>

            <!-- Department field (read-only) -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">部门/院系</label>
              <div class="px-3 py-2 bg-gray-100 rounded-md text-gray-700">
                {{ userInfo.department || '未设置' }}
              </div>
            </div>

            <!-- Created time field (read-only) -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">注册时间</label>
              <div class="px-3 py-2 bg-gray-100 rounded-md text-gray-700">
                {{ userInfo.createdTime || '未设置' }}
              </div>
            </div>
          </div>

          <!-- Action buttons -->
          <div class="mt-8 flex justify-end space-x-3">
            <button
              v-if="!isEditing"
              @click="startEditing"
              class="px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition-colors"
            >
              编辑信息
            </button>
            <template v-else>
              <button
                @click="cancelEdit"
                class="px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 transition-colors"
              >
                取消
              </button>
              <button
                @click="updateProfile"
                class="px-4 py-2 bg-green-500 text-white rounded-md hover:bg-green-600 transition-colors"
              >
                保存
              </button>
            </template>
          </div>
        </div>
      </div>
    </div>
  </template>

  <style scoped>
  /* Additional custom styles can be added here if needed */
  </style>