import { useState } from 'react';
import { Alert, Button, Flex, Form, Input, InputNumber, Modal, Switch, Table, Tag } from 'antd';
import type { TableProps } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import { stageApi } from '../../api/referenceApi';
import { kpiDependentKeys, queryKeys } from '../../api/queryKeys';
import type { DealStage, DealStageRequest } from '../../types';
import { RowActions } from './RowActions';
import { useCrudMutations } from './useCrudMutations';
import { QueryError } from '../QueryError';

export function StagesTab() {
  const [form] = Form.useForm<DealStageRequest>();
  const [editing, setEditing] = useState<DealStage | null | undefined>(undefined);
  const isFinal = Form.useWatch('isFinal', form);
  const { data, isLoading, error } = useQuery({ queryKey: queryKeys.stages, queryFn: stageApi.getAll });
  const { save, remove } = useCrudMutations(stageApi, [queryKeys.stages, ...kpiDependentKeys], form, () =>
    setEditing(undefined),
  );

  const open = (s: DealStage | null) => {
    form.resetFields();
    form.setFieldsValue(
      s ?? { orderIndex: Math.max(0, ...(data ?? []).map((x) => x.orderIndex)) + 1, isFinal: false, isSuccess: false },
    );
    setEditing(s);
  };

  const columns: TableProps<DealStage>['columns'] = [
    { title: 'Порядок', dataIndex: 'orderIndex', key: 'orderIndex', width: 100 },
    { title: 'Название', dataIndex: 'name', key: 'name' },
    {
      title: 'Тип',
      key: 'type',
      render: (_, s) =>
        s.isFinal ? (
          <Tag color={s.isSuccess ? 'success' : 'error'}>{s.isSuccess ? 'Завершающий — успех' : 'Завершающий — проигрыш'}</Tag>
        ) : (
          <Tag color="blue">Промежуточный</Tag>
        ),
    },
    {
      title: 'Действия',
      key: 'actions',
      width: 100,
      render: (_, s) => <RowActions onEdit={() => open(s)} onDelete={() => remove.mutate(s.id)} />,
    },
  ];

  return (
    <>
      <Alert
        type="info"
        showIcon
        style={{ marginBottom: 16 }}
        title="Новая сделка создаётся на первом промежуточном этапе. Выручка и конверсия считаются по завершающим этапам."
      />
      <Flex justify="flex-end" style={{ marginBottom: 16 }}>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => open(null)}>
          Добавить этап
        </Button>
      </Flex>
      <QueryError error={error} />
      <Table columns={columns} dataSource={data ?? []} rowKey="id" loading={isLoading} pagination={false} />
      <Modal
        title={editing ? 'Редактирование этапа' : 'Новый этап'}
        open={editing !== undefined}
        onCancel={() => setEditing(undefined)}
        onOk={() => form.submit()}
        confirmLoading={save.isPending}
        forceRender
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={(values) => save.mutate({ id: editing?.id, data: { ...values, isSuccess: values.isFinal && values.isSuccess } })}
        >
          <Form.Item name="name" label="Название" rules={[{ required: true, message: 'Введите название' }, { max: 100 }]}>
            <Input />
          </Form.Item>
          <Form.Item name="orderIndex" label="Порядковый номер в воронке" rules={[{ required: true, message: 'Укажите номер' }]}>
            <InputNumber min={1} max={1000} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="isFinal" label="Завершающий этап" valuePropName="checked">
            <Switch />
          </Form.Item>
          <Form.Item name="isSuccess" label="Успешное завершение" valuePropName="checked">
            <Switch disabled={!isFinal} />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
