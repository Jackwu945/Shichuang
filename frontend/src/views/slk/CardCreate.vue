<script setup>
import { ref, computed, onMounted } from 'vue'
import { cardApi } from '../../api/card.js'
import { useRouter } from 'vue-router'
import ShareModal from '../components/ShareModal.vue'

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

// 获取当前用户名
const getCurrentUsername = () => {
    return getCookie('username') || 'default_user'
}

// 表单数据
const form = ref({
    longUrl: '',
    title: '',
    subtitle: '',
    description: '',
    coverImage: '',
    useDefaultImage: false,
    directJump: false,
    cardType: 'general',
    targetPlatform: 'other',
    createdBy: getCurrentUsername(), // 使用从 Cookie 获取的用户名
    remarks: ''
})

// 图片预览
const imagePreview = ref('')
const imageFile = ref(null)
const uploadLoading = ref(false)
const createLoading = ref(false)

// 是否显示成功弹窗
const showSuccessModal = ref(false)
const createdCard = ref(null)

// 是否显示分享弹窗
const showShareModal = ref(false)

// 卡片类型选项
const cardTypes = [
    { value: 'general', label: '通用卡片', icon: '📋' },
    { value: 'recruit', label: '社团招新', icon: '🎓' },
    { value: 'activity', label: '活动推广', icon: '🎉' }
]

// 平台选项
const platforms = [
    { value: 'other', label: '通用', icon: '🌐' },
    { value: 'wechat', label: '微信', icon: '💬' },
    { value: 'qq', label: 'QQ', icon: '🐧' },
    { value: 'xuexitong', label: '学习通', icon: '📚' }
]

// 处理图片选择
const handleImageSelect = (event) => {
    const file = event.target.files[0]
    if (!file) return

    // 验证文件类型
    if (!['image/jpeg', 'image/jpg', 'image/png'].includes(file.type)) {
        alert('只支持 JPG、JPEG、PNG 格式的图片')
        return
    }

    // 验证文件大小（1MB）
    if (file.size > 1024 * 1024) {
        alert('图片大小不能超过 1MB')
        return
    }

    imageFile.value = file

    // 生成预览
    const reader = new FileReader()
    reader.onload = (e) => {
        imagePreview.value = e.target.result
        form.value.useDefaultImage = false
    }
    reader.readAsDataURL(file)
}

// 上传图片
const uploadImage = async () => {
    if (!imageFile.value) {
        alert('请先选择图片')
        return
    }

    uploadLoading.value = true
    try {
        const response = await cardApi.uploadImage(imageFile.value)
        if (response.code === 200) {
            // 确保存储的路径不包含 scheme
            let imagePath = response.data
            if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
                try {
                    const url = new URL(imagePath)
                    imagePath = url.pathname
                } catch (e) {
                    console.error('解析图片URL失败:', e)
                }
            }
            form.value.coverImage = imagePath
            alert('图片上传成功！')
        } else {
            alert('上传失败: ' + response.message)
        }
    } catch (error) {
        alert('上传失败: ' + error.message)
    } finally {
        uploadLoading.value = false
    }
}

// 使用默认图片
const useDefaultImage = () => {
    form.value.useDefaultImage = true
    form.value.coverImage = ''
    imageFile.value = null
    // 设置一个默认图片预览（可以是占位图）
    imagePreview.value = 'default'
}

// 创建卡片
const createCard = async () => {
    // 验证必填字段
    if (!form.value.longUrl) {
        alert('请输入长链接')
        return
    }
    if (!form.value.title) {
        alert('请输入卡片标题')
        return
    }
    if (!form.value.useDefaultImage && !form.value.coverImage) {
        alert('请上传封面图片或选择使用默认图片')
        return
    }

    createLoading.value = true
    try {
        const response = await cardApi.createCard(form.value)
        if (response.code === 200) {
            createdCard.value = response.data
            showSuccessModal.value = true
        } else {
            alert('创建失败: ' + response.message)
        }
    } catch (error) {
        alert('创建失败: ' + error.message)
    } finally {
        createLoading.value = false
    }
}

// 复制链接
const copyLink = (url) => {
    navigator.clipboard.writeText(url)
    alert('已复制到剪贴板！')
}

// 查看卡片
const viewCard = () => {
    window.open(createdCard.value.shortUrl, '_blank')
}

// 显示分享弹窗
const openShareModal = () => {
    showSuccessModal.value = false
    showShareModal.value = true
}

// 关闭分享弹窗
const closeShareModal = () => {
    showShareModal.value = false
}

// 分享完成
const onShared = (platform) => {
    console.log('已分享到:', platform)
}

// 关闭弹窗并重置表单
const closeModal = () => {
    showSuccessModal.value = false
    // 重置表单
    form.value = {
        longUrl: '',
        title: '',
        subtitle: '',
        description: '',
        coverImage: '',
        useDefaultImage: false,
        directJump: false,
        cardType: 'general',
        targetPlatform: 'other',
        createdBy: getCurrentUsername(),
        remarks: ''
    }
    imagePreview.value = ''
    imageFile.value = null
}

// 前往卡片列表
const goToCardList = () => {
    router.push('/starlink/cards')
}

// 返回仪表板
const goToDashboard = () => {
    router.push('/starlink/dashboard')
}

// 退出登录
const logout = () => {
    if (confirm('确定要退出登录吗？')) {
        deleteAllCookies()
        router.push('/login')
    }
}

// 短链接选择相关（修改变量名）
const linksWithoutCards = ref([])
const selectedLinkId = ref('')
const loadingLinks = ref(false)
const isManualInput = ref(true) // 默认手动输入模式

// 获取有短链接但没有卡片的记录
const fetchLinksWithoutCards = async () => {
    loadingLinks.value = true
    try {
        const response = await cardApi.getLinksWithoutCards()
        if (response.code === 200) {
            linksWithoutCards.value = response.data || []
        }
    } catch (error) {
        console.error('获取短链接列表失败:', error)
    } finally {
        loadingLinks.value = false
    }
}

// 选择短链接时自动填充表单
const handleLinkSelect = async (event) => {
    const shortCode = event.target.value

    if (shortCode === 'manual') {
        // 切换到手动输入模式
        isManualInput.value = true
        selectedLinkId.value = ''
        // 清空表单
        form.value = {
            longUrl: '',
            title: '',
            subtitle: '',
            description: '',
            coverImage: '',
            useDefaultImage: false,
            directJump: false,
            cardType: 'general',
            targetPlatform: 'other',
            createdBy: getCurrentUsername(),
            remarks: ''
        }
        imagePreview.value = ''
        imageFile.value = null
        return
    }

    if (!shortCode) {
        return
    }

    isManualInput.value = false
    selectedLinkId.value = shortCode

    // 从列表中找到选中的短链接（使用 shortCode 查找）
    const selectedLink = linksWithoutCards.value.find(link => link.shortCode === shortCode)
    console.log('选中的短链接数据:', selectedLink) // 调试日志
    console.log('当前短链接列表:', linksWithoutCards.value) // 调试日志

    if (selectedLink) {
        // 先清空表单，再填充数据
        form.value = {
            longUrl: '',
            title: '',
            subtitle: '',
            description: '',
            coverImage: '',
            useDefaultImage: false,
            directJump: false,
            cardType: 'general',
            targetPlatform: 'other',
            createdBy: getCurrentUsername(),
            remarks: ''
        }

        // 自动填充长链接
        form.value.longUrl = selectedLink.longUrl || ''

        // 如果有描述信息，填充到副标题
        if (selectedLink.description) {
            form.value.subtitle = selectedLink.description
        }

        // 根据长链接智能推荐标题和平台
        if (selectedLink.longUrl) {
            // QQ群链接检测
            if (selectedLink.longUrl.includes('qun.qq.com') || selectedLink.longUrl.includes('qm.qq.com')) {
                form.value.targetPlatform = 'qq'
                form.value.cardType = 'recruit'
                if (!form.value.title) {
                    form.value.title = 'QQ群'
                }
                form.value.directJump = true
            }
            // 微信链接检测
            else if (selectedLink.longUrl.includes('weixin.qq.com') || selectedLink.longUrl.includes('wx.qq.com')) {
                form.value.targetPlatform = 'wechat'
                if (!form.value.title) {
                    form.value.title = '微信群/公众号'
                }
                form.value.directJump = true
            }
            // 学习通链接检测
            else if (selectedLink.longUrl.includes('chaoxing.com') || selectedLink.longUrl.includes('xuexitong')) {
                form.value.targetPlatform = 'xuexitong'
                form.value.cardType = 'activity'
                if (!form.value.title) {
                    form.value.title = '学习通课程'
                }
                form.value.directJump = true
            }
            // 其他链接
            else {
                form.value.targetPlatform = 'other'
                if (!form.value.title) {
                    form.value.title = '链接'
                }
            }
        }

        // 清空图片选择
        imagePreview.value = ''
        imageFile.value = null
    } else {
        console.error('未找到对应的短链接，shortCode:', shortCode)
    }
}

// 组件挂载时获取短链接列表
onMounted(() => {
    fetchLinksWithoutCards()
})
</script>

<template>
    <div class="min-h-screen bg-gradient-to-br from-purple-50 to-pink-50 py-12 px-4">
        <div class="max-w-4xl mx-auto">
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
                        @click="goToCardList"
                        class="px-4 py-2 bg-purple-100 text-purple-700 rounded-lg hover:bg-purple-200 transition text-sm font-medium"
                    >
                        🎴 我的卡片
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
                <h1 class="text-4xl font-bold text-gray-800 mb-2">🎨 创建卡片链接</h1>
                <p class="text-gray-600">为您的链接打造精美的展示卡片</p>
            </div>

            <!-- 创建表单 -->
            <div class="bg-white rounded-2xl shadow-xl p-8">
                <div class="space-y-6">
                    <!-- 短链接选择下拉框 -->
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">
                            选择已有短链接或手动创建
                        </label>
                        <select
                            v-model="selectedLinkId"
                            @change="handleLinkSelect"
                            class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent transition"
                            :disabled="loadingLinks"
                        >
                            <option value="manual">✨ 手动创建新卡片</option>
                            <option disabled>─────────────────</option>
                            <option
                                v-for="link in linksWithoutCards"
                                :key="link.shortCode"
                                :value="link.shortCode"
                            >
                                {{ link.shortCode }} - {{ link.longUrl.substring(0, 50) }}{{ link.longUrl.length > 50 ? '...' : '' }}
                            </option>
                        </select>
                        <p class="text-xs text-gray-500 mt-1">
                            <span v-if="isManualInput">💡 当前为手动创建模式</span>
                            <span v-else>✅ 已选择短链接，为其补充卡片信息（长链接已自动填充）</span>
                        </p>
                        <p class="text-xs text-blue-600 mt-1" v-if="linksWithoutCards.length > 0">
                            📌 共找到 {{ linksWithoutCards.length }} 个还没有卡片的短链接
                        </p>
                    </div>

                    <!-- 长链接 -->
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">
                            长链接 URL <span class="text-red-500">*</span>
                        </label>
                        <input
                            v-model="form.longUrl"
                            type="url"
                            placeholder="https://example.com/your-long-url"
                            class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent transition"
                            :readonly="!isManualInput"
                        />
                        <p class="text-xs text-gray-500 mt-1" v-if="!isManualInput">
                            🔒 已从选中的短链接自动填充，不可修改
                        </p>
                    </div>
                    <!-- 卡片标题 -->
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">
                            卡片标题 <span class="text-red-500">*</span>
                        </label>
                        <input
                            v-model="form.title"
                            type="text"
                            placeholder="输入吸引人的标题（最多20个字）"
                            maxlength="20"
                            class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent transition"
                        />
                        <p class="text-xs text-gray-500 mt-1">{{ form.title.length }}/20</p>
                    </div>

                    <!-- 副标题 -->
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">副标题（可选）</label>
                        <input
                            v-model="form.subtitle"
                            type="text"
                            placeholder="输入副标题"
                            class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent transition"
                        />
                    </div>

                    <!-- 描述 -->
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">卡片描述（可选）</label>
                        <textarea
                            v-model="form.description"
                            placeholder="详细描述卡片内容（最多200个字）"
                            maxlength="200"
                            rows="3"
                            class="w-full px-4 py-3 border-2 border-gray-200 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent transition resize-none"
                        ></textarea>
                        <p class="text-xs text-gray-500 mt-1">{{ form.description.length }}/200</p>
                    </div>

                    <!-- 封面图片 -->
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">
                            封面图片 <span class="text-red-500">*</span>
                        </label>
                        
                        <div class="space-y-3">
                            <!-- 图片预览区域 -->
                            <div v-if="imagePreview || form.useDefaultImage" class="relative w-full h-48 bg-gray-100 rounded-lg overflow-hidden border-2 border-dashed">
                                <!-- 自定义图片预览 -->
                                <div v-if="imagePreview && imagePreview !== 'default'" class="relative w-full h-full">
                                    <img :src="imagePreview" alt="预览" class="w-full h-full object-cover" />
                                    <button
                                        @click="imagePreview = ''; imageFile = null; form.useDefaultImage = false; form.coverImage = ''"
                                        class="absolute top-2 right-2 bg-red-500 text-white rounded-full w-8 h-8 flex items-center justify-center hover:bg-red-600 transition shadow-lg"
                                        title="删除图片"
                                    >
                                        ✕
                                    </button>
                                    <div class="absolute bottom-2 left-2 bg-black bg-opacity-60 text-white px-3 py-1 rounded-full text-xs">
                                        📷 已选择自定义图片
                                    </div>
                                </div>

                                <!-- 默认图片预览 -->
                                <div v-else class="relative w-full h-full bg-gradient-to-br from-blue-100 via-purple-100 to-pink-100 flex flex-col items-center justify-center fade-in">
                                    <div class="text-xl font-bold text-gray-800 mb-2">✨ 使用系统默认图片</div>
                                    <div class="text-sm text-gray-600 mb-4 text-center px-6">系统将根据目标平台自动选择合适的封面</div>
                                    <!-- 装饰性元素 -->
                                    <div class="absolute top-4 left-4 text-3xl opacity-30">🖼️</div>
                                    <div class="absolute bottom-4 right-4 text-3xl opacity-30">📸</div>
                                    <button
                                        @click="imagePreview = ''; form.useDefaultImage = false"
                                        class="absolute top-2 right-2 bg-red-500 text-white rounded-full w-8 h-8 flex items-center justify-center hover:bg-red-600 transition shadow-lg hover:scale-110"
                                        title="取消使用默认图片"
                                    >
                                        ✕
                                    </button>
                                </div>
                            </div>

                            <!-- 空状态提示 -->
                            <div v-else class="w-full h-48 bg-gradient-to-br from-gray-50 to-gray-100 border-2 border-dashed border-gray-300 rounded-lg flex flex-col items-center justify-center text-gray-400 hover:border-purple-300 transition">
                                <div class="text-6xl mb-3">📷</div>
                                <div class="text-base font-medium text-gray-500">请选择图片或使用默认图片</div>
                                <div class="text-xs text-gray-400 mt-2">👇 点击下方按钮开始</div>
                            </div>

                            <!-- 状态提示 -->
                            <div v-if="form.coverImage" class="flex items-center gap-2 p-3 bg-green-50 border border-green-200 rounded-lg">
                                <span class="text-green-600 text-xl">✓</span>
                                <span class="text-sm text-green-700 font-medium">图片已上传成功</span>
                            </div>

                            <!-- 操作按钮 -->
                            <div class="flex gap-2">
                                <label class="flex-1 cursor-pointer">
                                    <div class="px-4 py-3 bg-purple-100 text-purple-700 rounded-lg text-center hover:bg-purple-200 transition font-medium">
                                        📁 选择图片
                                    </div>
                                    <input
                                        type="file"
                                        accept="image/jpeg,image/jpg,image/png"
                                        @change="handleImageSelect"
                                        class="hidden"
                                    />
                                </label>
                                <button
                                    v-if="imageFile && !form.coverImage"
                                    @click="uploadImage"
                                    :disabled="uploadLoading"
                                    class="flex-1 px-4 py-3 bg-green-500 text-white rounded-lg hover:bg-green-600 transition font-medium disabled:bg-gray-400 disabled:cursor-not-allowed"
                                >
                                    {{ uploadLoading ? '⏳ 上传中...' : '⬆️ 上传图片' }}
                                </button>
                                <button
                                    @click="useDefaultImage"
                                    :class="[
                                        'flex-1 px-4 py-3 rounded-lg transition font-medium',
                                        form.useDefaultImage
                                            ? 'bg-green-500 text-white hover:bg-green-600'
                                            : 'bg-blue-500 text-white hover:bg-blue-600'
                                    ]"
                                >
                                    {{ form.useDefaultImage ? '✓ 已使用默认' : '🖼️ 使用默认图片' }}
                                </button>
                            </div>

                            <div class="flex items-start gap-2 text-xs text-gray-500">
                                <span>💡</span>
                                <div>
                                    <div>支持 JPG、PNG 格式，建议尺寸 80x80 以上，不超过 1MB</div>
                                    <div class="mt-1 text-blue-600">使用默认图片：系统将根据目标平台（QQ、微信、学习通等）自动选择合适的封面</div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <!-- 高级选项 -->
                    <div class="border-t-2 border-gray-100 pt-6">
                        <h3 class="text-lg font-semibold text-gray-800 mb-4">高级选项</h3>

                        <!-- 直跳开关 -->
                        <label class="flex items-center gap-3 p-4 bg-gray-50 rounded-lg cursor-pointer hover:bg-gray-100 transition">
                            <input
                                type="checkbox"
                                v-model="form.directJump"
                                class="w-5 h-5 text-purple-600 rounded"
                            />
                            <div class="flex-1">
                                <div class="font-medium text-gray-800">🚀 启用直接跳转</div>
                                <div class="text-sm text-gray-600 mt-1">
                                    <strong>开启：</strong>用户点击短链接或扫描二维码后，立即跳转到目标页面（QQ群、企业微信、学习通等），不显示卡片页
                                </div>
                                <div class="text-sm text-gray-600 mt-1">
                                    <strong>关闭：</strong>先显示精美的卡片页面，展示标题、描述、图片等信息，用户点击按钮后再跳转
                                </div>
                            </div>
                        </label>

                        <!-- 说明卡片 -->
                        <div class="bg-blue-50 border border-blue-200 rounded-lg p-4">
                            <div class="flex items-start gap-3">
                                <span class="text-2xl">💡</span>
                                <div class="flex-1">
                                    <div class="font-semibold text-blue-900 mb-2">使用建议</div>
                                    <ul class="text-sm text-blue-800 space-y-1">
                                        <li>• 社团招新QQ群：建议<strong>开启直跳</strong>，学生扫码直接进入QQ群确认页</li>
                                        <li>• 活动推广宣传：建议<strong>关闭直跳</strong>，先展示活动详情吸引用户</li>
                                        <li>• 课程学习通链接：建议<strong>开启直跳</strong>，学生快速进入课程页面</li>
                                    </ul>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 创建按钮 -->
                    <button
                        @click="createCard"
                        :disabled="createLoading"
                        class="w-full py-4 bg-gradient-to-r from-purple-600 to-pink-600 text-white font-bold text-lg rounded-xl hover:from-purple-700 hover:to-pink-700 transition shadow-lg disabled:from-gray-400 disabled:to-gray-400"
                    >
                        {{ createLoading ? '创建中...' : '🚀 创建卡片链接' }}
                    </button>
                </div>
            </div>

            <!-- 返回按钮 -->
            <div class="text-center mt-6">
                <button
                    @click="goToCardList"
                    class="text-purple-600 hover:text-purple-700 font-medium"
                >
                    ← 返回卡片列表
                </button>
            </div>
        </div>

        <!-- 成功弹窗 -->
        <div v-if="showSuccessModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
            <div class="bg-white rounded-2xl shadow-2xl max-w-lg w-full p-8 animate-bounce-in">
                <div class="text-center">
                    <div class="text-6xl mb-4">🎉</div>
                    <h2 class="text-3xl font-bold text-gray-800 mb-2">创建成功！</h2>
                    <p class="text-gray-600 mb-6">您的卡片链接已经创建完成</p>
                    
                    <!-- 卡片信息 -->
                    <div class="bg-gray-50 rounded-xl p-6 mb-6 text-left">
                        <div class="space-y-3">
                            <div>
                                <p class="text-sm text-gray-600">卡片链接</p>
                                <div class="flex items-center gap-2">
                                    <p class="text-lg font-semibold text-purple-600 flex-1 truncate">
                                        {{ createdCard?.shortUrl }}
                                    </p>
                                    <button
                                        @click="copyLink(createdCard?.shortUrl)"
                                        class="px-3 py-1 bg-purple-100 text-purple-600 rounded-lg hover:bg-purple-200 text-sm"
                                    >
                                        复制
                                    </button>
                                </div>
                            </div>
                            <div>
                                <p class="text-sm text-gray-600">二维码</p>
                                <div class="flex justify-center mt-2">
                                  <!-- 模板内：使用 cardApi.getQRCodeUrl(createdCard.shortCode) 作为图片 src -->
                                  <img
                                      :src="createdCard ? cardApi.getQRCodeUrl(createdCard.shortCode) : ''"
                                      alt="二维码"
                                      class="w-48 h-48 border-2 border-gray-200 rounded-lg"
                                  />

                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 操作按钮 -->
                    <div class="flex gap-3">
                        <button
                            @click="viewCard"
                            class="flex-1 py-3 bg-purple-600 text-white rounded-lg hover:bg-purple-700 font-medium"
                        >
                            查看卡片
                        </button>
                        <button
                            @click="openShareModal"
                            class="flex-1 py-3 bg-green-600 text-white rounded-lg hover:bg-green-700 font-medium"
                        >
                            分享卡片
                        </button>
                        <button
                            @click="closeModal"
                            class="flex-1 py-3 bg-gray-200 text-gray-800 rounded-lg hover:bg-gray-300 font-medium"
                        >
                            继续创建
                        </button>
                    </div>
                </div>
            </div>
        </div>

        <!-- 分享弹窗 -->
        <ShareModal
            :show="showShareModal"
            :card-info="createdCard"
            @close="closeShareModal"
            @shared="onShared"
        />
    </div>
</template>

<style scoped>
@keyframes bounce-in {
    0% {
        opacity: 0;
        transform: scale(0.9) translateY(20px);
    }
    100% {
        opacity: 1;
        transform: scale(1) translateY(0);
    }
}

.animate-bounce-in {
    animation: bounce-in 0.3s ease-out;
}

@keyframes fadeIn {
    from {
        opacity: 0;
        transform: scale(0.95);
    }
    to {
        opacity: 1;
        transform: scale(1);
    }
}

@keyframes pulse {
    0%, 100% {
        transform: scale(1);
    }
    50% {
        transform: scale(1.05);
    }
}

.fade-in {
    animation: fadeIn 0.3s ease-out;
}

.pulse-once {
    animation: pulse 0.5s ease-in-out;
}
</style>
