/**
 * 通用表单弹窗组件
 * 用于新增/编辑复用，基于 Ant Design Modal + Form
 */
import React, { useEffect, useCallback } from 'react';
import { Modal, Form, message } from 'antd';
import type { FormInstance } from 'antd/es/form';

// 组件 Props 定义
export interface FormModalProps {
  open: boolean;
  title: string;
  mode: 'create' | 'edit';
  initialValues?: Record<string, any>;
  onSubmit: (values: Record<string, any>) => Promise<void>;
  onCancel: () => void;
  loading?: boolean;
  width?: number;
  children: React.ReactNode; // Form.Item 内容
  form?: FormInstance;
  confirmLoading?: boolean;
  okText?: string;
  cancelText?: string;
  className?: string;
  style?: React.CSSProperties;
}

const FormModal: React.FC<FormModalProps> = ({
  open,
  title,
  mode,
  initialValues,
  onSubmit,
  onCancel,
  loading = false,
  width = 640,
  children,
  form: externalForm,
  confirmLoading,
  okText,
  cancelText,
  className,
  style,
}) => {
  const [internalForm] = Form.useForm();
  const form = externalForm || internalForm;

  // 当弹窗打开或初始值变化时，设置表单值
  useEffect(() => {
    if (open) {
      if (mode === 'edit' && initialValues) {
        form.setFieldsValue(initialValues);
      } else {
        form.resetFields();
      }
    }
  }, [open, mode, initialValues, form]);

  // 处理确认提交
  const handleOk = useCallback(async () => {
    try {
      const values = await form.validateFields();
      await onSubmit(values);
    } catch (error: any) {
      // 表单验证失败或提交出错
      if (error?.errorFields) {
        // 表单验证错误，不处理，由 Form 组件显示错误信息
        return;
      }
      message.error(error?.message || '操作失败');
    }
  }, [form, onSubmit]);

  // 处理取消
  const handleCancel = useCallback(() => {
    form.resetFields();
    onCancel();
  }, [form, onCancel]);

  // 根据模式设置默认按钮文字
  const defaultOkText = okText || (mode === 'create' ? '创建' : '保存');
  const defaultCancelText = cancelText || '取消';

  return (
    <Modal
      open={open}
      title={title}
      width={width}
      onOk={handleOk}
      onCancel={handleCancel}
      confirmLoading={confirmLoading || loading}
      okText={defaultOkText}
      cancelText={defaultCancelText}
      className={className}
      style={style}
      destroyOnClose={false}
      maskClosable={false}
    >
      <Form
        form={form}
        layout="vertical"
        autoComplete="off"
        style={{ marginTop: 16 }}
      >
        {children}
      </Form>
    </Modal>
  );
};

export default FormModal;
