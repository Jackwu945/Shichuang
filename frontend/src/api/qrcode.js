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
const apiClient = axios.create({
    baseURL: API_BASE_URL,
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    },
    withCredentials: true  // 重要：允许携带 Cookie
})

// 请求拦截器：添加 Token
apiClient.interceptors.request.use(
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
     * 生成直链二维码
     * POST /api/qrcode/direct
     */
    generateDirectQRCode: (data) => {
        return apiClient.post('/api/qrcode/direct', data)
    }
}
