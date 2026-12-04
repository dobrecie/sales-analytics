import { Card } from 'antd';
import { PageHeader } from '../components/PageHeader';
import { ClientsTab } from '../components/references/ClientsTab';

/** Клиенты для руководителя и менеджера (менеджер может добавлять клиентов под свои сделки). */
export function ClientsPage() {
  return (
    <>
      <PageHeader title="Клиенты" subtitle="Компании-покупатели" />
      <Card>
        <ClientsTab />
      </Card>
    </>
  );
}
