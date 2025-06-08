<script setup>

</script>

<template>
  <div class="welcome-container">
    <div class="text-center">
      <h1 class="text-2xl font-bold mb-4">欢迎来到学生控制面板</h1>
      <p class="mb-4">请从左侧菜单选择您需要管理的内容。</p>
    </div>
    <!-- 可以添加一些数据概览卡片 -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 mt-6">
      <div class="bg-white p-4 rounded-lg shadow">
        <h3 class="font-semibold text-lg">课程与案例</h3>
        <p class="text-gray-600">查看你看过的课程与案例</p>
      </div>
      <div class="bg-white p-4 rounded-lg shadow">
        <h3 class="font-semibold text-lg">公告管理</h3>
        <p class="text-gray-600">查看系统公告</p>
      </div>
      <div class="bg-white p-4 rounded-lg shadow">
        <h3 class="font-semibold text-lg">个人信息</h3>
        <p class="text-gray-600">查看和更新您的个人资料</p>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>