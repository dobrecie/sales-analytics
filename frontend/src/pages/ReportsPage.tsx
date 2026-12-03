import React from 'react';
import { Typography } from 'antd';

const { Title } = Typography;

export const ReportsPage: React.FC = () => (
  <div>
    <Title level={3}>Отчёты</Title>
    <p>Здесь будут отчёты по продажам</p>
  </div>
);