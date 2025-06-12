import axios from 'axios'

// Create axios instance
const api = axios.create({
    baseURL: 'http://localhost:8080/api/',
    timeout: 30000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// Request interceptor
api.interceptors.request.use(
    config => {
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// Response interceptor
api.interceptors.response.use(
    response => {
        return response.data
    },
    error => {
        const message = error.response?.data?.message || error.message || 'Request failed'
        return Promise.reject(new Error(message))
    }
)

// Execute code
export const executeCode = async (data) => {
    return await api.post('/code/execute', data)
}

// Get problem list
export const getProblems = async () => {
    return await api.get('/problems')
}

// Get problem details
export const getProblemDetail = async (id) => {
    return await api.get(`/problems/${id}`)
}

// Create a new problem
export const createProblem = async (problemData) => {
    return await api.post('/problems', problemData)
}