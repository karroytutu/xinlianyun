import React, { useState, useCallback } from 'react';
import { Modal, message, Space, Button, Form, Input, Select, InputNumber, DatePicker, Table, Typography } from 'antd';
import { PlusOutlined, DeleteOutlined } from '@ant-design/icons';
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
import type { PurchaseOrder, PurchaseOrderQuery, CreatePurchaseOrderParams } from '@/types/order';
import { PurchaseOrderStatusEnum, ApprovalStatusEnum } from '@/types/order';
import {
  pagePurchaseOrders,
  createPurchaseOrder,
  getPurchaseOrder,
  approvePurchaseOrder,
  cancelPurchaseOrder,
} from '@/api/order/purchaseOrderApi';

const { Text } = Typography;

// 采购订单状态映射
const purchaseStatusMap: Record<number, { text: string; color: string }> = {
  [PurchaseOrderStatusEnum.DRAFT]: { text: '草稿', color: 'default' },
  [PurchaseOrderStatusEnum.SUBMITTED]: { text: '已提交', color: 'processing' },
  [PurchaseOrderStatusEnum.CONFIRMED]: { text: '已确认', color: 'cyan' },
  [PurchaseOrderStatusEnum.PARTIAL_RECEIVED]: { text: '部分入库', color: 'warning' },
  [PurchaseOrderStatusEnum.COMPLETED]: { text: '已完成', color: 'success' },
  [PurchaseOrderStatusEnum.CANCELLED]: { text: '已取消', color: 'error' },
};

// 审批状态映射
const approvalStatusMap: Record<number, { text: string; color: string }> = {
  [ApprovalStatusEnum.NOT_REQUIRED]: { text: '无需审批', color: 'default' },
  [ApprovalStatusEnum.PENDING]: { text: '待审批', color: 'warning' },
  [ApprovalStatusEnum.APPROVED]: { text: '已通过', color: 'success' },
  [ApprovalStatusEnum.REJECTED]: { text: '已拒绝', color: 'error' },
};

// 采购明细项类型
interface PurchaseItem {
  key: string;
  skuId: string;
  skuCode: string;
  skuName: string;
  unit: string;
  quantity: number;
  unitPrice: number;
  amount: number;
}

/**
 * 采购订单管理页面
 */
const PurchaseOrderList: React.FC = () => {
  const [form] = Form.useForm();
  const [detailOpen, setDetailOpen] = useState(false);
  const [currentOrder, setCurrentOrder] = useState<PurchaseOrder | null>(null);
  const [orderItems, setOrderItems] = useState<PurchaseItem[]>([]);

  // 表格配置
  const table = useTable<PurchaseOrder, PurchaseOrderQuery>({
    fetchApi: pagePurchaseOrders,
    defaultPageSize: 10,
  });

  // 表单配置
  const formModal = useForm({
    createTitle: '新增采购订单',
    editTitle: '编辑采购订单',
    onSubmitCreate: async (values) => {
      if (orderItems.length === 0) {
        message.error('请添加采购明细');
        return;
      }
      await createPurchaseOrder({
        ...values,
        requestDeliveryDate: values.requestDeliveryDate?.format('YYYY-MM-DD'),
        items: orderItems.map((item) => ({
          skuId: item.skuId,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
        })),
      } as CreatePurchaseOrderParams);
      message.success('采购订单创建成功');
    },
    onSuccess: () => {
      table.refresh();
      setOrderItems([]);
    },
  });

  // 搜索字段配置
  const searchFields: SearchField[] = [
    { name: 'purchaseOrderNo', label: '订单编号', type: 'input' },
    { name: 'supplierName', label: '供应商名称', type: 'input' },
    {
      name: 'status',
      label: '订单状态',
      type: 'select',
      options: [
        { label: '草稿', value: PurchaseOrderStatusEnum.DRAFT },
        { label: '已提交', value: PurchaseOrderStatusEnum.SUBMITTED },
        { label: '已确认', value: PurchaseOrderStatusEnum.CONFIRMED },
        { label: '部分入库', value: PurchaseOrderStatusEnum.PARTIAL_RECEIVED },
        { label: '已完成', value: PurchaseOrderStatusEnum.COMPLETED },
        { label: '已取消', value: PurchaseOrderStatusEnum.CANCELLED },
      ],
    },
    { name: 'createdAt', label: '创建时间', type: 'rangePicker' },
  ];

  // 生成唯一key
  const generateKey = () => `item_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`;

  // 添加明细行
  const handleAddItem = useCallback(() => {
    setOrderItems([
      ...orderItems,
      {
        key: generateKey(),
        skuId: '',
        skuCode: '',
        skuName: '',
        unit: '',
        quantity: 1,
        unitPrice: 0,
        amount: 0,
      },
    ]);
  }, [orderItems]);

  // 删除明细行
  const handleRemoveItem = useCallback((key: string) => {
    setOrderItems(orderItems.filter((item) => item.key !== key));
  }, [orderItems]);

  // 更新明细行
  const handleUpdateItem = useCallback((key: string, field: string, value: any) => {
    setOrderItems(orderItems.map((item) => {
      if (item.key !== key) return item;
      const updated = { ...item, [field]: value };
      updated.amount = updated.quantity * updated.unitPrice;
      return updated;
    }));
  }, [orderItems]);

  // 处理查看详情
  const handleViewDetail = useCallback(async (record: PurchaseOrder) => {
    try {
      const detail = await getPurchaseOrder(record.id);
      setCurrentOrder(detail);
      setDetailOpen(true);
    } catch {
      message.error('获取详情失败');
    }
  }, []);

  // 处理审核
  const handleApprove = useCallback((record: PurchaseOrder) => {
    Modal.confirm({
      title: '确认审核',
      content: `确定要审核通过采购订单"${record.purchaseOrderNo}"吗？`,
      okText: '确定',
      cancelText: '取消',
      onOk: async () => {
        await approvePurchaseOrder(record.id);
        message.success('审核成功');
        table.refresh();
      },
    });
  }, [table]);

  // 处理取消
  const handleCancel = useCallback((record: PurchaseOrder) => {
    Modal.confirm({
      title: '取消订单',
      content: `确定要取消采购订单"${record.purchaseOrderNo}"吗？`,
      okText: '确定',
      cancelText: '取消',
      okButtonProps: { danger: true },
      onOk: async () => {
        await cancelPurchaseOrder(record.id);
        message.success('订单已取消');
        table.refresh();
      },
    });
  }, [table]);

  // 表格列定义
  const columns = [
    { title: '订单编号', dataIndex: 'purchaseOrderNo', width: 150 },
    { title: '供应商', dataIndex: 'supplierName', width: 180 },
    { title: '仓库', dataIndex: 'warehouseName', width: 120 },
    {
      title: '订单状态',
      dataIndex: 'status',
      width: 100,
      render: (status: PurchaseOrderStatusEnum) => (
        <StatusTag status={status} statusMap={purchaseStatusMap} />
      ),
    },
    {
      title: '审批状态',
      dataIndex: 'approvalStatus',
      width: 100,
      render: (status: ApprovalStatusEnum) => (
        status ? <StatusTag status={status} statusMap={approvalStatusMap} /> : '-'
      ),
    },
    {
      title: '总金额',
      dataIndex: 'totalAmount',
      width: 120,
      align: 'right' as const,
      render: (value: number) => `¥${(value || 0).toFixed(2)}`,
    },
    {
      title: '创建时间',
      dataIndex: 'createdAt',
      width: 160,
      render: (time: string) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '操作',
      key: 'action',
      width: 200,
      fixed: 'right' as const,
      render: (_: unknown, record: PurchaseOrder) => {
        const isDraft = record.status === PurchaseOrderStatusEnum.DRAFT;
        const isPendingApproval = record.approvalStatus === ApprovalStatusEnum.PENDING;
        const canCancel = record.status < PurchaseOrderStatusEnum.PARTIAL_RECEIVED;

        return (
          <Space size="small">
            <Button type="link" size="small" onClick={() => handleViewDetail(record)}>
              详情
            </Button>
            {isDraft && (
              <PermissionButton
                permission="order:purchase:edit"
                type="link"
                size="small"
                onClick={() => formModal.openEdit(record.id, record)}
              >
                编辑
              </PermissionButton>
            )}
            {isPendingApproval && (
              <PermissionButton
                permission="order:purchase:approve"
                type="link"
                size="small"
                onClick={() => handleApprove(record)}
              >
                审核
              </PermissionButton>
            )}
            {canCancel && (
              <PermissionButton
                permission="order:purchase:approve"
                type="link"
                size="small"
                danger
                onClick={() => handleCancel(record)}
              >
                取消
              </PermissionButton>
            )}
          </Space>
        );
      },
    },
  ];

  // 明细表格列定义
  const itemColumns = [
    { title: 'SKU编码', dataIndex: 'skuCode', width: 120 },
    { title: '商品名称', dataIndex: 'skuName', width: 200 },
    { title: '单位', dataIndex: 'unit', width: 60 },
    {
      title: '数量',
      dataIndex: 'quantity',
      width: 100,
      render: (value: number, record: PurchaseItem) => (
        <InputNumber
          min={1}
          value={value}
          onChange={(val) => handleUpdateItem(record.key, 'quantity', val || 1)}
          style={{ width: '100%' }}
        />
      ),
    },
    {
      title: '单价',
      dataIndex: 'unitPrice',
      width: 120,
      render: (value: number, record: PurchaseItem) => (
        <InputNumber
          min={0}
          precision={2}
          value={value}
          onChange={(val) => handleUpdateItem(record.key, 'unitPrice', val || 0)}
          style={{ width: '100%' }}
          formatter={(v) => `¥${v}`}
          parser={(v) => v?.replace(/¥\s?|(,*)/g, '') as any}
        />
      ),
    },
    {
      title: '金额',
      dataIndex: 'amount',
      width: 120,
      align: 'right' as const,
      render: (value: number) => <Text strong>¥{value.toFixed(2)}</Text>,
    },
    {
      title: '操作',
      key: 'action',
      width: 60,
      render: (_: unknown, record: PurchaseItem) => (
        <Button
          type="text"
          danger
          icon={<DeleteOutlined />}
          onClick={() => handleRemoveItem(record.key)}
        />
      ),
    },
  ];

  // 详情抽屉配置
  const detailItems: DetailItem[] = currentOrder ? [
    { label: '订单编号', value: currentOrder.purchaseOrderNo },
    { label: '供应商', value: currentOrder.supplierName },
    { label: '仓库', value: currentOrder.warehouseName },
    { label: '采购员', value: currentOrder.purchaserName },
    {
      label: '订单状态',
      value: currentOrder.status,
      render: (v) => <StatusTag status={v} statusMap={purchaseStatusMap} />,
    },
    {
      label: '审批状态',
      value: currentOrder.approvalStatus,
      render: (v) => v ? <StatusTag status={v} statusMap={approvalStatusMap} /> : '-',
    },
    {
      label: '总金额',
      value: currentOrder.totalAmount,
      render: (v) => `¥${(v || 0).toFixed(2)}`,
    },
    {
      label: '要求到货日期',
      value: currentOrder.requestDeliveryDate,
      render: (v) => v ? dayjs(v).format('YYYY-MM-DD') : '-',
    },
    { label: '备注', value: currentOrder.remark, span: 2 },
    {
      label: '创建时间',
      value: currentOrder.createdAt,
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
            permission="order:purchase:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => {
              setOrderItems([]);
              formModal.openCreate();
            }}
          >
            新增采购订单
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
        onCancel={() => {
          formModal.closeForm();
          setOrderItems([]);
        }}
        loading={formModal.loading}
        width={800}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            name="supplierId"
            label="供应商"
            rules={[{ required: true, message: '请选择供应商' }]}
          >
            <Select showSearch placeholder="请选择供应商" filterOption={false} />
          </Form.Item>
          <Form.Item name="warehouseId" label="仓库">
            <Select placeholder="请选择仓库" />
          </Form.Item>
          <Form.Item name="requestDeliveryDate" label="要求到货日期">
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea placeholder="请输入备注" rows={2} maxLength={500} />
          </Form.Item>

          {/* 采购明细 */}
          <div style={{ marginBottom: 8, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <Text strong>采购明细</Text>
            <Button type="dashed" icon={<PlusOutlined />} onClick={handleAddItem}>
              添加商品
            </Button>
          </div>
          <Table
            columns={itemColumns}
            dataSource={orderItems}
            rowKey="key"
            pagination={false}
            size="small"
            scroll={{ x: 800 }}
            locale={{ emptyText: '暂无商品，请点击"添加商品"按钮添加' }}
            summary={() =>
              orderItems.length > 0 ? (
                <Table.Summary fixed>
                  <Table.Summary.Row>
                    <Table.Summary.Cell index={0} colSpan={5} align="right">
                      <Text strong>合计：</Text>
                    </Table.Summary.Cell>
                    <Table.Summary.Cell index={1} align="right">
                      <Text strong>
                        ¥{orderItems.reduce((sum, item) => sum + item.amount, 0).toFixed(2)}
                      </Text>
                    </Table.Summary.Cell>
                    <Table.Summary.Cell index={2} />
                  </Table.Summary.Row>
                </Table.Summary>
              ) : null
            }
          />
        </Form>
      </FormModal>

      {/* 详情抽屉 */}
      <DetailDrawer
        open={detailOpen}
        title="采购订单详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setCurrentOrder(null);
        }}
        width={640}
      >
        {currentOrder?.items && currentOrder.items.length > 0 && (
          <div style={{ marginTop: 16 }}>
            <Text strong style={{ marginBottom: 8, display: 'block' }}>采购明细</Text>
            <Table
              columns={[
                { title: 'SKU编码', dataIndex: 'skuCode', width: 120 },
                { title: '商品名称', dataIndex: 'skuName', width: 180 },
                { title: '单位', dataIndex: 'unit', width: 60 },
                { title: '数量', dataIndex: 'quantity', width: 80 },
                { title: '单价', dataIndex: 'unitPrice', render: (v) => `¥${v.toFixed(2)}` },
                { title: '金额', dataIndex: 'amount', render: (v) => `¥${v.toFixed(2)}` },
              ]}
              dataSource={currentOrder.items}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </div>
        )}
      </DetailDrawer>
    </div>
  );
};

export default PurchaseOrderList;
