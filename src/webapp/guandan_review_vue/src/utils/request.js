import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import router from '../router'


//113.44.158.129
//import.meta.env.VITE_API_BASE_URL
const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://113.44.158.129:8082'
const TIMEOUT = parseInt(import.meta.env.VITE_REQUEST_TIMEOUT) || 80000

const request = axios.create({
  baseURL: BASE_URL,
  timeout: TIMEOUT,
  headers: {
    'Content-Type': 'application/json',
    'X-User-Id': '1001'
  }
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    ElMessage.error('请求异常，请稍后重试')
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response) => {
    if (response.data instanceof Blob) {
      return response;
    }

    const res = response.data;
    if (res.code !== 200) {
      ElMessage.error(res.msg || '请求失败');
      return Promise.reject(res);
    }
    return res;
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('username');
      ElMessageBox.confirm('登录状态已过期，请重新登录', '提示', {
        confirmButtonText: '确定',
        type: 'warning'
      }).then(() => {
        router.push('/');
      });
    }
    ElMessage.error(error.response?.data?.msg || '网络错误');
    return Promise.reject(error);
  }
);

export default request
export { BASE_URL }