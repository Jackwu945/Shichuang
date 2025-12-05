<template>
  <div class="h-screen flex flex-col">
    <!-- 顶部工具栏 -->
    <header class="bg-white border-b border-gray-200 px-5 h-15 flex items-center justify-between">
      <h1 class="text-2xl font-bold text-blue-500 m-0">代码实训</h1>
      <div class="flex items-center gap-4">
        <div class="flex items-center gap-4">
          <!-- 模式选择下拉框 -->
          <div class="relative mode-dropdown">
            <template v-if="showCourseDropdown">
              <select
                  v-model="selectedCourse"
                  class="flex items-center gap-2 bg-white border border-gray-300 rounded px-4 py-2 text-gray-700 hover:bg-gray-50"
              >
                <option v-for="course in courses" :key="course.value" :value="course.value">
                  {{ course.label }}
                </option>
              </select>
            </template>
            <template v-else>
              <div class="flex items-center gap-2 bg-white border border-gray-300 rounded px-4 py-2 text-gray-700">
                课程: {{ courseName }}
              </div>
            </template>
          </div>

          <!-- 语言选择下拉框 -->
          <div class="relative language-dropdown">
            <button
                @click="showLanguageDropdown = !showLanguageDropdown"
                class="flex items-center gap-2 bg-white border border-gray-300 rounded px-4 py-2 text-gray-700 hover:bg-gray-50"
            >
              {{ languages.find(l => l.value === selectedLanguage)?.label }}
              <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
              </svg>
            </button>

            <!-- Dropdown menu -->
            <div v-if="showLanguageDropdown"
                 class="absolute top-full left-0 mt-1 w-full bg-white border border-gray-200 rounded-md shadow-lg z-10">
              <div
                  v-for="lang in languages"
                  :key="lang.value"
                  @click="selectLanguage(lang.value)"
                  class="px-4 py-2 hover:bg-blue-50 cursor-pointer"
                  :class="{'bg-blue-50': selectedLanguage === lang.value}"
              >
                {{ lang.label }}
              </div>
            </div>
          </div>
        </div>
        <button
            @click="runCode"
            :disabled="isRunning"
            class="flex items-center gap-2 bg-blue-600 hover:bg-blue-700 text-white py-2 px-4 rounded transition-colors"
            :class="{'opacity-70 cursor-not-allowed': isRunning}"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM9.555 7.168A1 1 0 008 8v4a1 1 0 001.555.832l3-2a1 1 0 000-1.664l-3-2z" clip-rule="evenodd" />
          </svg>
          {{ isRunning ? '运行中...' : '开始调试' }}
        </button>
      </div>
    </header>

    <!-- 主内容区域 -->
    <div class="flex flex-1 h-full">
      <!-- 左侧题目列表 -->
      <div class="w-87 border-r border-gray-200 p-5 flex flex-col gap-5 overflow-y-auto">
        <!-- 题目列表卡片 -->
        <div class="bg-white rounded-lg shadow-sm border border-gray-200 flex-shrink-0 problem-list">
          <div class="px-4 py-3 border-b border-gray-200">
            <h3 class="text-lg font-medium text-gray-900">题目列表</h3>
          </div>
          <div class="p-4">
            <div v-if="loading" class="text-center py-5">
              <div class="flex items-center justify-center">
                <svg class="animate-spin h-5 w-5 text-blue-500" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
                <span class="ml-2 text-gray-600">加载题目中...</span>
              </div>
            </div>
            <div v-else-if="problems.length === 0" class="text-center py-5 text-gray-400">
              暂无题目
            </div>
            <div v-else class="flex flex-col gap-2">
              <div
                  v-for="problem in problems"
                  :key="problem.id"
                  class="p-4 border border-gray-200 rounded-lg cursor-pointer transition-all duration-300 flex justify-between items-center hover:border-blue-500 hover:bg-blue-50"
                  :class="{
        'border-blue-500 bg-blue-500 text-white': selectedProblem?.id === problem.id,
        'hover:border-blue-500 hover:bg-blue-50': selectedProblem?.id !== problem.id
      }"
                  @click="selectProblem(problem)"
              >
                <div class="font-medium">{{ problem.title }}</div>
                <div
                    v-if="problem.id !== 'free'"
                    class="px-2 py-1 rounded text-xs font-medium"
                    :class="{
          'bg-green-500 text-white': problem.difficulty.toLowerCase() === 'easy' && selectedProblem?.id !== problem.id,
          'bg-yellow-500 text-white': problem.difficulty.toLowerCase() === 'medium' && selectedProblem?.id !== problem.id,
          'bg-red-500 text-white': problem.difficulty.toLowerCase() === 'hard' && selectedProblem?.id !== problem.id,
          'bg-white bg-opacity-30 text-blue-800': selectedProblem?.id === problem.id
        }"
                >
                  {{ problem.difficulty }}
                </div>
              </div>
            </div>
          </div>
        </div>
        <!-- 题目详情卡片 -->
        <div v-if="selectedProblem" class="bg-white rounded-lg shadow-sm border border-gray-200 flex-1 overflow-y-auto">
          <div class="px-4 py-3 border-b border-gray-200">
            <h3 class="text-lg font-medium text-gray-900">{{ selectedProblem.title }}</h3>
          </div>
          <div class="p-4 leading-relaxed">
            <div class="mb-4">
              <h4 class="text-blue-500 font-medium mb-2">问题描述：</h4>
              <p class="text-gray-700">{{ selectedProblem.description }}</p>
            </div>
            <div v-if="selectedProblem.id !== 'free' && selectedProblem.examples && selectedProblem.examples.length > 0">
              <h4 class="text-blue-500 font-medium mb-2">示例：</h4>
              <div
                  v-for="(example, index) in selectedProblem.examples"
                  :key="index"
                  class="bg-gray-50 p-3 rounded mb-3 font-mono text-sm"
              >
                <div class="mb-1"><strong>输入：</strong>{{ example.input }}</div>
                <div><strong>输出：</strong>{{ example.output }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧代码编辑器 -->
      <div class="flex-1 p-5 flex flex-col gap-5 min-w-0">
        <!-- 代码编辑器卡片 -->
        <div class="bg-white rounded-lg shadow-sm border border-gray-200 flex-2 min-h-125 flex flex-col">
          <div class="px-4 py-3 border-b border-gray-200">
            <h3 class="text-lg font-medium text-gray-900">代码编辑器 - {{ selectedLanguage.toUpperCase() }}</h3>
          </div>
          <div class="flex-1 p-4 flex flex-col h-full">
            <div ref="editorContainer" class="h-full w-full border border-gray-200 rounded"></div>
          </div>
        </div>

        <!-- 运行结果卡片 -->
        <div class="bg-white rounded-lg shadow-sm border border-gray-200 flex-1 min-h-62 max-h-100 flex flex-col">
          <div class="px-4 py-3 border-b border-gray-200 flex justify-between items-center">
            <h3 class="text-lg font-medium text-gray-900">运行结果</h3>
            <button
                v-if="executionResult"
                @click="clearResult"
                class="px-3 py-1 text-sm bg-red-500 text-white rounded hover:bg-red-600 transition-colors"
            >
              清除
            </button>
          </div>
          <div class="p-4 flex-1 overflow-y-auto">
            <div v-if="!executionResult" class="text-gray-400 text-center py-10 italic">
              点击"开始调试"运行代码
            </div>
            <div v-else class="py-2">
              <div
                  class="flex items-center gap-2 mb-4 font-medium"
                  :class="{
            'text-green-500': executionResult.status === 'success',
            'text-red-500': executionResult.status === 'error'
          }"
              >
                <svg v-if="executionResult.status === 'success'" xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd" />
                </svg>
                <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd" />
                </svg>
                {{ executionResult.status === 'success' ? '运行成功' : '运行失败' }}
              </div>

              <div class="mb-4">
                <h4 class="text-gray-600 font-medium mb-2">输出：</h4>
                <pre class="bg-gray-50 p-3 rounded text-sm font-mono leading-relaxed whitespace-pre-wrap">{{ executionResult.output }}</pre>
              </div>

              <div v-if="executionResult.error" class="mb-4">
                <h4 class="text-gray-600 font-medium mb-2">错误：</h4>
                <pre class="bg-red-50 text-red-500 p-3 rounded text-sm font-mono leading-relaxed whitespace-pre-wrap">{{ executionResult.error }}</pre>
              </div>

              <div class="text-gray-400 text-xs">
                执行时间：{{ executionResult.executionTime }}ms
              </div>
            </div>
          </div>
        </div>
      </div>
      </div>
    </div>
</template>

<script setup>
import * as monaco from 'monaco-editor'
import { ElMessage } from 'element-plus'
import {executeCode, getProblemsByCourseId, getStudentCourses} from '../api/code'
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'

// 响应式数据
const selectedLanguage = ref('python')
const selectedProblem = ref(null)
const isRunning = ref(false)
const executionResult = ref(null)
const editorContainer = ref(null)
const problems = ref([])
const loading = ref(false)
const courses = ref([{ label: '自由模式', value: 'free' }]) // Default option
// Get the current route
const route = useRoute()
let editor = null
// Modified course selection handling
const showCourseDropdown = ref(true) // Control dropdown visibility
const courseName = ref('自由模式') // For displaying course name when dropdown is hidden

// For dropdown functionality
const showLanguageDropdown = ref(false)

// Check for CourseId parameter in URL
const getInitialCourseId = () => {
  // 支持多种参数名称：courseId, CourseId, courseid
  const courseId = route.query.courseId || route.query.CourseId || route.query.courseid
  console.log('URL query params:', route.query)
  console.log('Initial course ID from URL:', courseId)
  return courseId || 'free'
}
const selectedCourse = ref(getInitialCourseId()) // Default selected value
// Method to select language and hide dropdown
const selectLanguage = (lang) => {
  selectedLanguage.value = lang
  showLanguageDropdown.value = false
  event.stopPropagation() // Add this line
}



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



// 选择题目
const selectProblem = (problem) => {
  selectedProblem.value = problem
  executionResult.value = null
}

// 运行代码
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
    // 构建请求数据
    const requestData = {
      code,
      language: selectedLanguage.value
    }

    // 只在非自由模式下传递 problemId
    if (selectedProblem.value?.id && selectedProblem.value.id !== 'free') {
      requestData.problemId = selectedProblem.value.id
    }

    const result = await executeCode(requestData)

    executionResult.value = result.data
    if (result.data.status === 'success') {
      ElMessage.success('代码执行成功')
    } else {
      ElMessage.error('代码执行失败')
    }
  } catch (error) {
    ElMessage.error('执行请求失败:' + error.message)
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

  setTimeout(() => {
    if (editor) {
      editor.layout()
    }
  }, 100)
}

// 可选的编程语言
const languages = [
  { label: 'Python', value: 'python' },
  { label: 'C++', value: 'cpp' },
  { label: 'Java', value: 'java' }
]

// 监听语言变化
watch(selectedLanguage, (newLang) => {
  if (editor) {
    const model = editor.getModel()
    monaco.editor.setModelLanguage(model, newLang === 'cpp' ? 'cpp' : newLang)
    editor.setValue(codeTemplates[newLang])
  }
})

// Load problems based on selected course
const loadProblemsByCourse = async (courseId) => {
  loading.value = true
  try {
    if (courseId === 'free') {
      // Free mode - show only one task
      problems.value = [{
        id: 'free',
        title: '自由模式',
        description: '在自由模式下，您可以编写任何代码并运行，无需解决特定问题。',
        difficulty: 'Easy',
        examples: []
      }]
      selectedProblem.value = problems.value[0]
    } else {
      // Course mode - fetch problems for the selected course
      console.log('Fetching problems for course ID:', courseId)
      const result = await getProblemsByCourseId(courseId)
      console.log('API response:', result)

      // 后端返回格式：{ code: 200, message: "...", data: [...] }
      if (result && (result.success || result.code === 200) && result.data) {
        // Ensure we're processing the data correctly
        const problemList = Array.isArray(result.data) ? result.data : []
        console.log('Problem list:', problemList)

        problems.value = problemList.map(problem => {
          try {
            // 检查 examples 是否已经是数组（可能已经被解析）
            let examples = []
            if (typeof problem.examples === 'string') {
              examples = JSON.parse(problem.examples)
            } else if (Array.isArray(problem.examples)) {
              examples = problem.examples
            }
            return { ...problem, examples }
          } catch (error) {
            console.error(`Failed to parse examples for problem ${problem.id}:`, error)
            return { ...problem, examples: [] }
          }
        })

        // Select the first problem if available
        if (problems.value.length > 0) {
          selectedProblem.value = problems.value[0]
          console.log('Selected first problem:', selectedProblem.value)
        } else {
          selectedProblem.value = null
          ElMessage.warning('该课程暂无题目，请联系教师添加题目')
        }
      } else {
        problems.value = []
        selectedProblem.value = null
        console.error('Invalid response format:', result)
        ElMessage.warning('该课程暂无题目')
      }
    }
  } catch (error) {
    console.error('Error loading problems:', error)
    ElMessage.error('加载题目失败：' + error.message)
    problems.value = []
    selectedProblem.value = null
  } finally {
    loading.value = false
  }
}

// Watch for course selection changes
watch(selectedCourse, (newCourseId, oldCourseId) => {
  console.log('Course changed from', oldCourseId, 'to', newCourseId)
  loadProblemsByCourse(newCourseId);
});

// 生命周期
onMounted(async () => {
  // Add click handler for dropdown
  document.addEventListener('click', (e) => {
    const dropdown = document.querySelector('.language-dropdown')
    if (dropdown && !dropdown.contains(e.target)) {
      showLanguageDropdown.value = false
    }
  })


  // Fetch student courses
  try {
    const result = await getStudentCourses()
    // Ensure result.data is an array
    if (Array.isArray(result.data)) {
      const fetchedCourses = result.data.map(course => ({
        label: course.courseName,
        value: course.id
      }))
      courses.value = [{ label: '自由模式', value: 'free' }].concat(fetchedCourses)

      // Check if CourseId from URL exists in the fetched courses
      const courseIdFromUrl = route.query.courseId || route.query.CourseId || route.query.courseid
      console.log('Course ID from URL in onMounted:', courseIdFromUrl)

      if (courseIdFromUrl) {
        const matchingCourse = courses.value.find(c => c.value.toString() === courseIdFromUrl.toString())
        console.log('Matching course found:', matchingCourse)

        if (matchingCourse) {
          // Valid course ID found
          selectedCourse.value = matchingCourse.value
          courseName.value = matchingCourse.label
          showCourseDropdown.value = false
        } else {
          // Invalid course ID - default to free mode
          console.warn('No matching course found for ID:', courseIdFromUrl)
          selectedCourse.value = 'free'
          showCourseDropdown.value = true
        }
      }
    } else {
      console.error('Expected an array but got:', typeof result.data, result.data)
    }
  } catch (error) {
    console.error('Failed to load courses:', error)
  }

  // Load problems based on the initially selected course
  console.log('About to load problems for course:', selectedCourse.value)
  await loadProblemsByCourse(selectedCourse.value)
  console.log('Finished loading problems')

  // Initialize editor
  setTimeout(() => {
    initEditor()
  }, 200)

  // Add resize handler
  window.addEventListener('resize', () => {
    if (editor) {
      editor.layout()
    }
  })
})
</script>

<style scoped>
/* 自定义类用于特定的尺寸 */
.w-87 {
  width: 350px;
  max-height: 100%; /* Ensure it doesn't exceed the parent height */
}

.problem-list {
  max-height: 400px; /* Set a maximum height for the problem list */
  overflow-y: auto; /* Enable vertical scrolling */
  padding-right: 8px; /* Add padding for better scroll visibility */
}

.problem-list::-webkit-scrollbar {
  width: 6px; /* Customize scrollbar width */
}

.problem-list::-webkit-scrollbar-thumb {
  background-color: #cbd5e0; /* Customize scrollbar color */
  border-radius: 3px;
}

.problem-list::-webkit-scrollbar-thumb:hover {
  background-color: #a0aec0; /* Darker color on hover */
}

.h-15 {
  height: 60px;
}

.flex-2 {
  flex: 2;
}

.min-h-125 {
  min-height: 500px;
}

.min-h-62 {
  min-height: 250px;
}

.max-h-100 {
  max-height: 400px;
}
.flex {
  display: flex;
}

.items-center {
  align-items: center;
}

.gap-4 {
  gap: 1rem; /* Adjust spacing as needed */
}
</style>