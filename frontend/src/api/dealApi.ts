import apiClient from './apiClient';
import type { Deal } from '../types';

export const dealApi = {
  getAll: () => apiClient.get<Deal[]>('/deals'),
  getByManager: (managerId: number) =>
    apiClient.get<Deal[]>(`/manager/${managerId}/deals`),
};