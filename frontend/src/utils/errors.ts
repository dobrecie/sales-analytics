import { isAxiosError } from 'axios';
import type { ApiError } from '../types';

/** Достаёт человекочитаемое сообщение из ошибки API ({code, message, field}). */
export function getErrorMessage(error: unknown, fallback = 'Произошла ошибка'): string {
  if (isAxiosError<ApiError>(error)) {
    if (error.response?.data?.message) return error.response.data.message;
    if (!error.response) return 'Сервер недоступен. Проверьте, что backend запущен';
    if (error.response.status === 403) return 'Недостаточно прав для выполнения операции';
  }
  return fallback;
}

/** Поле формы, к которому относится ошибка (для подсветки в Form). */
export function getErrorField(error: unknown): string | null {
  return isAxiosError<ApiError>(error) ? (error.response?.data?.field ?? null) : null;
}
