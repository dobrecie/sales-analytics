import apiClient from './apiClient';
import type { ChangeStageRequest, Deal, DealRequest, DealStageHistory } from '../types';

export const dealApi = {
  getAll: (managerId?: number) =>
    apiClient.get<Deal[]>('/deals', { params: { managerId } }).then((r) => r.data),
  create: (data: DealRequest) => apiClient.post<Deal>('/deals', data).then((r) => r.data),
  update: (id: number, data: DealRequest) => apiClient.put<Deal>(`/deals/${id}`, data).then((r) => r.data),
  remove: (id: number) => apiClient.delete(`/deals/${id}`),
  changeStage: (id: number, data: ChangeStageRequest) =>
    apiClient.patch<Deal>(`/deals/${id}/stage`, data).then((r) => r.data),
  history: (id: number) => apiClient.get<DealStageHistory[]>(`/deals/${id}/history`).then((r) => r.data),
};
