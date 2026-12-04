import type { CompletionStatus, Role } from '../types';

export const ROLE_LABELS: Record<Role, string> = {
  ADMIN: 'Администратор',
  HEAD: 'Руководитель отдела',
  MANAGER: 'Менеджер',
};

/** Цвета выполнения плана: зелёный ≥100%, жёлтый ≥80%, красный <80%. */
export const STATUS_COLORS: Record<CompletionStatus, string> = {
  SUCCESS: '#52c41a',
  WARNING: '#faad14',
  DANGER: '#ff4d4f',
};

export const STATUS_LABELS: Record<CompletionStatus, string> = {
  SUCCESS: 'Выполнен',
  WARNING: 'Близко к плану',
  DANGER: 'Не выполнен',
};

/** CSS-класс строки таблицы по статусу выполнения (см. index.css). */
export const rowClassByStatus = (status: CompletionStatus | null | undefined) =>
  status ? `row-${status.toLowerCase()}` : '';
