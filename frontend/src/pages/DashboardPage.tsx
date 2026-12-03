import React from 'react';
import { Typography, Card, Row, Col, Statistic } from 'antd';
import { DollarOutlined, CheckCircleOutlined, RiseOutlined } from '@ant-design/icons';

const { Title } = Typography;

export const DashboardPage: React.FC = () => {
  return (
    <div>
      <Title level={3}>Аналитическая панель</Title>
      <Row gutter={[16, 16]}>
        <Col span={8}>
          <Card>
            <Statistic
              title="Выручка за период"
              value={1250000}
              prefix={<DollarOutlined />}
              suffix="р."
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic
              title="Успешные сделки"
              value={42}
              prefix={<CheckCircleOutlined />}
              suffix="шт."
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card>
            <Statistic
              title="Конверсия"
              value={28.5}
              prefix={<RiseOutlined />}
              suffix="%"
            />
          </Card>
        </Col>
      </Row>
    </div>
  );
};