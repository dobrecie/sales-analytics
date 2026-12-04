import apiClient from './apiClient';
import type {
  Analysis,
  Dashboard,
  KpiResult,
  ManagerKpi,
  PeriodParams,
  Plan,
  PlanRequest,
  Report,
  ReportType,
} from '../types';

export const kpiApi = {
  getDashboard: (params: PeriodParams) =>
    apiClient.get<Dashboard>('/dashboard', { params }).then((r) => r.data),
  getManagerKpi: (managerId: number, params: PeriodParams) =>
    apiClient.get<ManagerKpi>(`/manager/${managerId}/kpi`, { params }).then((r) => r.data),
};

export const planApi = {
  getAll: (params: Partial<PeriodParams> & { managerId?: number }) =>
    apiClient.get<Plan[]>('/plans', { params }).then((r) => r.data),
  create: (data: PlanRequest) => apiClient.post<Plan>('/plans', data).then((r) => r.data),
  update: (id: number, data: PlanRequest) => apiClient.put<Plan>(`/plans/${id}`, data).then((r) => r.data),
  remove: (id: number) => apiClient.delete(`/plans/${id}`),
};

export const analysisApi = {
  analyze: (params: PeriodParams & { managerId?: number }) =>
    apiClient.get<Analysis>('/analysis', { params }).then((r) => r.data),
  snapshots: () => apiClient.get<KpiResult[]>('/analysis/snapshots').then((r) => r.data),
  saveSnapshot: (params: PeriodParams) =>
    apiClient.post<KpiResult[]>('/analysis/snapshots', null, { params }).then((r) => r.data),
  removeSnapshot: (id: number) => apiClient.delete(`/analysis/snapshots/${id}`),
};

export const reportApi = {
  get: (params: PeriodParams & { type: ReportType; managerId?: number }) =>
    apiClient.get<Report>('/reports', { params }).then((r) => r.data),
};
