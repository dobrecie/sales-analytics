import { useState } from 'react';
import { Button, Flex, Form, Input, Modal, Table } from 'antd';
import type { TableProps } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import { departmentApi } from '../../api/referenceApi';
import { queryKeys } from '../../api/queryKeys';
import type { Department, DepartmentRequest } from '../../types';
import { RowActions } from './RowActions';
import { useCrudMutations } from './useCrudMutations';
import { QueryError } from '../QueryError';

export function DepartmentsTab() {
  const [form] = Form.useForm<DepartmentRequest>();
  const [editing, setEditing] = useState<Department | null | undefined>(undefined);
  const { data, isLoading, error } = useQuery({ queryKey: queryKeys.departments, queryFn: departmentApi.getAll });
  const { save, remove } = useCrudMutations(departmentApi, [queryKeys.departments, queryKeys.managers], form, () =>
    setEditing(undefined),
  );

  const open = (d: Department | null) => {
    form.resetFields();
    if (d) form.setFieldsValue({ name: d.name });
    setEditing(d);
  };

  const columns: TableProps<Department>['columns'] = [
    { title: 'Название', dataIndex: 'name', key: 'name' },
    { title: 'Активных менеджеров', dataIndex: 'managersCount', key: 'managersCount', align: 'right' },
    {
      title: 'Действия',
      key: 'actions',
      width: 100,
      render: (_, d) => <RowActions onEdit={() => open(d)} onDelete={() => remove.mutate(d.id)} />,
    },
  ];

  return (
    <>
      <Flex justify="flex-end" style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => open(null)}>
          Добавить подразделение
        </Button>
      </Flex>
      <QueryError error={error} />
      <Table columns={columns} dataSource={data ?? []} rowKey="id" loading={isLoading} pagination={false} />
      <Modal
        title={editing ? 'Редактирование подразделения' : 'Новое подразделение'}
        open={editing !== undefined}
        onCancel={() => setEditing(undefined)}
        onOk={() => form.submit()}
        confirmLoading={save.isPending}
        forceRender
      >
        <Form form={form} layout="vertical" onFinish={(data) => save.mutate({ id: editing?.id, data })}>
          <Form.Item name="name" label="Название" rules={[{ required: true, message: 'Введите название' }, { max: 100 }]}>
            <Input />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
