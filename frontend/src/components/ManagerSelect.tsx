import type { CSSProperties } from 'react';
import { Select } from 'antd';
import { useQuery } from '@tanstack/react-query';
import { managerApi } from '../api/referenceApi';
import { queryKeys } from '../api/queryKeys';

interface ManagerSelectProps {
  id?: string;
  value?: number | null;
  onChange?: (value: number | undefined) => void;
  allowClear?: boolean;
  placeholder?: string;
  activeOnly?: boolean;
  style?: CSSProperties;
}

/** Выпадающий список менеджеров (используется в фильтрах и формах). */
export function ManagerSelect({
  id,
  value,
  onChange,
  allowClear = true,
  placeholder = 'Все менеджеры',
  activeOnly = false,
  style,
}: ManagerSelectProps) {
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.managers,
    queryFn: () => managerApi.getAll(),
  });

  const options = (data ?? [])
    // Неактивного менеджера, уже выбранного в форме (редактирование старой сделки/плана), оставляем в списке —
    // иначе вместо ФИО в поле был бы виден голый id
    .filter((m) => !activeOnly || m.isActive || m.id === value)
    .map((m) => ({
      value: m.id,
      label: m.isActive ? m.fullName : `${m.fullName} (неактивен)`,
    }));

  return (
    <Select
      id={id}
      value={value ?? undefined}
      onChange={(v) => onChange?.(v ?? undefined)}
      options={options}
      loading={isLoading}
      allowClear={allowClear}
      placeholder={placeholder}
      showSearch={{ optionFilterProp: 'label' }}
      style={{ minWidth: 240, ...style }}
    />
  );
}
