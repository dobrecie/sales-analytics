import React from 'react';
import { Typography, Table, Button, Tag } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import { dealApi } from '../api/dealApi';
import { useAuth } from '../auth/AuthProvider';

const { Title } = Typography;

export const DealsPage: React.FC = () => {
  const { user } = useAuth();

  const { data: deals, isLoading } = useQuery({
    queryKey: ['deals'],
    queryFn: () => dealApi.getAll().then((r) => r.data),
  });

  const getStageColor = (stageName: string) => {
    const colors: Record<string, string> = {
      'Новая': 'blue',
      'В работе': 'orange',
      'Переговоры': 'purple',
      'Завершена успешно': 'green',
      'Завершена неуспешно': 'red',
    };
    return colors[stageName] || 'default';
  };

  const columns = [
    { title: 'Название', dataIndex: 'name', key: 'name' },
    { title: 'Клиент', dataIndex: 'clientName', key: 'clientName' },
    { title: 'Менеджер', dataIndex: 'managerName', key: 'managerName' },
    {
      title: 'Сумма',
      dataIndex: 'amount',
      key: 'amount',
      render: (amount: number) => `${amount?.toLocaleString()} р.`,
    },
    {
      title: 'Этап',
      dataIndex: 'stageName',
      key: 'stageName',
      render: (stageName: string) => (
        <Tag color={getStageColor(stageName)}>{stageName}</Tag>
      ),
    },
    {
      title: 'Дата создания',
      dataIndex: 'createdDate',
      key: 'createdDate',
      render: (date: string) => date ? new Date(date).toLocaleDateString('ru-RU') : '-',
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <Title level={3}>
          {user?.role === 'MANAGER' ? 'Мои сделки' : 'Все сделки'}
        </Title>
        <Button type="primary" icon={<PlusOutlined />}>
          Создать сделку
        </Button>
      </div>
      <Table
        columns={columns}
        dataSource={deals || []}
        rowKey="id"
        loading={isLoading}
        locale={{ emptyText: 'Сделки не найдены' }}
      />
    </div>
  );
};