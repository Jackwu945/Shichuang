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
      identityCard: '',
      avatarUrl: ''
    });

    // Create a copy of userInfo for editing to preserve original data
    const editingInfo = ref({});

    const isEditing = ref(false);
    const isLoading = ref(true);
    const error = ref('');
    const success = ref('');
    const avatarFile = ref(null);
    const previewUrl = ref('');
    const fileInputRef = ref(null);
    const showAvatarModal = ref(false);

    // Handle file selection
    const handleFileChange = (event) => {
      const file = event.target.files[0];
      if (file) {
        avatarFile.value = file;
        previewUrl.value = URL.createObjectURL(file);
      }
    };

    // Close avatar modal
    const closeAvatarModal = () => {
      showAvatarModal.value = false;
      avatarFile.value = null;
      previewUrl.value = '';
    };

    // Update avatar (placeholder for now)
    const updateAvatar = async () => {
      if (!avatarFile.value) return;

      try {
        error.value = '';
        success.value = '';
        const token = getCookie('token');

        // Phase 1: Upload the file to the server
        const formData = new FormData();
        formData.append('file', avatarFile.value);

        const uploadResponse = await axios.post('http://localhost:8080/api/files/upload/image', formData, {
          headers: {
            'Authorization': token,
            'Content-Type': 'multipart/form-data'
          }
        });

        if (!uploadResponse.data) {
          error.value = '头像上传失败';
          return;
        }

        // Get the file URL from response
        const fileUrl = uploadResponse.data;

        // Phase 2: Update the user's avatar with the returned URL
        const updateResponse = await axios.post('http://localhost:8080/api/users/avatar', null, {
          headers: { 'Authorization': token },
          params: { 'avatarUrl': fileUrl }
        });

        if (updateResponse.data && updateResponse.data.success) {
          success.value = '头像更新成功';
          await fetchUserInfo();  // Refresh user info to show new avatar
          closeAvatarModal();
        } else {
          error.value = updateResponse.data?.message || '头像更新失败';
          closeAvatarModal()
        }
      } catch (err) {
        error.value = err.message;
        console.error('Failed to update avatar:', err);
        closeAvatarModal()
      }
    };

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
            <!-- Avatar section - top centered -->
            <div class="flex justify-center mb-8">
              <div class="relative">
                <div @click="showAvatarModal = true" class="cursor-pointer group">
                  <img
                      :src="userInfo.avatarUrl ? `http://localhost:8080/uploads/${userInfo.avatarUrl}` : '/images/default-avatar.png'"
                    alt=""
                    class="w-24 h-24 rounded-full object-cover border-2 border-gray-200 transition-all duration-300 group-hover:opacity-80"
                  />
                  <div class="absolute inset-0 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity duration-300 rounded-full">
                    <span class="bg-black bg-opacity-50 text-white text-xs px-2 py-1 rounded">
                      更换头像
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Avatar change modal -->
            <div v-if="showAvatarModal" class="fixed inset-0 flex items-center justify-center z-50" style="background: rgba(0, 0, 0, 0.5);">
              <div class="bg-white rounded-lg p-6 w-96 max-w-full">
                <h3 class="text-lg font-medium mb-4">更换头像</h3>

                <!-- Preview area -->
                <div class="flex justify-center mb-4">
                  <img
                    :src="previewUrl || userInfo.avatarUrl || '/images/default-avatar.png'"
                    alt="Avatar preview"
                    class="w-32 h-32 rounded-full object-cover border-2 border-gray-300"
                  />
                </div>

                <!-- File upload controls -->
                <div class="mb-6">
                  <label class="block mb-2 text-sm font-medium text-gray-700">
                    选择新头像
                  </label>
                  <input
                    type="file"
                    ref="fileInputRef"
                    @change="handleFileChange"
                    accept="image/*"
                    class="block w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:border-0 file:text-sm file:font-semibold file:bg-blue-50 file:text-blue-700 hover:file:bg-blue-100"
                  />
                </div>

                <div class="flex justify-end space-x-3">
                  <button
                    @click="closeAvatarModal"
                    class="px-4 py-2 bg-gray-200 text-gray-800 rounded hover:bg-gray-300"
                  >
                    取消
                  </button>
                  <button
                    @click="updateAvatar"
                    class="px-4 py-2 bg-blue-500 text-white rounded hover:bg-blue-600"
                    :disabled="!avatarFile"
                    :class="{'opacity-50 cursor-not-allowed': !avatarFile}"
                  >
                    上传
                  </button>
                </div>
              </div>
            </div>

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
    /* Make sure file input styling is consistent */
    input[type="file"]::-webkit-file-upload-button {
      cursor: pointer;
    }

    .hidden {
      display: none;
    }
    </style>