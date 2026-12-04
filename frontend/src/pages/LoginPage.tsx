import { Alert, Button, Card, Flex, Form, Input, Typography } from 'antd';
import { AppstoreOutlined, LockOutlined, UserOutlined } from '@ant-design/icons';
import { useMutation } from '@tanstack/react-query';
import { Navigate, useNavigate } from 'react-router-dom';
import { authApi } from '../api/authApi';
import { useAuth } from '../auth/AuthContext';
import { homePath } from '../auth/homePath';
import type { AuthRequest } from '../types';
import { getErrorMessage } from '../utils/errors';

const DEMO_ACCOUNTS = [
  { login: 'head', role: 'Руководитель отдела' },
  { login: 'manager', role: 'Менеджер' },
  { login: 'admin', role: 'Администратор' },
];

export function LoginPage() {
  const navigate = useNavigate();
  const { login, token, user } = useAuth();
  const [form] = Form.useForm<AuthRequest>();

  const mutation = useMutation({
    mutationFn: authApi.login,
    onSuccess: (response) => {
      login(response);
      navigate(homePath(response.role), { replace: true });
    },
  });

  if (token && user) {
    return <Navigate to={homePath(user.role)} replace />;
  }

  return (
    <Flex
      justify="center"
      align="center"
      style={{ minHeight: '100vh', padding: 16, background: 'linear-gradient(135deg, #e6f4ff 0%, #f5f7fa 100%)' }}
    >
      <Card style={{ width: '100%', maxWidth: 420 }}>
        <Flex vertical align="center" gap={4} style={{ marginBottom: 24 }}>
          <AppstoreOutlined style={{ fontSize: 40, color: '#1677ff' }} />
          <Typography.Title level={3} style={{ margin: 0 }}>
            Аналитика продаж
          </Typography.Title>
          <Typography.Text type="secondary" style={{ textAlign: 'center' }}>
            Оценка эффективности менеджеров по продажам
          </Typography.Text>
        </Flex>

        {mutation.isError && (
          <Alert
            type="error"
            showIcon
            title={getErrorMessage(mutation.error, 'Не удалось выполнить вход')}
            style={{ marginBottom: 16 }}
          />
        )}

        <Form form={form} onFinish={(values) => mutation.mutate(values)} size="large" layout="vertical">
          <Form.Item name="login" rules={[{ required: true, message: 'Введите логин' }]}>
            <Input prefix={<UserOutlined />} placeholder="Логин" autoComplete="username" autoFocus />
          </Form.Item>
          <Form.Item name="password" rules={[{ required: true, message: 'Введите пароль' }]}>
            <Input.Password prefix={<LockOutlined />} placeholder="Пароль" autoComplete="current-password" />
          </Form.Item>
          <Button type="primary" htmlType="submit" loading={mutation.isPending} block>
            Войти
          </Button>
        </Form>

        <Card size="small" style={{ marginTop: 24, background: '#fafafa' }}>
          <Typography.Text type="secondary" style={{ fontSize: 12 }}>
            Тестовые учётные записи (пароль <Typography.Text code>password123</Typography.Text>):
          </Typography.Text>
          <Flex gap={8} wrap style={{ marginTop: 8 }}>
            {DEMO_ACCOUNTS.map((a) => (
              <Button
                key={a.login}
                size="small"
                onClick={() => form.setFieldsValue({ login: a.login, password: 'password123' })}
              >
                {a.login} — {a.role}
              </Button>
            ))}
          </Flex>
        </Card>
      </Card>
    </Flex>
  );
}
