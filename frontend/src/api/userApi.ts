import apiClient from './apiClient';
import type { User } from '../types';

export interface CreateUserRequest {
  login: string;
  password: string;
  fullName: string;
  email: string;
  role: string;
}

export const userApi = {
  getAll: () => apiClient.get<User[]>('/admin/users'),
  toggleActive: (id: number) =>
    apiClient.patch<User>(`/admin/users/${id}/toggle-active`),
  create: (data: CreateUserRequest) =>
    apiClient.post<User>('/admin/users', data),
};