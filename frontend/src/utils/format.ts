import dayjs, { type Dayjs } from 'dayjs';

const moneyFormatter = new Intl.NumberFormat('ru-RU', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const numberFormatter = new Intl.NumberFormat('ru-RU', { maximumFractionDigits: 2 });

export const DATE_FORMAT = 'DD.MM.YYYY';
export const API_DATE_FORMAT = 'YYYY-MM-DD';

/** 1234567.8 → «1 234 567,80 р.» */
export const formatMoney = (value: number | null | undefined) =>
  value === null || value === undefined ? '—' : `${moneyFormatter.format(value)}\u00a0р.`;

export const formatNumber = (value: number | null | undefined) =>
  value === null || value === undefined ? '—' : numberFormatter.format(value);

export const formatPercent = (value: number | null | undefined) =>
  value === null || value === undefined ? '—' : `${numberFormatter.format(value)}\u00a0%`;

export const formatDate = (value: string | null | undefined) =>
  value ? dayjs(value).format(DATE_FORMAT) : '—';

export const formatDateTime = (value: string | null | undefined) =>
  value ? dayjs(value).format('DD.MM.YYYY HH:mm') : '—';

export const toApiDate = (value: Dayjs) => value.format(API_DATE_FORMAT);

/** «2026-03» → «мар 2026» */
export const formatMonth = (value: string) => dayjs(`${value}-01`).format('MMM YYYY');

/** Форматирование значения показателя по коду KPI. */
export const formatKpiValue = (code: string, value: number | null | undefined) => {
  switch (code) {
    case 'REVENUE':
    case 'AVG_CHECK':
      return formatMoney(value);
    case 'CONVERSION':
      return formatPercent(value);
    default:
      return formatNumber(value);
  }
};

/** Период плана в человекочитаемом виде: «Март 2026», «2 кв. 2026», «2026 г.» или «01.03.2026 – 15.03.2026». */
export const formatPeriod = (start: string, end: string) => {
  const s = dayjs(start);
  const e = dayjs(end);
  const isMonthStart = s.date() === 1;
  const isMonthEnd = e.date() === e.daysInMonth();
  if (isMonthStart && isMonthEnd && s.year() === e.year()) {
    const months = e.month() - s.month() + 1;
    if (months === 1) {
      const label = s.format('MMMM YYYY');
      return label.charAt(0).toUpperCase() + label.slice(1);
    }
    if (months === 3 && s.month() % 3 === 0) return `${s.month() / 3 + 1} кв. ${s.year()}`;
    if (months === 12) return `${s.year()} г.`;
  }
  return `${s.format(DATE_FORMAT)} – ${e.format(DATE_FORMAT)}`;
};

/**
 * Форматирование числовых полей ввода по-русски: «1 500,5».
 * Пока пользователь печатает, текст не трогаем, чтобы курсор не прыгал.
 */
export const numberInputFormat = {
  formatter: (value: number | string | undefined, info: { userTyping: boolean; input: string }) => {
    if (info.userTyping) return info.input;
    if (value === undefined || value === '') return '';
    const [int, frac] = String(value).split('.');
    return int.replace(/\B(?=(\d{3})+(?!\d))/g, ' ') + (frac !== undefined ? `,${frac}` : '');
  },
  parser: (text: string | undefined) => {
    const normalized = (text ?? '').replace(/[\s\u00a0]/g, '').replace(',', '.');
    return normalized === '' ? (undefined as unknown as number) : Number(normalized);
  },
};
