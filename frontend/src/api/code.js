import axios from 'axios'

// Create axios instance
// 后期开发全部给我传入token，参照getStudentCourses方法！！！接口也要更新！！！

// Helper function to get token from cookies
const getTokenFromCookies = () => {
    const match = document.cookie.match(new RegExp('(^| )token=([^;]+)'))
    return match ? match[2] : null
}

const api = axios.create({
    baseURL: '/api/',
    timeout: 30000,
    headers: {
        'Content-Type': 'application/json'
    }
})

// Request interceptor
api.interceptors.request.use(
    config => {
        const token = getTokenFromCookies()
        if (token) {
            config.headers['Authorization'] = `${token}`
        }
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

// fetch student's courses
export const getStudentCourses = async () => {
    return await api.get('/enrollments/student/courses')
}

// Get problems by course ID
export const getProblemsByCourseId = async (courseId) => {
    if (!courseId) {
        throw new Error('Course ID is required');
    }

    console.log('API: Calling getProblemsByCourseId with courseId:', courseId);
    const url = `/problems/course/${courseId}`;
    console.log('API: Request URL:', url);

    const result = await api.get(url);
    console.log('API: Response:', result);

    return result;
}