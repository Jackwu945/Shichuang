<script setup>
import { ref, computed } from 'vue'
import { cardApi } from '../../api/card.js'

const props = defineProps({
    show: {
        type: Boolean,
        default: false
    },
    cardInfo: {
        type: Object,
        required: true
    }
})

const emit = defineEmits(['close', 'shared'])

// 分享选项
const shareOptions = [
    { 
        platform: 'wechat', 
        name: '微信', 
        icon: '💬', 
        color: 'bg-green-500',
        description: '分享到微信好友或朋友圈'
    },
    { 
        platform: 'qq', 
        name: 'QQ', 
        icon: '🐧', 
        color: 'bg-blue-500',
        description: '分享到QQ好友或QQ空间'
    },
    { 
        platform: 'xuexitong', 
        name: '学习通', 
        icon: '📚', 
        color: 'bg-orange-500',
        description: '分享到学习通课程群'
    },
    { 
        platform: 'link', 
        name: '复制链接', 
        icon: '🔗', 
        color: 'bg-gray-500',
        description: '复制链接到剪贴板'
    },
    { 
        platform: 'qrcode', 
        name: '二维码', 
        icon: '📱', 
        color: 'bg-purple-500',
        description: '下载或分享二维码图片'
    }
]

// 分享统计
const shareStats = ref({
    wechat: 0,
    qq: 0,
    xuexitong: 0,
    link: 0,
    qrcode: 0
})

// 分享链接
const shareUrl = computed(() => {
    return props.cardInfo?.shortUrl || ''
})

// 分享到微信
const shareToWechat = async () => {
    try {
        // 记录分享
        await cardApi.recordShare(props.cardInfo.shortCode)
        shareStats.value.wechat++
        
        // 检查是否支持Web Share API
        if (navigator.share) {
            await navigator.share({
                title: props.cardInfo.title,
                text: props.cardInfo.description || '',
                url: shareUrl.value
            })
            alert('分享成功！')
        } else {
            // 降级方案：复制链接
            await copyLink()
            alert('链接已复制，请在微信中粘贴分享！')
        }
        
        emit('shared', 'wechat')
    } catch (error) {
        if (error.name !== 'AbortError') {
            console.error('分享失败:', error)
        }
    }
}

// 分享到QQ
const shareToQQ = async () => {
    try {
        // 记录分享
        await cardApi.recordShare(props.cardInfo.shortCode)
        shareStats.value.qq++
        
        // QQ分享链接
        const qqShareUrl = `https://connect.qq.com/widget/shareqq/index.html?url=${encodeURIComponent(shareUrl.value)}&title=${encodeURIComponent(props.cardInfo.title)}&desc=${encodeURIComponent(props.cardInfo.description || '')}`
        
        window.open(qqShareUrl, '_blank', 'width=600,height=400')
        emit('shared', 'qq')
    } catch (error) {
        console.error('分享失败:', error)
        alert('分享失败，请稍后重试')
    }
}

// 分享到学习通
const shareToXuexitong = async () => {
    try {
        // 记录分享
        await cardApi.recordShare(props.cardInfo.shortCode)
        shareStats.value.xuexitong++
        
        // 学习通分享（复制链接）
        await copyLink()
        alert('链接已复制，请在学习通中粘贴分享！')
        emit('shared', 'xuexitong')
    } catch (error) {
        console.error('分享失败:', error)
        alert('分享失败，请稍后重试')
    }
}

// 复制链接
const copyLink = async () => {
    try {
        await navigator.clipboard.writeText(shareUrl.value)
        await cardApi.recordShare(props.cardInfo.shortCode)
        shareStats.value.link++
        alert('链接已复制到剪贴板！')
        emit('shared', 'link')
    } catch (error) {
        console.error('复制失败:', error)
        alert('复制失败，请手动复制')
    }
}

// 下载二维码
const downloadQRCode = async () => {
    try {
        await cardApi.recordShare(props.cardInfo.shortCode)
        shareStats.value.qrcode++
        
        // 创建下载链接
        const link = document.createElement('a')
        link.href = props.cardInfo.qrCodeUrl
        link.download = `qrcode_${props.cardInfo.shortCode}.png`
        link.click()
        
        emit('shared', 'qrcode')
    } catch (error) {
        console.error('下载失败:', error)
        alert('下载失败，请稍后重试')
    }
}

// 处理分享
const handleShare = (platform) => {
    switch (platform) {
        case 'wechat':
            shareToWechat()
            break
        case 'qq':
            shareToQQ()
            break
        case 'xuexitong':
            shareToXuexitong()
            break
        case 'link':
            copyLink()
            break
        case 'qrcode':
            downloadQRCode()
            break
    }
}

// 关闭弹窗
const close = () => {
    emit('close')
}
</script>

<template>
    <div v-if="show" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4" @click.self="close">
        <div class="bg-white rounded-2xl shadow-2xl max-w-2xl w-full p-8 animate-slide-up">
            <!-- 头部 -->
            <div class="flex justify-between items-start mb-6">
                <div>
                    <h2 class="text-2xl font-bold text-gray-800">分享卡片</h2>
                    <p class="text-gray-600 mt-1">{{ cardInfo.title }}</p>
                </div>
                <button @click="close" class="text-gray-400 hover:text-gray-600 text-2xl">
                    ✕
                </button>
            </div>

            <!-- 二维码预览 -->
            <div class="bg-gradient-to-br from-purple-50 to-pink-50 rounded-xl p-6 mb-6 text-center">
                <img
                    :src="cardInfo.qrCodeUrl"
                    alt="二维码"
                    class="w-48 h-48 mx-auto bg-white p-4 rounded-xl shadow-md"
                />
                <p class="text-sm text-gray-600 mt-3">扫描二维码访问卡片</p>
            </div>

            <!-- 链接展示 -->
            <div class="bg-gray-50 rounded-xl p-4 mb-6">
                <div class="flex items-center gap-3">
                    <input
                        :value="shareUrl"
                        readonly
                        class="flex-1 px-4 py-2 bg-white border border-gray-200 rounded-lg text-sm font-mono text-gray-700"
                    />
                    <button
                        @click="copyLink"
                        class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition whitespace-nowrap"
                    >
                        复制
                    </button>
                </div>
            </div>

            <!-- 分享选项 -->
            <div class="space-y-3">
                <p class="text-sm font-semibold text-gray-700 mb-3">选择分享方式</p>
                <div class="grid grid-cols-2 gap-3">
                    <button
                        v-for="option in shareOptions"
                        :key="option.platform"
                        @click="handleShare(option.platform)"
                        class="flex items-center gap-4 p-4 border-2 border-gray-200 rounded-xl hover:border-blue-500 hover:bg-blue-50 transition group"
                    >
                        <div :class="option.color" class="w-12 h-12 rounded-full flex items-center justify-center text-2xl group-hover:scale-110 transition">
                            {{ option.icon }}
                        </div>
                        <div class="flex-1 text-left">
                            <div class="font-semibold text-gray-800">{{ option.name }}</div>
                            <div class="text-xs text-gray-500">{{ option.description }}</div>
                        </div>
                    </button>
                </div>
            </div>

            <!-- 分享统计 -->
            <div v-if="Object.values(shareStats).some(v => v > 0)" class="mt-6 pt-6 border-t border-gray-200">
                <p class="text-sm font-semibold text-gray-700 mb-3">分享统计</p>
                <div class="flex gap-4 text-center">
                    <div v-for="(value, key) in shareStats" :key="key" v-show="value > 0" class="flex-1">
                        <div class="text-2xl font-bold text-blue-600">{{ value }}</div>
                        <div class="text-xs text-gray-600">{{ key }}</div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
@keyframes slide-up {
    from {
        opacity: 0;
        transform: translateY(20px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.animate-slide-up {
    animation: slide-up 0.3s ease-out;
}
</style>

