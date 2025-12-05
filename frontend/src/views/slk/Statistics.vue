<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { linkApi } from '../../api/link.js'

const route = useRoute()
const router = useRouter()
const shortCode = route.params.shortCode

// 数据
const linkDetail = ref(null)
const basicStats = ref(null)
const trend7Days = ref([])
const trend30Days = ref([])
const browserStats = ref([])
const osStats = ref([])
const refererStats = ref([])
const loading = ref(true)
const activeTrend = ref('7days')

// 加载所有统计数据
const loadAllStats = async () => {
    loading.value = true
    try {
        const [detail, basic, trend7, trend30, browser, os, referer] = await Promise.all([
            linkApi.getLinkDetail(shortCode),
            linkApi.getBasicStats(shortCode),
            linkApi.get7DaysTrend(shortCode),
            linkApi.get30DaysTrend(shortCode),
            linkApi.getBrowserStats(shortCode),
            linkApi.getOsStats(shortCode),
            linkApi.getRefererStats(shortCode)
        ])

        if (detail.code === 200) linkDetail.value = detail.data
        if (basic.code === 200) basicStats.value = basic.data
        if (trend7.code === 200) trend7Days.value = trend7.data
        if (trend30.code === 200) trend30Days.value = trend30.data
        if (browser.code === 200) browserStats.value = browser.data
        if (os.code === 200) osStats.value = os.data
        if (referer.code === 200) refererStats.value = referer.data
    } catch (error) {
        console.error('加载统计数据失败:', error)
        alert('加载失败')
    } finally {
        loading.value = false
    }
}

const goBack = () => {
    router.push('/')
}

const currentTrend = () => {
    return activeTrend.value === '7days' ? trend7Days.value : trend30Days.value
}

onMounted(() => {
    loadAllStats()
})
</script>

<template>
    <div class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 py-12 px-4">
        <div class="max-w-7xl mx-auto">
            <!-- 返回按钮 -->
            <button
                @click="goBack"
                class="mb-6 px-4 py-2 bg-white rounded-lg shadow hover:shadow-md transition"
            >
                ← 返回首页
            </button>

            <div v-if="loading" class="text-center py-20">
                <p class="text-xl text-gray-600">加载中...</p>
            </div>

            <div v-else>
                <!-- 短链接信息 -->
                <div class="bg-white rounded-lg shadow-lg p-8 mb-6">
                    <h1 class="text-3xl font-bold text-gray-800 mb-4">统计数据</h1>
                    <div v-if="linkDetail" class="space-y-2">
                        <p class="text-lg"><span class="font-semibold">短链接:</span> {{ linkDetail.shortUrl }}</p>
                        <p class="text-sm text-gray-600 break-all"><span class="font-semibold">原始链接:</span> {{ linkDetail.longUrl }}</p>
                        <p v-if="linkDetail.description" class="text-sm text-gray-600">{{ linkDetail.description }}</p>
                    </div>
                </div>

                <!-- 基础统计卡片 -->
                <div v-if="basicStats" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-6 mb-6">
                    <div class="bg-white rounded-lg shadow-lg p-6">
                        <h3 class="text-gray-600 text-sm font-medium mb-2">页面浏览量 (PV)</h3>
                        <p class="text-4xl font-bold text-blue-600">{{ basicStats.pv || 0 }}</p>
                    </div>
                    <div class="bg-white rounded-lg shadow-lg p-6">
                        <h3 class="text-gray-600 text-sm font-medium mb-2">独立访客 (UV)</h3>
                        <p class="text-4xl font-bold text-purple-600">{{ basicStats.uv || 0 }}</p>
                    </div>
                    <div class="bg-white rounded-lg shadow-lg p-6">
                        <h3 class="text-gray-600 text-sm font-medium mb-2">今日访问</h3>
                        <p class="text-4xl font-bold text-green-600">{{ basicStats.todayCount || 0 }}</p>
                    </div>
                    <div class="bg-white rounded-lg shadow-lg p-6">
                        <h3 class="text-gray-600 text-sm font-medium mb-2">本周访问</h3>
                        <p class="text-4xl font-bold text-orange-600">{{ basicStats.weekCount || 0 }}</p>
                    </div>
                    <div class="bg-white rounded-lg shadow-lg p-6">
                        <h3 class="text-gray-600 text-sm font-medium mb-2">本月访问</h3>
                        <p class="text-4xl font-bold text-pink-600">{{ basicStats.monthCount || 0 }}</p>
                    </div>
                </div>

                <!-- 访问趋势 -->
                <div class="bg-white rounded-lg shadow-lg p-8 mb-6">
                    <div class="flex justify-between items-center mb-6">
                        <h2 class="text-2xl font-semibold text-gray-800">访问趋势</h2>
                        <div class="flex gap-2">
                            <button
                                @click="activeTrend = '7days'"
                                :class="activeTrend === '7days' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700'"
                                class="px-4 py-2 rounded-lg"
                            >
                                7天
                            </button>
                            <button
                                @click="activeTrend = '30days'"
                                :class="activeTrend === '30days' ? 'bg-blue-600 text-white' : 'bg-gray-200 text-gray-700'"
                                class="px-4 py-2 rounded-lg"
                            >
                                30天
                            </button>
                        </div>
                    </div>

                    <div class="overflow-x-auto">
                        <div class="flex items-end gap-2 h-64 min-w-max">
                            <div
                                v-for="item in currentTrend()"
                                :key="item.date"
                                class="flex flex-col items-center"
                            >
                                <div
                                    class="w-12 bg-blue-500 rounded-t hover:bg-blue-600 transition"
                                    :style="{ height: (item.count / Math.max(...currentTrend().map(t => t.count || 0), 1) * 200) + 'px' }"
                                    :title="`${item.count || 0} 次访问`"
                                ></div>
                                <p class="text-xs text-gray-600 mt-2 rotate-45 origin-top-left">{{ item.date }}</p>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 浏览器和操作系统统计 -->
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
                    <!-- 浏览器统计 -->
                    <div class="bg-white rounded-lg shadow-lg p-8">
                        <h2 class="text-2xl font-semibold text-gray-800 mb-6">浏览器分布</h2>
                        <div class="space-y-3">
                            <div v-for="item in browserStats" :key="item.name" class="flex items-center">
                                <span class="w-24 text-sm text-gray-700">{{ item.name }}</span>
                                <div class="flex-1 mx-4 bg-gray-200 rounded-full h-6 overflow-hidden">
                                    <div
                                        class="bg-blue-500 h-full flex items-center justify-end px-2"
                                        :style="{ width: item.percentage + '%' }"
                                    >
                                        <span class="text-xs text-white font-medium">{{ item.percentage.toFixed(1) }}%</span>
                                    </div>
                                </div>
                                <span class="w-12 text-sm text-gray-600 text-right">{{ item.count }}</span>
                            </div>
                        </div>
                    </div>

                    <!-- 操作系统统计 -->
                    <div class="bg-white rounded-lg shadow-lg p-8">
                        <h2 class="text-2xl font-semibold text-gray-800 mb-6">操作系统分布</h2>
                        <div class="space-y-3">
                            <div v-for="item in osStats" :key="item.name" class="flex items-center">
                                <span class="w-24 text-sm text-gray-700">{{ item.name }}</span>
                                <div class="flex-1 mx-4 bg-gray-200 rounded-full h-6 overflow-hidden">
                                    <div
                                        class="bg-green-500 h-full flex items-center justify-end px-2"
                                        :style="{ width: item.percentage + '%' }"
                                    >
                                        <span class="text-xs text-white font-medium">{{ item.percentage.toFixed(1) }}%</span>
                                    </div>
                                </div>
                                <span class="w-12 text-sm text-gray-600 text-right">{{ item.count }}</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 来源统计 -->
                <div class="bg-white rounded-lg shadow-lg p-8">
                    <h2 class="text-2xl font-semibold text-gray-800 mb-6">访问来源</h2>
                    <div class="space-y-3">
                        <div v-for="item in refererStats" :key="item.referer" class="flex items-center">
                            <span class="flex-1 text-sm text-gray-700 truncate">{{ item.referer || '直接访问' }}</span>
                            <div class="w-48 mx-4 bg-gray-200 rounded-full h-6 overflow-hidden">
                                <div
                                    class="bg-purple-500 h-full flex items-center justify-end px-2"
                                    :style="{ width: item.percentage + '%' }"
                                >
                                    <span class="text-xs text-white font-medium">{{ item.percentage.toFixed(1) }}%</span>
                                </div>
                            </div>
                            <span class="w-12 text-sm text-gray-600 text-right">{{ item.count }}</span>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* 可以添加额外的样式 */
</style>

