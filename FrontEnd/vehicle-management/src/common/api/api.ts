import axios, { AxiosResponse, InternalAxiosRequestConfig } from 'axios';
import { baseURL } from './base';
import { Toast } from 'antd-mobile';

// 定义响应数据类型
interface ApiResponse<T = any> {
  ok: boolean;
  data: T;
  msg?: string;
}

// 创建请求实例
const request = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'application/json'
  }
});

const uploadRequest = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'multipart/form-data'
  },
  timeout: 1000 * 60 * 5
});

// 请求拦截器
const handleRequest = (config: InternalAxiosRequestConfig) => {
  if (config.url && !config.url.includes('v1')) {
    config.url = config.url.replace('/snapp/', '/snapp/v1/');
  }
  if (config.method?.toLowerCase() === 'post' && config.data) {
    config.data = JSON.stringify(config.data);
  }
  if (config.auth) {
    const { username, password } = config.auth;
    config.headers.Authorization = `Basic ${btoa(`${username}:${password}`)}`;
  }
  return config;
};

const handleUploadRequest = (config: InternalAxiosRequestConfig) => {
  if (config.url && !config.url.includes('v1')) {
    config.url = config.url.replace('/snapp/', '/snapp/v1/');
  }
  if (config.auth) {
    const { username, password } = config.auth;
    config.headers.Authorization = `Basic ${btoa(`${username}:${password}`)}`;
  }
  return config;
};

// 错误处理
const handleError = (error: any) => {
  const errorMsg = error.response?.data?.msg || error.message || '请求失败';
  Toast.show({
    icon: 'fail',
    content: errorMsg
  });
  throw errorMsg; // 抛出错误，让调用方可以捕获
};

// 响应处理
const handleResponse = <T>(response: AxiosResponse<ApiResponse<T>>) => {
  const { data } = response;
  if (!data.ok) {
    const error = new Error(data.msg || '请求失败');
    return Promise.reject(error);
  }
  return data.data;
};

const handleUploadResponse = (response: AxiosResponse<any>) => {
  if (!response.data.data || !response.data.files || response.data.data.result !== 'ok') {
    const error = new Error(response.data?.data?.msg || '上传失败');
    return Promise.reject(error);
  }
  return response.data.data.data.attrs.url;
};

// 添加拦截器
request.interceptors.request.use(handleRequest, handleError);
request.interceptors.response.use(handleResponse, handleError);

uploadRequest.interceptors.request.use(handleUploadRequest, handleError);
uploadRequest.interceptors.response.use(handleUploadResponse, handleError);

// 导出请求方法
export const http = {
  get: <T>(url: string, params?: object, config?: object) =>
    request.get<ApiResponse<T>, T>(url, { ...config, params }),

  post: <T>(url: string, data?: object | null, config?: object) =>
    request.post<ApiResponse<T>, T>(url, data || undefined, config),

  put: <T>(url: string, data?: object, config?: object) =>
    request.put<ApiResponse<T>, T>(url, data, config),

  delete: <T>(url: string, config?: object) => request.delete<ApiResponse<T>, T>(url, config)
};

export const uploadHttp = (url: string, formData: FormData, config?: object): Promise<string> =>
  uploadRequest.post<any>(url, formData, config).then((response: any) => response);

export default {
  http,
  uploadHttp
};
