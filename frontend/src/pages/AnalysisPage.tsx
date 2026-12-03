import React from 'react';
import { Typography } from 'antd';

const { Title } = Typography;

export const AnalysisPage: React.FC = () => (
  <div>
    <Title level={3}>Анализ результатов</Title>
    <p>Здесь будет анализ KPI менеджеров</p>
  </div>
);