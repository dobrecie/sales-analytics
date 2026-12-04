import dayjs, { type Dayjs } from 'dayjs';
import type { PeriodParams } from '../types';
import { toApiDate } from './format';

export type PeriodType = 'month' | 'quarter' | 'year';

export const PERIOD_TYPE_LABELS: Record<PeriodType, string> = {
  month: 'Месяц',
  quarter: 'Квартал',
  year: 'Год',
};

/** Границы месяца/квартала/года, содержащего дату. */
export function periodBounds(type: PeriodType, date: Dayjs): [Dayjs, Dayjs] {
  if (type === 'quarter') {
    const startMonth = Math.floor(date.month() / 3) * 3;
    const start = date.month(startMonth).startOf('month');
    return [start, start.add(2, 'month').endOf('month')];
  }
  return [date.startOf(type), date.endOf(type)];
}

export const toPeriodParams = ([start, end]: [Dayjs, Dayjs]): PeriodParams => ({
  periodStart: toApiDate(start),
  periodEnd: toApiDate(end),
});

/** Быстрые варианты периода для RangePicker. */
export const rangePresets: { label: string; value: [Dayjs, Dayjs] }[] = [
  { label: 'Текущий месяц', value: periodBounds('month', dayjs()) },
  { label: 'Прошлый месяц', value: periodBounds('month', dayjs().subtract(1, 'month')) },
  { label: 'Текущий квартал', value: periodBounds('quarter', dayjs()) },
  { label: 'Прошлый квартал', value: periodBounds('quarter', dayjs().subtract(3, 'month')) },
  { label: 'С начала года', value: [dayjs().startOf('year'), dayjs()] },
  { label: 'Последние 12 месяцев', value: [dayjs().subtract(11, 'month').startOf('month'), dayjs()] },
  { label: 'Прошлый год', value: periodBounds('year', dayjs().subtract(1, 'year')) },
];
