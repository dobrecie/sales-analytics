import { useEffect, useMemo } from 'react';
import { App, DatePicker, Form, Input, Modal, Select, Tag, Typography } from 'antd';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import dayjs, { type Dayjs } from 'dayjs';
import { dealApi } from '../../api/dealApi';
import { kpiDependentKeys, queryKeys } from '../../api/queryKeys';
import type { ChangeStageRequest, Deal, DealStage } from '../../types';
import { getErrorMessage } from '../../utils/errors';
import { DATE_FORMAT, toApiDate } from '../../utils/format';
import { nextStage, stageColor } from './stageUtils';

interface StageChangeModalProps {
  deal: Deal | null;
  stages: DealStage[];
  onClose: () => void;
}

interface FormValues {
  stageId: number;
  comment?: string;
  closedDate?: Dayjs;
}

export function StageChangeModal({ deal, stages, onClose }: StageChangeModalProps) {
  const [form] = Form.useForm<FormValues>();
  const { message } = App.useApp();
  const queryClient = useQueryClient();
  const selectedStageId = Form.useWatch('stageId', form);

  const selectedStage = useMemo(() => stages.find((s) => s.id === selectedStageId), [stages, selectedStageId]);

  useEffect(() => {
    if (deal) {
      form.resetFields();
      form.setFieldsValue({ stageId: nextStage(deal, stages)?.id, closedDate: dayjs() });
    }
  }, [deal, stages, form]);

  const mutation = useMutation({
    mutationFn: (data: ChangeStageRequest) => dealApi.changeStage(deal!.id, data),
    onSuccess: (updated) => {
      kpiDependentKeys.forEach((key) => queryClient.invalidateQueries({ queryKey: key }));
      queryClient.invalidateQueries({ queryKey: queryKeys.dealHistory(updated.id) });
      message.success(`Сделка переведена на этап «${updated.stageName}»`);
      onClose();
    },
    onError: (error) => message.error(getErrorMessage(error)),
  });

  const onFinish = (values: FormValues) => {
    mutation.mutate({
      stageId: values.stageId,
      comment: values.comment,
      closedDate: selectedStage?.isFinal && values.closedDate ? toApiDate(values.closedDate) : undefined,
    });
  };

  return (
    <Modal
      title="Смена этапа сделки"
      open={!!deal}
      onCancel={onClose}
      onOk={() => form.submit()}
      okText="Перевести"
      confirmLoading={mutation.isPending}
      forceRender
    >
      {deal && (
        <Typography.Paragraph>
          <Typography.Text strong>{deal.name}</Typography.Text>
          <br />
          Текущий этап: <Tag color={stageColor(deal)}>{deal.stageName}</Tag>
        </Typography.Paragraph>
      )}
      <Form form={form} layout="vertical" onFinish={onFinish}>
        <Form.Item name="stageId" label="Новый этап" rules={[{ required: true, message: 'Выберите этап' }]}>
          <Select
            options={[...stages]
              .sort((a, b) => a.orderIndex - b.orderIndex)
              .map((s) => ({
                value: s.id,
                disabled: s.id === deal?.stageId,
                label: s.isFinal ? `${s.name} (${s.isSuccess ? 'успех' : 'проигрыш'})` : s.name,
              }))}
          />
        </Form.Item>
        {selectedStage?.isFinal && deal && (
          <Form.Item name="closedDate" label="Дата закрытия" rules={[{ required: true, message: 'Укажите дату' }]}>
            <DatePicker
              format={DATE_FORMAT}
              style={{ width: '100%' }}
              disabledDate={(d) => d.isAfter(dayjs(), 'day') || d.isBefore(dayjs(deal.createdDate), 'day')}
            />
          </Form.Item>
        )}
        <Form.Item name="comment" label="Комментарий" rules={[{ max: 500 }]}>
          <Input.TextArea rows={3} placeholder="Например: клиент согласовал коммерческое предложение" />
        </Form.Item>
      </Form>
    </Modal>
  );
}
