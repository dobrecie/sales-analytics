import { App } from 'antd';
import type { FormInstance } from 'antd';
import { useMutation, useQueryClient, type QueryKey } from '@tanstack/react-query';
import { kpiDependentKeys } from '../../api/queryKeys';
import { getErrorField, getErrorMessage } from '../../utils/errors';

interface CrudApi<T, R> {
  create: (data: R) => Promise<T>;
  update: (id: number, data: R) => Promise<T>;
  remove?: (id: number) => Promise<unknown>;
}

/**
 * Общие мутации для справочников: сохранение (создание/изменение) и удаление
 * с инвалидацией кэша и выводом ошибок API в поля формы.
 */
export function useCrudMutations<T, R>(
  api: CrudApi<T, R>,
  keys: QueryKey[],
  form: FormInstance,
  onSaved: () => void,
) {
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  // Названия из справочников (клиенты, этапы, отделы) показываются в сделках, планах и отчётах —
  // поэтому кроме своих ключей обновляем и всё, что от них зависит
  const invalidate = () =>
    [...keys, ...kpiDependentKeys].forEach((key) => queryClient.invalidateQueries({ queryKey: key }));

  const save = useMutation({
    mutationFn: ({ id, data }: { id?: number; data: R }) => (id ? api.update(id, data) : api.create(data)),
    onSuccess: (_, { id }) => {
      invalidate();
      message.success(id ? 'Изменения сохранены' : 'Запись добавлена');
      onSaved();
    },
    onError: (error) => {
      const field = getErrorField(error);
      if (field) form.setFields([{ name: field, errors: [getErrorMessage(error)] }]);
      else message.error(getErrorMessage(error));
    },
  });

  const remove = useMutation({
    mutationFn: (id: number) => api.remove!(id),
    onSuccess: () => {
      invalidate();
      message.success('Запись удалена');
    },
    onError: (error) => message.error(getErrorMessage(error)),
  });

  return { save, remove };
}
