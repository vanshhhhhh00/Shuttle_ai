import axios from 'axios';

const API_BASE_URL = '/api'; // Proxied by Vite → http://localhost:8081/api

const api = axios.create({
  baseURL: API_BASE_URL,
});

// Add a request interceptor to attach JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

export default api;
