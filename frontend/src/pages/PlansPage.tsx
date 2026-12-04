import { useState } from 'react';
import { App, Button, Card, DatePicker, Flex, Popconfirm, Segmented, Space, Table, Tooltip } from 'antd';
import type { TableProps } from 'antd';
import { DeleteOutlined, EditOutlined, PlusOutlined } from '@ant-design/icons';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';
import { planApi } from '../api/kpiApi';
import { kpiDependentKeys, queryKeys } from '../api/queryKeys';
import { CompletionProgress } from '../components/Completion';
import { rowClassByStatus } from '../utils/labels';
import { ManagerSelect } from '../components/ManagerSelect';
import { PageHeader } from '../components/PageHeader';
import { PlanFormModal } from '../components/plans/PlanFormModal';
import type { Plan } from '../types';
import { getErrorMessage } from '../utils/errors';
import { formatKpiValue, formatPeriod } from '../utils/format';
import { PERIOD_TYPE_LABELS, periodBounds, toPeriodParams, type PeriodType } from '../utils/period';
import { QueryError } from '../components/QueryError';

export function PlansPage() {
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  const [periodType, setPeriodType] = useState<PeriodType>('quarter');
  const [periodDate, setPeriodDate] = useState<Dayjs>(dayjs());
  const [managerId, setManagerId] = useState<number | undefined>();
  const [formState, setFormState] = useState<{ open: boolean; plan: Plan | null }>({ open: false, plan: null });

  const params = { ...toPeriodParams(periodBounds(periodType, periodDate)), managerId };
  const { data: plans, isLoading, error } = useQuery({
    queryKey: [...queryKeys.plans, params],
    queryFn: () => planApi.getAll(params),
  });

  const deleteMutation = useMutation({
    mutationFn: planApi.remove,
    onSuccess: () => {
      kpiDependentKeys.forEach((key) => queryClient.invalidateQueries({ queryKey: key }));
      message.success('План удалён');
    },
    onError: (error) => message.error(getErrorMessage(error)),
  });

  const columns: TableProps<Plan>['columns'] = [
    { title: 'Менеджер', dataIndex: 'managerName', key: 'managerName', sorter: (a, b) => a.managerName.localeCompare(b.managerName, 'ru') },
    { title: 'Показатель', dataIndex: 'kpiName', key: 'kpiName' },
    {
      title: 'Период',
      key: 'period',
      render: (_, p) => formatPeriod(p.startDate, p.endDate),
      sorter: (a, b) => a.startDate.localeCompare(b.startDate),
    },
    { title: 'План', key: 'plan', align: 'right', render: (_, p) => formatKpiValue(p.kpiCode, p.planValue) },
    { title: 'Факт', key: 'fact', align: 'right', render: (_, p) => formatKpiValue(p.kpiCode, p.factValue) },
    {
      title: 'Выполнение',
      key: 'completion',
      width: 200,
      render: (_, p) => <CompletionProgress percent={p.completionPercent} status={p.status} />,
      sorter: (a, b) => (a.completionPercent ?? 0) - (b.completionPercent ?? 0),
    },
    {
      title: 'Действия',
      key: 'actions',
      width: 100,
      render: (_, plan) => (
        <Space size={4}>
          <Tooltip title="Редактировать">
            <Button size="small" icon={<EditOutlined />} onClick={() => setFormState({ open: true, plan })} />
          </Tooltip>
          <Popconfirm
            title="Удалить план?"
            okText="Удалить"
            cancelText="Отмена"
            okButtonProps={{ danger: true }}
            onConfirm={() => deleteMutation.mutate(plan.id)}
          >
            <Button size="small" danger icon={<DeleteOutlined />} />
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <>
      <PageHeader
        title="Планы продаж"
        subtitle="Факт и процент выполнения рассчитываются автоматически по сделкам за период плана"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setFormState({ open: true, plan: null })}>
            Новый план
          </Button>
        }
      />
<QueryError error={error} />
      <Card>
        <Flex gap={12} wrap style={{ marginBottom: 16 }}>
          <Segmented
            value={periodType}
            onChange={(v) => setPeriodType(v as PeriodType)}
            options={(['month', 'quarter', 'year'] as PeriodType[]).map((t) => ({ value: t, label: PERIOD_TYPE_LABELS[t] }))}
          />
          <DatePicker
            picker={periodType}
            value={periodDate}
            allowClear={false}
            onChange={(d) => d && setPeriodDate(d)}
            format={periodType === 'month' ? 'MMMM YYYY' : periodType === 'quarter' ? 'Q-[й квартал] YYYY' : 'YYYY [г.]'}
          />
          <ManagerSelect value={managerId} onChange={setManagerId} />
        </Flex>
        <Table
          columns={columns}
          dataSource={plans ?? []}
          rowKey="id"
          loading={isLoading}
          rowClassName={(p) => rowClassByStatus(p.status)}
          scroll={{ x: 900 }}
          pagination={{ defaultPageSize: 20, showTotal: (t) => `Всего планов: ${t}` }}
          locale={{ emptyText: 'Планов на выбранный период нет' }}
        />
      </Card>
      <PlanFormModal open={formState.open} plan={formState.plan} onClose={() => setFormState({ open: false, plan: null })} />
    </>
  );
}
