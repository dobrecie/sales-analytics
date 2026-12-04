// ==========================================
// Типы DTO, совпадающие с ответами backend (пакет by.bsuir.sales.dto)
// ==========================================

export type Role = 'ADMIN' | 'HEAD' | 'MANAGER';

export type CompletionStatus = 'SUCCESS' | 'WARNING' | 'DANGER';

/** Единый формат ошибки API. */
export interface ApiError {
  code: string;
  message: string;
  field: string | null;
}

// ---------- Аутентификация ----------

export interface AuthRequest {
  login: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  userId: number;
  login: string;
  fullName: string;
  role: Role;
  managerId: number | null;
}

/** Текущий пользователь, хранится в AuthProvider и localStorage. */
export interface SessionUser {
  id: number;
  login: string;
  fullName: string;
  role: Role;
  managerId: number | null;
}

// ---------- Пользователи и профиль ----------

export interface User {
  id: number;
  login: string;
  fullName: string;
  email: string | null;
  role: Role;
  isActive: boolean;
  managerId: number | null;
  departmentId: number | null;
  departmentName: string | null;
  position: string | null;
}

export interface CreateUserRequest {
  login: string;
  password: string;
  fullName: string;
  email?: string;
  role: Role;
  departmentId?: number;
  position?: string;
}

export interface UpdateUserRequest {
  fullName: string;
  email?: string;
  role: Role;
  password?: string;
  departmentId?: number;
  position?: string;
}

export interface Profile {
  id: number;
  login: string;
  fullName: string;
  email: string | null;
  role: Role;
  managerId: number | null;
  departmentName: string | null;
  position: string | null;
  hireDate: string | null;
}

export interface UpdateProfileRequest {
  fullName: string;
  email?: string;
  currentPassword?: string;
  newPassword?: string;
}

// ---------- Справочники ----------

export interface Client {
  id: number;
  name: string;
  unp: string | null;
  contactInfo: string | null;
  managerId: number | null;
  managerName: string | null;
}

export interface ClientRequest {
  name: string;
  unp?: string;
  contactInfo?: string;
  managerId?: number | null;
}

export interface Department {
  id: number;
  name: string;
  managersCount: number;
}

export interface DepartmentRequest {
  name: string;
}

export interface DealStage {
  id: number;
  name: string;
  orderIndex: number;
  isFinal: boolean;
  isSuccess: boolean;
}

export type DealStageRequest = Omit<DealStage, 'id'>;

export interface KpiType {
  id: number;
  code: string;
  name: string;
  calculable: boolean;
}

export interface KpiTypeRequest {
  code: string;
  name: string;
}

export interface Manager {
  id: number;
  userId: number;
  login: string;
  fullName: string;
  departmentId: number | null;
  departmentName: string | null;
  position: string | null;
  hireDate: string | null;
  isActive: boolean;
  userActive: boolean;
}

export interface ManagerRequest {
  departmentId?: number | null;
  position?: string;
  hireDate?: string | null;
  isActive: boolean;
}

// ---------- Сделки ----------

export interface Deal {
  id: number;
  name: string;
  clientId: number;
  clientName: string;
  managerId: number;
  managerName: string;
  amount: number;
  stageId: number;
  stageName: string;
  stageOrder: number;
  stageFinal: boolean;
  stageSuccess: boolean;
  createdDate: string;
  closedDate: string | null;
}

export interface DealRequest {
  name: string;
  clientId: number;
  managerId?: number;
  amount: number;
  createdDate?: string;
}

export interface ChangeStageRequest {
  stageId: number;
  comment?: string;
  closedDate?: string;
}

export interface DealStageHistory {
  id: number;
  fromStageName: string | null;
  toStageName: string;
  changedAt: string;
  changedBy: string | null;
  comment: string | null;
}

// ---------- KPI, планы, анализ ----------

export interface KpiMetrics {
  revenue: number;
  wonCount: number;
  lostCount: number;
  newDeals: number;
  conversion: number;
  avgCheck: number;
}

export interface MonthlySales {
  month: string; // yyyy-MM
  revenue: number;
  wonCount: number;
  newDeals: number;
}

export interface StageDistribution {
  stageId: number;
  stageName: string;
  orderIndex: number;
  count: number;
  totalAmount: number;
}

export interface ManagerPerformance {
  managerId: number;
  managerName: string;
  departmentName: string | null;
  revenue: number;
  wonCount: number;
  newDeals: number;
  conversion: number;
  avgCheck: number;
}

export interface Dashboard {
  periodStart: string;
  periodEnd: string;
  metrics: KpiMetrics;
  openDealsCount: number;
  openDealsAmount: number;
  monthlySales: MonthlySales[];
  stageDistribution: StageDistribution[];
  managers: ManagerPerformance[];
}

export interface Plan {
  id: number;
  managerId: number;
  managerName: string;
  kpiTypeId: number;
  kpiCode: string;
  kpiName: string;
  planValue: number;
  startDate: string;
  endDate: string;
  factValue: number | null;
  deviation: number | null;
  completionPercent: number | null;
  status: CompletionStatus | null;
}

export interface PlanRequest {
  managerId: number;
  kpiTypeId: number;
  planValue: number;
  startDate: string;
  endDate: string;
}

export interface ManagerKpi {
  managerId: number;
  managerName: string;
  departmentName: string | null;
  periodStart: string;
  periodEnd: string;
  metrics: KpiMetrics;
  monthly: MonthlySales[];
  plans: Plan[];
}

export interface ManagerSummary {
  managerId: number;
  managerName: string;
  planCount: number;
  completedCount: number;
  avgCompletion: number | null;
  status: CompletionStatus | null;
}

export interface Analysis {
  periodStart: string;
  periodEnd: string;
  totalPlans: number;
  completedPlans: number;
  avgCompletion: number | null;
  rows: Plan[];
  managers: ManagerSummary[];
}

export interface KpiResult {
  id: number;
  managerId: number;
  managerName: string;
  periodStart: string;
  periodEnd: string;
  revenue: number;
  wonCount: number;
  avgCheck: number;
  conversion: number;
  planValue: number | null;
  planPercent: number | null;
  deviation: number | null;
  calculatedAt: string;
  calculatedBy: string | null;
}

// ---------- Отчёты ----------

export type ReportType = 'monthly' | 'quarterly' | 'yearly';

export interface ReportRow {
  periodKey: string;
  periodLabel: string;
  managerId: number | null;
  managerName: string;
  newDeals: number;
  wonCount: number;
  lostCount: number;
  revenue: number;
  avgCheck: number;
  conversion: number;
  revenuePlan: number | null;
  completionPercent: number | null;
}

export interface Report {
  type: string;
  periodStart: string;
  periodEnd: string;
  rows: ReportRow[];
  totals: ReportRow;
}

/** Параметры периода для запросов. */
export interface PeriodParams {
  periodStart: string;
  periodEnd: string;
}
