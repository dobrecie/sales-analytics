export interface AuthRequest {
  login: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  role: string;
  fullName: string;
}

export interface User {
  id: number;
  login: string;
  fullName: string;
  email: string;
  role: string;
  isActive: boolean;
}

export interface Deal {
  id: number;
  name: string;
  clientName: string;
  managerName: string;
  amount: number;
  stageName: string;
  createdDate: string;
  closedDate?: string;
}

export interface KpiResult {
  managerName: string;
  periodStart: string;
  periodEnd: string;
  revenue: number;
  wonCount: number;
  avgCheck: number;
  conversion: number;
  planValue?: number;
  planPercent?: number;
  deviation?: number;
}