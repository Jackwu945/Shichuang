import axios from 'axios'
import { useRouter } from 'vue-router'

const request = axios.create({
    baseURL: '/api',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// 请求拦截器 - 添加 Token
request.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// 响应拦截器 - 处理错误
request.interceptors.response.use(
    response => {
        return response.data
    },
    error => {
        // 对于 400、401 等业务错误,返回后端的错误信息
        if (error.response && error.response.data) {
            // 返回 resolve 而不是 reject,让前端可以获取到后端的 message
            return Promise.resolve({
                code: error.response.data.code || error.response.status,
                message: error.response.data.message || '请求失败',
                data: null
            })
        }
        // 网络错误等其他情况才 reject
        return Promise.reject(error.message || '网络错误')
    }
)

export default request

