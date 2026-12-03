import apiClient from './apiClient';

export interface DashboardData {
  totalRevenue: number;
  totalDeals: number;
  wonDeals: number;
  conversionRate: number;
  avgCheck: number;
  monthlySales: { month: string; revenue: number; dealsCount: number }[];
  stageDistribution: { stageName: string; count: number; totalAmount: number }[];
  topManagers: { managerName: string; revenue: number; dealsCount: number; conversionRate: number }[];
}

export const kpiApi = {
  getDashboard: () => apiClient.get<DashboardData>('/dashboard'),
};