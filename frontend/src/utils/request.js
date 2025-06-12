import axios from 'axios'

// 创建axios实例
const request = axios.create({
    baseURL: 'http://localhost:8080/api', // 直接使用后端完整URL
    timeout: 10000,
    withCredentials: false
})

// 获取Cookie的工具函数
const getCookie = (name) => {
    const value = `; ${document.cookie}`
    const parts = value.split(`; ${name}=`)
    if (parts.length === 2) return parts.pop().split(';').shift()
    return null
}

// 请求拦截器
request.interceptors.request.use(
    (config) => {
        console.log('=== 请求拦截器被调用 ===');
        console.log('请求URL:', config.url);
        console.log('请求方法:', config.method);
        console.log('请求数据:', config.data);

        // 从cookie中获取token
        const token = getCookie('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
            console.log('添加Authorization头:', config.headers.Authorization);
        } else {
            console.log('未找到token');
        }

        return config
    },
    (error) => {
        console.error('请求拦截器错误:', error);
        return Promise.reject(error)
    }
)

// 响应拦截器
request.interceptors.response.use(
    (response) => {
        console.log('收到响应:', response.status, response.data);
        return response
    },
    (error) => {
        console.error('响应拦截器错误:', error);

        if (error.response) {
            const { status, data } = error.response
            console.error('错误状态码:', status);
            console.error('错误数据:', data);

            switch (status) {
                case 401:
                    throw new Error('未授权，请重新登录')
                case 403:
                    throw new Error('权限不足')
                case 404:
                    throw new Error('请求的资源不存在')
                case 500:
                    throw new Error('服务器内部错误')
                default:
                    throw new Error(data?.message || `请求失败 (${status})`)
            }
        } else if (error.request) {
            throw new Error('网络错误，请检查网络连接')
        } else {
            throw new Error('请求配置错误')
        }
    }
)

// 导出常用的请求方法
export const api = {
    get: (url, params = {}) => {
        console.log('=== api.get 被调用 ===', url, params);
        return request.get(url, { params });
    },
    post: (url, data = {}) => {
        console.log('=== api.post 被调用 ===', url, data);
        return request.post(url, data);
    },
    put: (url, data = {}) => {
        console.log('=== api.put 被调用 ===', url, data);
        return request.put(url, data);
    },
    delete: (url) => {
        console.log('=== api.delete 被调用 ===', url);
        return request.delete(url);
    },
    upload: (url, formData) => {
        console.log('=== api.upload 被调用 ===', url, formData);
        return request.post(url, formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
    }
}

export default request