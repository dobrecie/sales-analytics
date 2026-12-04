import { useState } from 'react';
import { Alert, Card, Col, Empty, Flex, Row, Typography } from 'antd';
import { useQuery } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';
import { Bar, CartesianGrid, ComposedChart, Legend, Line, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { kpiApi } from '../api/kpiApi';
import { queryKeys } from '../api/queryKeys';
import { useAuth } from '../auth/AuthContext';
import { CompletionProgress } from '../components/Completion';
import { KpiCards } from '../components/KpiCards';
import { ManagerSelect } from '../components/ManagerSelect';
import { PageHeader } from '../components/PageHeader';
import { PeriodPicker } from '../components/PeriodPicker';
import { getErrorMessage } from '../utils/errors';
import { formatKpiValue, formatMoney, formatMonth, formatNumber, formatPeriod } from '../utils/format';
import { toPeriodParams } from '../utils/period';

/**
 * Личные показатели. Менеджер видит свои KPI, руководитель может выбрать любого менеджера.
 */
export function KpiPage() {
  const { user } = useAuth();
  const isHead = user?.role === 'HEAD';
  const [period, setPeriod] = useState<[Dayjs, Dayjs]>([dayjs().subtract(11, 'month').startOf('month'), dayjs()]);
  const [selectedManager, setSelectedManager] = useState<number | undefined>();
  const managerId = isHead ? selectedManager : (user?.managerId ?? undefined);
  const params = toPeriodParams(period);

  const { data, isLoading, error } = useQuery({
    queryKey: [...queryKeys.managerKpi, managerId, params],
    queryFn: () => kpiApi.getManagerKpi(managerId!, params),
    enabled: !!managerId,
  });

  const monthly = (data?.monthly ?? []).map((m) => ({ ...m, label: formatMonth(m.month) }));

  return (
    <>
      <PageHeader
        title={isHead ? 'Показатели менеджеров' : 'Мои показатели'}
        subtitle={data ? `${data.managerName}${data.departmentName ? ` · ${data.departmentName}` : ''}` : undefined}
        extra={
          <>
            {isHead && (
              <ManagerSelect value={selectedManager} onChange={setSelectedManager} allowClear={false} placeholder="Выберите менеджера" />
            )}
            <PeriodPicker value={period} onChange={setPeriod} />
          </>
        }
      />

      {!managerId ? (
        <Card>
          <Empty
            description={
              isHead
                ? 'Выберите менеджера, чтобы посмотреть его показатели'
                : 'Ваша учётная запись не привязана к менеджеру. Обратитесь к администратору'
            }
          />
        </Card>
      ) : (
        <>
          {error && <Alert type="error" showIcon title={getErrorMessage(error)} style={{ marginBottom: 16 }} />}
          <KpiCards metrics={data?.metrics} loading={isLoading} />
          <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
            <Col xs={24} xl={15}>
              <Card title="Динамика по месяцам" loading={isLoading}>
                <ResponsiveContainer width="100%" height={340}>
                  <ComposedChart data={monthly}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} />
                    <XAxis dataKey="label" />
                    <YAxis yAxisId="money" width={80} tickFormatter={(v: number) => `${Math.round(v / 1000)} тыс`} />
                    <YAxis yAxisId="count" orientation="right" allowDecimals={false} />
                    <Tooltip
                      formatter={(value, name) =>
                        name === 'Выручка' ? formatMoney(Number(value)) : formatNumber(Number(value))
                      }
                    />
                    <Legend />
                    <Bar yAxisId="money" dataKey="revenue" name="Выручка" fill="#1677ff" radius={[4, 4, 0, 0]} />
                    <Line yAxisId="count" dataKey="wonCount" name="Успешные сделки" stroke="#52c41a" strokeWidth={2} />
                    <Line yAxisId="count" dataKey="newDeals" name="Новые сделки" stroke="#13c2c2" strokeWidth={2} />
                  </ComposedChart>
                </ResponsiveContainer>
              </Card>
            </Col>
            <Col xs={24} xl={9}>
              <Card title="Выполнение планов" loading={isLoading} styles={{ body: { maxHeight: 400, overflowY: 'auto' } }}>
                {!data?.plans.length ? (
                  <Empty description="Планов на период нет" image={Empty.PRESENTED_IMAGE_SIMPLE} />
                ) : (
                  <Flex vertical gap={16}>
                    {data.plans.map((p) => (
                      <div key={p.id}>
                        <Typography.Text strong>{p.kpiName}</Typography.Text>{' '}
                        <Typography.Text type="secondary">· {formatPeriod(p.startDate, p.endDate)}</Typography.Text>
                        <div style={{ fontSize: 12, margin: '2px 0 4px' }}>
                          Факт {formatKpiValue(p.kpiCode, p.factValue)} из {formatKpiValue(p.kpiCode, p.planValue)}
                        </div>
                        <CompletionProgress percent={p.completionPercent} status={p.status} />
                      </div>
                    ))}
                  </Flex>
                )}
              </Card>
            </Col>
          </Row>
        </>
      )}
    </>
  );
}
