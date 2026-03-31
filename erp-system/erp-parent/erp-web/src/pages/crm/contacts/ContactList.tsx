import React, { useState, useCallback } from 'react';
import { Modal, message, Space, Form, Input, Select, Switch } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import {
  SearchForm,
  DataTable,
  FormModal,
  StatusTag,
  PermissionButton,
} from '@/components/common';
import type { SearchField } from '@/components/common';
import { useTable, useForm } from '@/composables';
import type { Contact, ContactQuery, CreateContactParams } from '@/types/crm';
import { pageContacts, createContact, updateContact, deleteContact } from '@/api/crm/contactApi';

/**
 * 联系人管理页面
 */
const ContactList: React.FC = () => {
  const [form] = Form.useForm();
  const [customerSearchLoading, setCustomerSearchLoading] = useState(false);
  const [customerOptions] = useState<{ label: string; value: string }[]>([]);

  // 表格配置
  const table = useTable<Contact, ContactQuery>({
    fetchApi: pageContacts,
    defaultPageSize: 10,
  });

  // 表单配置
  const formModal = useForm({
    createTitle: '新增联系人',
    editTitle: '编辑联系人',
    onSubmitCreate: async (values) => {
      await createContact(values as CreateContactParams);
      message.success('联系人创建成功');
    },
    onSubmitEdit: async (id, values) => {
      await updateContact(id, { ...values, id });
      message.success('联系人更新成功');
    },
    onSuccess: () => {
      table.refresh();
    },
  });

  // 搜索字段配置
  const searchFields: SearchField[] = [
    { name: 'contactName', label: '联系人姓名', type: 'input' },
    { name: 'mobile', label: '手机号', type: 'input' },
  ];

  // 表格列定义
  const columns = [
    { title: '姓名', dataIndex: 'contactName', width: 120 },
    { title: '所属客户', dataIndex: 'customerName', width: 180 },
    { title: '职位', dataIndex: 'position', width: 120 },
    { title: '手机号', dataIndex: 'mobile', width: 130 },
    { title: '固定电话', dataIndex: 'phone', width: 130 },
    { title: '邮箱', dataIndex: 'email', width: 180 },
    {
      title: '主要联系人',
      dataIndex: 'isDefault',
      width: 100,
      align: 'center' as const,
      render: (value: number) => (
        <StatusTag
          status={value}
          statusMap={{
            1: { text: '是', color: 'success' },
            0: { text: '否', color: 'default' },
          }}
        />
      ),
    },
    {
      title: '操作',
      key: 'action',
      width: 150,
      fixed: 'right' as const,
      render: (_: unknown, record: Contact) => (
        <Space size="small">
          <PermissionButton
            permission="crm:contact:edit"
            type="link"
            size="small"
            onClick={() => handleEdit(record)}
          >
            编辑
          </PermissionButton>
          <PermissionButton
            permission="crm:contact:delete"
            type="link"
            size="small"
            danger
            onClick={() => handleDelete(record)}
          >
            删除
          </PermissionButton>
        </Space>
      ),
    },
  ];

  // 处理编辑
  const handleEdit = useCallback((record: Contact) => {
    formModal.openEdit(record.id, {
      ...record,
      isDefault: record.isDefault === 1,
    });
  }, [formModal]);

  // 处理删除
  const handleDelete = useCallback((record: Contact) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除联系人"${record.contactName}"吗？`,
      okText: '确定',
      cancelText: '取消',
      okButtonProps: { danger: true },
      onOk: async () => {
        await deleteContact(record.id);
        message.success('删除成功');
        table.refresh();
      },
    });
  }, [table]);

  return (
    <div>
      {/* 搜索表单 */}
      <SearchForm
        fields={searchFields}
        onSearch={table.search}
        onReset={table.reset}
        loading={table.loading}
      />

      {/* 数据表格 */}
      <DataTable
        columns={columns}
        dataSource={table.dataSource}
        loading={table.loading}
        pagination={table.pagination}
        rowKey="id"
        scroll={{ x: 1200 }}
        toolbar={
          <PermissionButton
            permission="crm:contact:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => formModal.openCreate()}
          >
            新增联系人
          </PermissionButton>
        }
      />

      {/* 新增/编辑表单弹窗 */}
      <FormModal
        open={formModal.formOpen}
        title={formModal.formTitle}
        mode={formModal.formMode}
        initialValues={formModal.initialValues}
        onSubmit={formModal.handleSubmit}
        onCancel={formModal.closeForm}
        loading={formModal.loading}
        width={600}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            name="customerId"
            label="所属客户"
            rules={[{ required: true, message: '请选择所属客户' }]}
          >
            <Select
              showSearch
              placeholder="请选择所属客户"
              filterOption={false}
              loading={customerSearchLoading}
              options={customerOptions}
              onSearch={async (value) => {
                if (value) {
                  setCustomerSearchLoading(true);
                  try {
                    // 这里应该调用客户搜索API
                    // const result = await searchCustomers(value);
                    // setCustomerOptions(result.map(c => ({ label: c.customerName, value: c.id })));
                  } finally {
                    setCustomerSearchLoading(false);
                  }
                }
              }}
            />
          </Form.Item>
          <Form.Item
            name="contactName"
            label="姓名"
            rules={[{ required: true, message: '请输入姓名' }]}
          >
            <Input placeholder="请输入姓名" maxLength={50} />
          </Form.Item>
          <Form.Item name="position" label="职位">
            <Input placeholder="请输入职位" maxLength={50} />
          </Form.Item>
          <Form.Item name="mobile" label="手机号">
            <Input placeholder="请输入手机号" maxLength={20} />
          </Form.Item>
          <Form.Item name="phone" label="固定电话">
            <Input placeholder="请输入固定电话" maxLength={20} />
          </Form.Item>
          <Form.Item name="email" label="邮箱">
            <Input placeholder="请输入邮箱" type="email" maxLength={100} />
          </Form.Item>
          <Form.Item name="wechat" label="微信">
            <Input placeholder="请输入微信号" maxLength={50} />
          </Form.Item>
          <Form.Item name="isDefault" label="是否主要联系人" valuePropName="checked">
            <Switch checkedChildren="是" unCheckedChildren="否" />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea placeholder="请输入备注" rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </FormModal>
    </div>
  );
};

export default ContactList;
