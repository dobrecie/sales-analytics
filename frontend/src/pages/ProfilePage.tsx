import { useEffect } from 'react';
import { App, Button, Card, Col, Descriptions, Divider, Form, Input, Row, Tag } from 'antd';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { profileApi } from '../api/authApi';
import { queryKeys } from '../api/queryKeys';
import { useAuth } from '../auth/AuthContext';
import { ROLE_LABELS } from '../utils/labels';
import { PageHeader } from '../components/PageHeader';
import type { UpdateProfileRequest } from '../types';
import { getErrorField, getErrorMessage } from '../utils/errors';
import { formatDate } from '../utils/format';

interface FormValues extends UpdateProfileRequest {
  confirmPassword?: string;
}

export function ProfilePage() {
  const [form] = Form.useForm<FormValues>();
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  const { updateUser } = useAuth();

  const { data: profile, isLoading } = useQuery({ queryKey: queryKeys.profile, queryFn: profileApi.get });

  useEffect(() => {
    if (profile) form.setFieldsValue({ fullName: profile.fullName, email: profile.email ?? '' });
  }, [profile, form]);

  const mutation = useMutation({
    mutationFn: profileApi.update,
    onSuccess: (updated, variables) => {
      queryClient.setQueryData(queryKeys.profile, updated);
      updateUser({ fullName: updated.fullName });
      form.setFieldsValue({ currentPassword: undefined, newPassword: undefined, confirmPassword: undefined });
      message.success(variables.newPassword ? 'Профиль и пароль обновлены' : 'Профиль обновлён');
    },
    onError: (error) => {
      const field = getErrorField(error);
      if (field) form.setFields([{ name: field as keyof FormValues, errors: [getErrorMessage(error)] }]);
      else message.error(getErrorMessage(error));
    },
  });

  const onFinish = ({ confirmPassword: _confirm, ...values }: FormValues) => {
    void _confirm;
    mutation.mutate({
      ...values,
      currentPassword: values.newPassword ? values.currentPassword : undefined,
      newPassword: values.newPassword || undefined,
    });
  };

  return (
    <>
      <PageHeader title="Профиль" subtitle="Личные данные и смена пароля" />
      <Row gutter={[16, 16]}>
        <Col xs={24} lg={10}>
          <Card title="Учётная запись" loading={isLoading}>
            {profile && (
              <Descriptions
                column={1}
                items={[
                  { key: 'login', label: 'Логин', children: profile.login },
                  { key: 'role', label: 'Роль', children: <Tag color="blue">{ROLE_LABELS[profile.role]}</Tag> },
                  { key: 'name', label: 'ФИО', children: profile.fullName },
                  { key: 'email', label: 'Email', children: profile.email || 'не указан' },
                  ...(profile.managerId
                    ? [
                        { key: 'dep', label: 'Подразделение', children: profile.departmentName ?? '—' },
                        { key: 'pos', label: 'Должность', children: profile.position ?? '—' },
                        { key: 'hire', label: 'Дата приёма', children: formatDate(profile.hireDate) },
                      ]
                    : []),
                ]}
              />
            )}
          </Card>
        </Col>
        <Col xs={24} lg={14}>
          <Card title="Редактирование профиля">
            <Form form={form} layout="vertical" onFinish={onFinish} style={{ maxWidth: 480 }}>
              <Form.Item name="fullName" label="ФИО" rules={[{ required: true, message: 'Введите ФИО' }, { max: 150 }]}>
                <Input />
              </Form.Item>
              <Form.Item name="email" label="Email" rules={[{ type: 'email', message: 'Некорректный email' }, { max: 100 }]}>
                <Input placeholder="user@example.com" />
              </Form.Item>

              <Divider titlePlacement="start" plain>
                Смена пароля (необязательно)
              </Divider>
              <Form.Item name="newPassword" label="Новый пароль" rules={[{ min: 6, message: 'Не менее 6 символов' }]}>
                <Input.Password autoComplete="new-password" />
              </Form.Item>
              <Form.Item
                name="confirmPassword"
                label="Повторите новый пароль"
                dependencies={['newPassword']}
                rules={[
                  ({ getFieldValue }) => ({
                    validator(_, value) {
                      if (!getFieldValue('newPassword') || value === getFieldValue('newPassword')) return Promise.resolve();
                      return Promise.reject(new Error('Пароли не совпадают'));
                    },
                  }),
                ]}
              >
                <Input.Password autoComplete="new-password" />
              </Form.Item>
              <Form.Item
                name="currentPassword"
                label="Текущий пароль"
                dependencies={['newPassword']}
                rules={[
                  ({ getFieldValue }) => ({
                    required: !!getFieldValue('newPassword'),
                    message: 'Введите текущий пароль для смены пароля',
                  }),
                ]}
              >
                <Input.Password autoComplete="current-password" />
              </Form.Item>
              <Button type="primary" htmlType="submit" loading={mutation.isPending}>
                Сохранить
              </Button>
            </Form>
          </Card>
        </Col>
      </Row>
    </>
  );
}
