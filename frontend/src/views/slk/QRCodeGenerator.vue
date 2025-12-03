<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { qrcodeApi } from '../../api/qrcode.js'
import { linkApi } from '../../api/link.js'

const router = useRouter()

// 表单数据
const longUrl = ref('')
const platform = ref('other')
const qrCodeUrl = ref('')
const loading = ref(false)
const step = ref(1)
const generatedResult = ref(null)
const shortCode = ref('')

// 用户现有链接
const userLinks = ref([])
const loadingLinks = ref(false)
const selectedLink = ref('') // 选中的链接
const inputMode = ref('select') // 'select' 或 'manual'

// 生成类型：direct（直链） 或 card（卡片）
const generateType = ref('direct')

// 计算属性：只返回 status 为 1 的有效链接
const activeLinks = computed(() => {
    return userLinks.value.filter(link => link.status === 1)
})

// 获取用户现有链接
const fetchUserLinks = async () => {
    loadingLinks.value = true
    try {
        const response = await linkApi.getMyLinks()
        if (response.code === 200) {
            userLinks.value = response.data || []
        }
    } catch (error) {
        console.error('获取链接失败:', error)
    } finally {
        loadingLinks.value = false
    }
}

// 切换输入模式
const switchToSelect = () => {
    inputMode.value = 'select'
    if (selectedLink.value) {
        longUrl.value = selectedLink.value
    }
}

const switchToManual = () => {
    inputMode.value = 'manual'
    selectedLink.value = ''
}

// 选择链接
const onSelectLink = () => {
    if (selectedLink.value) {
        longUrl.value = selectedLink.value
    }
}

// 添加弹窗控制
const showQRModal = ref(false)

// 生成直链二维码
const generateQRCode = async () => {
    if (!longUrl.value) {
        alert('请输入或选择链接')
        return
    }

    loading.value = true
    try {
        // 调用卡片链接创建接口
        const response = await qrcodeApi.createCardLink({
            longUrl: longUrl.value,
            title: '二维码链接',
            subtitle: '',
            description: `通过二维码生成器创建`,
            coverImage: '',
            useDefaultImage: true,
            directJump: true,  // 直接跳转，不显示卡片页面
            cardType: 'qrcode',
            targetPlatform: platform.value,
            createdBy: getCookie('username') || 'anonymous',
            remarks: '二维码生成器创建'
        })

        if (response.code === 200) {
            generatedResult.value = response.data
            shortCode.value = response.data.shortCode
            // 使用后端的二维码接口URL
            qrCodeUrl.value = qrcodeApi.getCardQRCodeUrl(response.data.shortCode)
            // 显示弹窗
            showQRModal.value = true
        } else {
            alert('生成失败: ' + response.message)
        }
    } catch (error) {
        console.error('生成失败:', error)
        alert('生成失败: ' + (error.response?.data?.message || error.message))
    } finally {
        loading.value = false
    }
}

// 复制链接
const copyLink = (url) => {
    navigator.clipboard.writeText(url)
    alert('已复制到剪贴板！')
}

// 下载二维码
const downloadQRCode = async () => {
    try {
        // 创建临时 canvas 来下载图片
        const img = new Image()
        img.crossOrigin = 'anonymous'
        img.src = qrCodeUrl.value

        img.onload = () => {
            const canvas = document.createElement('canvas')
            canvas.width = img.width
            canvas.height = img.height
            const ctx = canvas.getContext('2d')
            ctx.drawImage(img, 0, 0)

            canvas.toBlob((blob) => {
                const url = URL.createObjectURL(blob)
                const link = document.createElement('a')
                link.href = url
                link.download = `qrcode_${shortCode.value}.png`
                link.click()
                URL.revokeObjectURL(url)
            }, 'image/png')
        }
    } catch (error) {
        console.error('下载失败:', error)
        alert('下载失败，请重试')
    }
}

// 关闭弹窗
const closeModal = () => {
    showQRModal.value = false
}

// 重新生成
const reset = () => {
    longUrl.value = ''
    shortCode.value = ''
    qrCodeUrl.value = ''
    generatedResult.value = null
    selectedLink.value = ''
    showQRModal.value = false
    step.value = 1
}

// 返回仪表板
const goToDashboard = () => {
    router.push('/starlink/dashboard')
}

// 前往卡片列表
const goToCards = () => {
    router.push('/starlink/cards')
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

// 页面加载时获取用户链接
onMounted(() => {
    fetchUserLinks()
})
</script>

<template>
    <div class="min-h-screen bg-gradient-to-br from-green-50 to-blue-50 py-12 px-4">
        <div class="max-w-3xl mx-auto">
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
                        @click="goToCards"
                        class="px-4 py-2 bg-purple-100 text-purple-700 rounded-lg hover:bg-purple-200 transition text-sm font-medium"
                    >
                        🎴 卡片链接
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
            <div class="text-center mb-8">
                <h1 class="text-4xl font-bold text-gray-800 mb-2">📱 二维码生成器</h1>
                <p class="text-gray-600">为任何链接快速生成二维码</p>
            </div>

            <!-- 步骤1: 输入链接 -->
            <div v-if="step === 1" class="bg-white rounded-2xl shadow-xl p-8">
                <h2 class="text-2xl font-semibold text-gray-800 mb-6">输入链接</h2>

                <!-- 输入模式切换 -->
                <div class="mb-6">
                    <div class="flex gap-2 mb-4">
                        <button
                            @click="switchToSelect"
                            :class="[
                                'flex-1 py-2 px-4 rounded-lg font-medium transition',
                                inputMode === 'select'
                                    ? 'bg-blue-600 text-white'
                                    : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                            ]"
                        >
                            📋 选择现有链接
                        </button>
                        <button
                            @click="switchToManual"
                            :class="[
                                'flex-1 py-2 px-4 rounded-lg font-medium transition',
                                inputMode === 'manual'
                                    ? 'bg-blue-600 text-white'
                                    : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                            ]"
                        >
                            ✏️ 手动输入
                        </button>
                    </div>

                    <!-- 选择模式 -->
                    <div v-if="inputMode === 'select'">
                        <label class="block text-sm font-semibold text-gray-700 mb-2">
                            选择已有链接 <span class="text-red-500">*</span>
                        </label>
                        <select
                            v-model="selectedLink"
                            @change="onSelectLink"
                            class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent transition text-lg"
                        >
                            <option value="">-- 请选择链接 --</option>
                            <option
                                v-for="link in activeLinks"
                                :key="link.shortCode"
                                :value="link.longUrl"
                            >
                                {{ link.longUrl.length > 60 ? link.longUrl.substring(0, 60) + '...' : link.longUrl }}
                                ({{ link.shortCode }})
                            </option>
                        </select>
                        <p v-if="loadingLinks" class="text-xs text-gray-500 mt-2">
                            正在加载您的链接...
                        </p>
                        <p v-else-if="activeLinks.length === 0" class="text-xs text-orange-600 mt-2">
                            您还没有可用的短链接，请切换到手动输入模式
                        </p>
                        <p v-else class="text-xs text-gray-500 mt-2">
                            共 {{ activeLinks.length }} 条有效链接可选
                            <span v-if="userLinks.length > activeLinks.length" class="text-gray-400">
                                （已过滤 {{ userLinks.length - activeLinks.length }} 条失效链接）
                            </span>
                        </p>
                    </div>

                    <!-- 手动输入模式 -->
                    <div v-if="inputMode === 'manual'">
                        <label class="block text-sm font-semibold text-gray-700 mb-2">
                            长链接 URL <span class="text-red-500">*</span>
                        </label>
                        <input
                            v-model="longUrl"
                            type="url"
                            placeholder="https://example.com/your-link"
                            class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent transition text-lg"
                            @keyup.enter="generateQRCode"
                        />
                        <p class="text-xs text-gray-500 mt-2">
                            支持任何有效的URL，包括QQ群、微信群、学习通等
                        </p>
                    </div>
                </div>

                <!-- 已选择的链接预览 -->
                <div v-if="longUrl" class="mb-6 bg-blue-50 rounded-xl p-4">
                    <p class="text-sm font-semibold text-gray-700 mb-2">当前链接：</p>
                    <p class="text-sm text-gray-800 break-all">{{ longUrl }}</p>
                </div>

                <!-- 生成按钮 -->
                <button
                    @click="generateQRCode"
                    :disabled="loading || !longUrl"
                    class="w-full py-4 bg-gradient-to-r from-green-600 to-blue-600 text-white font-bold text-lg rounded-xl hover:from-green-700 hover:to-blue-700 transition shadow-lg disabled:from-gray-400 disabled:to-gray-400 disabled:cursor-not-allowed"
                >
                    {{ loading ? '生成中...' : '🚀 生成二维码' }}
                </button>

                <!-- 功能说明 -->
                <div class="mt-8 bg-blue-50 rounded-xl p-6">
                    <h3 class="font-semibold text-gray-800 mb-3 flex items-center gap-2">
                        <span class="text-2xl">💡</span>
                        使用场景
                    </h3>
                    <ul class="space-y-2 text-sm text-gray-700">
                        <li class="flex items-start gap-2">
                            <span>🎓</span>
                            <span>社团招新：生成QQ群二维码，方便学生扫码入群</span>
                        </li>
                        <li class="flex items-start gap-2">
                            <span>📚</span>
                            <span>课程学习：分享学习通课程链接的二维码</span>
                        </li>
                        <li class="flex items-start gap-2">
                            <span>💬</span>
                            <span>活动推广：企业微信群二维码用于活动报名</span>
                        </li>
                        <li class="flex items-start gap-2">
                            <span>🔗</span>
                            <span>任意链接：将长链接转为易于分享的二维码</span>
                        </li>
                    </ul>
                </div>
            </div>

            <!-- 步骤2: 显示结果 (保留原有逻辑) -->
            <div v-if="step === 2" class="bg-white rounded-2xl shadow-xl p-8">
                <div class="text-center">
                    <div class="text-6xl mb-4">✅</div>
                    <h2 class="text-3xl font-bold text-gray-800 mb-2">生成成功！</h2>
                    <p class="text-gray-600 mb-8">您的二维码已生成</p>

                    <!-- 二维码展示 -->
                    <div class="bg-gradient-to-br from-green-50 to-blue-50 rounded-2xl p-8 mb-8">
                        <img
                            :src="qrCodeUrl"
                            alt="二维码"
                            class="w-80 h-80 mx-auto bg-white p-4 rounded-xl shadow-lg"
                        />
                    </div>

                    <!-- 短链接信息 -->
                    <div class="bg-gray-50 rounded-xl p-6 mb-6">
                        <p class="text-sm text-gray-600 mb-3">短链接</p>
                        <div class="flex items-center justify-between gap-4">
                            <p class="text-lg font-mono text-blue-600">{{ generatedResult?.shortUrl }}</p>
                            <button
                                @click="copyLink(generatedResult?.shortUrl)"
                                class="px-4 py-2 bg-blue-100 text-blue-700 rounded-lg hover:bg-blue-200 transition text-sm font-medium"
                            >
                                📋 复制
                            </button>
                        </div>
                    </div>

                    <!-- 平台信息 -->
                    <div class="bg-gray-50 rounded-xl p-6 mb-6">
                        <p class="text-sm text-gray-600 mb-3">平台信息</p>
                        <div class="grid grid-cols-2 gap-4">
                            <div>
                                <p class="text-xs text-gray-500">二维码类型</p>
                                <p class="text-lg font-semibold text-gray-800">直链二维码</p>
                            </div>
                            <div>
                                <p class="text-xs text-gray-500">短代码</p>
                                <p class="text-lg font-semibold text-gray-800">{{ shortCode }}</p>
                            </div>
                        </div>
                    </div>

                    <!-- 原始链接 -->
                    <div class="bg-gray-50 rounded-xl p-6 mb-8">
                        <p class="text-sm text-gray-600 mb-3">原始链接</p>
                        <p class="text-sm text-gray-800 break-all">{{ longUrl }}</p>
                    </div>

                    <!-- 操作按钮 -->
                    <div class="grid grid-cols-2 gap-4">
                        <button
                            @click="downloadQRCode"
                            class="py-4 bg-blue-600 text-white rounded-xl hover:bg-blue-700 font-semibold text-lg transition shadow-lg"
                        >
                            💾 下载二维码
                        </button>
                        <button
                            @click="reset"
                            class="py-4 bg-green-600 text-white rounded-xl hover:bg-green-700 font-semibold text-lg transition shadow-lg"
                        >
                            🔄 再生成一个
                        </button>
                    </div>

                    <!-- 分享提示 -->
                    <div class="mt-8 bg-gradient-to-r from-green-100 to-blue-100 rounded-xl p-6">
                        <h3 class="font-semibold text-gray-800 mb-3 flex items-center justify-center gap-2">
                            <span class="text-2xl">📤</span>
                            分享方式
                        </h3>
                        <div class="grid grid-cols-3 gap-4 text-sm">
                            <div class="text-center">
                                <div class="text-3xl mb-2">💬</div>
                                <p class="font-medium">微信分享</p>
                            </div>
                            <div class="text-center">
                                <div class="text-3xl mb-2">🐧</div>
                                <p class="font-medium">QQ分享</p>
                            </div>
                            <div class="text-center">
                                <div class="text-3xl mb-2">📱</div>
                                <p class="font-medium">扫码访问</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 二维码弹窗 -->
        <div
            v-if="showQRModal"
            class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4"
            @click.self="closeModal"
        >
            <div class="bg-white rounded-2xl shadow-2xl max-w-2xl w-full max-h-[90vh] overflow-y-auto">
                <!-- 弹窗头部 -->
                <div class="sticky top-0 bg-white border-b border-gray-200 px-8 py-6 flex items-center justify-between">
                    <div>
                        <h2 class="text-2xl font-bold text-gray-800">✅ 二维码生成成功</h2>
                        <p class="text-sm text-gray-600 mt-1">扫描下方二维码或复制链接分享</p>
                    </div>
                    <button
                        @click="closeModal"
                        class="text-gray-400 hover:text-gray-600 text-3xl font-light"
                    >
                        ×
                    </button>
                </div>

                <!-- 弹窗内容 -->
                <div class="px-8 py-6">
                    <!-- 二维码展示 -->
                    <div class="bg-gradient-to-br from-green-50 to-blue-50 rounded-2xl p-8 mb-6">
                        <img
                            :src="qrCodeUrl"
                            alt="二维码"
                            class="w-64 h-64 mx-auto bg-white p-4 rounded-xl shadow-lg"
                        />
                    </div>

                    <!-- 短链接信息 -->
                    <div class="bg-gray-50 rounded-xl p-5 mb-6">
                        <p class="text-sm text-gray-600 mb-3 font-medium">🔗 短链接</p>
                        <div class="flex items-center gap-3">
                            <input
                                :value="generatedResult?.shortUrl"
                                readonly
                                class="flex-1 px-4 py-3 bg-white border border-gray-200 rounded-lg font-mono text-blue-600 text-sm"
                            />
                            <button
                                @click="copyLink(generatedResult?.shortUrl)"
                                class="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition font-medium whitespace-nowrap"
                            >
                                📋 复制
                            </button>
                        </div>
                    </div>

                    <!-- 短代码信息 -->
                    <div class="bg-gray-50 rounded-xl p-5 mb-6">
                        <p class="text-sm text-gray-600 mb-2 font-medium">📌 短代码</p>
                        <p class="text-2xl font-bold text-gray-800">{{ shortCode }}</p>
                    </div>

                    <!-- 原始链接 -->
                    <div class="bg-gray-50 rounded-xl p-5 mb-6">
                        <p class="text-sm text-gray-600 mb-2 font-medium">🎯 原始链接</p>
                        <p class="text-sm text-gray-800 break-all leading-relaxed">{{ longUrl }}</p>
                    </div>

                    <!-- 操作按钮 -->
                    <div class="grid grid-cols-2 gap-4 mb-6">
                        <button
                            @click="downloadQRCode"
                            class="py-4 bg-blue-600 text-white rounded-xl hover:bg-blue-700 font-semibold transition shadow-lg"
                        >
                            💾 下载二维码
                        </button>
                        <button
                            @click="reset"
                            class="py-4 bg-green-600 text-white rounded-xl hover:bg-green-700 font-semibold transition shadow-lg"
                        >
                            🔄 再生成一个
                        </button>
                    </div>

                    <!-- 分享提示 -->
                    <div class="bg-gradient-to-r from-green-100 to-blue-100 rounded-xl p-5">
                        <h3 class="font-semibold text-gray-800 mb-3 flex items-center gap-2">
                            <span class="text-xl">📤</span>
                            分享方式
                        </h3>
                        <div class="grid grid-cols-3 gap-4 text-sm">
                            <div class="text-center">
                                <div class="text-2xl mb-2">💬</div>
                                <p class="font-medium text-gray-700">微信分享</p>
                            </div>
                            <div class="text-center">
                                <div class="text-2xl mb-2">🐧</div>
                                <p class="font-medium text-gray-700">QQ分享</p>
                            </div>
                            <div class="text-center">
                                <div class="text-2xl mb-2">📱</div>
                                <p class="font-medium text-gray-700">扫码访问</p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* 自定义样式 */
</style>
