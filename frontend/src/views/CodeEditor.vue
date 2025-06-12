<template>
  <div class="home-container">
    <!-- 顶部工具栏 -->
    <el-header class="header">
      <div class="header-content">
        <h1>代码实训</h1>
        <div class="header-actions">
          <el-select v-model="selectedLanguage" placeholder="选择编程语言" style="width: 150px">
            <el-option label="Python" value="python" />
            <el-option label="C++" value="cpp" />
            <el-option label="Java" value="java" />
          </el-select>
          <el-button type="primary" @click="runCode" :loading="isRunning">
            <el-icon>
              <VideoPlay />
            </el-icon>
            开始调试
          </el-button>
        </div>
      </div>
    </el-header>

    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 左侧题目列表 -->
      <div class="left-panel">
        <el-card class="problem-list-card">
          <template #header>
            <div class="card-header">
              <span>题目列表</span>
            </div>
          </template>
          <div class="problem-list">
            <div v-if="loading" style="text-align: center; padding: 20px;">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span style="margin-left: 8px;">加载题目中...</span>
            </div>
            <div v-else-if="problems.length === 0" style="text-align: center; padding: 20px; color: #999;">
              暂无题目
            </div>
            <div v-else v-for="problem in problems" :key="problem.id" class="problem-item"
              :class="{ active: selectedProblem?.id === problem.id }" @click="selectProblem(problem)">
              <div class="problem-title">{{ problem.title }}</div>
              <div class="problem-difficulty" :class="problem.difficulty.toLowerCase()">
                {{ problem.difficulty }}
              </div>
            </div>
          </div>
        </el-card>

        <!-- 题目详情 -->
        <el-card v-if="selectedProblem" class="problem-detail-card">
          <template #header>
            <div class="card-header">
              <span>{{ selectedProblem.title }}</span>
            </div>
          </template>
          <div class="problem-detail">
            <div class="problem-description">
              <h4>问题描述：</h4>
              <p>{{ selectedProblem.description }}</p>
            </div>
            <div class="problem-examples">
              <h4>示例：</h4>
              <div v-for="(example, index) in selectedProblem.examples" :key="index" class="example">
                <div><strong>输入：</strong>{{ example.input }}</div>
                <div><strong>输出：</strong>{{ example.output }}</div>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 右侧代码编辑器 -->
      <div class="right-panel">
        <el-card class="editor-card">
          <template #header>
            <div class="card-header">
              <span>代码编辑器 - {{ selectedLanguage.toUpperCase() }}</span>
            </div>
          </template>
          <div class="editor-container">
            <div ref="editorContainer" class="monaco-editor"></div>
          </div>
        </el-card>

        <!-- 运行结果 -->
        <el-card class="result-card">
          <template #header>
            <div class="card-header">
              <span>运行结果</span>
              <el-button v-if="executionResult" @click="clearResult" size="small" type="danger">清除</el-button>
            </div>
          </template>
          <div class="result-container">
            <div v-if="!executionResult" class="no-result">
              点击"开始调试"运行代码
            </div>
            <div v-else class="result-content">
              <div class="result-status" :class="executionResult.status">
                <el-icon v-if="executionResult.status === 'success'">
                  <SuccessFilled />
                </el-icon>
                <el-icon v-else>
                  <CircleCloseFilled />
                </el-icon>
                {{ executionResult.status === 'success' ? '运行成功' : '运行失败' }}
              </div>
              <div class="result-output">
                <h4>输出：</h4>
                <pre>{{ executionResult.output }}</pre>
              </div>
              <div v-if="executionResult.error" class="result-error">
                <h4>错误：</h4>
                <pre>{{ executionResult.error }}</pre>
              </div>
              <div class="result-time">
                执行时间：{{ executionResult.executionTime }}ms
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as monaco from 'monaco-editor'
import { VideoPlay, SuccessFilled, CircleCloseFilled, Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { executeCode, getProblems } from '../api/code'

// 响应式数据
const selectedLanguage = ref('python')
const selectedProblem = ref(null)
const isRunning = ref(false)
const executionResult = ref(null)
const editorContainer = ref(null)
const problems = ref([]) // 改为空数组，从数据库获取
const loading = ref(false)
let editor = null

// 默认代码模板
const codeTemplates = {
  python: `# Hello World 示例
def main():
    print("Hello, World!")
    return "Hello, World!"

if __name__ == "__main__":
    result = main()
    print(f"运行结果: {result}")`,
  cpp: `#include <iostream>
using namespace std;

int main() {
    cout << "Hello, World!" << endl;
    return 0;
}`,
  java: `public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
    }
}`
}

// 加载题目列表
const loadProblems = async () => {
  loading.value = true
  try {
    const result = await getProblems()
    problems.value = result.data.map(problem => {
      try {
        // Safely parse examples with error handling
        const examples = problem.examples ? JSON.parse(problem.examples) : []
        return { ...problem, examples }
      } catch (error) {
        console.error(`Failed to parse examples for problem ${problem.id}:`, error)
        return { ...problem, examples: [] }
      }
    })

    // Default select first problem
    if (problems.value.length > 0) {
      selectedProblem.value = problems.value[0]
    }
  } catch (error) {
    ElMessage.error('加载题目失败：' + error.message)
  } finally {
    loading.value = false
  }
}
// 选择题目
const selectProblem = (problem) => {
  selectedProblem.value = problem
  executionResult.value = null
}

// 运行代码
const runCode = async () => {
  if (!editor) {
    ElMessage.error('编辑器未初始化')
    return
  }

  const code = editor.getValue()
  if (!code.trim()) {
    ElMessage.warning('请先编写代码')
    return
  }

  isRunning.value = true
  try {
    const result = await executeCode({
      code,
      language: selectedLanguage.value,
      problemId: selectedProblem.value?.id
    })
  
    executionResult.value = result.data
    if (result.data.status === 'success') {
      ElMessage.success('代码执行成功')
    } else {
      ElMessage.error('代码执行失败')
    }
  } catch (error) {
    ElMessage.error('执行请求失败：' + error.message)
    executionResult.value = {
      status: 'error',
      error: error.message,
      output: '',
      executionTime: 0
    }
  } finally {
    isRunning.value = false
  }
}

// 清除结果
const clearResult = () => {
  executionResult.value = null
}

// 初始化Monaco编辑器
const initEditor = () => {
  if (!editorContainer.value) return

  editor = monaco.editor.create(editorContainer.value, {
    value: codeTemplates[selectedLanguage.value],
    language: selectedLanguage.value === 'cpp' ? 'cpp' : selectedLanguage.value,
    theme: 'vs-dark',
    fontSize: 14,
    automaticLayout: true,
    scrollBeyondLastLine: false,
    minimap: { enabled: false },
    wordWrap: 'on',
    lineNumbers: 'on',
    folding: true,
    selectOnLineNumbers: true,
    roundedSelection: false,
    readOnly: false,
    cursorStyle: 'line',
    matchBrackets: 'always'
  })

  // 强制刷新编辑器布局
  setTimeout(() => {
    if (editor) {
      editor.layout()
    }
  }, 100)
}

// 监听语言变化
watch(selectedLanguage, (newLang) => {
  if (editor) {
    const model = editor.getModel()
    monaco.editor.setModelLanguage(model, newLang === 'cpp' ? 'cpp' : newLang)
    editor.setValue(codeTemplates[newLang])
  }
})

// 生命周期
onMounted(async () => {
  // 加载题目列表
  await loadProblems()

  // 延迟初始化编辑器，确保DOM已渲染
  setTimeout(() => {
    initEditor()
  }, 200)

  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    if (editor) {
      editor.layout()
    }
  })
})

onUnmounted(() => {
  // 清理事件监听器
  window.removeEventListener('resize', () => {
    if (editor) {
      editor.layout()
    }
  })

  // 销毁编辑器
  if (editor) {
    editor.dispose()
  }
})
</script>

<style scoped>
.home-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 20px;
  height: 60px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.header-content h1 {
  margin: 0;
  color: #409eff;
  font-size: 24px;
}

.header-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.main-content {
  flex: 1;
  display: flex;
  height: calc(100vh - 60px);
}

.left-panel {
  width: 350px;
  border-right: 1px solid #e4e7ed;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow-y: auto;
}

.right-panel {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-width: 0;
}

.problem-list-card {
  flex-shrink: 0;
}

.problem-detail-card {
  flex: 1;
  overflow-y: auto;
}

.editor-card {
  flex: 2;
  min-height: 500px;
}

.result-card {
  flex: 1;
  min-height: 250px;
  max-height: 400px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.problem-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.problem-item {
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.problem-item:hover {
  border-color: #409eff;
  background: #f0f9ff;
}

.problem-item.active {
  border-color: #409eff;
  background: #409eff;
  color: white;
}

.problem-title {
  font-weight: 500;
  font-size: 16px;
}

.problem-difficulty {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.problem-difficulty.easy {
  background: #67c23a;
  color: white;
}

.problem-difficulty.medium {
  background: #e6a23c;
  color: white;
}

.problem-difficulty.hard {
  background: #f56c6c;
  color: white;
}

.problem-item.active .problem-difficulty {
  background: rgba(255, 255, 255, 0.2);
}

.problem-detail {
  line-height: 1.6;
}

.problem-description h4,
.problem-examples h4 {
  margin: 0 0 10px 0;
  color: #409eff;
}

.example {
  background: #f8f9fa;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 10px;
  font-family: 'Courier New', monospace;
}

.editor-container {
  height: 100%;
  min-height: 500px;
}

.monaco-editor {
  height: 100%;
  min-height: 500px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
}

.result-container {
  height: 100%;
  overflow-y: auto;
}

.no-result {
  color: #909399;
  text-align: center;
  padding: 40px;
  font-style: italic;
}

.result-content {
  padding: 10px 0;
}

.result-status {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 15px;
  font-weight: 500;
}

.result-status.success {
  color: #67c23a;
}

.result-status.error {
  color: #f56c6c;
}

.result-output h4,
.result-error h4 {
  margin: 0 0 8px 0;
  color: #606266;
}

.result-output pre,
.result-error pre {
  background: #f8f9fa;
  padding: 10px;
  border-radius: 4px;
  margin: 0;
  white-space: pre-wrap;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.4;
}

.result-error pre {
  background: #fef0f0;
  color: #f56c6c;
}

.result-time {
  margin-top: 10px;
  color: #909399;
  font-size: 12px;
}
</style>