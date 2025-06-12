import axios from 'axios'

// 创建axios实例
const api = axios.create({
    baseURL: '/api',
    timeout: 30000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// 请求拦截器
api.interceptors.request.use(
    config => {
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// 响应拦截器
api.interceptors.response.use(
    response => {
        return response.data
    },
    error => {
        const message = error.response?.data?.message || error.message || '请求失败'
        return Promise.reject(new Error(message))
    }
)

// 执行代码
export const executeCode = async (data) => {
    return await api.post('/code/execute', data)
}

// 获取题目列表
export const getProblems = async () => {
    return await api.get('/problems')
}

// 获取题目详情
export const getProblemDetail = async (id) => {
    return await api.get(`/problems/${id}`)
} 