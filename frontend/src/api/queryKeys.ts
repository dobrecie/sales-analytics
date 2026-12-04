/** Ключи TanStack Query — в одном месте, чтобы корректно инвалидировать кэш после мутаций. */
export const queryKeys = {
  users: ['users'] as const,
  profile: ['profile'] as const,
  deals: ['deals'] as const,
  dealHistory: (id: number) => ['deals', id, 'history'] as const,
  clients: ['clients'] as const,
  departments: ['departments'] as const,
  stages: ['deal-stages'] as const,
  kpiTypes: ['kpi-types'] as const,
  managers: ['managers'] as const,
  plans: ['plans'] as const,
  dashboard: ['dashboard'] as const,
  managerKpi: ['manager-kpi'] as const,
  analysis: ['analysis'] as const,
  snapshots: ['analysis', 'snapshots'] as const,
  reports: ['reports'] as const,
};

/** Всё, что зависит от сделок и планов — для инвалидации после их изменения. */
export const kpiDependentKeys = [
  queryKeys.deals,
  queryKeys.plans,
  queryKeys.dashboard,
  queryKeys.managerKpi,
  queryKeys.analysis,
  queryKeys.reports,
];
