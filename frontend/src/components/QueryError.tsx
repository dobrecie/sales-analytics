import { Alert } from 'antd';
import { getErrorMessage } from '../utils/errors';

/** Ошибка загрузки данных: без неё сбой выглядел бы как «пустая таблица». */
export function QueryError({ error }: { error: unknown }) {
  if (!error) return null;
  return <Alert type="error" showIcon title={getErrorMessage(error)} style={{ marginBottom: 16 }} />;
}
