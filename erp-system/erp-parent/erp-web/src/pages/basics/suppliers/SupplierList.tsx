/**
 * 供应商管理页面
 * 管理供应商基础信息
 */
import React, { useState } from 'react';
import { Button, Space, Modal, message, Form, Input, InputNumber, Select, Row, Col, Divider } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, EyeOutlined, CheckOutlined, StopOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';

import { SearchForm, DataTable, FormModal, DetailDrawer, StatusTag, PermissionButton } from '@/components/common';
import { useTable, useForm } from '@/composables';
import {
  pageSuppliers,
  getSupplier,
  createSupplier,
  updateSupplier,
  deleteSupplier,
  updateSupplierStatus,
} from '@/api/basics/supplierApi';
import type { Supplier, SupplierQuery, CreateSupplierParams, UpdateSupplierParams } from '@/types/basics';
import { defaultStatusMaps } from '@/components/common/StatusTag';

// 供应商状态映射
const supplierStatusMap = defaultStatusMaps.enabled;

// 供应商等级选项
const supplierLevelOptions = [
  { label: '战略供应商', value: 1 },
  { label: '重点供应商', value: 2 },
  { label: '普通供应商', value: 3 },
];

const SupplierList: React.FC = () => {
  const [form] = Form.useForm();

  // 详情抽屉
  const [detailOpen, setDetailOpen] = useState(false);
  const [currentSupplier, setCurrentSupplier] = useState<Supplier | null>(null);

  // 表格数据
  const {
    dataSource,
    loading,
    pagination,
    search,
    reset,
    refresh,
  } = useTable<Supplier, SupplierQuery>({
    fetchApi: pageSuppliers,
    defaultParams: { size: 10 },
  });

  // 表单管理
  const {
    formOpen,
    formMode,
    formTitle,
    editingId,
    initialValues,
    loading: formLoading,
    openCreate,
    openEdit,
    closeForm,
    handleSubmit,
  } = useForm({
    createTitle: '新增供应商',
    editTitle: '编辑供应商',
    onSubmitCreate: async (values) => {
      const params: CreateSupplierParams = {
        supplierCode: values.supplierCode,
        supplierName: values.supplierName,
        supplierLevel: values.supplierLevel,
        contact: values.contact,
        phone: values.phone,
        email: values.email,
        address: values.address,
        bankName: values.bankName,
        bankAccount: values.bankAccount,
        taxNo: values.taxNo,
        paymentDays: values.paymentDays,
        creditLimit: values.creditLimit,
        remark: values.remark,
      };
      await createSupplier(params);
      message.success('创建成功');
    },
    onSubmitEdit: async (id, values) => {
      await updateSupplier(id, {
        supplierName: values.supplierName,
        supplierLevel: values.supplierLevel,
        contact: values.contact,
        phone: values.phone,
        email: values.email,
        address: values.address,
        bankName: values.bankName,
        bankAccount: values.bankAccount,
        taxNo: values.taxNo,
        paymentDays: values.paymentDays,
        creditLimit: values.creditLimit,
        remark: values.remark,
        version: values.version,
      });
      message.success('更新成功');
    },
    onSuccess: refresh,
  });

  // 搜索字段配置
  const searchFields = [
    { name: 'supplierCode', label: '供应商编码', type: 'input' as const },
    { name: 'supplierName', label: '供应商名称', type: 'input' as const },
    { name: 'contact', label: '联系人', type: 'input' as const },
    {
      name: 'status',
      label: '状态',
      type: 'select' as const,
      options: [
        { label: '合作中', value: 1 },
        { label: '已停用', value: 0 },
      ],
    },
  ];

  // 表格列配置
  const columns = [
    {
      title: '供应商编码',
      dataIndex: 'supplierCode',
      width: 120,
      fixed: 'left' as const,
    },
    {
      title: '供应商名称',
      dataIndex: 'supplierName',
      width: 200,
      ellipsis: true,
    },
    {
      title: '联系人',
      dataIndex: 'contact',
      width: 80,
    },
    {
      title: '联系电话',
      dataIndex: 'phone',
      width: 120,
    },
    {
      title: '地址',
      dataIndex: 'address',
      width: 200,
      ellipsis: true,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (status: number) => (
        <StatusTag status={status} statusMap={supplierStatusMap} />
      ),
    },
    {
      title: '创建时间',
      dataIndex: 'createdAt',
      width: 160,
      render: (val: string) => val ? dayjs(val).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '操作',
      key: 'action',
      width: 220,
      fixed: 'right' as const,
      render: (_: unknown, record: Supplier) => (
        <Space size="small">
          <PermissionButton
            permission="basics:supplier:edit"
            type="link"
            size="small"
            icon={<EditOutlined />}
            onClick={() => openEdit(record.id, record)}
          >
            编辑
          </PermissionButton>
          <PermissionButton
            permission="basics:supplier:view"
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => handleViewDetail(record)}
          >
            详情
          </PermissionButton>
          {record.status === 1 ? (
            <PermissionButton
              permission="basics:supplier:edit"
              type="link"
              size="small"
              danger
              icon={<StopOutlined />}
              onClick={() => handleStatusChange(record, 0)}
            >
              停用
            </PermissionButton>
          ) : (
            <PermissionButton
              permission="basics:supplier:edit"
              type="link"
              size="small"
              icon={<CheckOutlined />}
              onClick={() => handleStatusChange(record, 1)}
            >
              启用
            </PermissionButton>
          )}
          <PermissionButton
            permission="basics:supplier:delete"
            type="link"
            size="small"
            danger
            icon={<DeleteOutlined />}
            onClick={() => handleDelete(record)}
          >
            删除
          </PermissionButton>
        </Space>
      ),
    },
  ];

  // 查看详情
  const handleViewDetail = async (record: Supplier) => {
    try {
      const detail = await getSupplier(record.id);
      setCurrentSupplier(detail);
      setDetailOpen(true);
    } catch (error) {
      message.error('获取详情失败');
    }
  };

  // 处理状态变更
  const handleStatusChange = (record: Supplier, status: number) => {
    Modal.confirm({
      title: status === 1 ? '确认启用' : '确认停用',
      content: status === 1 
        ? `确定要启用供应商"${record.supplierName}"吗？` 
        : `确定要停用供应商"${record.supplierName}"吗？`,
      onOk: async () => {
        try {
          await updateSupplierStatus(record.id, status);
          message.success('操作成功');
          refresh();
        } catch (error) {
          message.error('操作失败');
        }
      },
    });
  };

  // 处理删除
  const handleDelete = (record: Supplier) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除供应商"${record.supplierName}"吗？此操作不可恢复。`,
      okType: 'danger',
      onOk: async () => {
        try {
          await deleteSupplier(record.id);
          message.success('删除成功');
          refresh();
        } catch (error) {
          message.error('删除失败');
        }
      },
    });
  };

  // 详情抽屉内容
  const detailItems = currentSupplier ? [
    { label: '供应商编码', value: currentSupplier.supplierCode },
    { label: '供应商名称', value: currentSupplier.supplierName },
    { 
      label: '供应商等级', 
      value: supplierLevelOptions.find(o => o.value === currentSupplier.supplierLevel)?.label || '-' 
    },
    { label: '状态', value: currentSupplier.status, render: (v: number) => (
      <StatusTag status={v} statusMap={supplierStatusMap} />
    )},
    { label: '联系人', value: currentSupplier.contact },
    { label: '联系电话', value: currentSupplier.phone },
    { label: '邮箱', value: currentSupplier.email },
    { label: '地址', value: currentSupplier.address, span: 2 },
    { label: '开户银行', value: currentSupplier.bankName },
    { label: '银行账号', value: currentSupplier.bankAccount },
    { label: '统一信用代码', value: currentSupplier.taxNo },
    { label: '账期（天）', value: currentSupplier.paymentDays },
    { 
      label: '信用额度', 
      value: currentSupplier.creditLimit,
      render: (v: number) => v ? `¥${v.toFixed(2)}` : '-'
    },
    { label: '备注', value: currentSupplier.remark, span: 2 },
    { 
      label: '创建时间', 
      value: currentSupplier.createdAt,
      render: (v: string) => v ? dayjs(v).format('YYYY-MM-DD HH:mm:ss') : '-'
    },
    { 
      label: '更新时间', 
      value: currentSupplier.updatedAt,
      render: (v: string) => v ? dayjs(v).format('YYYY-MM-DD HH:mm:ss') : '-'
    },
  ] : [];

  return (
    <div>
      {/* 搜索表单 */}
      <div style={{ marginBottom: 16 }}>
        <SearchForm
          fields={searchFields}
          onSearch={search}
          onReset={reset}
          loading={loading}
        />
      </div>

      {/* 供应商列表 */}
      <DataTable
        columns={columns}
        dataSource={dataSource}
        loading={loading}
        pagination={pagination}
        scroll={{ x: 1300 }}
        toolbar={
          <PermissionButton
            permission="basics:supplier:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => openCreate()}
          >
            新增供应商
          </PermissionButton>
        }
        style={{ marginBottom: 0 }}
      />

      {/* 新增/编辑表单弹窗 */}
      <FormModal
        open={formOpen}
        title={formTitle}
        mode={formMode}
        initialValues={initialValues}
        onSubmit={handleSubmit}
        onCancel={closeForm}
        loading={formLoading}
        width={800}
        form={form}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="supplierCode"
              label="供应商编码"
              rules={[{ required: true, message: '请输入供应商编码' }]}
            >
              <Input placeholder="请输入供应商编码" disabled={formMode === 'edit'} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="supplierName"
              label="供应商名称"
              rules={[{ required: true, message: '请输入供应商名称' }]}
            >
              <Input placeholder="请输入供应商名称" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="supplierLevel" label="供应商等级">
              <Select placeholder="请选择供应商等级" options={supplierLevelOptions} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="contact" label="联系人">
              <Input placeholder="请输入联系人" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="phone" label="联系电话">
              <Input placeholder="请输入联系电话" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="email" label="邮箱">
              <Input placeholder="请输入邮箱" />
            </Form.Item>
          </Col>
        </Row>
        <Form.Item name="address" label="地址">
          <Input placeholder="请输入地址" />
        </Form.Item>

        <Divider plain>财务信息</Divider>

        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="bankName" label="开户银行">
              <Input placeholder="请输入开户银行" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="bankAccount" label="银行账号">
              <Input placeholder="请输入银行账号" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="taxNo" label="统一信用代码">
              <Input placeholder="请输入统一信用代码" />
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="paymentDays" label="账期（天）">
              <InputNumber placeholder="请输入账期" min={0} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="creditLimit" label="信用额度">
              <InputNumber
                placeholder="请输入信用额度"
                min={0}
                precision={2}
                style={{ width: '100%' }}
              />
            </Form.Item>
          </Col>
        </Row>
        <Form.Item name="remark" label="备注">
          <Input.TextArea rows={2} placeholder="请输入备注" />
        </Form.Item>
        <Form.Item name="version" hidden>
          <Input />
        </Form.Item>
      </FormModal>

      {/* 详情抽屉 */}
      <DetailDrawer
        open={detailOpen}
        title="供应商详情"
        items={detailItems}
        onClose={() => setDetailOpen(false)}
        width={640}
      />
    </div>
  );
};

export default SupplierList;
