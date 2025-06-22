<template>
  <div class="p-6">
    <div class="flex justify-between items-center mb-6">
      <h1 class="text-2xl font-bold">图书类别管理</h1>
      <button @click="openAddModal" class="px-4 py-2 bg-green-500 hover:bg-green-700 text-white font-bold rounded">
        添加类别
      </button>
    </div>
    
    <!-- 修改后的类别列表表格 -->
    <div class="bg-white rounded-lg shadow overflow-hidden mx-auto w-3/4">
      <table class="w-full divide-y divide-gray-200">
        <thead class="bg-gray-50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">类别名称</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
          </tr>
        </thead>
        <tbody class="bg-white divide-y divide-gray-200">
          <tr v-for="category in categories" :key="category.id">
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ category.id }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ category.name }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
              <button @click="editCategory(category)" class="text-indigo-600 hover:text-indigo-900 mr-4">编辑</button>
              <button @click="deleteCategory(category.id)" class="text-red-600 hover:text-red-900">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 添加/编辑类别模态框 -->
    <div v-if="showModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 flex items-center justify-center">
      <div class="bg-white rounded-lg p-6 w-96">
        <h2 class="text-xl font-semibold mb-4">{{ isEditing ? '编辑类别' : '添加类别' }}</h2>
        <form @submit.prevent="submitForm">
          <div class="mb-4">
            <label class="block text-gray-700 text-sm font-bold mb-2" for="name">类别名称</label>
            <input v-model="formData.name" id="name" type="text" class="shadow appearance-none border rounded w-full py-2 px-3 text-gray-700 leading-tight focus:outline-none focus:shadow-outline" required>
          </div>
          <div class="flex justify-end">
            <button type="button" @click="closeModal" class="bg-gray-500 hover:bg-gray-700 text-white font-bold py-2 px-4 rounded mr-2">取消</button>
            <button type="submit" class="bg-blue-500 hover:bg-blue-700 text-white font-bold py-2 px-4 rounded">保存</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const categories = ref([])
const showModal = ref(false)
const isEditing = ref(false)
const formData = ref({
  id: null,
  name: ''
})

// 获取类别列表
const fetchCategories = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/category')
    categories.value = response.data.data
  } catch (error) {
    console.error('获取类别列表失败:', error)
  }
}

// 打开添加模态框
const openAddModal = () => {
  isEditing.value = false
  formData.value = { id: null, name: '' }
  showModal.value = true
}

// 打开编辑模态框
const editCategory = (category) => {
  isEditing.value = true
  formData.value = { ...category }
  showModal.value = true
}

// 关闭模态框
const closeModal = () => {
  showModal.value = false
}

// 提交表单
const submitForm = async () => {
  try {
    if (isEditing.value) {
      await axios.put('http://localhost:8080/api/category', formData.value)
    } else {
      await axios.post('http://localhost:8080/api/category', formData.value)
    }
    await fetchCategories()
    closeModal()
  } catch (error) {
    console.error('保存类别失败:', error)
  }
}

// 删除类别
const deleteCategory = async (id) => {
  if (confirm('确定要删除这个类别吗？')) {
    try {
      await axios.delete(`http://localhost:8080/api/category/${id}`)
      await fetchCategories()
    } catch (error) {
      console.error('删除类别失败:', error)
    }
  }
}

onMounted(() => {
  fetchCategories()
})
</script>