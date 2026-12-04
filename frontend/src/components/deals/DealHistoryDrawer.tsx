import { Drawer, Empty, Spin, Tag, Timeline, Typography } from 'antd';
import { useQuery } from '@tanstack/react-query';
import { dealApi } from '../../api/dealApi';
import { queryKeys } from '../../api/queryKeys';
import type { Deal } from '../../types';
import { formatDateTime } from '../../utils/format';

/** История изменения этапов сделки (таблица deal_stage_history). */
export function DealHistoryDrawer({ deal, onClose }: { deal: Deal | null; onClose: () => void }) {
  const { data, isLoading } = useQuery({
    queryKey: queryKeys.dealHistory(deal?.id ?? 0),
    queryFn: () => dealApi.history(deal!.id),
    enabled: !!deal,
  });

  return (
    <Drawer title={deal ? `История: ${deal.name}` : 'История'} open={!!deal} onClose={onClose} size="large">
      {isLoading ? (
        <Spin />
      ) : !data?.length ? (
        <Empty description="История пуста" />
      ) : (
        <Timeline
          items={data.map((h) => ({
            color: h.toStageName === 'Проиграна' ? 'red' : h.fromStageName ? 'blue' : 'green',
            title: formatDateTime(h.changedAt),
            content: (
              <>
                <div>
                  {h.fromStageName ? (
                    <>
                      <Tag>{h.fromStageName}</Tag>→ <Tag color="blue">{h.toStageName}</Tag>
                    </>
                  ) : (
                    <>
                      Создана на этапе <Tag color="blue">{h.toStageName}</Tag>
                    </>
                  )}
                </div>
                {h.comment && <Typography.Text italic>«{h.comment}»</Typography.Text>}
                <div>
                  <Typography.Text type="secondary" style={{ fontSize: 12 }}>
                    {h.changedBy ?? 'Система'}
                  </Typography.Text>
                </div>
              </>
            ),
          }))}
        />
      )}
    </Drawer>
  );
}
