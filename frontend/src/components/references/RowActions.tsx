import { Button, Popconfirm, Space, Tooltip } from 'antd';
import { DeleteOutlined, EditOutlined } from '@ant-design/icons';

export function RowActions({ onEdit, onDelete }: { onEdit: () => void; onDelete?: () => void }) {
  return (
    <Space size={4}>
      <Tooltip title="Редактировать">
        <Button size="small" icon={<EditOutlined />} onClick={onEdit} />
      </Tooltip>
      {onDelete && (
        <Popconfirm title="Удалить запись?" okText="Удалить" cancelText="Отмена" okButtonProps={{ danger: true }} onConfirm={onDelete}>
          <Button size="small" danger icon={<DeleteOutlined />} />
        </Popconfirm>
      )}
    </Space>
  );
}
