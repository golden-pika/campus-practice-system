import axios from 'axios'

const request = axios.create({
    baseURL: 'http://localhost:8080',  // ← 必须和后端的端口一致！
    timeout: 5000
})

// 添加响应拦截器（可选，用于统一处理错误）
request.interceptors.response.use(
    response => response.data,
    error => {
        console.error('API Error:', error)
        return Promise.reject(error)
    }
)

export default request