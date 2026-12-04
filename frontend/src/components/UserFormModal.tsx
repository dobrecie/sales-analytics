import { useEffect } from 'react';
import { App, Form, Input, Modal, Select } from 'antd';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { userApi } from '../api/userApi';
import { departmentApi } from '../api/referenceApi';
import { queryKeys } from '../api/queryKeys';
import type { CreateUserRequest, Role, User } from '../types';
import { getErrorField, getErrorMessage } from '../utils/errors';
import { ROLE_LABELS } from '../utils/labels';

type FormValues = CreateUserRequest;

/** Создание и редактирование учётной записи (администратор). */
export function UserFormModal({ open, user, onClose }: { open: boolean; user: User | null; onClose: () => void }) {
  const [form] = Form.useForm<FormValues>();
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  const role = Form.useWatch('role', form);
  const isEdit = !!user;

  const { data: departments = [] } = useQuery({
    queryKey: queryKeys.departments,
    queryFn: departmentApi.getAll,
    enabled: open,
  });

  useEffect(() => {
    if (!open) return;
    form.resetFields();
    if (user) {
      form.setFieldsValue({
        login: user.login,
        fullName: user.fullName,
        email: user.email ?? undefined,
        role: user.role,
        departmentId: user.departmentId ?? undefined,
        position: user.position ?? undefined,
      });
    } else {
      form.setFieldsValue({ role: 'MANAGER' });
    }
  }, [open, user, form]);

  const mutation = useMutation({
    mutationFn: (values: FormValues) =>
      user
        ? userApi.update(user.id, {
            fullName: values.fullName,
            email: values.email,
            role: values.role,
            password: values.password || undefined,
            departmentId: values.departmentId,
            position: values.position,
          })
        : userApi.create(values),
    onSuccess: () => {
      [queryKeys.users, queryKeys.managers, queryKeys.departments].forEach((key) =>
        queryClient.invalidateQueries({ queryKey: key }),
      );
      message.success(user ? 'Учётная запись обновлена' : 'Пользователь создан');
      onClose();
    },
    onError: (error) => {
      const field = getErrorField(error);
      if (field) form.setFields([{ name: field as keyof FormValues, errors: [getErrorMessage(error)] }]);
      else message.error(getErrorMessage(error));
    },
  });

  return (
    <Modal
      title={isEdit ? 'Редактирование пользователя' : 'Новый пользователь'}
      open={open}
      onCancel={onClose}
      onOk={() => form.submit()}
      okText={isEdit ? 'Сохранить' : 'Создать'}
      confirmLoading={mutation.isPending}
      forceRender
    >
      <Form form={form} layout="vertical" onFinish={(v) => mutation.mutate(v)}>
        <Form.Item
          name="login"
          label="Логин"
          rules={[
            { required: true, message: 'Введите логин' },
            { min: 3, max: 50, message: 'От 3 до 50 символов' },
            { pattern: /^[a-zA-Z0-9._-]+$/, message: 'Латинские буквы, цифры, «.», «-», «_»' },
          ]}
        >
          <Input disabled={isEdit} />
        </Form.Item>
        <Form.Item
          name="password"
          label={isEdit ? 'Новый пароль (оставьте пустым, чтобы не менять)' : 'Пароль'}
          rules={[{ required: !isEdit, message: 'Введите пароль' }, { min: 6, message: 'Не менее 6 символов' }]}
        >
          <Input.Password autoComplete="new-password" />
        </Form.Item>
        <Form.Item name="fullName" label="ФИО" rules={[{ required: true, message: 'Введите ФИО' }, { max: 150 }]}>
          <Input />
        </Form.Item>
        <Form.Item name="email" label="Email" rules={[{ type: 'email', message: 'Некорректный email' }]}>
          <Input />
        </Form.Item>
        <Form.Item name="role" label="Роль" rules={[{ required: true, message: 'Выберите роль' }]}>
          <Select options={(Object.keys(ROLE_LABELS) as Role[]).map((r) => ({ value: r, label: ROLE_LABELS[r] }))} />
        </Form.Item>
        {role === 'MANAGER' && (
          <>
            <Form.Item name="departmentId" label="Подразделение" rules={[{ required: true, message: 'Выберите подразделение' }]}>
              <Select placeholder="Выберите подразделение" options={departments.map((d) => ({ value: d.id, label: d.name }))} />
            </Form.Item>
            <Form.Item name="position" label="Должность">
              <Input placeholder="Менеджер по продажам" />
            </Form.Item>
          </>
        )}
      </Form>
    </Modal>
  );
}
