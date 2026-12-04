import { DatePicker } from 'antd';
import type { Dayjs } from 'dayjs';
import { DATE_FORMAT } from '../utils/format';
import { rangePresets } from '../utils/period';

interface PeriodPickerProps {
  value: [Dayjs, Dayjs];
  onChange: (value: [Dayjs, Dayjs]) => void;
}

/** Выбор периода с быстрыми вариантами (текущий месяц, квартал, год и т.д.). */
export function PeriodPicker({ value, onChange }: PeriodPickerProps) {
  return (
    <DatePicker.RangePicker
      value={value}
      format={DATE_FORMAT}
      presets={rangePresets}
      allowClear={false}
      onChange={(range) => {
        if (range?.[0] && range[1]) onChange([range[0], range[1]]);
      }}
    />
  );
}
