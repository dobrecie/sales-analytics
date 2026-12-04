import { useState } from 'react';
import { Alert, Button, Card, Empty, Flex, Form, Segmented, Table, Typography } from 'antd';
import type { TableProps } from 'antd';
import { DownloadOutlined, FileSearchOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';
import { reportApi } from '../api/kpiApi';
import { queryKeys } from '../api/queryKeys';
import { ManagerSelect } from '../components/ManagerSelect';
import { PageHeader } from '../components/PageHeader';
import { PeriodPicker } from '../components/PeriodPicker';
import type { ReportRow, ReportType } from '../types';
import { exportToCsv } from '../utils/csv';
import { getErrorMessage } from '../utils/errors';
import { formatDate, formatMoney, formatPercent } from '../utils/format';
import { toPeriodParams } from '../utils/period';

const TYPE_LABELS: Record<ReportType, string> = {
  monthly: 'Помесячный',
  quarterly: 'Поквартальный',
  yearly: 'Годовой',
};

interface ReportParams {
  type: ReportType;
  managerId?: number;
  periodStart: string;
  periodEnd: string;
}

export function ReportsPage() {
  const [type, setType] = useState<ReportType>('monthly');
  const [managerId, setManagerId] = useState<number | undefined>();
  const [period, setPeriod] = useState<[Dayjs, Dayjs]>([dayjs().startOf('year'), dayjs()]);
  const [hideEmpty, setHideEmpty] = useState(true);
  // Отчёт формируется по кнопке: запрос выполняется только после выбора параметров
  const [params, setParams] = useState<ReportParams | null>(null);

  const { data: report, isFetching, error } = useQuery({
    queryKey: [...queryKeys.reports, params],
    queryFn: () => reportApi.get(params!),
    enabled: !!params,
  });

  const rows = (report?.rows ?? []).filter((r) => !hideEmpty || r.newDeals > 0 || r.wonCount > 0 || r.lostCount > 0);

  const columns: TableProps<ReportRow>['columns'] = [
    {
      title: 'Период',
      dataIndex: 'periodLabel',
      key: 'periodLabel',
      onCell: (row, index) => {
        // Объединяем ячейки периода для подряд идущих строк одного интервала
        if (index === undefined) return {};
        const prev = rows[index - 1];
        if (prev && prev.periodKey === row.periodKey) return { rowSpan: 0 };
        let span = 1;
        while (rows[index + span]?.periodKey === row.periodKey) span++;
        return { rowSpan: span };
      },
    },
    { title: 'Менеджер', dataIndex: 'managerName', key: 'managerName' },
    { title: 'Новые сделки', dataIndex: 'newDeals', key: 'newDeals', align: 'right' },
    { title: 'Успешные', dataIndex: 'wonCount', key: 'wonCount', align: 'right' },
    { title: 'Проигранные', dataIndex: 'lostCount', key: 'lostCount', align: 'right' },
    { title: 'Выручка', dataIndex: 'revenue', key: 'revenue', align: 'right', render: formatMoney },
    { title: 'Средний чек', dataIndex: 'avgCheck', key: 'avgCheck', align: 'right', render: formatMoney },
    { title: 'Конверсия', dataIndex: 'conversion', key: 'conversion', align: 'right', render: formatPercent },
    { title: 'План по выручке', dataIndex: 'revenuePlan', key: 'revenuePlan', align: 'right', render: formatMoney },
    {
      title: '% плана',
      dataIndex: 'completionPercent',
      key: 'completionPercent',
      align: 'right',
      render: (v: number | null) =>
        v === null ? '—' : <span style={{ color: v >= 100 ? '#389e0d' : v >= 80 ? '#d48806' : '#cf1322' }}>{formatPercent(v)}</span>,
    },
  ];

  const handleExport = () => {
    if (!report) return;
    const manager = rows[0]?.managerName && managerId ? `_${rows[0].managerName.split(' ')[0]}` : '';
    exportToCsv(
      `Отчёт_${report.type.toLowerCase()}_${report.periodStart}_${report.periodEnd}${manager}`,
      [
        { title: 'Период', value: (r) => r.periodLabel },
        { title: 'Менеджер', value: (r) => r.managerName },
        { title: 'Новые сделки', value: (r) => r.newDeals },
        { title: 'Успешные сделки', value: (r) => r.wonCount },
        { title: 'Проигранные сделки', value: (r) => r.lostCount },
        { title: 'Выручка, р.', value: (r) => r.revenue },
        { title: 'Средний чек, р.', value: (r) => r.avgCheck },
        { title: 'Конверсия, %', value: (r) => r.conversion },
        { title: 'План по выручке, р.', value: (r) => r.revenuePlan },
        { title: 'Выполнение плана, %', value: (r) => r.completionPercent },
      ],
      [...rows, report.totals],
    );
  };

  const totals = report?.totals;

  return (
    <>
      <PageHeader title="Отчёты" subtitle="Сводные показатели по менеджерам за период с экспортом в CSV (Excel)" />
      <Card style={{ marginBottom: 16 }}>
        <Form layout="inline" style={{ rowGap: 12 }}>
          <Form.Item label="Тип отчёта">
            <Segmented
              value={type}
              onChange={(v) => setType(v as ReportType)}
              options={(Object.keys(TYPE_LABELS) as ReportType[]).map((t) => ({ value: t, label: TYPE_LABELS[t] }))}
            />
          </Form.Item>
          <Form.Item label="Менеджер">
            <ManagerSelect value={managerId} onChange={setManagerId} />
          </Form.Item>
          <Form.Item label="Период">
            <PeriodPicker value={period} onChange={setPeriod} />
          </Form.Item>
          <Form.Item>
            <Button
              type="primary"
              icon={<FileSearchOutlined />}
              loading={isFetching}
              onClick={() => setParams({ type, managerId, ...toPeriodParams(period) })}
            >
              Сформировать
            </Button>
          </Form.Item>
        </Form>
      </Card>

      {error && <Alert type="error" showIcon title={getErrorMessage(error)} style={{ marginBottom: 16 }} />}

      <Card
        title={
          report
            ? `${TYPE_LABELS[report.type.toLowerCase() as ReportType]} отчёт за ${formatDate(report.periodStart)} – ${formatDate(report.periodEnd)}`
            : 'Отчёт'
        }
        extra={
          report && (
            <Flex gap={12} align="center">
              <Segmented
                size="small"
                value={hideEmpty ? 'hide' : 'all'}
                onChange={(v) => setHideEmpty(v === 'hide')}
                options={[
                  { value: 'hide', label: 'Без пустых строк' },
                  { value: 'all', label: 'Все строки' },
                ]}
              />
              <Button icon={<DownloadOutlined />} onClick={handleExport}>
                Экспорт в CSV
              </Button>
            </Flex>
          )
        }
      >
        {!params ? (
          <Empty description="Выберите параметры и нажмите «Сформировать»" />
        ) : (
          <Table
            columns={columns}
            dataSource={rows}
            rowKey={(r) => `${r.periodKey}-${r.managerId}`}
            loading={isFetching}
            pagination={false}
            size="small"
            bordered
            scroll={{ x: 1100 }}
            summary={() =>
              totals && (
                <Table.Summary fixed>
                  <Table.Summary.Row className="table-total-row">
                    <Table.Summary.Cell index={0} colSpan={2}>
                      <Typography.Text strong>Итого за период</Typography.Text>
                    </Table.Summary.Cell>
                    <Table.Summary.Cell index={2} align="right">{totals.newDeals}</Table.Summary.Cell>
                    <Table.Summary.Cell index={3} align="right">{totals.wonCount}</Table.Summary.Cell>
                    <Table.Summary.Cell index={4} align="right">{totals.lostCount}</Table.Summary.Cell>
                    <Table.Summary.Cell index={5} align="right">{formatMoney(totals.revenue)}</Table.Summary.Cell>
                    <Table.Summary.Cell index={6} align="right">{formatMoney(totals.avgCheck)}</Table.Summary.Cell>
                    <Table.Summary.Cell index={7} align="right">{formatPercent(totals.conversion)}</Table.Summary.Cell>
                    <Table.Summary.Cell index={8} align="right">{formatMoney(totals.revenuePlan)}</Table.Summary.Cell>
                    <Table.Summary.Cell index={9} align="right">{formatPercent(totals.completionPercent)}</Table.Summary.Cell>
                  </Table.Summary.Row>
                </Table.Summary>
              )
            }
          />
        )}
      </Card>
    </>
  );
}
