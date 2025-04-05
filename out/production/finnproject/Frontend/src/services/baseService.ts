import axios from 'axios';
import type { AxiosInstance, AxiosError, AxiosRequestConfig } from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

/**
 * Axios instance for making API calls.
 */
export const apiClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  },
  withCredentials: true
});

// Attach token from localStorage to every request
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token'); // Alternatively, retrieve from your user store if needed
    console.log('Request interceptor: attaching token', token);
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    console.error('Request error:', error);
    return Promise.reject(error);
  }
);

/**
 * Handles errors from API calls.
 * @param error
 * @returns {Promise<never>}
 */
const handleErrors = (error: AxiosError | any) => {
  if (error.response) {
    console.error("Backend returned code", error.response.status, "body was:", error.response.data);
    return Promise.reject({
      status: error.response.status,
      message: error.response.data.message || 'Unknown error occurred',
    });
  } else if (error.request) {
    console.error("No response received");
    return Promise.reject({
      status: 0,
      message: 'No response from server'
    });
  } else {
    console.error('Error', error.message);
    return Promise.reject({
      status: 0,
      message: error.message
    });
  }
};

export default class BaseService {
  public url: string;
  constructor(endpoint?: string) {
    this.url = endpoint ? `${API_BASE_URL}/${endpoint}` : API_BASE_URL;
  }

  async get(params = '', options: AxiosRequestConfig = {}) {
    try {
      const response = await apiClient.get(params ? `${this.url}/${params}` : this.url, this.mergeOptions(options));
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  async post(endpoint = '', data: any, options: AxiosRequestConfig = {}) {
    try {
      const fullOptions = this.mergeOptions(options);
      const response = await apiClient.post(endpoint ? `${this.url}/${endpoint}` : this.url, data, fullOptions);
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  async put(endpoint = '', data: any, options: AxiosRequestConfig = {}) {
    try {
      const response = await apiClient.put(endpoint ? `${this.url}/${endpoint}` : this.url, data, this.mergeOptions(options));
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  async delete(endpoint = '', options: AxiosRequestConfig = {}) {
    try {
      const response = await apiClient.delete(endpoint ? `${this.url}/${endpoint}` : this.url, this.mergeOptions(options));
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  async patch(endpoint = '', data: any, options: AxiosRequestConfig = {}) {
    try {
      const response = await apiClient.patch(endpoint ? `${this.url}/${endpoint}` : this.url, data, this.mergeOptions(options));
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  mergeOptions(options: AxiosRequestConfig = {}): AxiosRequestConfig {
    return {
      ...options,
      headers: {
        ...apiClient.defaults.headers.common,
        ...options.headers
      }
    };
  }
}
