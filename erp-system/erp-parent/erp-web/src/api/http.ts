import axios, { type AxiosInstance, type AxiosRequestConfig, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios';
import { message } from 'antd';
import { getToken, clearAuthStorage } from '@/utils/storage';
import type { ApiResponse } from '@/types/api';

// 获取基础URL
const getBaseURL = () => {
  return import.meta.env.VITE_API_BASE_URL || '/dev-api';
};

// 创建axios实例
const http: AxiosInstance = axios.create({
  baseURL: getBaseURL(),
  timeout: 60000,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
  },
});

// 请求拦截器
http.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 注入Authorization Bearer Token
    const token = getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
http.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const { data } = response;
    
    // 处理统一响应格式 { code, message, data, timestamp }
    if (data.code !== 200) {
      // 业务错误
      message.error(data.message || '操作失败');
      return Promise.reject(new Error(data.message || '操作失败'));
    }
    
    return response;
  },
  (error) => {
    if (error.response) {
      const { status, data } = error.response;
      
      switch (status) {
        case 401:
          // 未授权，清除token并跳转到登录页
          message.error('登录已过期，请重新登录');
          clearAuthStorage();
          window.location.href = '/login';
          break;
        case 403:
          message.error('没有权限访问该资源');
          break;
        case 404:
          message.error('请求的资源不存在');
          break;
        case 500:
          message.error(data?.message || '服务器内部错误');
          break;
        default:
          message.error(data?.message || `请求失败: ${status}`);
      }
    } else if (error.request) {
      message.error('网络请求失败，请检查网络连接');
    } else {
      message.error(error.message || '请求发生错误');
    }
    
    return Promise.reject(error);
  }
);

// 封装请求方法
export const get = <T = any>(url: string, config?: AxiosRequestConfig): Promise<T> => {
  return http.get<ApiResponse<T>>(url, config).then((res) => res.data.data);
};

export const post = <T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
  return http.post<ApiResponse<T>>(url, data, config).then((res) => res.data.data);
};

export const put = <T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
  return http.put<ApiResponse<T>>(url, data, config).then((res) => res.data.data);
};

export const patch = <T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> => {
  return http.patch<ApiResponse<T>>(url, data, config).then((res) => res.data.data);
};

export const del = <T = any>(url: string, config?: AxiosRequestConfig): Promise<T> => {
  return http.delete<ApiResponse<T>>(url, config).then((res) => res.data.data);
};

// 导出axios实例和原始方法
export { http };
export default http;
