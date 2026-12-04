import { useState } from 'react';
import { Alert, Card, Col, Empty, Row, Statistic, Table } from 'antd';
import { FunnelPlotOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  ComposedChart,
  Legend,
  Line,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { kpiApi } from '../api/kpiApi';
import { queryKeys } from '../api/queryKeys';
import { KpiCards } from '../components/KpiCards';
import { PageHeader } from '../components/PageHeader';
import { PeriodPicker } from '../components/PeriodPicker';
import type { ManagerPerformance } from '../types';
import { getErrorMessage } from '../utils/errors';
import { formatMoney, formatMonth, formatNumber, formatPercent } from '../utils/format';
import { toPeriodParams } from '../utils/period';

const STAGE_COLORS = ['#91caff', '#69b1ff', '#4096ff', '#52c41a', '#ff7875', '#b37feb', '#ffc069'];
const compactMoney = (v: number) =>
  v >= 1_000_000 ? `${(v / 1_000_000).toFixed(1)} млн` : v >= 1000 ? `${Math.round(v / 1000)} тыс` : String(v);

export function DashboardPage() {
  const [period, setPeriod] = useState<[Dayjs, Dayjs]>([dayjs().startOf('year'), dayjs()]);
  const params = toPeriodParams(period);

  const { data, isLoading, error } = useQuery({
    queryKey: [...queryKeys.dashboard, params],
    queryFn: () => kpiApi.getDashboard(params),
  });

  const monthly = (data?.monthlySales ?? []).map((m) => ({ ...m, label: formatMonth(m.month) }));

  const managerColumns = [
    { title: '#', key: 'rank', width: 48, render: (_: unknown, __: ManagerPerformance, i: number) => i + 1 },
    { title: 'Менеджер', dataIndex: 'managerName', key: 'managerName' },
    { title: 'Подразделение', dataIndex: 'departmentName', key: 'departmentName', responsive: ['lg' as const] },
    {
      title: 'Выручка',
      dataIndex: 'revenue',
      key: 'revenue',
      align: 'right' as const,
      render: formatMoney,
      sorter: (a: ManagerPerformance, b: ManagerPerformance) => a.revenue - b.revenue,
    },
    { title: 'Успешные', dataIndex: 'wonCount', key: 'wonCount', align: 'right' as const },
    { title: 'Новые', dataIndex: 'newDeals', key: 'newDeals', align: 'right' as const },
    {
      title: 'Конверсия',
      dataIndex: 'conversion',
      key: 'conversion',
      align: 'right' as const,
      render: formatPercent,
      sorter: (a: ManagerPerformance, b: ManagerPerformance) => a.conversion - b.conversion,
    },
    { title: 'Средний чек', dataIndex: 'avgCheck', key: 'avgCheck', align: 'right' as const, render: formatMoney },
  ];

  return (
    <>
      <PageHeader
        title="Аналитическая панель"
        subtitle="Ключевые показатели отдела продаж за выбранный период"
        extra={<PeriodPicker value={period} onChange={setPeriod} />}
      />

      {error && <Alert type="error" showIcon title={getErrorMessage(error)} style={{ marginBottom: 16 }} />}
      {data && data.metrics.newDeals + data.metrics.wonCount + data.metrics.lostCount === 0 && data.openDealsCount === 0 && (
        <Alert
          type="info"
          showIcon
          style={{ marginBottom: 16 }}
          title="За выбранный период нет сделок"
          description="Все показатели считаются автоматически по сделкам. Выберите другой период вверху справа или заведите сделки в разделе «Сделки» и переводите их по этапам — после перевода в «Успешно закрыта» сумма попадёт в выручку."
        />
      )}

      <KpiCards metrics={data?.metrics} loading={isLoading} />

      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={24} xl={16}>
          <Card title="Динамика продаж по месяцам" loading={isLoading}>
            {monthly.length === 0 ? (
              <Empty description="Нет данных" />
            ) : (
              <ResponsiveContainer width="100%" height={320}>
                <ComposedChart data={monthly}>
                  <CartesianGrid strokeDasharray="3 3" vertical={false} />
                  <XAxis dataKey="label" />
                  <YAxis yAxisId="money" tickFormatter={compactMoney} width={70} />
                  <YAxis yAxisId="count" orientation="right" allowDecimals={false} />
                  <Tooltip
                    formatter={(value, name) =>
                      name === 'Выручка' ? formatMoney(Number(value)) : formatNumber(Number(value))
                    }
                  />
                  <Legend />
                  <Bar yAxisId="money" dataKey="revenue" name="Выручка" fill="#1677ff" radius={[4, 4, 0, 0]} />
                  <Line yAxisId="count" dataKey="newDeals" name="Новые сделки" stroke="#13c2c2" strokeWidth={2} />
                  <Line yAxisId="count" dataKey="wonCount" name="Успешные сделки" stroke="#52c41a" strokeWidth={2} />
                </ComposedChart>
              </ResponsiveContainer>
            )}
          </Card>
        </Col>
        <Col xs={24} xl={8}>
          <Card title="Воронка продаж (текущий срез)" loading={isLoading}>
            <Row gutter={16} style={{ marginBottom: 12 }}>
              <Col span={12}>
                <Statistic
                  title="Сделок в работе"
                  value={data?.openDealsCount ?? 0}
                  prefix={<FunnelPlotOutlined />}
                />
              </Col>
              <Col span={12}>
                <Statistic
                  title="Сумма в работе"
                  value={data?.openDealsAmount ?? 0}
                  precision={0}
                  suffix="р."
                  groupSeparator=" "
                />
              </Col>
            </Row>
            <ResponsiveContainer width="100%" height={240}>
              <BarChart data={data?.stageDistribution ?? []} layout="vertical" margin={{ left: 10 }}>
                <CartesianGrid strokeDasharray="3 3" horizontal={false} />
                <XAxis type="number" allowDecimals={false} />
                <YAxis type="category" dataKey="stageName" width={130} tick={{ fontSize: 12 }} />
                <Tooltip
                  formatter={(value, _name, item) =>
                    [`${formatNumber(Number(value))} шт. / ${formatMoney(item.payload.totalAmount)}`, 'Сделок']
                  }
                />
                <Bar dataKey="count" name="Сделок" radius={[0, 4, 4, 0]}>
                  {(data?.stageDistribution ?? []).map((s, i) => (
                    <Cell key={s.stageId} fill={STAGE_COLORS[i % STAGE_COLORS.length]} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </Card>
        </Col>
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={24} xl={10}>
          <Card title="Выручка по менеджерам" loading={isLoading}>
            <ResponsiveContainer width="100%" height={Math.max(220, (data?.managers.length ?? 0) * 56)}>
              <BarChart data={data?.managers ?? []} layout="vertical" margin={{ left: 10 }}>
                <CartesianGrid strokeDasharray="3 3" horizontal={false} />
                <XAxis type="number" tickFormatter={compactMoney} />
                <YAxis
                  type="category"
                  dataKey="managerName"
                  width={150}
                  tick={{ fontSize: 12 }}
                  tickFormatter={(name: string) => name.split(' ').slice(0, 2).join(' ')}
                />
                <Tooltip formatter={(value) => formatMoney(Number(value))} />
                <Bar dataKey="revenue" name="Выручка" fill="#1677ff" radius={[0, 4, 4, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </Card>
        </Col>
        <Col xs={24} xl={14}>
          <Card title="Рейтинг менеджеров" loading={isLoading}>
            <Table
              columns={managerColumns}
              dataSource={data?.managers ?? []}
              rowKey="managerId"
              pagination={false}
              size="small"
              scroll={{ x: true }}
            />
          </Card>
        </Col>
      </Row>
    </>
  );
}
