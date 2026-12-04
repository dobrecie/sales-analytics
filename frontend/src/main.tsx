import React from 'react';
import ReactDOM from 'react-dom/client';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { App as AntApp, ConfigProvider } from 'antd';
import ruLocale from 'antd/locale/ru_RU';
import dayjs from 'dayjs';
import 'dayjs/locale/ru';
import quarterOfYear from 'dayjs/plugin/quarterOfYear';
import App from './App';
import './index.css';

dayjs.extend(quarterOfYear);
dayjs.locale('ru');

// В ru_RU у antd кнопки подтверждения подписаны «OK» — заменяем на русские
const ruRU = {
  ...ruLocale,
  Modal: { ...ruLocale.Modal!, okText: 'Сохранить', justOkText: 'Понятно' },
  Popconfirm: { ...ruLocale.Popconfirm!, okText: 'Да' },
};

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 1,
      refetchOnWindowFocus: false,
      staleTime: 30_000,
    },
  },
});

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <ConfigProvider locale={ruRU} theme={{ token: { colorPrimary: '#1677ff', borderRadius: 8 } }}>
      <AntApp>
        <QueryClientProvider client={queryClient}>
          <App />
        </QueryClientProvider>
      </AntApp>
    </ConfigProvider>
  </React.StrictMode>,
);
