import { useState } from 'react';
import { Alert, App, Button, Card, Col, Flex, Popconfirm, Row, Statistic, Table, Tabs, Tag } from 'antd';
import type { TableProps } from 'antd';
import { DeleteOutlined, SaveOutlined } from '@ant-design/icons';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';
import { Bar, BarChart, CartesianGrid, Cell, ReferenceLine, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { analysisApi } from '../api/kpiApi';
import { queryKeys } from '../api/queryKeys';
import { CompletionProgress, StatusTag } from '../components/Completion';
import { STATUS_COLORS, rowClassByStatus } from '../utils/labels';
import { ManagerSelect } from '../components/ManagerSelect';
import { PageHeader } from '../components/PageHeader';
import { PeriodPicker } from '../components/PeriodPicker';
import type { KpiResult, ManagerSummary, Plan } from '../types';
import { getErrorMessage } from '../utils/errors';
import { formatDateTime, formatKpiValue, formatMoney, formatPercent, formatPeriod } from '../utils/format';
import { periodBounds, toPeriodParams } from '../utils/period';

export function AnalysisPage() {
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  const [period, setPeriod] = useState<[Dayjs, Dayjs]>(periodBounds('quarter', dayjs()));
  const [managerId, setManagerId] = useState<number | undefined>();
  const params = { ...toPeriodParams(period), managerId };

  const { data, isLoading, error } = useQuery({
    queryKey: [...queryKeys.analysis, params],
    queryFn: () => analysisApi.analyze(params),
  });
  const { data: snapshots, isLoading: snapshotsLoading } = useQuery({
    queryKey: queryKeys.snapshots,
    queryFn: analysisApi.snapshots,
  });

  const saveMutation = useMutation({
    mutationFn: () => analysisApi.saveSnapshot(toPeriodParams(period)),
    onSuccess: (saved) => {
      queryClient.invalidateQueries({ queryKey: queryKeys.snapshots });
      message.success(`Зафиксированы результаты ${saved.length} менеджеров`);
    },
    onError: (e) => message.error(getErrorMessage(e)),
  });
  const deleteSnapshot = useMutation({
    mutationFn: analysisApi.removeSnapshot,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: queryKeys.snapshots }),
    onError: (e) => message.error(getErrorMessage(e)),
  });

  const columns: TableProps<Plan>['columns'] = [
    { title: 'Менеджер', dataIndex: 'managerName', key: 'managerName' },
    { title: 'Показатель', dataIndex: 'kpiName', key: 'kpiName' },
    { title: 'Период плана', key: 'period', render: (_, p) => formatPeriod(p.startDate, p.endDate) },
    { title: 'План', key: 'plan', align: 'right', render: (_, p) => formatKpiValue(p.kpiCode, p.planValue) },
    { title: 'Факт', key: 'fact', align: 'right', render: (_, p) => formatKpiValue(p.kpiCode, p.factValue) },
    {
      title: 'Отклонение',
      key: 'deviation',
      align: 'right',
      render: (_, p) =>
        p.deviation === null ? '—' : (
          <span style={{ color: p.deviation >= 0 ? '#389e0d' : '#cf1322', fontWeight: 500 }}>
            {p.deviation > 0 ? '+' : ''}
            {formatKpiValue(p.kpiCode, p.deviation)}
          </span>
        ),
      sorter: (a, b) => (a.deviation ?? 0) - (b.deviation ?? 0),
    },
    {
      title: '% выполнения',
      key: 'completion',
      width: 190,
      render: (_, p) => <CompletionProgress percent={p.completionPercent} status={p.status} />,
      sorter: (a, b) => (a.completionPercent ?? 0) - (b.completionPercent ?? 0),
    },
    { title: 'Статус', key: 'status', render: (_, p) => <StatusTag status={p.status} /> },
  ];

  const managerColumns: TableProps<ManagerSummary>['columns'] = [
    { title: 'Менеджер', dataIndex: 'managerName', key: 'managerName' },
    { title: 'Планов', dataIndex: 'planCount', key: 'planCount', align: 'right' },
    { title: 'Выполнено', dataIndex: 'completedCount', key: 'completedCount', align: 'right' },
    {
      title: 'Средний % выполнения',
      key: 'avg',
      width: 220,
      render: (_, m) => <CompletionProgress percent={m.avgCompletion} status={m.status} />,
    },
  ];

  const snapshotColumns: TableProps<KpiResult>['columns'] = [
    { title: 'Рассчитано', dataIndex: 'calculatedAt', key: 'calculatedAt', render: formatDateTime },
    { title: 'Период', key: 'period', render: (_, r) => formatPeriod(r.periodStart, r.periodEnd) },
    { title: 'Менеджер', dataIndex: 'managerName', key: 'managerName' },
    { title: 'Выручка', dataIndex: 'revenue', key: 'revenue', align: 'right', render: formatMoney },
    { title: 'План по выручке', dataIndex: 'planValue', key: 'planValue', align: 'right', render: formatMoney },
    { title: '% плана', dataIndex: 'planPercent', key: 'planPercent', align: 'right', render: formatPercent },
    { title: 'Успешных', dataIndex: 'wonCount', key: 'wonCount', align: 'right' },
    { title: 'Конверсия', dataIndex: 'conversion', key: 'conversion', align: 'right', render: formatPercent },
    { title: 'Средний чек', dataIndex: 'avgCheck', key: 'avgCheck', align: 'right', render: formatMoney },
    { title: 'Кто рассчитал', dataIndex: 'calculatedBy', key: 'calculatedBy' },
    {
      title: '',
      key: 'actions',
      render: (_, r) => (
        <Popconfirm title="Удалить запись?" okText="Удалить" cancelText="Отмена" onConfirm={() => deleteSnapshot.mutate(r.id)}>
          <Button size="small" danger icon={<DeleteOutlined />} />
        </Popconfirm>
      ),
    },
  ];

  const chartData = (data?.managers ?? []).map((m) => ({
    name: m.managerName.split(' ').slice(0, 2).join(' '),
    value: m.avgCompletion ?? 0,
    status: m.status,
  }));

  const analysisTab = (
    <>
      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} sm={8}>
          <Card size="small" loading={isLoading}>
            <Statistic title="Планов в периоде" value={data?.totalPlans ?? 0} />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card size="small" loading={isLoading}>
            <Statistic title="Выполнено" value={data?.completedPlans ?? 0} suffix={`из ${data?.totalPlans ?? 0}`} />
          </Card>
        </Col>
        <Col xs={24} sm={8}>
          <Card size="small" loading={isLoading}>
            <Statistic title="Средний % выполнения" value={data?.avgCompletion ?? 0} precision={2} suffix="%" decimalSeparator="," />
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={24} xl={12}>
          <Card title="Сводка по менеджерам" size="small">
            <Table
              columns={managerColumns}
              dataSource={data?.managers ?? []}
              rowKey="managerId"
              pagination={false}
              size="small"
              loading={isLoading}
              rowClassName={(m) => rowClassByStatus(m.status)}
            />
          </Card>
        </Col>
        <Col xs={24} xl={12}>
          <Card title="Средний % выполнения планов" size="small">
            <ResponsiveContainer width="100%" height={Math.max(200, chartData.length * 50)}>
              <BarChart data={chartData} layout="vertical" margin={{ left: 10, right: 20 }}>
                <CartesianGrid strokeDasharray="3 3" horizontal={false} />
                <XAxis type="number" unit="%" />
                <YAxis type="category" dataKey="name" width={140} tick={{ fontSize: 12 }} />
                <Tooltip formatter={(v) => formatPercent(Number(v))} />
                <ReferenceLine x={100} stroke="#52c41a" strokeDasharray="4 4" />
                <ReferenceLine x={80} stroke="#faad14" strokeDasharray="4 4" />
                <Bar dataKey="value" name="Выполнение" radius={[0, 4, 4, 0]}>
                  {chartData.map((d) => (
                    <Cell key={d.name} fill={d.status ? STATUS_COLORS[d.status] : '#d9d9d9'} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>

      <Card
        title="План / факт по каждому плану"
        size="small"
        extra={
          <Flex gap={6} wrap>
            <Tag color="success">≥ 100% — выполнен</Tag>
            <Tag color="warning">80–99% — близко</Tag>
            <Tag color="error">&lt; 80% — не выполнен</Tag>
          </Flex>
        }
      >
        <Table
          columns={columns}
          dataSource={data?.rows ?? []}
          rowKey="id"
          loading={isLoading}
          rowClassName={(p) => rowClassByStatus(p.status)}
          scroll={{ x: 1100 }}
          pagination={{ defaultPageSize: 20 }}
          locale={{ emptyText: 'Нет планов, пересекающихся с выбранным периодом' }}
        />
      </Card>
    </>
  );

  return (
    <>
      <PageHeader
        title="Анализ результатов"
        subtitle="Отклонение фактических показателей от плановых"
        extra={
          <>
            <ManagerSelect value={managerId} onChange={setManagerId} />
            <PeriodPicker value={period} onChange={setPeriod} />
            <Popconfirm
              title="Зафиксировать результаты?"
              description="KPI всех активных менеджеров за выбранный период будут сохранены в историю расчётов"
              okText="Сохранить"
              cancelText="Отмена"
              onConfirm={() => saveMutation.mutate()}
            >
              <Button icon={<SaveOutlined />} loading={saveMutation.isPending}>
                Зафиксировать
              </Button>
            </Popconfirm>
          </>
        }
      />
      {error && <Alert type="error" showIcon title={getErrorMessage(error)} style={{ marginBottom: 16 }} />}
      {data && data.totalPlans === 0 && (
        <Alert
          type="info"
          showIcon
          style={{ marginBottom: 16 }}
          title="На выбранный период нет планов"
          description="Анализ сравнивает план с фактом. Сначала задайте планы в разделе «Планы продаж» (менеджер, показатель, период, значение) — факт по сделкам программа посчитает сама. Или выберите другой период."
        />
      )}
      <Tabs
        items={[
          { key: 'analysis', label: 'План / факт', children: analysisTab },
          {
            key: 'snapshots',
            label: `Сохранённые расчёты (${snapshots?.length ?? 0})`,
            children: (
              <Card size="small">
                <Table
                  columns={snapshotColumns}
                  dataSource={snapshots ?? []}
                  rowKey="id"
                  loading={snapshotsLoading}
                  size="small"
                  scroll={{ x: 1200 }}
                  locale={{ emptyText: 'Расчёты ещё не сохранялись' }}
                />
              </Card>
            ),
          },
        ]}
      />
    </>
  );
}
