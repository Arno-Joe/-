import request from './request'
import { ElMessage } from 'element-plus'


export const fetchUserInfo = async () => {
  try {
    let userId = localStorage.getItem('userId');

    const response = await request.get('/user/info', {
      params: { userId: userId }
    });

    if (response.code === 200 && response.data) {
      const userInfo = response.data;
      const baseUrl = import.meta.env.VITE_API_BASE_URL;
      return baseUrl + userInfo.avatar;
    } else {
      ElMessage.error('获取用户信息失败');
      return null;
    }
  } catch (error) {
    console.error('获取用户信息失败:', error);
    ElMessage.error('获取用户信息失败：' + (error.response?.data?.msg || error.message));
    return null;
  }
};