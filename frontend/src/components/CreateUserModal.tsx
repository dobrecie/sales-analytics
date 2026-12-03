import React from 'react';
import { Modal, Form, Input, Select, message } from 'antd';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { userApi, type CreateUserRequest } from '../api/userApi';

interface CreateUserModalProps {
  open: boolean;
  onCancel: () => void;
}

export const CreateUserModal: React.FC<CreateUserModalProps> = ({ open, onCancel }) => {
  const [form] = Form.useForm();
  const queryClient = useQueryClient();

  const mutation = useMutation({
    mutationFn: (data: CreateUserRequest) => userApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['users'] });
      message.success('Пользователь создан');
      form.resetFields();
      onCancel();
    },
    onError: (error: any) => {
      message.error(error.response?.data?.message || 'Ошибка создания');
    },
  });

  const onFinish = (values: CreateUserRequest) => {
    mutation.mutate(values);
  };

  return (
    <Modal
      title="Создать пользователя"
      open={open}
      onCancel={onCancel}
      onOk={() => form.submit()}
      confirmLoading={mutation.isPending}
    >
      <Form form={form} layout="vertical" onFinish={onFinish}>
        <Form.Item
          name="login"
          label="Логин"
          rules={[{ required: true, message: 'Введите логин' }]}
        >
          <Input />
        </Form.Item>
        <Form.Item
          name="password"
          label="Пароль"
          rules={[{ required: true, message: 'Введите пароль' }]}
        >
          <Input.Password />
        </Form.Item>
        <Form.Item
          name="fullName"
          label="ФИО"
          rules={[{ required: true, message: 'Введите ФИО' }]}
        >
          <Input />
        </Form.Item>
        <Form.Item
          name="email"
          label="Email"
          rules={[
            { required: true, message: 'Введите email' },
            { type: 'email', message: 'Некорректный email' },
          ]}
        >
          <Input />
        </Form.Item>
        <Form.Item
          name="role"
          label="Роль"
          rules={[{ required: true, message: 'Выберите роль' }]}
        >
          <Select>
            <Select.Option value="ADMIN">Администратор</Select.Option>
            <Select.Option value="HEAD">Руководитель</Select.Option>
            <Select.Option value="MANAGER">Менеджер</Select.Option>
          </Select>
        </Form.Item>
      </Form>
    </Modal>
  );
};