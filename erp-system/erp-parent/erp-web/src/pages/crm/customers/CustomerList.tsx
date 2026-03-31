import React, { useState, useCallback } from 'react';
import { Modal, message, Space, Button, Form, Input, Select, InputNumber } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import {
  SearchForm,
  DataTable,
  FormModal,
  DetailDrawer,
  StatusTag,
  PermissionButton,
} from '@/components/common';
import type { SearchField } from '@/components/common';
import type { DetailItem } from '@/components/common/DetailDrawer';
import { useTable, useForm } from '@/composables';
import type { Customer, CustomerQuery, CreateCustomerParams } from '@/types/crm';
import { CustomerTypeEnum, CustomerStatusEnum } from '@/types/crm';
import {
  pageCustomers,
  createCustomer,
  updateCustomer,
  deleteCustomer,
  getCustomerCredit,
} from '@/api/crm/customerApi';

// 客户类型映射
const customerTypeMap: Record<number, { text: string; color: string }> = {
  [CustomerTypeEnum.SUPERMARKET]: { text: '超市', color: 'blue' },
  [CustomerTypeEnum.CONVENIENCE]: { text: '便利店', color: 'green' },
  [CustomerTypeEnum.DISTRIBUTOR]: { text: '二批商', color: 'orange' },
  [CustomerTypeEnum.KA]: { text: 'KA客户', color: 'purple' },
};

// 客户状态映射
const customerStatusMap: Record<number, { text: string; color: string }> = {
  [CustomerStatusEnum.POTENTIAL]: { text: '潜在客户', color: 'default' },
  [CustomerStatusEnum.FORMAL]: { text: '正式客户', color: 'success' },
  [CustomerStatusEnum.DISABLED]: { text: '停用', color: 'warning' },
  [CustomerStatusEnum.BLACKLIST]: { text: '黑名单', color: 'error' },
};

/**
 * 客户管理页面
 */
const CustomerList: React.FC = () => {
  const [form] = Form.useForm();
  // hasPermission is used by PermissionButton component
  const [detailOpen, setDetailOpen] = useState(false);
  const [currentCustomer, setCurrentCustomer] = useState<Customer | null>(null);
  const [creditInfo, setCreditInfo] = useState<{
    creditLimit: number;
    creditUsed: number;
    availableCredit: number;
  } | null>(null);

  // 表格配置
  const table = useTable<Customer, CustomerQuery>({
    fetchApi: pageCustomers,
    defaultPageSize: 10,
  });

  // 表单配置
  const formModal = useForm({
    createTitle: '新增客户',
    editTitle: '编辑客户',
    onSubmitCreate: async (values) => {
      await createCustomer(values as CreateCustomerParams);
      message.success('客户创建成功');
    },
    onSubmitEdit: async (id, values) => {
      await updateCustomer(id, { ...values, id, version: 0 });
      message.success('客户更新成功');
    },
    onSuccess: () => {
      table.refresh();
    },
  });

  // 搜索字段配置
  const searchFields: SearchField[] = [
    { name: 'customerCode', label: '客户编码', type: 'input' },
    { name: 'customerName', label: '客户名称', type: 'input' },
    {
      name: 'customerType',
      label: '客户类型',
      type: 'select',
      options: [
        { label: '超市', value: CustomerTypeEnum.SUPERMARKET },
        { label: '便利店', value: CustomerTypeEnum.CONVENIENCE },
        { label: '二批商', value: CustomerTypeEnum.DISTRIBUTOR },
        { label: 'KA客户', value: CustomerTypeEnum.KA },
      ],
    },
    {
      name: 'status',
      label: '状态',
      type: 'select',
      options: [
        { label: '潜在客户', value: CustomerStatusEnum.POTENTIAL },
        { label: '正式客户', value: CustomerStatusEnum.FORMAL },
        { label: '停用', value: CustomerStatusEnum.DISABLED },
        { label: '黑名单', value: CustomerStatusEnum.BLACKLIST },
      ],
    },
  ];

  // 表格列定义
  const columns = [
    { title: '客户编码', dataIndex: 'customerCode', width: 120 },
    { title: '客户名称', dataIndex: 'customerName', width: 180 },
    {
      title: '客户类型',
      dataIndex: 'customerType',
      width: 100,
      render: (type: CustomerTypeEnum) => (
        <StatusTag status={type} statusMap={customerTypeMap} />
      ),
    },
    { title: '联系人', dataIndex: 'contactName', width: 100 },
    { title: '电话', dataIndex: 'phone', width: 130 },
    {
      title: '信用额度',
      dataIndex: 'creditLimit',
      width: 120,
      align: 'right' as const,
      render: (value: number) => `¥${(value || 0).toFixed(2)}`,
    },
    {
      title: '可用额度',
      dataIndex: 'availableCredit',
      width: 120,
      align: 'right' as const,
      render: (value: number) => {
        const color = value > 0 ? 'green' : 'red';
        return <span style={{ color }}>¥{(value || 0).toFixed(2)}</span>;
      },
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (status: CustomerStatusEnum) => (
        <StatusTag status={status} statusMap={customerStatusMap} />
      ),
    },
    {
      title: '操作',
      key: 'action',
      width: 180,
      fixed: 'right' as const,
      render: (_: unknown, record: Customer) => (
        <Space size="small">
          <PermissionButton
            permission="crm:customer:edit"
            type="link"
            size="small"
            onClick={() => handleEdit(record)}
          >
            编辑
          </PermissionButton>
          <Button type="link" size="small" onClick={() => handleViewDetail(record)}>
            详情
          </Button>
          <PermissionButton
            permission="crm:customer:delete"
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
  const handleEdit = useCallback((record: Customer) => {
    formModal.openEdit(record.id, {
      ...record,
      customerType: record.customerType,
      status: record.status,
    });
  }, [formModal]);

  // 处理查看详情
  const handleViewDetail = useCallback(async (record: Customer) => {
    setCurrentCustomer(record);
    setDetailOpen(true);
    try {
      const credit = await getCustomerCredit(record.id);
      setCreditInfo(credit);
    } catch {
      setCreditInfo(null);
    }
  }, []);

  // 处理删除
  const handleDelete = useCallback((record: Customer) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除客户"${record.customerName}"吗？`,
      okText: '确定',
      cancelText: '取消',
      okButtonProps: { danger: true },
      onOk: async () => {
        await deleteCustomer(record.id);
        message.success('删除成功');
        table.refresh();
      },
    });
  }, [table]);

  // 详情抽屉配置
  const detailItems: DetailItem[] = currentCustomer ? [
    { label: '客户编码', value: currentCustomer.customerCode },
    { label: '客户名称', value: currentCustomer.customerName },
    {
      label: '客户类型',
      value: currentCustomer.customerType,
      render: (v) => <StatusTag status={v} statusMap={customerTypeMap} />,
    },
    {
      label: '状态',
      value: currentCustomer.status,
      render: (v) => <StatusTag status={v} statusMap={customerStatusMap} />,
    },
    { label: '联系电话', value: currentCustomer.phone },
    { label: '邮箱', value: currentCustomer.email },
    { label: '省份', value: currentCustomer.province },
    { label: '城市', value: currentCustomer.city },
    { label: '区/县', value: currentCustomer.district },
    { label: '详细地址', value: currentCustomer.address, span: 2 },
    { label: '销售员', value: currentCustomer.salespersonName },
    { label: '账期(天)', value: currentCustomer.paymentDays },
    {
      label: '信用额度',
      value: creditInfo?.creditLimit || currentCustomer.creditLimit,
      render: (v) => `¥${(v || 0).toFixed(2)}`,
    },
    {
      label: '已用额度',
      value: creditInfo?.creditUsed || currentCustomer.creditUsed,
      render: (v) => `¥${(v || 0).toFixed(2)}`,
    },
    {
      label: '可用额度',
      value: creditInfo?.availableCredit || currentCustomer.availableCredit,
      render: (v) => {
        const color = v > 0 ? 'green' : 'red';
        return <span style={{ color }}>¥{(v || 0).toFixed(2)}</span>;
      },
    },
    { label: '累计订单数', value: currentCustomer.totalOrderCount },
    {
      label: '累计订单金额',
      value: currentCustomer.totalOrderAmount,
      render: (v) => `¥${(v || 0).toFixed(2)}`,
    },
    {
      label: '最后下单时间',
      value: currentCustomer.lastOrderTime,
      render: (v) => v ? dayjs(v).format('YYYY-MM-DD HH:mm') : '-',
    },
    { label: '备注', value: currentCustomer.remark, span: 2 },
    {
      label: '创建时间',
      value: currentCustomer.createdAt,
      render: (v) => v ? dayjs(v).format('YYYY-MM-DD HH:mm:ss') : '-',
    },
  ] : [];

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
        scroll={{ x: 1400 }}
        toolbar={
          <PermissionButton
            permission="crm:customer:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => formModal.openCreate()}
          >
            新增客户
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
        width={720}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            name="customerName"
            label="客户名称"
            rules={[{ required: true, message: '请输入客户名称' }]}
          >
            <Input placeholder="请输入客户名称" maxLength={100} />
          </Form.Item>
          <Form.Item
            name="customerType"
            label="客户类型"
            rules={[{ required: true, message: '请选择客户类型' }]}
          >
            <Select placeholder="请选择客户类型">
              <Select.Option value={CustomerTypeEnum.SUPERMARKET}>超市</Select.Option>
              <Select.Option value={CustomerTypeEnum.CONVENIENCE}>便利店</Select.Option>
              <Select.Option value={CustomerTypeEnum.DISTRIBUTOR}>二批商</Select.Option>
              <Select.Option value={CustomerTypeEnum.KA}>KA客户</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item name="phone" label="联系电话">
            <Input placeholder="请输入联系电话" maxLength={20} />
          </Form.Item>
          <Form.Item name="address" label="详细地址">
            <Input.TextArea placeholder="请输入详细地址" rows={2} maxLength={200} />
          </Form.Item>
          <Form.Item name="salespersonId" label="负责业务员">
            <Input placeholder="请输入负责业务员ID" />
          </Form.Item>
          <Form.Item name="paymentDays" label="账期天数">
            <InputNumber min={0} placeholder="账期天数" style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="creditLimit" label="信用额度">
            <InputNumber
              min={0}
              precision={2}
              placeholder="信用额度"
              style={{ width: '100%' }}
              formatter={(value) => `¥ ${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}
              parser={(value) => value!.replace(/\¥\s?|(,*)/g, '') as any}
            />
          </Form.Item>
          <Form.Item name="status" label="状态">
            <Select placeholder="请选择状态">
              <Select.Option value={CustomerStatusEnum.POTENTIAL}>潜在客户</Select.Option>
              <Select.Option value={CustomerStatusEnum.FORMAL}>正式客户</Select.Option>
              <Select.Option value={CustomerStatusEnum.DISABLED}>停用</Select.Option>
              <Select.Option value={CustomerStatusEnum.BLACKLIST}>黑名单</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea placeholder="请输入备注" rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </FormModal>

      {/* 详情抽屉 */}
      <DetailDrawer
        open={detailOpen}
        title="客户详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setCurrentCustomer(null);
          setCreditInfo(null);
        }}
        width={640}
      />
    </div>
  );
};

export default CustomerList;
