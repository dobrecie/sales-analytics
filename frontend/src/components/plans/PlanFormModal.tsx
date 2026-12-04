import { useEffect } from 'react';
import { App, DatePicker, Form, InputNumber, Modal, Segmented, Select } from 'antd';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';
import { planApi } from '../../api/kpiApi';
import { kpiTypeApi } from '../../api/referenceApi';
import { queryKeys } from '../../api/queryKeys';
import type { Plan, PlanRequest } from '../../types';
import { getErrorField, getErrorMessage } from '../../utils/errors';
import { DATE_FORMAT, toApiDate } from '../../utils/format';
import { PERIOD_TYPE_LABELS, periodBounds, type PeriodType } from '../../utils/period';
import { ManagerSelect } from '../ManagerSelect';

type PeriodMode = PeriodType | 'custom';

interface FormValues {
  managerId: number;
  kpiTypeId: number;
  planValue: number;
  periodMode: PeriodMode;
  periodDate?: Dayjs;
  customRange?: [Dayjs, Dayjs];
}

const UNIT_BY_CODE: Record<string, string> = {
  REVENUE: 'р.',
  AVG_CHECK: 'р.',
  CONVERSION: '%',
  WON_COUNT: 'шт.',
  NEW_DEALS: 'шт.',
};

/** Определяет тип периода существующего плана, чтобы открыть форму в нужном режиме. */
function detectMode(plan: Plan): PeriodMode {
  const s = dayjs(plan.startDate);
  const e = dayjs(plan.endDate);
  for (const type of ['month', 'quarter', 'year'] as PeriodType[]) {
    const [bs, be] = periodBounds(type, s);
    if (bs.isSame(s, 'day') && be.isSame(e, 'day')) return type;
  }
  return 'custom';
}

export function PlanFormModal({ open, plan, onClose }: { open: boolean; plan: Plan | null; onClose: () => void }) {
  const [form] = Form.useForm<FormValues>();
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  const periodMode = Form.useWatch('periodMode', form) ?? 'month';
  const kpiTypeId = Form.useWatch('kpiTypeId', form);

  const { data: kpiTypes = [] } = useQuery({ queryKey: queryKeys.kpiTypes, queryFn: kpiTypeApi.getAll, enabled: open });
  const kpiCode = kpiTypes.find((k) => k.id === kpiTypeId)?.code ?? '';

  useEffect(() => {
    if (!open) return;
    form.resetFields();
    if (plan) {
      const mode = detectMode(plan);
      form.setFieldsValue({
        managerId: plan.managerId,
        kpiTypeId: plan.kpiTypeId,
        planValue: plan.planValue,
        periodMode: mode,
        periodDate: dayjs(plan.startDate),
        customRange: [dayjs(plan.startDate), dayjs(plan.endDate)],
      });
    } else {
      form.setFieldsValue({ periodMode: 'month', periodDate: dayjs() });
    }
  }, [open, plan, form]);

  const mutation = useMutation({
    mutationFn: (data: PlanRequest) => (plan ? planApi.update(plan.id, data) : planApi.create(data)),
    onSuccess: () => {
      [queryKeys.plans, queryKeys.analysis, queryKeys.managerKpi, queryKeys.reports].forEach((key) =>
        queryClient.invalidateQueries({ queryKey: key }),
      );
      message.success(plan ? 'План обновлён' : 'План создан');
      onClose();
    },
    onError: (error) => {
      const field = getErrorField(error);
      const fieldMap: Record<string, keyof FormValues> = {
        startDate: periodMode === 'custom' ? 'customRange' : 'periodDate',
        endDate: periodMode === 'custom' ? 'customRange' : 'periodDate',
      };
      const target = field ? (fieldMap[field] ?? (field as keyof FormValues)) : null;
      if (target) form.setFields([{ name: target, errors: [getErrorMessage(error)] }]);
      else message.error(getErrorMessage(error));
    },
  });

  const onFinish = (values: FormValues) => {
    const [start, end] =
      values.periodMode === 'custom'
        ? values.customRange!
        : periodBounds(values.periodMode, values.periodDate ?? dayjs());
    mutation.mutate({
      managerId: values.managerId,
      kpiTypeId: values.kpiTypeId,
      planValue: values.planValue,
      startDate: toApiDate(start),
      endDate: toApiDate(end),
    });
  };

  return (
    <Modal
      title={plan ? 'Редактирование плана' : 'Новый план продаж'}
      open={open}
      onCancel={onClose}
      onOk={() => form.submit()}
      okText={plan ? 'Сохранить' : 'Создать'}
      confirmLoading={mutation.isPending}
      forceRender
    >
      <Form form={form} layout="vertical" onFinish={onFinish}>
        <Form.Item name="managerId" label="Менеджер" rules={[{ required: true, message: 'Выберите менеджера' }]}>
          <ManagerSelect activeOnly allowClear={false} placeholder="Выберите менеджера" />
        </Form.Item>
        <Form.Item name="kpiTypeId" label="Показатель" rules={[{ required: true, message: 'Выберите показатель' }]}>
          <Select
            placeholder="Выберите показатель"
            options={kpiTypes.map((k) => ({ value: k.id, label: k.name, disabled: !k.calculable }))}
          />
        </Form.Item>
        <Form.Item name="periodMode" label="Период">
          <Segmented
            options={[
              ...(['month', 'quarter', 'year'] as PeriodType[]).map((t) => ({ value: t, label: PERIOD_TYPE_LABELS[t] })),
              { value: 'custom', label: 'Произвольный' },
            ]}
          />
        </Form.Item>
        {periodMode === 'custom' ? (
          <Form.Item name="customRange" rules={[{ required: true, message: 'Укажите период' }]}>
            <DatePicker.RangePicker format={DATE_FORMAT} style={{ width: '100%' }} />
          </Form.Item>
        ) : (
          <Form.Item name="periodDate" rules={[{ required: true, message: 'Укажите период' }]}>
            <DatePicker
              picker={periodMode}
              style={{ width: '100%' }}
              format={periodMode === 'month' ? 'MMMM YYYY' : periodMode === 'quarter' ? 'Q-[й квартал] YYYY' : 'YYYY [г.]'}
            />
          </Form.Item>
        )}
        <Form.Item
          name="planValue"
          label="Плановое значение"
          rules={[
            { required: true, message: 'Введите плановое значение' },
            { type: 'number', min: 0.01, message: 'Значение должно быть больше нуля' },
            ...(kpiCode === 'CONVERSION' ? [{ type: 'number' as const, max: 100, message: 'Не более 100%' }] : []),
          ]}
        >
          <InputNumber<number>
            style={{ width: '100%' }}
            min={0.01}
            precision={kpiCode === 'WON_COUNT' || kpiCode === 'NEW_DEALS' ? 0 : 2}
            decimalSeparator=","
            suffix={UNIT_BY_CODE[kpiCode]}
            formatter={(v) => `${v ?? ''}`.replace(/\B(?=(\d{3})+(?!\d))/g, ' ')}
            parser={(v) => Number((v ?? '').replace(/\s/g, '').replace(',', '.'))}
          />
        </Form.Item>
      </Form>
    </Modal>
  );
}
