import { useState } from 'react';
import { Alert, Button, Flex, Form, Input, Modal, Table, Tag } from 'antd';
import type { TableProps } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import { kpiTypeApi } from '../../api/referenceApi';
import { queryKeys } from '../../api/queryKeys';
import type { KpiType, KpiTypeRequest } from '../../types';
import { RowActions } from './RowActions';
import { useCrudMutations } from './useCrudMutations';
import { QueryError } from '../QueryError';

export function KpiTypesTab() {
  const [form] = Form.useForm<KpiTypeRequest>();
  const [editing, setEditing] = useState<KpiType | null | undefined>(undefined);
  const { data, isLoading, error } = useQuery({ queryKey: queryKeys.kpiTypes, queryFn: kpiTypeApi.getAll });
  const { save, remove } = useCrudMutations(kpiTypeApi, [queryKeys.kpiTypes, queryKeys.plans], form, () =>
    setEditing(undefined),
  );

  const open = (k: KpiType | null) => {
    form.resetFields();
    if (k) form.setFieldsValue({ code: k.code, name: k.name });
    setEditing(k);
  };

  const columns: TableProps<KpiType>['columns'] = [
    { title: 'Код', dataIndex: 'code', key: 'code', render: (v) => <Tag>{v}</Tag> },
    { title: 'Название', dataIndex: 'name', key: 'name' },
    {
      title: 'Автоматический расчёт',
      dataIndex: 'calculable',
      key: 'calculable',
      render: (v: boolean) => (v ? <Tag color="success">Да</Tag> : <Tag color="default">Нет</Tag>),
    },
    {
      title: 'Действия',
      key: 'actions',
      width: 100,
      render: (_, k) => <RowActions onEdit={() => open(k)} onDelete={() => remove.mutate(k.id)} />,
    },
  ];

  return (
    <>
      <Alert
        type="info"
        showIcon
        style={{ marginBottom: 16 }}
        title="Факт рассчитывается для кодов REVENUE, WON_COUNT, NEW_DEALS, CONVERSION, AVG_CHECK. По остальным показателям планы создать нельзя."
      />
      <Flex justify="flex-end" style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => open(null)}>
          Добавить показатель
        </Button>
      </Flex>
      <QueryError error={error} />
      <Table columns={columns} dataSource={data ?? []} rowKey="id" loading={isLoading} pagination={false} />
      <Modal
        title={editing ? 'Редактирование показателя' : 'Новый показатель'}
        open={editing !== undefined}
        onCancel={() => setEditing(undefined)}
        onOk={() => form.submit()}
        confirmLoading={save.isPending}
        forceRender
      >
        <Form form={form} layout="vertical" onFinish={(data) => save.mutate({ id: editing?.id, data })}>
          <Form.Item
            name="code"
            label="Код"
            rules={[
              { required: true, message: 'Введите код' },
              { pattern: /^[A-Z][A-Z0-9_]*$/, message: 'Латинские заглавные буквы, цифры и _' },
            ]}
          >
            <Input placeholder="REVENUE" />
          </Form.Item>
          <Form.Item name="name" label="Название" rules={[{ required: true, message: 'Введите название' }, { max: 100 }]}>
            <Input placeholder="Выручка, р." />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
