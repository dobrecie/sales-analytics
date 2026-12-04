import { useMemo, useState } from 'react';
import { App, Button, Card, Flex, Input, Popconfirm, Select, Space, Table, Tag, Tooltip } from 'antd';
import type { TableProps } from 'antd';
import { EditOutlined, LockOutlined, PlusOutlined, UnlockOutlined } from '@ant-design/icons';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { userApi } from '../api/userApi';
import { queryKeys } from '../api/queryKeys';
import { useAuth } from '../auth/AuthContext';
import { ROLE_LABELS } from '../utils/labels';
import { PageHeader } from '../components/PageHeader';
import { UserFormModal } from '../components/UserFormModal';
import type { Role, User } from '../types';
import { getErrorMessage } from '../utils/errors';

const ROLE_COLORS: Record<Role, string> = { ADMIN: 'red', HEAD: 'gold', MANAGER: 'blue' };

export function UsersPage() {
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  const { user: currentUser } = useAuth();
  const [formState, setFormState] = useState<{ open: boolean; user: User | null }>({ open: false, user: null });
  const [search, setSearch] = useState('');
  const [roleFilter, setRoleFilter] = useState<Role | undefined>();

  const { data: users, isLoading } = useQuery({ queryKey: queryKeys.users, queryFn: userApi.getAll });

  const toggleMutation = useMutation({
    mutationFn: userApi.toggleActive,
    onSuccess: (u) => {
      queryClient.invalidateQueries({ queryKey: queryKeys.users });
      queryClient.invalidateQueries({ queryKey: queryKeys.managers });
      message.success(u.isActive ? `${u.login}: учётная запись разблокирована` : `${u.login}: учётная запись заблокирована`);
    },
    onError: (error) => message.error(getErrorMessage(error)),
  });

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    return (users ?? []).filter(
      (u) =>
        (!roleFilter || u.role === roleFilter) &&
        (!q || u.login.toLowerCase().includes(q) || u.fullName.toLowerCase().includes(q)),
    );
  }, [users, search, roleFilter]);

  const columns: TableProps<User>['columns'] = [
    { title: 'Логин', dataIndex: 'login', key: 'login', sorter: (a, b) => a.login.localeCompare(b.login) },
    { title: 'ФИО', dataIndex: 'fullName', key: 'fullName', sorter: (a, b) => a.fullName.localeCompare(b.fullName, 'ru') },
    { title: 'Роль', dataIndex: 'role', key: 'role', render: (r: Role) => <Tag color={ROLE_COLORS[r]}>{ROLE_LABELS[r]}</Tag> },
    { title: 'Подразделение', dataIndex: 'departmentName', key: 'departmentName', render: (v) => v ?? '—' },
    { title: 'Email', dataIndex: 'email', key: 'email', render: (v) => v ?? '—' },
    {
      title: 'Статус',
      dataIndex: 'isActive',
      key: 'isActive',
      render: (active: boolean) => <Tag color={active ? 'green' : 'red'}>{active ? 'Активна' : 'Заблокирована'}</Tag>,
    },
    {
      title: 'Действия',
      key: 'actions',
      width: 120,
      render: (_, u) => (
        <Space size={4}>
          <Tooltip title="Редактировать">
            <Button size="small" icon={<EditOutlined />} onClick={() => setFormState({ open: true, user: u })} />
          </Tooltip>
          <Popconfirm
            title={u.isActive ? 'Заблокировать учётную запись?' : 'Разблокировать учётную запись?'}
            description={u.isActive ? 'Пользователь не сможет войти в систему' : undefined}
            okText="Да"
            cancelText="Отмена"
            disabled={u.id === currentUser?.id}
            onConfirm={() => toggleMutation.mutate(u.id)}
          >
            <Tooltip title={u.id === currentUser?.id ? 'Нельзя заблокировать себя' : u.isActive ? 'Заблокировать' : 'Разблокировать'}>
              <Button
                size="small"
                danger={u.isActive}
                disabled={u.id === currentUser?.id}
                icon={u.isActive ? <LockOutlined /> : <UnlockOutlined />}
              />
            </Tooltip>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <>
      <PageHeader
        title="Учётные записи"
        subtitle="Создание пользователей, назначение ролей, блокировка доступа"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setFormState({ open: true, user: null })}>
            Новый пользователь
          </Button>
        }
      />
      <Card>
        <Flex gap={12} wrap style={{ marginBottom: 16 }}>
          <Input.Search placeholder="Поиск по логину или ФИО" allowClear onChange={(e) => setSearch(e.target.value)} style={{ width: 280 }} />
          <Select
            value={roleFilter}
            onChange={setRoleFilter}
            allowClear
            placeholder="Все роли"
            style={{ width: 220 }}
            options={(Object.keys(ROLE_LABELS) as Role[]).map((r) => ({ value: r, label: ROLE_LABELS[r] }))}
          />
        </Flex>
        <Table columns={columns} dataSource={filtered} rowKey="id" loading={isLoading} scroll={{ x: 900 }} />
      </Card>
      <UserFormModal open={formState.open} user={formState.user} onClose={() => setFormState({ open: false, user: null })} />
    </>
  );
}
