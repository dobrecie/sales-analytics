/**
 * Экспорт таблицы в CSV, совместимый с Excel:
 * разделитель «;», BOM для корректной кириллицы, десятичная запятая.
 */
export interface CsvColumn<T> {
  title: string;
  value: (row: T) => string | number | null | undefined;
}

const escape = (value: string | number | null | undefined) => {
  if (value === null || value === undefined) return '';
  const text = typeof value === 'number' ? String(value).replace('.', ',') : value;
  return /[";\n\r]/.test(text) ? `"${text.replace(/"/g, '""')}"` : text;
};

export function exportToCsv<T>(fileName: string, columns: CsvColumn<T>[], rows: T[]) {
  const lines = [
    columns.map((c) => escape(c.title)).join(';'),
    ...rows.map((row) => columns.map((c) => escape(c.value(row))).join(';')),
  ];
  const blob = new Blob(['﻿' + lines.join('\r\n')], { type: 'text/csv;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName.endsWith('.csv') ? fileName : `${fileName}.csv`;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}
