import { mockAccounts } from '../data/mockData';
import axios from 'axios';

const API_BASE = 'http://localhost:8080/api/account';
// 模拟API调用 - 获取所有账号信息
export const getAccountList = () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve(mockAccounts);
    }, 500); // 模拟网络延迟
  });
};
export const login = (credentials) => {
  // 直接转发到真实后端
  return axios.post(`${API_BASE}/login`, credentials)
    .then(response => {
      // axios 会处理状态码，2xx 会进入这里
      return response.data; // 直接返回后端定义的 {success, message, data} 格式
    })
    .catch(error => {
      // 网络错误或4xx/5xx状态码会进入这里
      // 为了保持与原有Mock代码相同的接口（返回Promise，失败时reject），这里可以抛出错误
      return Promise.reject(error.response?.data || { success: false, message: '网络请求失败' });
    });
};


// 模拟API调用 - 用户注册
export const register = (userData) => {
  return new Promise((resolve, reject) => {
    setTimeout(() => {
      // 简单验证
      if (!userData.username || !userData.password || !userData.phone) {
        reject({
          success: false,
          message: "请填写完整信息"
        });
        return;
      }
      
      // 模拟手机号格式验证
      const phoneRegex = /^1[3-9]\d{9}$/;
      if (!phoneRegex.test(userData.phone)) {
        reject({
          success: false,
          message: "手机号格式不正确"
        });
        return;
      }
      
      resolve({
        success: true,
        message: "注册成功",
        data: {
          id: Date.now(),
          ...userData,
          token: `mock-jwt-token-${Date.now()}`
        }
      });
    }, 1000);
  });
};