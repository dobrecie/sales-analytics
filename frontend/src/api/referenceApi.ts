import apiClient from './apiClient';
import type {
  Client,
  ClientRequest,
  DealStage,
  DealStageRequest,
  Department,
  DepartmentRequest,
  KpiType,
  KpiTypeRequest,
  Manager,
  ManagerRequest,
} from '../types';

/** Фабрика CRUD-методов для простых справочников. */
function crud<T, R>(path: string) {
  return {
    getAll: () => apiClient.get<T[]>(path).then((r) => r.data),
    create: (data: R) => apiClient.post<T>(path, data).then((r) => r.data),
    update: (id: number, data: R) => apiClient.put<T>(`${path}/${id}`, data).then((r) => r.data),
    remove: (id: number) => apiClient.delete(`${path}/${id}`),
  };
}

export const clientApi = crud<Client, ClientRequest>('/clients');
export const departmentApi = crud<Department, DepartmentRequest>('/departments');
export const stageApi = crud<DealStage, DealStageRequest>('/deal-stages');
export const kpiTypeApi = crud<KpiType, KpiTypeRequest>('/kpi-types');

export const managerApi = {
  getAll: (activeOnly = false) =>
    apiClient.get<Manager[]>('/managers', { params: { activeOnly } }).then((r) => r.data),
  update: (id: number, data: ManagerRequest) => apiClient.put<Manager>(`/managers/${id}`, data).then((r) => r.data),
};
