import { useEffect } from 'react';
import { App, DatePicker, Form, Input, InputNumber, Modal, Select } from 'antd';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';
import { dealApi } from '../../api/dealApi';
import { clientApi } from '../../api/referenceApi';
import { kpiDependentKeys, queryKeys } from '../../api/queryKeys';
import { useAuth } from '../../auth/AuthContext';
import type { Deal, DealRequest } from '../../types';
import { getErrorField, getErrorMessage } from '../../utils/errors';
import { DATE_FORMAT, toApiDate } from '../../utils/format';
import { ManagerSelect } from '../ManagerSelect';

interface DealFormModalProps {
  open: boolean;
  deal: Deal | null; // null — создание новой сделки
  onClose: () => void;
}

interface FormValues {
  name: string;
  clientId: number;
  managerId?: number;
  amount: number;
  createdDate?: Dayjs;
}

export function DealFormModal({ open, deal, onClose }: DealFormModalProps) {
  const [form] = Form.useForm<FormValues>();
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  const { user } = useAuth();
  const isHead = user?.role === 'HEAD';

  const { data: clients, isLoading: clientsLoading } = useQuery({
    queryKey: queryKeys.clients,
    queryFn: clientApi.getAll,
    enabled: open,
  });

  useEffect(() => {
    if (!open) return;
    if (deal) {
      form.setFieldsValue({
        name: deal.name,
        clientId: deal.clientId,
        managerId: deal.managerId,
        amount: deal.amount,
        createdDate: dayjs(deal.createdDate),
      });
    } else {
      form.resetFields();
      form.setFieldsValue({ createdDate: dayjs() });
    }
  }, [open, deal, form]);

  const mutation = useMutation({
    mutationFn: (data: DealRequest) => (deal ? dealApi.update(deal.id, data) : dealApi.create(data)),
    onSuccess: () => {
      kpiDependentKeys.forEach((key) => queryClient.invalidateQueries({ queryKey: key }));
      message.success(deal ? 'Сделка обновлена' : 'Сделка создана');
      onClose();
    },
    onError: (error) => {
      const field = getErrorField(error);
      if (field) form.setFields([{ name: field as keyof FormValues, errors: [getErrorMessage(error)] }]);
      else message.error(getErrorMessage(error));
    },
  });

  const onFinish = (values: FormValues) => {
    mutation.mutate({
      name: values.name,
      clientId: values.clientId,
      managerId: values.managerId,
      amount: values.amount,
      createdDate: values.createdDate ? toApiDate(values.createdDate) : undefined,
    });
  };

  return (
    <Modal
      title={deal ? 'Редактирование сделки' : 'Новая сделка'}
      open={open}
      onCancel={onClose}
      onOk={() => form.submit()}
      okText={deal ? 'Сохранить' : 'Создать'}
      confirmLoading={mutation.isPending}
      destroyOnHidden
      forceRender
    >
      <Form form={form} layout="vertical" onFinish={onFinish}>
        <Form.Item name="name" label="Название" rules={[{ required: true, message: 'Введите название сделки' }, { max: 200 }]}>
          <Input placeholder="Например: Поставка оборудования №123" />
        </Form.Item>
        <Form.Item name="clientId" label="Клиент" rules={[{ required: true, message: 'Выберите клиента' }]}>
          <Select
            loading={clientsLoading}
            placeholder="Выберите клиента"
            showSearch={{ optionFilterProp: 'label' }}
            options={(clients ?? []).map((c) => ({ value: c.id, label: c.unp ? `${c.name} (УНП ${c.unp})` : c.name }))}
          />
        </Form.Item>
        {isHead && (
          <Form.Item name="managerId" label="Ответственный менеджер" rules={[{ required: true, message: 'Выберите менеджера' }]}>
            <ManagerSelect activeOnly allowClear={false} placeholder="Выберите менеджера" />
          </Form.Item>
        )}
        <Form.Item
          name="amount"
          label="Сумма, р."
          rules={[
            { required: true, message: 'Введите сумму' },
            { type: 'number', min: 0.01, message: 'Сумма должна быть больше нуля' },
          ]}
        >
          <InputNumber<number>
            style={{ width: '100%' }}
            min={0.01}
            step={1000}
            precision={2}
            decimalSeparator=","
            formatter={(v) => `${v ?? ''}`.replace(/\B(?=(\d{3})+(?!\d))/g, ' ')}
            parser={(v) => Number((v ?? '').replace(/\s/g, '').replace(',', '.'))}
          />
        </Form.Item>
        <Form.Item name="createdDate" label="Дата создания">
          <DatePicker format={DATE_FORMAT} style={{ width: '100%' }} disabledDate={(d) => d.isAfter(dayjs(), 'day')} />
        </Form.Item>
      </Form>
    </Modal>
  );
}
