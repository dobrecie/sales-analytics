import type { Deal, DealStage } from '../../types';

/** Цвет тега этапа: успех — зелёный, проигрыш — красный, открытые — по порядку в воронке. */
export function stageColor(deal: Pick<Deal, 'stageFinal' | 'stageSuccess' | 'stageOrder'>) {
  if (deal.stageFinal) return deal.stageSuccess ? 'success' : 'error';
  const palette = ['blue', 'geekblue', 'purple', 'cyan', 'magenta'];
  return palette[(deal.stageOrder - 1) % palette.length];
}

/** Следующий этап воронки: ближайший по порядку незавершающий, а после последнего — успешное закрытие. */
export function nextStage(deal: Deal, stages: DealStage[]): DealStage | undefined {
  if (deal.stageFinal) return undefined;
  const sorted = [...stages].sort((a, b) => a.orderIndex - b.orderIndex);
  return (
    sorted.find((s) => !s.isFinal && s.orderIndex > deal.stageOrder) ?? sorted.find((s) => s.isFinal && s.isSuccess)
  );
}
