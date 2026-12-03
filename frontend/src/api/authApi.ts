import apiClient from './apiClient';
import type { AuthRequest, AuthResponse } from '../types';

export const authApi = {
  login: (data: AuthRequest) =>
    apiClient.post<AuthResponse>('/auth/login', data),
};