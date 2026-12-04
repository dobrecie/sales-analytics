import axios, { type AxiosError } from 'axios';
import type { ApiError } from '../types';

export const TOKEN_KEY = 'token';
export const USER_KEY = 'user';
/** Событие «проверь сессию»: 403 может означать, что администратор сменил пользователю роль. */
export const SESSION_CHECK_EVENT = 'session-check';

const apiClient = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

// SEC-3: JWT передаётся в заголовке Authorization: Bearer
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// 401 (токен истёк/учётная запись заблокирована) — выходим на страницу входа.
// Запрос самого входа не трогаем: там 401 означает «неверный пароль».
apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiError>) => {
    const isLoginRequest = error.config?.url?.includes('/auth/login');
    if (error.response?.status === 401 && !isLoginRequest) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    if (error.response?.status === 403 && !error.config?.url?.includes('/profile')) {
      window.dispatchEvent(new Event(SESSION_CHECK_EVENT));
    }
    return Promise.reject(error);
  },
);

export default apiClient;
