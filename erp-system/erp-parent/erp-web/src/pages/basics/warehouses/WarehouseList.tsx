/**
 * 仓库管理页面
 * 管理仓库基础信息
 */
import React from 'react';
import { Button, Space, Modal, message, Form, Input, InputNumber, Select, Row, Col } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';

import { SearchForm, DataTable, FormModal, StatusTag, PermissionButton } from '@/components/common';
import { useTable, useForm } from '@/composables';
import {
  pageWarehouses,
  createWarehouse,
  updateWarehouse,
  deleteWarehouse,
} from '@/api/basics/warehouseApi';
import type { Warehouse, WarehouseQuery, CreateWarehouseParams, UpdateWarehouseParams } from '@/types/basics';
import { defaultStatusMaps } from '@/components/common/StatusTag';

// 仓库状态映射
const warehouseStatusMap = defaultStatusMaps.enabled;

// 仓库类型选项
const warehouseTypeOptions = [
  { label: '常温仓', value: 1 },
  { label: '冷藏仓', value: 2 },
  { label: '冷冻仓', value: 3 },
];

const WarehouseList: React.FC = () => {
  const [form] = Form.useForm();

  // 表格数据
  const {
    dataSource,
    loading,
    pagination,
    search,
    reset,
    refresh,
  } = useTable<Warehouse, WarehouseQuery>({
    fetchApi: pageWarehouses,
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
    createTitle: '新增仓库',
    editTitle: '编辑仓库',
    onSubmitCreate: async (values) => {
      const params: CreateWarehouseParams = {
        warehouseCode: values.warehouseCode,
        warehouseName: values.warehouseName,
        warehouseType: values.warehouseType,
        address: values.address,
        managerName: values.managerName,
        managerPhone: values.managerPhone,
        capacity: values.capacity,
        area: values.area,
        remark: values.remark,
      };
      await createWarehouse(params);
      message.success('创建成功');
    },
    onSubmitEdit: async (id, values) => {
      await updateWarehouse(id, {
        warehouseName: values.warehouseName,
        warehouseType: values.warehouseType,
        address: values.address,
        managerName: values.managerName,
        managerPhone: values.managerPhone,
        capacity: values.capacity,
        area: values.area,
        remark: values.remark,
        version: values.version,
      });
      message.success('更新成功');
    },
    onSuccess: refresh,
  });

  // 搜索字段配置
  const searchFields = [
    { name: 'warehouseCode', label: '仓库编码', type: 'input' as const },
    { name: 'warehouseName', label: '仓库名称', type: 'input' as const },
    {
      name: 'status',
      label: '状态',
      type: 'select' as const,
      options: [
        { label: '启用', value: 1 },
        { label: '禁用', value: 0 },
      ],
    },
  ];

  // 表格列配置
  const columns = [
    {
      title: '仓库编码',
      dataIndex: 'warehouseCode',
      width: 120,
      fixed: 'left' as const,
    },
    {
      title: '仓库名称',
      dataIndex: 'warehouseName',
      width: 160,
      ellipsis: true,
    },
    {
      title: '类型',
      dataIndex: 'warehouseType',
      width: 100,
      render: (type: number) => warehouseTypeOptions.find(o => o.value === type)?.label || '-',
    },
    {
      title: '地址',
      dataIndex: 'address',
      width: 200,
      ellipsis: true,
    },
    {
      title: '负责人',
      dataIndex: 'managerName',
      width: 100,
    },
    {
      title: '联系电话',
      dataIndex: 'managerPhone',
      width: 120,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (status: number) => (
        <StatusTag status={status} statusMap={warehouseStatusMap} />
      ),
    },
    {
      title: '操作',
      key: 'action',
      width: 150,
      fixed: 'right' as const,
      render: (_: unknown, record: Warehouse) => (
        <Space size="small">
          <PermissionButton
            permission="basics:warehouse:edit"
            type="link"
            size="small"
            icon={<EditOutlined />}
            onClick={() => openEdit(record.id, record)}
          >
            编辑
          </PermissionButton>
          <PermissionButton
            permission="basics:warehouse:delete"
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

  // 处理删除
  const handleDelete = (record: Warehouse) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除仓库"${record.warehouseName}"吗？此操作不可恢复。`,
      okType: 'danger',
      onOk: async () => {
        try {
          await deleteWarehouse(record.id);
          message.success('删除成功');
          refresh();
        } catch (error) {
          message.error('删除失败');
        }
      },
    });
  };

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

      {/* 仓库列表 */}
      <DataTable
        columns={columns}
        dataSource={dataSource}
        loading={loading}
        pagination={pagination}
        scroll={{ x: 1000 }}
        toolbar={
          <PermissionButton
            permission="basics:warehouse:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => openCreate()}
          >
            新增仓库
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
        width={640}
        form={form}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="warehouseCode"
              label="仓库编码"
              rules={[{ required: true, message: '请输入仓库编码' }]}
            >
              <Input placeholder="请输入仓库编码" disabled={formMode === 'edit'} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="warehouseName"
              label="仓库名称"
              rules={[{ required: true, message: '请输入仓库名称' }]}
            >
              <Input placeholder="请输入仓库名称" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item 
              name="warehouseType" 
              label="仓库类型"
              rules={[{ required: true, message: '请选择仓库类型' }]}
            >
              <Select placeholder="请选择仓库类型" options={warehouseTypeOptions} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="managerName" label="负责人">
              <Input placeholder="请输入负责人" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="managerPhone" label="联系电话">
              <Input placeholder="请输入联系电话" />
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="capacity" label="库容量(SKU数)">
              <InputNumber placeholder="库容量" min={0} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
          <Col span={6}>
            <Form.Item name="area" label="面积(㎡)">
              <InputNumber placeholder="面积" min={0} style={{ width: '100%' }} />
            </Form.Item>
          </Col>
        </Row>
        <Form.Item name="address" label="地址">
          <Input placeholder="请输入仓库地址" />
        </Form.Item>
        <Form.Item name="remark" label="备注">
          <Input.TextArea rows={2} placeholder="请输入备注" />
        </Form.Item>
        <Form.Item name="version" hidden>
          <Input />
        </Form.Item>
      </FormModal>
    </div>
  );
};

export default WarehouseList;
