import { useState } from 'react';
import { App, DatePicker, Form, Input, Modal, Select, Switch, Table, Tag } from 'antd';
import type { TableProps } from 'antd';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';
import { departmentApi, managerApi } from '../../api/referenceApi';
import { queryKeys } from '../../api/queryKeys';
import type { Manager } from '../../types';
import { getErrorMessage } from '../../utils/errors';
import { DATE_FORMAT, formatDate, toApiDate } from '../../utils/format';
import { RowActions } from './RowActions';

interface FormValues {
  departmentId?: number;
  position?: string;
  hireDate?: Dayjs;
  isActive: boolean;
}

/** Менеджеры: привязка пользователя к подразделению, должность, дата приёма. */
export function ManagersTab() {
  const [form] = Form.useForm<FormValues>();
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  const [editing, setEditing] = useState<Manager | null>(null);

  const { data, isLoading } = useQuery({ queryKey: queryKeys.managers, queryFn: () => managerApi.getAll() });
  const { data: departments = [] } = useQuery({ queryKey: queryKeys.departments, queryFn: departmentApi.getAll });

  const save = useMutation({
    mutationFn: (values: FormValues) =>
      managerApi.update(editing!.id, {
        departmentId: values.departmentId ?? null,
        position: values.position,
        hireDate: values.hireDate ? toApiDate(values.hireDate) : null,
        isActive: values.isActive,
      }),
    onSuccess: () => {
      [queryKeys.managers, queryKeys.departments, queryKeys.users].forEach((key) =>
        queryClient.invalidateQueries({ queryKey: key }),
      );
      message.success('Изменения сохранены');
      setEditing(null);
    },
    onError: (e) => message.error(getErrorMessage(e)),
  });

  const open = (m: Manager) => {
    form.setFieldsValue({
      departmentId: m.departmentId ?? undefined,
      position: m.position ?? undefined,
      hireDate: m.hireDate ? dayjs(m.hireDate) : undefined,
      isActive: m.isActive,
    });
    setEditing(m);
  };

  const columns: TableProps<Manager>['columns'] = [
    { title: 'ФИО', dataIndex: 'fullName', key: 'fullName' },
    { title: 'Логин', dataIndex: 'login', key: 'login' },
    { title: 'Подразделение', dataIndex: 'departmentName', key: 'departmentName', render: (v) => v ?? '—' },
    { title: 'Должность', dataIndex: 'position', key: 'position', render: (v) => v ?? '—' },
    { title: 'Дата приёма', dataIndex: 'hireDate', key: 'hireDate', render: formatDate },
    {
      title: 'Статус',
      key: 'status',
      render: (_, m) =>
        !m.userActive ? (
          <Tag color="red">Учётная запись заблокирована</Tag>
        ) : (
          <Tag color={m.isActive ? 'green' : 'default'}>{m.isActive ? 'Активен' : 'Неактивен'}</Tag>
        ),
    },
    { title: 'Действия', key: 'actions', width: 80, render: (_, m) => <RowActions onEdit={() => open(m)} /> },
  ];

  return (
    <>
      <Table columns={columns} dataSource={data ?? []} rowKey="id" loading={isLoading} scroll={{ x: 900 }} pagination={false} />
      <Modal
        title={editing ? `Менеджер: ${editing.fullName}` : ''}
        open={!!editing}
        onCancel={() => setEditing(null)}
        onOk={() => form.submit()}
        confirmLoading={save.isPending}
        forceRender
      >
        <Form form={form} layout="vertical" onFinish={(v) => save.mutate(v)}>
          <Form.Item name="departmentId" label="Подразделение">
            <Select allowClear placeholder="Не указано" options={departments.map((d) => ({ value: d.id, label: d.name }))} />
          </Form.Item>
          <Form.Item name="position" label="Должность" rules={[{ max: 100 }]}>
            <Input />
          </Form.Item>
          <Form.Item name="hireDate" label="Дата приёма">
            <DatePicker format={DATE_FORMAT} style={{ width: '100%' }} disabledDate={(d) => d.isAfter(dayjs(), 'day')} />
          </Form.Item>
          <Form.Item name="isActive" label="Активен (участвует в планах и новых сделках)" valuePropName="checked">
            <Switch />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
