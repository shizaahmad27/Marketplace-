/**
 * @fileoverview Base service for API communication with standardized error handling.
 * Provides a foundation for all service classes to interact with the backend.
 */

import axios from 'axios';
import type { AxiosInstance, AxiosError, AxiosRequestConfig } from 'axios';

/**
 * Base URL for all API requests.
 */
const API_BASE_URL = 'http://localhost:8080/api';

/**
 * Axios instance for making API calls.
 * Configured with base URL, default headers, and credentials handling.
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
    const token = localStorage.getItem('token');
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
 * Handles errors from API calls with standardized logging and formatting.
 * Categorizes errors based on whether they're from server responses,
 * lack of response, or request setup issues.
 *
 * @param error - The error caught from an axios request
 * @returns Promise<never> A rejected promise with formatted error details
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

/**
 * Base service class that provides standardized HTTP methods for API communication.
 * All other service classes should extend this class.
 */
export default class BaseService {
  /**
   * The base URL for this service's API endpoint.
   */
  public url: string;

  /**
   * Creates a new BaseService instance.
   *
   * @param endpoint - Optional API endpoint path to append to the base URL
   */
  constructor(endpoint?: string) {
    this.url = endpoint ? `${API_BASE_URL}/${endpoint}` : API_BASE_URL;
  }

  /**
   * Performs a GET request to retrieve data.
   *
   * @param params - Path parameters to append to the URL
   * @param options - Additional request configuration options
   * @returns Promise<any> A promise that resolves to the response data
   */
  async get(params = '', options: AxiosRequestConfig = {}) {
    try {
      const response = await apiClient.get(params ? `${this.url}/${params}` : this.url, this.mergeOptions(options));
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  /**
   * Performs a POST request to create or submit data.
   *
   * @param endpoint - Additional path to append to the service URL
   * @param data - The data to send in the request body
   * @param options - Additional request configuration options
   * @returns Promise<any> A promise that resolves to the response data
   */
  async post(endpoint = '', data: any, options: AxiosRequestConfig = {}) {
    try {
      const fullOptions = this.mergeOptions(options);
      const response = await apiClient.post(endpoint ? `${this.url}/${endpoint}` : this.url, data, fullOptions);
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  /**
   * Performs a PUT request to update data.
   *
   * @param endpoint - Additional path to append to the service URL
   * @param data - The data to send in the request body
   * @param options - Additional request configuration options
   * @returns Promise<any> A promise that resolves to the response data
   */
  async put(endpoint = '', data: any, options: AxiosRequestConfig = {}) {
    try {
      const response = await apiClient.put(endpoint ? `${this.url}/${endpoint}` : this.url, data, this.mergeOptions(options));
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  /**
   * Performs a DELETE request to remove data.
   *
   * @param endpoint - Additional path to append to the service URL
   * @param options - Additional request configuration options
   * @returns Promise<any> A promise that resolves to the response data
   */
  async delete(endpoint = '', options: AxiosRequestConfig = {}) {
    try {
      const response = await apiClient.delete(endpoint ? `${this.url}/${endpoint}` : this.url, this.mergeOptions(options));
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  /**
   * Performs a PATCH request to partially update data.
   *
   * @param endpoint - Additional path to append to the service URL
   * @param data - The data to send in the request body
   * @param options - Additional request configuration options
   * @returns Promise<any> A promise that resolves to the response data
   */
  async patch(endpoint = '', data: any, options: AxiosRequestConfig = {}) {
    try {
      const response = await apiClient.patch(endpoint ? `${this.url}/${endpoint}` : this.url, data, this.mergeOptions(options));
      return response.data;
    } catch (error) {
      return handleErrors(error);
    }
  }

  /**
   * Merges custom options with default headers and configurations.
   *
   * @param options - Custom request options to merge
   * @returns AxiosRequestConfig Merged request configuration
   */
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
