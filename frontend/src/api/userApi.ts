import apiClient from './apiClient';
import type { CreateUserRequest, UpdateUserRequest, User } from '../types';

export const userApi = {
  getAll: () => apiClient.get<User[]>('/admin/users').then((r) => r.data),
  create: (data: CreateUserRequest) => apiClient.post<User>('/admin/users', data).then((r) => r.data),
  update: (id: number, data: UpdateUserRequest) =>
    apiClient.put<User>(`/admin/users/${id}`, data).then((r) => r.data),
  toggleActive: (id: number) => apiClient.patch<User>(`/admin/users/${id}/toggle-active`).then((r) => r.data),
};
