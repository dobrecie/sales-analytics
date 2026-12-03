import React from 'react';
import { Layout, Menu, Button, Dropdown, Typography, Space } from 'antd';
import {
  DashboardOutlined,
  TransactionOutlined,
  BarChartOutlined,
  FileTextOutlined,
  UserOutlined,
  LogoutOutlined,
  TeamOutlined,
  BookOutlined,
} from '@ant-design/icons';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthProvider';

const { Header, Sider, Content } = Layout;
const { Title } = Typography;

export const MainLayout: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, logout } = useAuth();

  // Меню зависит от роли
  const getMenuItems = () => {
    if (user?.role === 'ADMIN') {
      return [
        { key: '/users', icon: <TeamOutlined />, label: 'Учётные записи' },
        { key: '/profile', icon: <UserOutlined />, label: 'Профиль' },
      ];
    }
    if (user?.role === 'HEAD') {
      return [
        { key: '/dashboard', icon: <DashboardOutlined />, label: 'Аналитическая панель' },
        { key: '/deals', icon: <TransactionOutlined />, label: 'Сделки' },
        { key: '/plans', icon: <BarChartOutlined />, label: 'Планы' },
        { key: '/analysis', icon: <FileTextOutlined />, label: 'Анализ результатов' },
        { key: '/reports', icon: <BookOutlined />, label: 'Отчёты' },
        { key: '/profile', icon: <UserOutlined />, label: 'Профиль' },
      ];
    }
    if (user?.role === 'MANAGER') {
      return [
        { key: '/deals', icon: <TransactionOutlined />, label: 'Мои сделки' },
        { key: '/kpi', icon: <BarChartOutlined />, label: 'Мои показатели' },
        { key: '/profile', icon: <UserOutlined />, label: 'Профиль' },
      ];
    }
    return [];
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider theme="light" width={250}>
        <div style={{ padding: '16px', textAlign: 'center', borderBottom: '1px solid #f0f0f0' }}>
          <Title level={4} style={{ margin: 0 }}>
            Аналитика продаж
          </Title>
          <div style={{ color: '#888', fontSize: '12px', marginTop: '4px' }}>
            {user?.fullName} ({user?.role})
          </div>
        </div>
        <Menu
          mode="inline"
          selectedKeys={[location.pathname]}
          items={getMenuItems()}
          onClick={({ key }) => navigate(key)}
          style={{ borderRight: 0 }}
        />
      </Sider>
      <Layout>
        <Header style={{ background: '#fff', padding: '0 24px', display: 'flex', justifyContent: 'flex-end', alignItems: 'center', borderBottom: '1px solid #f0f0f0' }}>
          <Space>
            <span>{user?.fullName}</span>
            <Button type="text" icon={<LogoutOutlined />} onClick={handleLogout}>
              Выйти
            </Button>
          </Space>
        </Header>
        <Content style={{ margin: '24px', padding: '24px', background: '#fff', borderRadius: '8px' }}>
          {children}
        </Content>
      </Layout>
    </Layout>
  );
};