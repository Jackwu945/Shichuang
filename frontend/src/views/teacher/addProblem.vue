<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const problem = ref({
  title: '',
  description: '',
  difficulty: 'Easy',
  examples: [{ input: '', output: '' }],
  constraints: '',
  courseId: null,
  teacherId: null
});

const courses = ref([]);
const currentUser = ref(null);
const loading = ref(false);
const error = ref('');
const success = ref('');
const aiLoading = ref(false);

const generateProblemWithAI = async () => {
  if (!problem.value.title) {
    error.value = '请先输入提示词（题目标题）再生成';
    return;
  }

  aiLoading.value = true;
  error.value = '';
  try {
    const token = getToken();
    const aiRes = await axios.post(
        '/api/ai/generate-question',
        {
          prompt: problem.value.title,
          difficulty: problem.value.difficulty
        },
        {
          headers: {
            'Authorization': token,
            'Content-Type': 'application/json'
          }
        }
    );


    if (aiRes.data && aiRes.data.success) {
      const aiData = JSON.parse(aiRes.data.data); // 因为是 JSON 字符串

      // 自动填充表单字段
      problem.value.title = aiData.title || problem.value.title;
      problem.value.description = aiData.description || '';
      problem.value.constraints = aiData.constraints || '';
      problem.value.examples = problem.value.examples = aiData.testCases.map(tc => ({
        input: typeof tc.input === 'object' ? JSON.stringify(tc.input) : tc.input,
        output: typeof tc.output === 'object' ? JSON.stringify(tc.output) : tc.output
      }));
      success.value = 'AI 生成成功，可继续修改后提交';
    } else {
      error.value = aiRes.data.message || 'AI 生成失败';
    }
  } catch (e) {
    console.error('AI请求失败:', e);
    error.value = e.response?.data?.message || 'AI生成失败';
  } finally {
    aiLoading.value = false;
  }
};
// Add a new example
const addExample = () => {
  problem.value.examples.push({ input: '', output: '' });
};

// Remove an example
const removeExample = (index) => {
  problem.value.examples.splice(index, 1);
};

// Get token from localStorage or cookie
const getToken = () => {
  return localStorage.getItem('token') || document.cookie.replace(/(?:(?:^|.*;\s*)token\s*=\s*([^;]*).*$)|^.*$/, "$1");
};

// Fetch user data and courses
const fetchData = async () => {
  try {
    const token = getToken();

    // Get current user information
    const userResponse = await axios.get('/api/users/info', {
      headers: { 'Authorization': token }
    });

    if (userResponse.data.success) {
      currentUser.value = userResponse.data.data;
      problem.value.teacherId = currentUser.value.id;
    }

    // Get courses taught by this teacher
    const coursesResponse = await axios.get('/api/courses/taught', {
      headers: { 'Authorization': token }
    });

    if (coursesResponse.data.success) {
      courses.value = coursesResponse.data.data || [];
    }
  } catch (err) {
    console.error('Error fetching data:', err);
    error.value = '获取数据失败，请刷新页面重试';
  }
};

// Submit the form
const submitProblem = async () => {
  try {
    loading.value = true;
    error.value = '';
    success.value = '';

    // Validate form
    if (!problem.value.title) {
      error.value = '请输入题目标题';
      loading.value = false;
      return;
    }

    if (!problem.value.description) {
      error.value = '请输入题目描述';
      loading.value = false;
      return;
    }

    if (!problem.value.courseId) {
      error.value = '请选择所属课程';
      loading.value = false;
      return;
    }

    // Format examples as JSON string (确保是字符串)
    const formattedProblem = {
      ...problem.value,
      examples: typeof problem.value.examples === 'string'
        ? problem.value.examples
        : JSON.stringify(problem.value.examples)
    };

    const token = getToken();
    const response = await axios.post('/api/problems', formattedProblem, {
      headers: {
        'Authorization': token,
        'Content-Type': 'application/json'
      }
    });

    if (response.data && response.data.success) {
      success.value = '题目添加成功';
      resetForm();
    } else {
      error.value = response.data.message || '题目添加失败';
    }
  } catch (err) {
    console.error('Error adding problem:', err);
    error.value = err.response?.data?.message || '题目添加失败';
  } finally {
    loading.value = false;
  }
};

// Reset the form
const resetForm = () => {
  problem.value = {
    title: '',
    description: '',
    difficulty: 'Easy',
    examples: [{ input: '', output: '' }],
    constraints: '',
    courseId: null,
    teacherId: currentUser.value?.id || null
  };
};

// Initialize component
onMounted(fetchData);
</script>

<template>
  <div class="add-problem-container">
    <div class="page-header">
      <h1>添加新题目</h1>
    </div>

    <div v-if="error" class="alert alert-danger">{{ error }}</div>
    <div v-if="success" class="alert alert-success">{{ success }}</div>

    <form @submit.prevent="submitProblem" class="problem-form">
      <div class="form-group">
        <label for="title">题目标题 <span class="required">*</span></label>
        <input
            type="text"
            id="title"
            v-model="problem.title"
            class="form-control"
            required
            placeholder="输入题目标题（如果使用AI出题，请在这里输入提示词以及选择难度）"
        />
      </div>

      <div class="form-group">
        <label for="difficulty">难度 <span class="required">*</span></label>
        <select id="difficulty" v-model="problem.difficulty" class="form-control" required>
          <option value="Easy">简单 (Easy)</option>
          <option value="Medium">中等 (Medium)</option>
          <option value="Hard">困难 (Hard)</option>
        </select>
      </div>

      <button
          type="button"
          class="btn btn-primary btn-sm form-group"
          style="margin-top: 10px;"
          @click="generateProblemWithAI"
          :disabled="aiLoading"
      >
        {{ aiLoading ? '生成中...' : '使用AI自动生成题目' }}
      </button>

      <div class="form-group">
        <label for="description">题目描述 <span class="required">*</span></label>
        <textarea
            id="description"
            v-model="problem.description"
            class="form-control"
            rows="6"
            required
            placeholder="输入题目完整描述"
        ></textarea>
      </div>

      <div class="form-group">
        <label>测试用例 <span class="required">*</span></label>
        <div v-for="(example, index) in problem.examples" :key="index" class="example-container">
          <div class="example-header">
            <h4>测试用例 #{{ index + 1 }}</h4>
            <button
                type="button"
                class="btn btn-danger btn-sm"
                @click="removeExample(index)"
                v-if="problem.examples.length > 1"
            >
              删除
            </button>
          </div>

          <div class="example-inputs">
            <div class="form-group">
              <label :for="'input-' + index">输入:</label>
              <textarea
                  :id="'input-' + index"
                  v-model="example.input"
                  class="form-control"
                  rows="3"
                  required
                  placeholder="例如: nums = [2,7,11,15], target = 9"
              ></textarea>
            </div>

            <div class="form-group">
              <label :for="'output-' + index">输出:</label>
              <textarea
                  :id="'output-' + index"
                  v-model="example.output"
                  class="form-control"
                  rows="3"
                  required
                  placeholder="例如: [0,1]"
              ></textarea>
            </div>
          </div>
        </div>

        <button type="button" class="btn btn-primary" @click="addExample">
          添加测试用例
        </button>
      </div>

      <div class="form-group">
        <label for="constraints">约束条件</label>
        <textarea
            id="constraints"
            v-model="problem.constraints"
            class="form-control"
            rows="3"
            placeholder="例如: 2 <= nums.length <= 10^4"
        ></textarea>
      </div>

      <div class="form-group">
        <label for="course">所属课程 <span class="required">*</span></label>
        <select id="course" v-model="problem.courseId" class="form-control" required>
          <option value="" disabled selected>请选择课程</option>
          <option v-for="course in courses" :key="course.id" :value="course.id">
            {{ course.courseName }}
          </option>
        </select>
      </div>

      <div class="form-buttons">
        <button type="submit" class="btn btn-success" :disabled="loading">
          {{ loading ? '添加中...' : '添加题目' }}
        </button>
        <button type="button" class="btn btn-secondary" @click="resetForm">
          重置
        </button>
      </div>
    </form>
  </div>
</template>

<style scoped>
.add-problem-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.form-group {
  margin-bottom: 20px;
}

.required {
  color: red;
}

.example-container {
  border: 1px solid #ddd;
  border-radius: 5px;
  padding: 15px;
  margin-bottom: 15px;
  background-color: #f9f9f9;
}

.example-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.example-header h4 {
  margin: 0;
  font-size: 1.1rem;
}

.example-inputs {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.form-control {
  display: block;
  width: 100%;
  padding: 0.375rem 0.75rem;
  font-size: 1rem;
  line-height: 1.5;
  color: #495057;
  background-color: #fff;
  background-clip: padding-box;
  border: 1px solid #ced4da;
  border-radius: 0.25rem;
  transition: border-color 0.15s ease-in-out, box-shadow 0.15s ease-in-out;
}

.alert {
  padding: 12px 16px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.alert-danger {
  color: #721c24;
  background-color: #f8d7da;
  border-color: #f5c6cb;
}

.alert-success {
  color: #155724;
  background-color: #d4edda;
  border-color: #c3e6cb;
}

.btn {
  display: inline-block;
  font-weight: 400;
  text-align: center;
  white-space: nowrap;
  vertical-align: middle;
  user-select: none;
  border: 1px solid transparent;
  padding: 0.375rem 0.75rem;
  font-size: 1rem;
  line-height: 1.5;
  border-radius: 0.25rem;
  transition: color 0.15s ease-in-out, background-color 0.15s ease-in-out,
    border-color 0.15s ease-in-out, box-shadow 0.15s ease-in-out;
  cursor: pointer;
}

.btn-primary {
  color: #fff;
  background-color: #007bff;
  border-color: #007bff;
}

.btn-success {
  color: #fff;
  background-color: #28a745;
  border-color: #28a745;
}

.btn-danger {
  color: #fff;
  background-color: #dc3545;
  border-color: #dc3545;
}

.btn-secondary {
  color: #fff;
  background-color: #6c757d;
  border-color: #6c757d;
}

.btn-sm {
  padding: 0.25rem 0.5rem;
  font-size: 0.875rem;
  line-height: 1.5;
  border-radius: 0.2rem;
}

.form-buttons {
  display: flex;
  gap: 15px;
  margin-top: 30px;
}

.btn-primary.btn-sm {
  background-color: #17a2b8; /* 蓝绿色 */
  border-color: #17a2b8;
}
</style>