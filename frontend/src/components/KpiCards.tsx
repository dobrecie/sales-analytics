import { Card, Col, Row, Statistic } from 'antd';
import {
  CheckCircleOutlined,
  CloseCircleOutlined,
  DollarOutlined,
  PercentageOutlined,
  PlusCircleOutlined,
  ShoppingOutlined,
} from '@ant-design/icons';
import type { KpiMetrics } from '../types';

interface KpiCardsProps {
  metrics: KpiMetrics | undefined;
  loading?: boolean;
}

/** Карточки основных KPI (FR-8): выручка, сделки, конверсия, средний чек. */
export function KpiCards({ metrics, loading }: KpiCardsProps) {
  const cards = [
    { title: 'Выручка', value: metrics?.revenue, icon: <DollarOutlined />, suffix: 'р.', precision: 2, color: '#1677ff' },
    { title: 'Успешные сделки', value: metrics?.wonCount, icon: <CheckCircleOutlined />, suffix: 'шт.', color: '#52c41a' },
    { title: 'Конверсия', value: metrics?.conversion, icon: <PercentageOutlined />, suffix: '%', precision: 2, color: '#722ed1' },
    { title: 'Средний чек', value: metrics?.avgCheck, icon: <ShoppingOutlined />, suffix: 'р.', precision: 2, color: '#fa8c16' },
    { title: 'Новые сделки', value: metrics?.newDeals, icon: <PlusCircleOutlined />, suffix: 'шт.', color: '#13c2c2' },
    { title: 'Проигранные сделки', value: metrics?.lostCount, icon: <CloseCircleOutlined />, suffix: 'шт.', color: '#ff4d4f' },
  ];

  return (
    <Row gutter={[16, 16]}>
      {cards.map((c) => (
        <Col key={c.title} xs={24} sm={12} xl={8} xxl={4}>
          <Card loading={loading} size="small">
            <Statistic
              title={c.title}
              value={c.value ?? 0}
              precision={c.precision}
              prefix={<span style={{ color: c.color }}>{c.icon}</span>}
              suffix={c.suffix}
              groupSeparator=" "
              decimalSeparator=","
            />
          </Card>
        </Col>
      ))}
    </Row>
  );
}
