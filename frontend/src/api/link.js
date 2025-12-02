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
            // Token 失效，清除所有 Cookie 并跳转到登录页
            document.cookie.split(";").forEach(c => {
                document.cookie = c.replace(/^ +/, "").replace(/=.*/, "=;expires=" + new Date().toUTCString() + ";path=/")
            })
            window.location.href = '/login'
        }
        return Promise.reject(error)
    }
)

export const linkApi = {
    /**
     * 创建短链接
     * POST /api/links
     */
    createLink: (data) => {
        return apiClient.post('/api/links', data)
    },

    /**
     * 获取当前用户的所有短链接
     * GET /api/links/user/me
     */
    getMyLinks: () => {
        return apiClient.get('/api/links/user/me')
    },

    /**
     * 获取短链接详情
     * GET /api/links/{shortCode}
     */
    getLinkDetail: (shortCode) => {
        return apiClient.get(`/api/links/${shortCode}`)
    },

    /**
     * 更新短链接
     * PUT /api/links/{shortCode}
     */
    updateLink: (shortCode, data) => {
        return apiClient.put(`/api/links/${shortCode}`, data)
    },

    /**
     * 删除短链接
     * DELETE /api/links/{shortCode}
     */
    deleteLink: (shortCode) => {
        return apiClient.delete(`/api/links/${shortCode}`)
    },

    /**
     * 生成二维码 URL（不需要额外传 token，浏览器会自动携带 Cookie）
     */
    generateQRCode: (shortCode) => {
        return `${API_BASE_URL}/api/links/${shortCode}/qrcode`
    },

    /**
     * 获取统计数据
     * GET /api/stats/{shortCode}
     */
    getStats: (shortCode) => {
        return apiClient.get(`/api/stats/${shortCode}`)
    },

    /**
     * 获取访问趋势（7天）
     * GET /api/stats/{shortCode}/trend/7days
     */
    getTrend7Days: (shortCode) => {
        return apiClient.get(`/api/stats/${shortCode}/trend/7days`)
    },

    /**
     * 获取访问趋势（30天）
     * GET /api/stats/{shortCode}/trend/30days
     */
    getTrend30Days: (shortCode) => {
        return apiClient.get(`/api/stats/${shortCode}/trend/30days`)
    },

    /**
     * 获取浏览器统计
     * GET /api/stats/{shortCode}/browser
     */
    getBrowserStats: (shortCode) => {
        return apiClient.get(`/api/stats/${shortCode}/browser`)
    },

    /**
     * 获取操作系统统计
     * GET /api/stats/{shortCode}/os
     */
    getOsStats: (shortCode) => {
        return apiClient.get(`/api/stats/${shortCode}/os`)
    },

    /**
     * 获取来源统计
     * GET /api/stats/{shortCode}/referer
     */
    getRefererStats: (shortCode) => {
        return apiClient.get(`/api/stats/${shortCode}/referer`)
    }
}

export const cardApi = {
    /**
     * 创建卡片链接
     * POST /api/cards
     */
    createCard: (data) => {
        return apiClient.post('/api/cards', data)
    },

    /**
     * 获取当前用户的所有卡片
     * GET /api/cards/my
     */
    getMyCards: () => {
        return apiClient.get('/api/cards/my')
    },

    /**
     * 获取卡片详情
     * GET /api/cards/{shortCode}
     */
    getCardDetail: (shortCode) => {
        return apiClient.get(`/api/cards/${shortCode}`)
    },

    /**
     * 删除卡片
     * DELETE /api/cards/{shortCode}
     */
    deleteCard: (shortCode) => {
        return apiClient.delete(`/api/cards/${shortCode}`)
    },

    /**
     * 上传卡片封面图片
     * POST /api/cards/upload-image
     */
    uploadImage: (file) => {
        const formData = new FormData()
        formData.append('file', file)
        return apiClient.post('/api/cards/upload-image', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
    },

    /**
     * 生成卡片二维码 URL
     */
    getQRCodeUrl: (shortCode) => {
        return `${API_BASE_URL}/api/cards/${shortCode}/qrcode`
    },

    /**
     * 记录卡片分享
     * POST /api/cards/{shortCode}/share
     */
    recordShare: (shortCode) => {
        return apiClient.post(`/api/cards/${shortCode}/share`)
    }
}
