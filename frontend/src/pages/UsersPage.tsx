import type { User } from '../types';

import React, { useState } from 'react';
import { Typography, Table, Button, Tag, message, Space } from 'antd';
import { PlusOutlined, LockOutlined, UnlockOutlined } from '@ant-design/icons';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { userApi } from '../api/userApi';
import { CreateUserModal } from '../components/CreateUserModal';

const { Title } = Typography;

export const UsersPage: React.FC = () => {
  const [modalOpen, setModalOpen] = useState(false);
  const queryClient = useQueryClient();

  const { data: users, isLoading } = useQuery({
    queryKey: ['users'],
    queryFn: () => userApi.getAll().then((r: { data: User[] }) => r.data),
  });

  const toggleMutation = useMutation({
    mutationFn: (id: number) => userApi.toggleActive(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      message.success('Статус обновлён');
    },
    onError: () => message.error('Не удалось изменить статус'),
  });

  const columns = [
    { title: 'Логин', dataIndex: 'login', key: 'login' },
    { title: 'ФИО', dataIndex: 'fullName', key: 'fullName' },
    { title: 'Роль', dataIndex: 'role', key: 'role' },
    { title: 'Email', dataIndex: 'email', key: 'email' },
    {
      title: 'Статус',
      dataIndex: 'isActive',
      key: 'isActive',
      render: (isActive: boolean) => (
        <Tag color={isActive ? 'green' : 'red'}>
          {isActive ? 'Активен' : 'Заблокирован'}
        </Tag>
      ),
    },
    {
      title: 'Действия',
      key: 'actions',
      render: (_: unknown, record: { id: number; isActive: boolean }) => (
        <Space>
          <Button
            size="small"
            icon={record.isActive ? <LockOutlined /> : <UnlockOutlined />}
            onClick={() => toggleMutation.mutate(record.id)}
          >
            {record.isActive ? 'Заблокировать' : 'Разблокировать'}
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <Title level={3}>Учётные записи</Title>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => setModalOpen(true)}>
          Создать пользователя
        </Button>
      </div>
      <Table
        columns={columns}
        dataSource={users || []}
        rowKey="id"
        loading={isLoading}
      />
      <CreateUserModal open={modalOpen} onCancel={() => setModalOpen(false)} />
    </div>
  );
};