import { Progress, Tag } from 'antd';
import type { CompletionStatus } from '../types';
import { formatPercent } from '../utils/format';
import { STATUS_COLORS, STATUS_LABELS } from '../utils/labels';

const TAG_COLORS: Record<CompletionStatus, string> = {
  SUCCESS: 'success',
  WARNING: 'warning',
  DANGER: 'error',
};

/** Прогресс-бар выполнения плана с цветом по статусу (зелёный ≥100%, жёлтый ≥80%, красный <80%). */
export function CompletionProgress({
  percent,
  status,
}: {
  percent: number | null | undefined;
  status: CompletionStatus | null | undefined;
}) {
  if (percent === null || percent === undefined || !status) return <span>—</span>;
  return (
    <Progress
      percent={Math.min(percent, 100)}
      strokeColor={STATUS_COLORS[status]}
      format={() => formatPercent(percent)}
      size="small"
      style={{ minWidth: 140, margin: 0 }}
    />
  );
}

export function StatusTag({ status }: { status: CompletionStatus | null | undefined }) {
  if (!status) return <Tag>Нет данных</Tag>;
  return <Tag color={TAG_COLORS[status]}>{STATUS_LABELS[status]}</Tag>;
}
