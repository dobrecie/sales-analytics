import React from 'react';
import { Typography, Card, Descriptions } from 'antd';
import { useAuth } from '../auth/AuthProvider';

const { Title } = Typography;

export const ProfilePage: React.FC = () => {
  const { user } = useAuth();

  return (
    <div>
      <Title level={3}>Профиль</Title>
      <Card>
        <Descriptions column={1}>
          <Descriptions.Item label="ФИО">{user?.fullName}</Descriptions.Item>
          <Descriptions.Item label="Логин">{user?.login}</Descriptions.Item>
          <Descriptions.Item label="Роль">{user?.role}</Descriptions.Item>
          <Descriptions.Item label="Email">{user?.email || 'не указан'}</Descriptions.Item>
        </Descriptions>
      </Card>
    </div>
  );
};