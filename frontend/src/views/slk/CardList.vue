<script setup>
import { ref, onMounted } from 'vue'
import { cardApi } from '../../api/card.js'
import { useRouter } from 'vue-router'

// 导入默认图片
import generalCardImg from '../../assets/images/default/generalCard.png'
// import recruitCardImg from '../assets/images/default/recruitCard.png'
// import activityCardImg from '../assets/images/default/activityCard.png'

const router = useRouter()

// 卡片列表
const cards = ref([])
const loading = ref(false)

// 显示二维码弹窗
const showQRModal = ref(false)
const selectedCard = ref(null)

// 加载卡片列表
const loadCards = async () => {
    loading.value = true
    try {
        const response = await cardApi.getMyCards()
        if (response.code === 200) {
            cards.value = response.data
        } else {
            console.error('加载失败:', response.message)
            alert('加载卡片失败: ' + response.message)
        }
    } catch (error) {
        console.error('加载失败:', error)
        if (error.response?.status === 401) {
            alert('登录已过期，请重新登录')
            router.push('/login')
        } else {
            alert('加载卡片失败，请稍后重试')
        }
    } finally {
        loading.value = false
    }
}

// 删除卡片
const deleteCard = async (shortCode) => {
    if (!confirm('确定要删除这个卡片吗？')) return

    try {
        const response = await cardApi.deleteCard(shortCode)
        if (response.code === 200) {
            alert('删除成功')
            await loadCards()
        }
    } catch (error) {
        alert('删除失败: ' + error.message)
    }
}

// 复制链接
const copyLink = (url) => {
    navigator.clipboard.writeText(url)
    alert('已复制到剪贴板！')
}

// 查看卡片
const viewCard = (url) => {
    window.open(url, '_blank')
}

// 显示二维码
const showQRCode = (card) => {
    selectedCard.value = card
    showQRModal.value = true
}

// 获取二维码 URL
const getQRCodeUrl = (shortCode) => {
    return cardApi.getQRCodeUrl(shortCode)
}

// 下载二维码
const downloadQRCode = () => {
    if (!selectedCard.value) return
    
    const link = document.createElement('a')
    link.href = getQRCodeUrl(selectedCard.value.shortCode)
    link.download = `qrcode_${selectedCard.value.shortCode}.png`
    link.click()
}

// 前往创建页
const goToCreate = () => {
    router.push('/starlink/cards/create')
}

// 返回仪表板
const goToDashboard = () => {
    router.push('/starlink/dashboard')
}

// 前往二维码生成器
const goToQRCode = () => {
    router.push('/starlink/qrcode')
}

// Helper function to get cookie
const getCookie = (name) => {
    const value = `; ${document.cookie}`
    const parts = value.split(`; ${name}=`)
    if (parts.length === 2) return parts.pop().split(';').shift()
    return null
}

// 清除所有 Cookie
const deleteAllCookies = () => {
    document.cookie.split(";").forEach(c => {
        document.cookie = c.replace(/^ +/, "").replace(/=.*/, "=;expires=" + new Date().toUTCString() + ";path=/")
    })
}

// 退出登录
const logout = () => {
    if (confirm('确定要退出登录吗？')) {
        deleteAllCookies()
        router.push('/login')
    }
}

// 获取卡片类型图标
const getCardTypeIcon = (type) => {
    const icons = {
        general: '📋',
        recruit: '🎓',
        activity: '🎉'
    }
    return icons[type] || '📋'
}

// 获取卡片类型名称
const getCardTypeName = (type) => {
    const names = {
        general: '通用卡片',
        recruit: '社团招新',
        activity: '活动推广'
    }
    return names[type] || '通用卡片'
}

// 获取平台图标
const getPlatformIcon = (platform) => {
    const icons = {
        other: '🌐',
        wechat: '💬',
        qq: '🐧',
        xuexitong: '📚'
    }
    return icons[platform] || '🌐'
}

// 默认图片映射
const defaultImages = {
    general: generalCardImg,
}

// 获取卡片封面图片路径
const getCardCoverImage = (card) => {
    // 如果没有封面图片或使用默认图片
    if (!card.coverImage || card.coverImage.startsWith('/images/default/')) {
        return defaultImages[card.cardType] || defaultImages.general
    }

    // 如果是完整的 URL（http 或 https），直接返回
    if (card.coverImage.startsWith('http://') || card.coverImage.startsWith('https://')) {
        return card.coverImage
    }

    // 如果是相对路径，添加 API 基础路径
    return card.coverImage.startsWith('/') ? card.coverImage : `/${card.coverImage}`
}

onMounted(() => {
    loadCards()
})
</script>

<template>
    <div class="min-h-screen bg-gradient-to-br from-blue-50 to-purple-50 py-12 px-4">
        <div class="max-w-7xl mx-auto">
            <!-- 导航栏 -->
            <div class="flex justify-between items-center mb-8">
                <div class="flex items-center gap-4">
                    <button
                        @click="goToDashboard"
                        class="text-gray-600 hover:text-gray-800 font-medium"
                    >
                        ← 返回仪表板
                    </button>
                    <button
                        @click="goToQRCode"
                        class="px-4 py-2 bg-green-100 text-green-700 rounded-lg hover:bg-green-200 transition text-sm font-medium"
                    >
                        📱 二维码生成
                    </button>
                </div>
                <button
                    @click="logout"
                    class="px-4 py-2 bg-gray-600 hover:bg-gray-700 text-white rounded-lg text-sm"
                >
                    退出登录
                </button>
            </div>

            <!-- 头部 -->
            <div class="flex justify-between items-center mb-8">
                <div>
                    <h1 class="text-4xl font-bold text-gray-800 mb-2">🎴 我的卡片</h1>
                    <p class="text-gray-600">管理您的所有卡片链接</p>
                </div>
                <button
                    @click="goToCreate"
                    class="px-6 py-3 bg-gradient-to-r from-purple-600 to-pink-600 text-white font-semibold rounded-xl hover:from-purple-700 hover:to-pink-700 transition shadow-lg"
                >
                    ➕ 创建新卡片
                </button>
            </div>

            <!-- 加载状态 -->
            <div v-if="loading" class="text-center py-12">
                <div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-purple-600"></div>
                <p class="text-gray-600 mt-4">加载中...</p>
            </div>

            <!-- 空状态 -->
            <div v-else-if="cards.length === 0" class="text-center py-20">
                <div class="text-6xl mb-4">📭</div>
                <h3 class="text-2xl font-bold text-gray-800 mb-2">还没有卡片</h3>
                <p class="text-gray-600 mb-6">创建您的第一个卡片链接吧！</p>
                <button
                    @click="goToCreate"
                    class="px-8 py-3 bg-purple-600 text-white font-semibold rounded-xl hover:bg-purple-700 transition"
                >
                    立即创建
                </button>
            </div>

            <!-- 卡片列表 -->
            <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                <div
                    v-for="card in cards"
                    :key="card.id"
                    class="bg-white rounded-2xl shadow-lg overflow-hidden hover:shadow-2xl transition transform hover:-translate-y-1"
                >
                    <!-- 卡片封面 -->
                    <div class="relative h-48 bg-gradient-to-br from-purple-400 to-pink-400">
                        <img
                            :src="getCardCoverImage(card)"
                            :alt="card.title"
                            class="w-full h-full object-cover"
                            @error="(e) => e.target.src = defaultImages.general"
                        />
                        <div class="absolute top-3 right-3 flex gap-2">
                            <span class="px-3 py-1 bg-white bg-opacity-90 text-sm font-medium rounded-full">
                                {{ getCardTypeIcon(card.cardType) }} {{ getCardTypeName(card.cardType) }}
                            </span>
                        </div>
                        <div class="absolute bottom-3 left-3">
                            <span class="px-3 py-1 bg-black bg-opacity-60 text-white text-sm rounded-full">
                                {{ getPlatformIcon(card.targetPlatform) }}
                            </span>
                        </div>
                    </div>

                    <!-- 卡片内容 -->
                    <div class="p-6">
                        <h3 class="text-xl font-bold text-gray-800 mb-2 truncate">
                            {{ card.title }}
                        </h3>
                        <p v-if="card.subtitle" class="text-sm text-gray-600 mb-3 truncate">
                            {{ card.subtitle }}
                        </p>
                        <p v-if="card.description" class="text-sm text-gray-500 mb-4 line-clamp-2">
                            {{ card.description }}
                        </p>

                        <!-- 短链接 -->
                        <div class="bg-gray-50 rounded-lg p-3 mb-4">
                            <p class="text-xs text-gray-500 mb-1">卡片链接</p>
                            <div class="flex items-center gap-2">
                                <p class="text-sm font-mono text-purple-600 flex-1 truncate">
                                    {{ card.shortUrl }}
                                </p>
                                <button
                                    @click="copyLink(card.shortUrl)"
                                    class="text-gray-500 hover:text-purple-600 transition"
                                    title="复制链接"
                                >
                                    📋
                                </button>
                            </div>
                        </div>

                        <!-- 标签 -->
                        <div class="flex flex-wrap gap-2 mb-4">
                            <span
                                v-if="card.directJump"
                                class="px-2 py-1 bg-green-100 text-green-700 text-xs rounded-full"
                            >
                                ⚡ 直跳
                            </span>
                            <span
                                v-if="card.useDefaultImage"
                                class="px-2 py-1 bg-blue-100 text-blue-700 text-xs rounded-full"
                            >
                                🖼️ 默认图
                            </span>
                        </div>

                        <!-- 操作按钮 -->
                        <div class="grid grid-cols-3 gap-2">
                            <button
                                @click="viewCard(card.shortUrl)"
                                class="px-3 py-2 bg-purple-100 text-purple-700 rounded-lg hover:bg-purple-200 transition text-sm font-medium"
                            >
                                查看
                            </button>
                            <button
                                @click="showQRCode(card)"
                                class="px-3 py-2 bg-blue-100 text-blue-700 rounded-lg hover:bg-blue-200 transition text-sm font-medium"
                            >
                                二维码
                            </button>
                            <button
                                @click="deleteCard(card.shortCode)"
                                class="px-3 py-2 bg-red-100 text-red-700 rounded-lg hover:bg-red-200 transition text-sm font-medium"
                            >
                                删除
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 二维码弹窗 -->
        <div v-if="showQRModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
            <div class="bg-white rounded-2xl shadow-2xl max-w-md w-full p-8">
                <div class="text-center">
                    <h3 class="text-2xl font-bold text-gray-800 mb-2">
                        {{ selectedCard?.title }}
                    </h3>
                    <p class="text-gray-600 mb-6">扫描二维码访问卡片</p>

                    <!-- 二维码 -->
                    <div class="bg-gray-50 rounded-xl p-6 mb-6">
                        <img
                            :src="getQRCodeUrl(selectedCard?.shortCode)"
                            alt="二维码"
                            class="w-64 h-64 mx-auto border-4 border-white shadow-lg rounded-lg"
                        />
                    </div>

                    <!-- 链接 -->
                    <div class="bg-purple-50 rounded-lg p-4 mb-6">
                        <p class="text-sm text-gray-600 mb-2">卡片链接</p>
                        <div class="flex items-center gap-2">
                            <p class="text-sm font-mono text-purple-600 flex-1 truncate">
                                {{ selectedCard?.shortUrl }}
                            </p>
                            <button
                                @click="copyLink(selectedCard?.shortUrl)"
                                class="px-3 py-1 bg-purple-600 text-white rounded-lg hover:bg-purple-700 text-sm"
                            >
                                复制
                            </button>
                        </div>
                    </div>

                    <!-- 操作按钮 -->
                    <div class="flex gap-3">
                        <button
                            @click="downloadQRCode"
                            class="flex-1 py-3 bg-green-600 text-white rounded-lg hover:bg-green-700 font-medium"
                        >
                            💾 下载二维码
                        </button>
                        <button
                            @click="showQRModal = false"
                            class="flex-1 py-3 bg-gray-200 text-gray-800 rounded-lg hover:bg-gray-300 font-medium"
                        >
                            关闭
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
.line-clamp-2 {
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
}
</style>
