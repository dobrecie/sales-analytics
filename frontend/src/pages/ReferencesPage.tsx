import { Card, Tabs } from 'antd';
import { PageHeader } from '../components/PageHeader';
import { ClientsTab } from '../components/references/ClientsTab';
import { DepartmentsTab } from '../components/references/DepartmentsTab';
import { KpiTypesTab } from '../components/references/KpiTypesTab';
import { ManagersTab } from '../components/references/ManagersTab';
import { StagesTab } from '../components/references/StagesTab';

export function ReferencesPage() {
  return (
    <>
      <PageHeader title="Справочники" subtitle="Нормативно-справочная информация системы" />
      <Card>
        <Tabs
          destroyOnHidden
          items={[
            { key: 'clients', label: 'Клиенты', children: <ClientsTab /> },
            { key: 'managers', label: 'Менеджеры', children: <ManagersTab /> },
            { key: 'departments', label: 'Подразделения', children: <DepartmentsTab /> },
            { key: 'stages', label: 'Этапы сделок', children: <StagesTab /> },
            { key: 'kpi', label: 'Виды KPI', children: <KpiTypesTab /> },
          ]}
        />
      </Card>
    </>
  );
}
