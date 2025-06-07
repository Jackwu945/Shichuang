<template>
  <div
    class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center px-4 sm:px-6 lg:px-8">
    <div class="max-w-md w-full space-y-8 text-center">
      <!-- 404 Number with Animation -->
      <div class="relative">
        <h1 class="text-9xl font-bold text-indigo-600 opacity-20 select-none animate-pulse">
          404
        </h1>
        <div class="absolute inset-0 flex items-center justify-center">
          <div class="text-6xl animate-bounce">🔍</div>
        </div>
      </div>

      <!-- Main Content -->
      <div class="space-y-6">
        <div class="space-y-2">
          <h2 class="text-3xl font-bold text-gray-900">
            页面未找到
          </h2>
          <p class="text-gray-600 text-lg">
            抱歉，您访问的页面不存在或已被移动
          </p>
        </div>

        <!-- Helpful Message -->
        <div class="bg-white rounded-lg shadow-md p-6 space-y-4">
          <p class="text-gray-700">
            可能的原因：
          </p>
          <ul class="text-left text-gray-600 space-y-2 text-sm">
            <li class="flex items-center">
              <span class="w-2 h-2 bg-indigo-400 rounded-full mr-3"></span>
              输入的网址有误
            </li>
            <li class="flex items-center">
              <span class="w-2 h-2 bg-indigo-400 rounded-full mr-3"></span>
              页面已被删除或移动
            </li>
            <li class="flex items-center">
              <span class="w-2 h-2 bg-indigo-400 rounded-full mr-3"></span>
              链接已过期或失效
            </li>
          </ul>
        </div>

        <!-- Navigation Buttons -->
        <div class="flex flex-col sm:flex-row gap-4 justify-center">
          <button @click="goHome"
            class="inline-flex items-center px-6 py-3 border border-transparent text-base font-medium rounded-md text-white bg-indigo-600 hover:bg-indigo-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 transition-colors duration-200">
            <svg class="-ml-1 mr-2 h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6">
              </path>
            </svg>
            返回首页
          </button>

          <button @click="goBack"
            class="inline-flex items-center px-6 py-3 border border-gray-300 text-base font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500 transition-colors duration-200">
            <svg class="-ml-1 mr-2 h-5 w-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18">
              </path>
            </svg>
            返回上页
          </button>
        </div>
      </div>

      <!-- Footer -->
      <div class="pt-8">
        <p class="text-xs text-gray-400">
          如果问题持续存在，请联系管理员
        </p>
      </div>
    </div>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'

export default {
  name: 'NotFound',
  setup() {
    const router = useRouter()

    const goHome = () => {
      router.push('/')
    }

    const goBack = () => {
      // 如果有历史记录就返回，否则去首页
      if (window.history.length > 1) {
        router.go(-1)
      } else {
        router.push('/')
      }
    }

    return {
      goHome,
      goBack
    }
  }
}
</script>

<style scoped>
/* Custom animations */
@keyframes bounce {

  0%,
  20%,
  53%,
  80%,
  100% {
    transform: translate3d(0, 0, 0);
  }

  40%,
  43% {
    transform: translate3d(0, -30px, 0);
  }

  70% {
    transform: translate3d(0, -15px, 0);
  }

  90% {
    transform: translate3d(0, -4px, 0);
  }
}

.animate-bounce {
  animation: bounce 2s infinite;
}

@keyframes pulse {

  0%,
  100% {
    opacity: 0.2;
  }

  50% {
    opacity: 0.1;
  }
}

.animate-pulse {
  animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

/* Hover effects */
.transition-colors {
  transition-property: color, background-color, border-color;
  transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1);
}
</style>