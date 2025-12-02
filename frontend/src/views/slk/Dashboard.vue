<script setup>
import { ref, onMounted, computed } from 'vue'
import { linkApi } from '../../api/link.js'
import { useRouter } from 'vue-router'

const router = useRouter()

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

// 表单数据
const form = ref({
    longUrl: '',
    strategy: 'random',
    description: '',
    expireTime: null,
    password: '',
    ipLimit: null
})

// 用户信息 - 从 Cookie 读取
const username = ref(getCookie('username') || '')

// 用户短链接列表
const links = ref([])
const loading = ref(false)
const createLoading = ref(false)
const showExpiredLinks = ref(false)

// 二维码弹窗状态
const qrcodeDialog = ref({
    visible: false,
    shortCode: '',
    shortUrl: '',
    qrcodeUrl: ''
})

// 编辑短链接相关状态
const editingLink = ref(null)
const editForm = ref({
    description: '',
    expireTime: null,
    password: '',
    ipLimit: null
})
const editLoading = ref(false)

// 计算属性：分离在用和失效的链接
const activeLinks = computed(() =>
    links.value.filter(link => link.status === 1)
)

const expiredLinks = computed(() =>
    links.value.filter(link => link.status === 0)
)

// 创建短链接
const createLink = async () => {
    if (!form.value.longUrl) {
        alert('请输入长链接URL')
        return
    }

    createLoading.value = true
    try {
        const response = await linkApi.createLink(form.value)
        if (response.code === 200) {
            alert('创建成功！')
            // 重置表单
            form.value = {
                longUrl: '',
                strategy: 'random',
                description: '',
                expireTime: null,
                password: '',
                ipLimit: null
            }
            // 刷新列表
            await loadUserLinks()
        } else {
            alert('创建失败: ' + response.message)
        }
    } catch (error) {
        alert('创建失败: ' + error.message)
    } finally {
        createLoading.value = false
    }
}

// 加载用户短链接
const loadUserLinks = async () => {
    loading.value = true
    try {
        const response = await linkApi.getMyLinks()
        if (response.code === 200) {
            links.value = response.data
        }
    } catch (error) {
        console.error('加载失败:', error)
    } finally {
        loading.value = false
    }
}

// 删除短链接
const deleteLink = async (shortCode) => {
    if (!confirm('确定要删除这个短链接吗？')) return

    try {
        const response = await linkApi.deleteLink(shortCode)
        if (response.code === 200) {
            alert('删除成功')
            await loadUserLinks()
        }
    } catch (error) {
        alert('删除失败: ' + error.message)
    }
}

// 复制短链接
const copyLink = (shortUrl) => {
    navigator.clipboard.writeText(shortUrl)
    alert('已复制到剪贴板')
}

// 查看统计
const viewStats = (shortCode) => {
    router.push(`/starlink/stats/${shortCode}`)
}

// 打开编辑弹窗
const openEdit = (link) => {
    editingLink.value = link
    editForm.value = {
        description: link.description || '',
        expireTime: link.expireTime || null,
        password: link.password || '',
        ipLimit: link.ipLimit || null
    }
}

// 保存编辑
const saveEdit = async () => {
    if (!editingLink.value) return
    editLoading.value = true
    try {
        const res = await linkApi.updateLink(editingLink.value.shortCode, editForm.value)
        if (res && res.code === 200) {
            alert('更新成功！')
            await loadUserLinks()
            editingLink.value = null
        } else {
            alert('更新失败: ' + (res && res.message ? res.message : '未知错误'))
        }
    } catch (e) {
        alert('更新失败: ' + e.message)
    } finally {
        editLoading.value = false
    }
}

const cancelEdit = () => {
    editingLink.value = null
}

// 前往卡片列表
const goToCards = () => {
    router.push('/starlink/cards')
}

// 前往二维码生成器
const goToQRCode = () => {
    router.push('/starlink/qrcode')
}

// 退出登录
const logout = () => {
    if (confirm('确定要退出登录吗？')) {
        deleteAllCookies()
        router.push('/login')
    }
}

// 切换失效链接显示
const toggleExpiredLinks = () => {
    showExpiredLinks.value = !showExpiredLinks.value
}

// 显示二维码
const showQRCode = (link) => {
    qrcodeDialog.value = {
        visible: true,
        shortCode: link.shortCode,
        shortUrl: link.shortUrl,
        qrcodeUrl: linkApi.generateQRCode(link.shortCode)
    }
}

// 关闭二维码弹窗
const closeQRCode = () => {
    qrcodeDialog.value.visible = false
}

// 下载二维码
const downloadQRCode = () => {
    const link = document.createElement('a')
    link.href = qrcodeDialog.value.qrcodeUrl
    link.download = `qrcode-${qrcodeDialog.value.shortCode}.png`
    link.click()
}

onMounted(() => {
    loadUserLinks()
})
</script>

<template>
    <div class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 py-12 px-4">
        <div class="max-w-6xl mx-auto">
            <!-- 头部 -->
            <div class="flex justify-between items-center mb-12">
                <div>
                  <h1 class="text-5xl md:text-6xl font-extrabold mb-2 leading-tight">
                    <!-- 星空渐变：深蓝→金黄→亮白，模拟星星闪烁的色彩 -->
                    <span class="bg-gradient-to-r from-cyan-400 via-blue-300 to-indigo-200 bg-clip-text text-transparent drop-shadow-lg">STAR·</span>
                    <span class="bg-gradient-to-r from-yellow-500 via-yellow-400 to-amber-200 bg-clip-text text-transparent drop-shadow-lg">LINK</span>
                  </h1>
                    <p class="text-gray-600 text-lg">链接所往，如光致远</p>
                </div>
                <div class="flex items-center gap-4">
                    <span class="text-gray-700">欢迎，{{ username }}</span>
                    <button
                        @click="logout"
                        class="px-4 py-2 bg-gray-600 hover:bg-gray-700 text-white rounded-lg text-sm"
                    >
                        退出登录
                    </button>
                </div>
            </div>

            <!-- 快捷导航 -->
            <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
                <button
                    @click="goToCards"
                    class="bg-gradient-to-r from-purple-600 to-pink-600 text-white p-6 rounded-xl shadow-lg hover:shadow-2xl transition transform hover:scale-105"
                >
                    <div class="text-4xl mb-2">🎨</div>
                    <div class="text-xl font-bold mb-1">卡片链接</div>
                    <div class="text-sm opacity-90">为链接打造精美展示卡片</div>
                </button>
                <button
                    @click="goToQRCode"
                    class="bg-gradient-to-r from-green-600 to-blue-600 text-white p-6 rounded-xl shadow-lg hover:shadow-2xl transition transform hover:scale-105"
                >
                    <div class="text-4xl mb-2">📱</div>
                    <div class="text-xl font-bold mb-1">二维码生成</div>
                    <div class="text-sm opacity-90">快速生成任何链接的二维码</div>
                </button>
                <button
                    @click="router.push('/teams')"
                    class="bg-gradient-to-r from-indigo-600 to-cyan-600 text-white p-6 rounded-xl shadow-lg hover:shadow-2xl transition transform hover:scale-105"
                >
                    <div class="text-4xl mb-2">👥</div>
                    <div class="text-xl font-bold mb-1">团队</div>
                    <div class="text-sm opacity-90">协作管理，邀请成员加入团队</div>
                </button>
            </div>

            <!-- 创建短链接表单 -->
            <div class="bg-white rounded-lg shadow-lg p-8 mb-8">
                <h2 class="text-2xl font-semibold mb-6 text-gray-800">创建新短链接</h2>

                <div class="space-y-4">
                    <!-- 长链接输入 -->
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-2">长链接 URL *</label>
                        <input
                            v-model="form.longUrl"
                            type="url"
                            placeholder="https://example.com/very/long/url"
                            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                        />
                    </div>

                    <!-- 策略选择 -->
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-2">生成策略</label>
                        <select
                            v-model="form.strategy"
                            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                        >
                            <option value="random">随机生成（推荐）</option>
                            <option value="hash">哈希生成</option>
                            <option value="shortcode">Base62编码</option>
                        </select>
                    </div>

                    <!-- 描述 -->
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-2">描述（可选）</label>
                        <input
                            v-model="form.description"
                            type="text"
                            placeholder="为这个短链接添加描述"
                            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                        />
                    </div>

                    <!-- 高级选项 -->
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-2">过期时间（可选）</label>
                            <input
                                v-model="form.expireTime"
                                type="datetime-local"
                                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                            />
                        </div>
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-2">访问密码（可选）</label>
                            <input
                                v-model="form.password"
                                type="password"
                                placeholder="设置访问密码"
                                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                            />
                        </div>
                    </div>

                    <!-- 创建按钮 -->
                    <button
                        @click="createLink"
                        :disabled="createLoading"
                        class="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 px-6 rounded-lg transition duration-200 disabled:bg-gray-400"
                    >
                        {{ createLoading ? '创建中...' : '创建短链接' }}
                    </button>
                </div>
            </div>

            <!-- 短链接列表 -->
            <div class="bg-white rounded-lg shadow-lg p-8">
                <div class="flex justify-between items-center mb-6">
                    <div>
                        <h2 class="text-2xl font-semibold text-gray-800">我的短链接</h2>
                        <p class="text-sm text-gray-500 mt-1">
                            在用: {{ activeLinks.length }} | 已失效: {{ expiredLinks.length }}
                        </p>
                    </div>
                    <button
                        @click="loadUserLinks"
                        class="text-blue-600 hover:text-blue-700 font-medium"
                    >
                        🔄 刷新
                    </button>
                </div>

                <div v-if="loading" class="text-center py-8">
                    <p class="text-gray-500">加载中...</p>
                </div>

                <div v-else-if="links.length === 0" class="text-center py-8">
                    <p class="text-gray-500">暂无短链接</p>
                </div>

                <div v-else class="space-y-6">
                    <!-- 在用的链接 -->
                    <div v-if="activeLinks.length > 0">
                        <h3 class="text-lg font-semibold text-gray-700 mb-3 flex items-center">
                            <span class="w-2 h-2 bg-green-500 rounded-full mr-2"></span>
                            在用链接 ({{ activeLinks.length }})
                        </h3>
                        <div class="space-y-4">
                            <div
                                v-for="link in activeLinks"
                                :key="link.shortCode"
                                class="border border-gray-200 rounded-lg p-4 hover:shadow-md transition duration-200"
                            >
                                <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
                                    <div class="flex-1">
                                        <div class="flex items-center gap-2 mb-2">
                                            <span class="text-lg font-semibold text-blue-600">{{ link.shortUrl }}</span>
                                            <button
                                                @click="copyLink(link.shortUrl)"
                                                class="text-gray-500 hover:text-gray-700"
                                                title="复制"
                                            >
                                                📋
                                            </button>
                                            <span class="px-2 py-1 text-xs font-semibold text-white bg-green-500 rounded-full">在用</span>
                                        </div>
                                        <p class="text-sm text-gray-600 break-all">{{ link.longUrl }}</p>
                                        <p v-if="link.description" class="text-sm text-gray-500 mt-1">{{ link.description }}</p>
                                    </div>

                                    <div class="flex gap-2">
                                        <button
                                            @click="showQRCode(link)"
                                            class="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white rounded-lg text-sm"
                                        >
                                            二维码
                                        </button>
                                        <button
                                            @click="viewStats(link.shortCode)"
                                            class="px-4 py-2 bg-green-600 hover:bg-green-700 text-white rounded-lg text-sm"
                                        >
                                            统计
                                        </button>
                                        <button
                                            @click="openEdit(link)"
                                            class="px-4 py-2 bg-yellow-500 hover:bg-yellow-600 text-white rounded-lg text-sm"
                                        >
                                            编辑
                                        </button>
                                        <button
                                            @click="deleteLink(link.shortCode)"
                                            class="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg text-sm"
                                        >
                                            删除
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 已失效的链接（可折叠） -->
                    <div v-if="expiredLinks.length > 0" class="border-t pt-6">
                        <button
                            @click="toggleExpiredLinks"
                            class="w-full flex items-center justify-between text-left mb-3 hover:bg-gray-50 p-2 rounded-lg transition"
                        >
                            <h3 class="text-lg font-semibold text-gray-700 flex items-center">
                                <span class="w-2 h-2 bg-red-500 rounded-full mr-2"></span>
                                已失效链接 ({{ expiredLinks.length }})
                            </h3>
                            <span class="text-gray-500 text-sm">
                                {{ showExpiredLinks ? '▲ 收起' : '▼ 展开' }}
                            </span>
                        </button>

                        <transition name="slide">
                            <div v-show="showExpiredLinks" class="space-y-4">
                                <div
                                    v-for="link in expiredLinks"
                                    :key="link.shortCode"
                                    class="border border-gray-200 rounded-lg p-4 bg-gray-50 opacity-75"
                                >
                                    <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
                                        <div class="flex-1">
                                            <div class="flex items-center gap-2 mb-2">
                                                <span class="text-lg font-semibold text-gray-500">{{ link.shortUrl }}</span>
                                                <span class="px-2 py-1 text-xs font-semibold text-white bg-red-500 rounded-full">已失效</span>
                                            </div>
                                            <p class="text-sm text-gray-600 break-all">{{ link.longUrl }}</p>
                                            <p v-if="link.description" class="text-sm text-gray-500 mt-1">{{ link.description }}</p>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </transition>
                    </div>
                </div>
            </div>
        </div>

        <!-- 二维码弹窗 -->
        <div
            v-if="qrcodeDialog && qrcodeDialog.visible"
            class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
            @click="closeQRCode"
        >
            <div
                class="bg-white rounded-lg shadow-2xl p-8 max-w-md w-full mx-4"
                @click.stop
            >
                <div class="flex justify-between items-center mb-6">
                    <h3 class="text-2xl font-bold text-gray-800">短链接二维码</h3>
                    <button
                        @click="closeQRCode"
                        class="text-gray-500 hover:text-gray-700 text-2xl"
                    >
                        ×
                    </button>
                </div>

                <div class="text-center">
                    <div class="mb-4">
                        <img
                            :src="qrcodeDialog && qrcodeDialog.qrcodeUrl"
                            alt="QR Code"
                            class="mx-auto w-64 h-64 border-2 border-gray-200 rounded-lg"
                        />
                    </div>

                    <div class="mb-6">
                        <p class="text-sm text-gray-600 mb-1">短链接</p>
                        <p class="text-lg font-semibold text-blue-600 break-all">
                            {{ qrcodeDialog && qrcodeDialog.shortUrl }}
                        </p>
                    </div>

                    <div class="flex gap-3">
                        <button
                            @click="downloadQRCode"
                            class="flex-1 bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 px-6 rounded-lg transition"
                        >
                            下载二维码
                        </button>
                        <button
                            @click="closeQRCode"
                            class="flex-1 bg-gray-200 hover:bg-gray-300 text-gray-800 font-semibold py-3 px-6 rounded-lg transition"
                        >
                            关闭
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- 编辑短链接弹窗 -->
        <div
            v-if="editingLink"
            class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
            @click="cancelEdit"
        >
            <div
                class="bg-white rounded-lg shadow-2xl p-8 max-w-md w-full mx-4"
                @click.stop
            >
                <div class="flex justify-between items-center mb-6">
                    <h3 class="text-2xl font-bold text-gray-800">编辑短链接</h3>
                    <button
                        @click="cancelEdit"
                        class="text-gray-500 hover:text-gray-700 text-2xl"
                    >
                        ×
                    </button>
                </div>

                <div class="space-y-4">
                    <!-- 描述 -->
                    <div>
                        <label class="block text-sm font-medium text-gray-700 mb-2">描述（可选）</label>
                        <input
                            v-model="editForm.description"
                            type="text"
                            placeholder="为这个短链接添加描述"
                            class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                        />
                    </div>

                    <!-- 高级选项 -->
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-2">过期时间（可选）</label>
                            <input
                                v-model="editForm.expireTime"
                                type="datetime-local"
                                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                            />
                        </div>
                        <div>
                            <label class="block text-sm font-medium text-gray-700 mb-2">访问密码（可选）</label>
                            <input
                                v-model="editForm.password"
                                type="password"
                                placeholder="设置访问密码"
                                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                            />
                        </div>
                    </div>

                    <!-- 保存按钮 -->
                    <button
                        @click="saveEdit"
                        :disabled="editLoading"
                        class="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-3 px-6 rounded-lg transition duration-200 disabled:bg-gray-400"
                    >
                        {{ editLoading ? '保存中...' : '保存更改' }}
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* 折叠动画 */
.slide-enter-active, .slide-leave-active {
    transition: all 0.3s ease;
}

.slide-enter-from {
    opacity: 0;
    transform: translateY(-10px);
}

.slide-leave-to {
    opacity: 0;
    transform: translateY(-10px);
}

/* 小的视觉增强：让 gradient 文本在深色/浅色背景下更有层次 */
.gradient-glow {
    text-shadow: 0 6px 20px rgba(99,102,241,0.08);
}
</style>
