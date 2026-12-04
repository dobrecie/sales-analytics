import { useMemo, useState } from 'react';
import { App, Button, Card, Flex, Input, Popconfirm, Select, Space, Table, Tag, Tooltip } from 'antd';
import type { TableProps } from 'antd';
import {
  ArrowRightOutlined,
  DeleteOutlined,
  EditOutlined,
  HistoryOutlined,
  PlusOutlined,
  SwapOutlined,
} from '@ant-design/icons';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { dealApi } from '../api/dealApi';
import { stageApi } from '../api/referenceApi';
import { kpiDependentKeys, queryKeys } from '../api/queryKeys';
import { useAuth } from '../auth/AuthContext';
import { ManagerSelect } from '../components/ManagerSelect';
import { PageHeader } from '../components/PageHeader';
import { DealFormModal } from '../components/deals/DealFormModal';
import { DealHistoryDrawer } from '../components/deals/DealHistoryDrawer';
import { StageChangeModal } from '../components/deals/StageChangeModal';
import { nextStage, stageColor } from '../components/deals/stageUtils';
import type { Deal } from '../types';
import { getErrorMessage } from '../utils/errors';
import { formatDate, formatMoney } from '../utils/format';
import { QueryError } from '../components/QueryError';

type StatusFilter = 'all' | 'open' | 'won' | 'lost';

export function DealsPage() {
  const { user } = useAuth();
  const isHead = user?.role === 'HEAD';
  const { message } = App.useApp();
  const queryClient = useQueryClient();

  const [managerId, setManagerId] = useState<number | undefined>();
  const [search, setSearch] = useState('');
  const [stageId, setStageId] = useState<number | undefined>();
  const [status, setStatus] = useState<StatusFilter>('all');
  const [formState, setFormState] = useState<{ open: boolean; deal: Deal | null }>({ open: false, deal: null });
  const [stageDeal, setStageDeal] = useState<Deal | null>(null);
  const [historyDeal, setHistoryDeal] = useState<Deal | null>(null);

  const { data: deals, isLoading, error } = useQuery({
    queryKey: [...queryKeys.deals, { managerId }],
    queryFn: () => dealApi.getAll(managerId),
  });
  const { data: stages = [] } = useQuery({ queryKey: queryKeys.stages, queryFn: stageApi.getAll });

  const invalidate = () => kpiDependentKeys.forEach((key) => queryClient.invalidateQueries({ queryKey: key }));

  const deleteMutation = useMutation({
    mutationFn: dealApi.remove,
    onSuccess: () => {
      invalidate();
      message.success('Сделка удалена');
    },
    onError: (error) => message.error(getErrorMessage(error)),
  });

  const advanceMutation = useMutation({
    mutationFn: ({ deal, targetId }: { deal: Deal; targetId: number }) =>
      dealApi.changeStage(deal.id, { stageId: targetId }),
    onSuccess: (updated) => {
      invalidate();
      queryClient.invalidateQueries({ queryKey: queryKeys.dealHistory(updated.id) });
      message.success(`Сделка переведена на этап «${updated.stageName}»`);
    },
    onError: (error) => message.error(getErrorMessage(error)),
  });

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return (deals ?? []).filter((d) => {
      if (stageId && d.stageId !== stageId) return false;
      if (status === 'open' && d.stageFinal) return false;
      if (status === 'won' && !(d.stageFinal && d.stageSuccess)) return false;
      if (status === 'lost' && !(d.stageFinal && !d.stageSuccess)) return false;
      if (q && !d.name.toLowerCase().includes(q) && !d.clientName.toLowerCase().includes(q)) return false;
      return true;
    });
  }, [deals, search, stageId, status]);

  const totalAmount = filtered.reduce((sum, d) => sum + d.amount, 0);

  const columns: TableProps<Deal>['columns'] = [
    {
      title: 'Название',
      dataIndex: 'name',
      key: 'name',
      sorter: (a, b) => a.name.localeCompare(b.name, 'ru'),
    },
    { title: 'Клиент', dataIndex: 'clientName', key: 'clientName' },
    ...(isHead ? [{ title: 'Менеджер', dataIndex: 'managerName', key: 'managerName' }] : []),
    {
      title: 'Сумма',
      dataIndex: 'amount',
      key: 'amount',
      align: 'right',
      render: formatMoney,
      sorter: (a, b) => a.amount - b.amount,
    },
    {
      title: 'Этап',
      key: 'stage',
      render: (_, d) => <Tag color={stageColor(d)}>{d.stageName}</Tag>,
      sorter: (a, b) => a.stageOrder - b.stageOrder,
    },
    {
      title: 'Создана',
      dataIndex: 'createdDate',
      key: 'createdDate',
      render: formatDate,
      sorter: (a, b) => a.createdDate.localeCompare(b.createdDate),
      defaultSortOrder: 'descend',
    },
    { title: 'Закрыта', dataIndex: 'closedDate', key: 'closedDate', render: formatDate },
    {
      title: 'Действия',
      key: 'actions',
      fixed: 'right',
      width: 190,
      render: (_, deal) => {
        const next = nextStage(deal, stages);
        return (
          <Space size={4}>
            <Tooltip title={next ? `Следующий этап: ${next.name}` : 'Сделка закрыта'}>
              <Button
                size="small"
                type="primary"
                ghost
                icon={<ArrowRightOutlined />}
                disabled={!next}
                loading={advanceMutation.isPending && advanceMutation.variables?.deal.id === deal.id}
                onClick={() => next && advanceMutation.mutate({ deal, targetId: next.id })}
              />
            </Tooltip>
            <Tooltip title="Сменить этап">
              <Button size="small" icon={<SwapOutlined />} onClick={() => setStageDeal(deal)} />
            </Tooltip>
            <Tooltip title="История этапов">
              <Button size="small" icon={<HistoryOutlined />} onClick={() => setHistoryDeal(deal)} />
            </Tooltip>
            <Tooltip title="Редактировать">
              <Button size="small" icon={<EditOutlined />} onClick={() => setFormState({ open: true, deal })} />
            </Tooltip>
            <Popconfirm
              title="Удалить сделку?"
              description="Будет удалена и история её этапов"
              okText="Удалить"
              cancelText="Отмена"
              okButtonProps={{ danger: true }}
              onConfirm={() => deleteMutation.mutate(deal.id)}
            >
              <Tooltip title="Удалить">
                <Button size="small" danger icon={<DeleteOutlined />} />
              </Tooltip>
            </Popconfirm>
          </Space>
        );
      },
    },
  ];

  return (
    <>
      <PageHeader
        title={isHead ? 'Сделки' : 'Мои сделки'}
        subtitle={`Найдено: ${filtered.length} на сумму ${formatMoney(totalAmount)}`}
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setFormState({ open: true, deal: null })}>
            Новая сделка
          </Button>
        }
      />
<QueryError error={error} />
      <Card>
        <Flex gap={12} wrap style={{ marginBottom: 16 }}>
          <Input.Search
            placeholder="Поиск по названию или клиенту"
            allowClear
            onChange={(e) => setSearch(e.target.value)}
            style={{ width: 300 }}
          />
          <Select
            value={status}
            onChange={setStatus}
            style={{ width: 170 }}
            options={[
              { value: 'all', label: 'Все сделки' },
              { value: 'open', label: 'В работе' },
              { value: 'won', label: 'Успешные' },
              { value: 'lost', label: 'Проигранные' },
            ]}
          />
          <Select
            value={stageId}
            onChange={setStageId}
            allowClear
            placeholder="Все этапы"
            style={{ width: 230 }}
            options={stages.map((s) => ({ value: s.id, label: s.name }))}
          />
          {isHead && <ManagerSelect value={managerId} onChange={setManagerId} />}
        </Flex>
        <Table
          columns={columns}
          dataSource={filtered}
          rowKey="id"
          loading={isLoading}
          size="middle"
          scroll={{ x: 1100 }}
          pagination={{ defaultPageSize: 15, showSizeChanger: true, showTotal: (t) => `Всего: ${t}` }}
          locale={{ emptyText: 'Сделки не найдены' }}
        />
      </Card>

      <DealFormModal
        open={formState.open}
        deal={formState.deal}
        onClose={() => setFormState({ open: false, deal: null })}
      />
      <StageChangeModal deal={stageDeal} stages={stages} onClose={() => setStageDeal(null)} />
      <DealHistoryDrawer deal={historyDeal} onClose={() => setHistoryDeal(null)} />
    </>
  );
}
