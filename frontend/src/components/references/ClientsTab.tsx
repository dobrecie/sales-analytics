import { useMemo, useState } from 'react';
import { Button, Flex, Form, Input, Modal, Table } from 'antd';
import type { TableProps } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import { clientApi } from '../../api/referenceApi';
import { queryKeys } from '../../api/queryKeys';
import { useAuth } from '../../auth/AuthContext';
import type { Client, ClientRequest } from '../../types';
import { ManagerSelect } from '../ManagerSelect';
import { RowActions } from './RowActions';
import { useCrudMutations } from './useCrudMutations';
import { QueryError } from '../QueryError';

export function ClientsTab() {
  const { user } = useAuth();
  const canDelete = user?.role === 'ADMIN' || user?.role === 'HEAD';
  const [form] = Form.useForm<ClientRequest>();
  const [editing, setEditing] = useState<Client | null | undefined>(undefined); // undefined — модалка закрыта
  const [search, setSearch] = useState('');

  const { data, isLoading, error } = useQuery({ queryKey: queryKeys.clients, queryFn: clientApi.getAll });
  const { save, remove } = useCrudMutations(clientApi, [queryKeys.clients, queryKeys.deals], form, () => setEditing(undefined));

  const open = (client: Client | null) => {
    form.resetFields();
    if (client) {
      form.setFieldsValue({
        name: client.name,
        unp: client.unp ?? '',
        contactInfo: client.contactInfo ?? '',
        managerId: client.managerId,
      });
    }
    setEditing(client);
  };

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return (data ?? []).filter((c) => !q || c.name.toLowerCase().includes(q) || c.unp?.includes(q));
  }, [data, search]);

  const columns: TableProps<Client>['columns'] = [
    { title: 'Название', dataIndex: 'name', key: 'name', sorter: (a, b) => a.name.localeCompare(b.name, 'ru') },
    { title: 'УНП', dataIndex: 'unp', key: 'unp', render: (v) => v ?? '—' },
    { title: 'Контакты', dataIndex: 'contactInfo', key: 'contactInfo', render: (v) => v ?? '—' },
    { title: 'Ответственный менеджер', dataIndex: 'managerName', key: 'managerName', render: (v) => v ?? '—' },
    {
      title: 'Действия',
      key: 'actions',
      width: 100,
      render: (_, c) => <RowActions onEdit={() => open(c)} onDelete={canDelete ? () => remove.mutate(c.id) : undefined} />,
    },
  ];

  return (
    <>
      <Flex justify="space-between" gap={12} wrap style={{ marginBottom: 16 }}>
        <Input.Search placeholder="Поиск по названию или УНП" allowClear onChange={(e) => setSearch(e.target.value)} style={{ width: 300 }} />
        <Button type="primary" icon={<PlusOutlined />} onClick={() => open(null)}>
          Добавить клиента
        </Button>
      </Flex>
      <QueryError error={error} />
      <Table columns={columns} dataSource={filtered} rowKey="id" loading={isLoading} scroll={{ x: 800 }} />
      <Modal
        title={editing ? 'Редактирование клиента' : 'Новый клиент'}
        open={editing !== undefined}
        onCancel={() => setEditing(undefined)}
        onOk={() => form.submit()}
        confirmLoading={save.isPending}
        forceRender
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={(values) =>
            save.mutate({ id: editing?.id, data: { ...values, managerId: values.managerId ?? null } })
          }
        >
          <Form.Item name="name" label="Название" rules={[{ required: true, message: 'Введите название' }, { max: 200 }]}>
            <Input placeholder="ООО «Компания»" />
          </Form.Item>
          <Form.Item name="unp" label="УНП" rules={[{ pattern: /^(\d{9})?$/, message: 'УНП — 9 цифр' }]}>
            <Input maxLength={9} placeholder="123456789" />
          </Form.Item>
          <Form.Item name="contactInfo" label="Контактная информация" rules={[{ max: 255 }]}>
            <Input.TextArea rows={2} placeholder="Адрес, телефон, email" />
          </Form.Item>
          <Form.Item name="managerId" label="Ответственный менеджер">
            <ManagerSelect activeOnly placeholder="Не закреплён" />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
