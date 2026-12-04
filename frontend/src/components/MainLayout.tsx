import { Suspense, useState } from 'react';
import { Avatar, Button, Dropdown, Flex, Layout, Menu, Spin, Typography, theme } from 'antd';
import type { MenuProps } from 'antd';
import {
  AppstoreOutlined,
  BarChartOutlined,
  BookOutlined,
  DashboardOutlined,
  FileTextOutlined,
  FundOutlined,
  LineChartOutlined,
  LogoutOutlined,
  ShopOutlined,
  TeamOutlined,
  TransactionOutlined,
  UserOutlined,
} from '@ant-design/icons';
import { Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import type { Role } from '../types';
import { ROLE_LABELS } from '../utils/labels';

const { Header, Sider, Content } = Layout;

type MenuItem = Required<MenuProps>['items'][number];

const MENU: Record<Role, MenuItem[]> = {
  HEAD: [
    { key: '/dashboard', icon: <DashboardOutlined />, label: 'Аналитическая панель' },
    { key: '/deals', icon: <TransactionOutlined />, label: 'Сделки' },
    { key: '/plans', icon: <FundOutlined />, label: 'Планы продаж' },
    { key: '/analysis', icon: <BarChartOutlined />, label: 'Анализ план/факт' },
    { key: '/kpi', icon: <LineChartOutlined />, label: 'Показатели менеджеров' },
    { key: '/reports', icon: <FileTextOutlined />, label: 'Отчёты' },
    { key: '/clients', icon: <ShopOutlined />, label: 'Клиенты' },
  ],
  MANAGER: [
    { key: '/kpi', icon: <LineChartOutlined />, label: 'Мои показатели' },
    { key: '/deals', icon: <TransactionOutlined />, label: 'Мои сделки' },
    { key: '/clients', icon: <ShopOutlined />, label: 'Клиенты' },
  ],
  ADMIN: [
    { key: '/users', icon: <TeamOutlined />, label: 'Учётные записи' },
    { key: '/references', icon: <BookOutlined />, label: 'Справочники' },
  ],
};

export function MainLayout() {
  const navigate = useNavigate();
  const location = useLocation();
  const { user, logout } = useAuth();
  const { token } = theme.useToken();
  const [collapsed, setCollapsed] = useState(false);

  const items: MenuItem[] = [
    ...(user ? MENU[user.role] : []),
    { type: 'divider' },
    { key: '/profile', icon: <UserOutlined />, label: 'Профиль' },
  ];

  const handleLogout = () => {
    logout();
    navigate('/login', { replace: true });
  };

  const userMenu: MenuProps['items'] = [
    { key: 'profile', icon: <UserOutlined />, label: 'Профиль', onClick: () => navigate('/profile') },
    { type: 'divider' },
    { key: 'logout', icon: <LogoutOutlined />, label: 'Выйти', danger: true, onClick: handleLogout },
  ];

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider
        theme="light"
        width={250}
        breakpoint="lg"
        collapsible
        collapsed={collapsed}
        onCollapse={setCollapsed}
        style={{ borderRight: `1px solid ${token.colorBorderSecondary}` }}
      >
        <Flex
          align="center"
          gap={10}
          style={{ height: 64, padding: '0 20px', borderBottom: `1px solid ${token.colorBorderSecondary}` }}
        >
          <AppstoreOutlined style={{ fontSize: 22, color: token.colorPrimary }} />
          {!collapsed && (
            <Typography.Text strong style={{ fontSize: 16, whiteSpace: 'nowrap' }}>
              Аналитика продаж
            </Typography.Text>
          )}
        </Flex>
        <Menu
          mode="inline"
          selectedKeys={[location.pathname]}
          items={items}
          onClick={({ key }) => navigate(key)}
          style={{ borderInlineEnd: 0, paddingTop: 8 }}
        />
      </Sider>
      <Layout>
        <Header
          style={{
            background: token.colorBgContainer,
            padding: '0 24px',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            borderBottom: `1px solid ${token.colorBorderSecondary}`,
          }}
        >
          <Typography.Text type="secondary">Оценка эффективности менеджеров по продажам</Typography.Text>
          <Dropdown menu={{ items: userMenu }} placement="bottomRight" trigger={['click']}>
            <Button type="text" style={{ height: 48 }}>
              <Flex align="center" gap={10}>
                <Avatar style={{ background: token.colorPrimary }} icon={<UserOutlined />} />
                <Flex vertical align="start" style={{ lineHeight: 1.3 }}>
                  <Typography.Text strong>{user?.fullName}</Typography.Text>
                  <Typography.Text type="secondary" style={{ fontSize: 12 }}>
                    {user ? ROLE_LABELS[user.role] : ''}
                  </Typography.Text>
                </Flex>
              </Flex>
            </Button>
          </Dropdown>
        </Header>
        <Content style={{ margin: 24 }}>
          <Suspense fallback={<Flex justify="center" style={{ padding: 80 }}><Spin size="large" /></Flex>}>
            <Outlet />
          </Suspense>
        </Content>
      </Layout>
    </Layout>
  );
}
