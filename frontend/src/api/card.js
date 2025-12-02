import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

// Helper function to get cookie
const getCookie = (name) => {
    const value = `; ${document.cookie}`
    const parts = value.split(`; ${name}=`)
    if (parts.length === 2) return parts.pop().split(';').shift()
    return null
}

// 创建 axios 实例
const api = axios.create({
    baseURL: API_BASE_URL,
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    },
    withCredentials: true  // 重要：允许携带 Cookie
})

// 请求拦截器：添加 Token
api.interceptors.request.use(
    config => {
        const token = getCookie('token')
        if (token) {
            // 添加 Bearer 前缀
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => Promise.reject(error)
)

// 响应拦截器：统一处理错误
api.interceptors.response.use(
    response => response.data,
    error => {
        if (error.response?.status === 401) {
            // Token 失效，清除所有 Cookie 并跳转到登录页
            document.cookie.split(";").forEach(c => {
                document.cookie = c.replace(/^ +/, "").replace(/=.*/, "=;expires=" + new Date().toUTCString() + ";path=/")
            })
            window.location.href = '/login'
        }
        return Promise.reject(error)
    }
)

export const cardApi = {
    // 创建卡片链接
    createCard(data) {
        return api.post('/cards', data)
    },

    // 上传图片
    uploadImage(file) {
        const formData = new FormData()
        formData.append('file', file)
        return api.post('/cards/upload-image', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
    },

    // 获取卡片详情
    getCardDetail(shortCode) {
        return api.get(`/cards/${shortCode}`)
    },

    // 获取当前用户的所有卡片（基于 token）
    getMyCards() {
        return api.get('/cards/my')
    },

    // 获取当前用户状态为1的卡片（可选择的卡片）
    getActiveCards() {
        return api.get('/cards/my?status=1')
    },

    // 获取有短链接但没有卡片的记录（用于补充卡片信息）
    getLinksWithoutCards() {
        return api.get('/links/without-cards')
    },

    // 删除卡片
    deleteCard(shortCode) {
        return api.delete(`/cards/${shortCode}`)
    },

    // 获取二维码
    getQRCodeUrl(shortCode) {
        return `/api/cards/${shortCode}/qrcode`
    },

    // 记录分享
    recordShare(shortCode) {
        return api.post(`/cards/${shortCode}/share`)
    },

    // 分享卡片到不同平台
    shareCard(shortCode, platform, shareUrl) {
        return api.post(`/cards/${shortCode}/share`, {
            platform,
            shareUrl
        })
    }
}
