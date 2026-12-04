import apiClient from './apiClient';
import type { AuthRequest, AuthResponse, Profile, UpdateProfileRequest } from '../types';

export const authApi = {
  login: (data: AuthRequest) => apiClient.post<AuthResponse>('/auth/login', data).then((r) => r.data),
};

export const profileApi = {
  get: () => apiClient.get<Profile>('/profile').then((r) => r.data),
  update: (data: UpdateProfileRequest) => apiClient.put<Profile>('/profile', data).then((r) => r.data),
};
