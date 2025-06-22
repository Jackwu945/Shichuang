<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';

const submissions = ref([]);
const loading = ref(true);
const error = ref(null);

onMounted(async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/code/admin/getSubmissions');
    submissions.value = response.data.data;
    loading.value = false;
  } catch (err) {
    console.error('Failed to fetch submissions:', err);
    error.value = err.message || 'Failed to load submissions';
    loading.value = false;
  }
});

// Format the submission date
const formatDate = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleString();
};
</script>

<template>
  <div class="code-insight-container">
    <h1>学生代码提交记录</h1>

    <div v-if="loading" class="loading">
      加载中...
    </div>

    <div v-else-if="error" class="error-message">
      {{ error }}
    </div>

    <div v-else>
      <table class="submissions-table">
        <thead>
          <tr>
            <th>学生姓名</th>
            <th>问题ID</th>
            <th>语言</th>
            <th>状态</th>
            <th>提交时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(submission, index) in submissions" :key="index">
            <td>{{ submission.username || '李华' }}</td>
            <td>{{ submission.problemId }}</td>
            <td>{{ submission.language }}</td>
            <td :class="submission.status === 'SUCCESS' ? 'success' : 'error'">
              {{ submission.status }}
            </td>
            <td>{{ formatDate(submission.createTime) }}</td>
            <td>
              <button @click="showDetails(submission)" class="view-btn">查看详情</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-if="submissions && submissions.length === 0" class="no-data">
        暂无提交记录
      </div>
    </div>
  </div>
</template>

<style scoped>
.code-insight-container {
  padding: 20px;
}

.loading, .error-message, .no-data {
  text-align: center;
  margin: 20px 0;
  padding: 10px;
}

.error-message {
  color: #f56c6c;
  background-color: #fef0f0;
  border-radius: 4px;
}

.submissions-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
}

.submissions-table th,
.submissions-table td {
  border: 1px solid #dcdfe6;
  padding: 12px;
  text-align: center;
}

.submissions-table th {
  background-color: #f5f7fa;
}

.submissions-table tr:hover {
  background-color: #f5f7fa;
}

.success {
  color: #67c23a;
}

.error {
  color: #f56c6c;
}

.view-btn {
  padding: 6px 12px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.view-btn:hover {
  background-color: #66b1ff;
}
</style>