import axios from 'axios'

// Helper function to get cookie
const getCookie = (name) => {
    const value = `; ${document.cookie}`
    const parts = value.split(`; ${name}=`)
    if (parts.length === 2) return parts.pop().split(';').shift()
    return null
}

// 创建 axios 实例
const apiClient = axios.create({
    baseURL: '/api',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    },
    withCredentials: true
})

// 请求拦截器：添加 Token
apiClient.interceptors.request.use(
    config => {
        const token = getCookie('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => Promise.reject(error)
)

// 响应拦截器：统一处理错误
apiClient.interceptors.response.use(
    response => response.data,
    error => {
        if (error.response?.status === 401) {
            document.cookie.split(";").forEach(c => {
                document.cookie = c.replace(/^ +/, "").replace(/=.*/, "=;expires=" + new Date().toUTCString() + ";path=/")
            })
            window.location.href = '/login'
        }
        return Promise.reject(error)
    }
)

export const qrcodeApi = {
    /**
     * 创建卡片链接（用于生成二维码）
     * POST /api/cards
     */
    createCardLink: (data) => {
        return apiClient.post('/cards', data)
    },

    /**
     * 获取卡片二维码图片URL
     * @param {string} shortCode - 短代码
     * @returns {string} 二维码图片URL
     */
    getCardQRCodeUrl(shortCode) {
        return `/api/cards/${shortCode}/qrcode?t=${Date.now()}`
    }
}
