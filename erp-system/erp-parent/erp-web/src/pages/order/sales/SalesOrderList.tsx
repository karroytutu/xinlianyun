import React, { useCallback } from 'react';
import { Modal, message, Space, Button } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import dayjs from 'dayjs';
import {
  SearchForm,
  DataTable,
  StatusTag,
  PermissionButton,
} from '@/components/common';
import type { SearchField } from '@/components/common';
import { useTable, usePermission } from '@/composables';
import type { SalesOrder, SalesOrderQuery } from '@/types/order';
import { OrderStatusEnum, ApprovalStatusEnum } from '@/types/order';
import {
  pageSalesOrders,
  approveSalesOrder,
  cancelSalesOrder,
} from '@/api/order/salesOrderApi';

// 订单状态映射
const orderStatusMap: Record<number, { text: string; color: string }> = {
  [OrderStatusEnum.DRAFT]: { text: '草稿', color: 'default' },
  [OrderStatusEnum.SUBMITTED]: { text: '已提交', color: 'processing' },
  [OrderStatusEnum.CONFIRMED]: { text: '已确认', color: 'cyan' },
  [OrderStatusEnum.WAREHOUSE_PROCESSING]: { text: '仓库处理中', color: 'blue' },
  [OrderStatusEnum.SHIPPED]: { text: '已发货', color: 'warning' },
  [OrderStatusEnum.DELIVERED]: { text: '已送达', color: 'lime' },
  [OrderStatusEnum.COMPLETED]: { text: '已完成', color: 'success' },
  [OrderStatusEnum.CANCELLED]: { text: '已取消', color: 'error' },
};

// 审批状态映射
const approvalStatusMap: Record<number, { text: string; color: string }> = {
  [ApprovalStatusEnum.NOT_REQUIRED]: { text: '无需审批', color: 'default' },
  [ApprovalStatusEnum.PENDING]: { text: '待审批', color: 'warning' },
  [ApprovalStatusEnum.APPROVED]: { text: '已通过', color: 'success' },
  [ApprovalStatusEnum.REJECTED]: { text: '已拒绝', color: 'error' },
};

/**
 * 销售订单列表页面
 */
const SalesOrderList: React.FC = () => {
  const navigate = useNavigate();
  const { hasPermission } = usePermission();

  // 表格配置
  const table = useTable<SalesOrder, SalesOrderQuery>({
    fetchApi: pageSalesOrders,
    defaultPageSize: 10,
  });

  // 搜索字段配置
  const searchFields: SearchField[] = [
    { name: 'orderNo', label: '订单编号', type: 'input' },
    { name: 'customerName', label: '客户名称', type: 'input' },
    {
      name: 'status',
      label: '订单状态',
      type: 'select',
      options: [
        { label: '草稿', value: OrderStatusEnum.DRAFT },
        { label: '已提交', value: OrderStatusEnum.SUBMITTED },
        { label: '已确认', value: OrderStatusEnum.CONFIRMED },
        { label: '仓库处理中', value: OrderStatusEnum.WAREHOUSE_PROCESSING },
        { label: '已发货', value: OrderStatusEnum.SHIPPED },
        { label: '已送达', value: OrderStatusEnum.DELIVERED },
        { label: '已完成', value: OrderStatusEnum.COMPLETED },
        { label: '已取消', value: OrderStatusEnum.CANCELLED },
      ],
    },
    { name: 'createdAt', label: '下单日期', type: 'rangePicker' },
  ];

  // 处理查看详情
  const handleViewDetail = useCallback((record: SalesOrder) => {
    navigate(`/order/sales/${record.id}`);
  }, [navigate]);

  // 处理编辑
  const handleEdit = useCallback((record: SalesOrder) => {
    navigate(`/order/sales/${record.id}/edit`);
  }, [navigate]);

  // 处理审核
  const handleApprove = useCallback((record: SalesOrder) => {
    Modal.confirm({
      title: '确认审核',
      content: `确定要审核通过订单"${record.orderNo}"吗？`,
      okText: '确定',
      cancelText: '取消',
      onOk: async () => {
        await approveSalesOrder(record.id);
        message.success('审核成功');
        table.refresh();
      },
    });
  }, [table]);

  // 处理取消
  const handleCancel = useCallback((record: SalesOrder) => {
    Modal.confirm({
      title: '取消订单',
      content: (
        <div>
          <p>确定要取消订单"{record.orderNo}"吗？</p>
        </div>
      ),
      okText: '确定',
      cancelText: '取消',
      okButtonProps: { danger: true },
      onOk: async () => {
        await cancelSalesOrder(record.id, { reason: '用户主动取消' });
        message.success('订单已取消');
        table.refresh();
      },
    });
  }, [table]);

  // 表格列定义
  const columns = [
    { title: '订单编号', dataIndex: 'orderNo', width: 150 },
    { title: '客户名称', dataIndex: 'customerName', width: 180 },
    { title: '仓库', dataIndex: 'warehouseName', width: 120 },
    {
      title: '订单状态',
      dataIndex: 'status',
      width: 100,
      render: (status: OrderStatusEnum) => (
        <StatusTag status={status} statusMap={orderStatusMap} />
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
      title: '优惠金额',
      dataIndex: 'discountAmount',
      width: 100,
      align: 'right' as const,
      render: (value: number) => value ? `¥${value.toFixed(2)}` : '-',
    },
    {
      title: '应付金额',
      dataIndex: 'orderAmount',
      width: 120,
      align: 'right' as const,
      render: (value: number) => (
        <span style={{ color: '#f5222d', fontWeight: 'bold' }}>
          ¥{(value || 0).toFixed(2)}
        </span>
      ),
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
      render: (_: unknown, record: SalesOrder) => {
        const isDraft = record.status === OrderStatusEnum.DRAFT;
        const isPendingApproval = record.approvalStatus === ApprovalStatusEnum.PENDING;
        const canCancel = record.status < OrderStatusEnum.SHIPPED;

        return (
          <Space size="small">
            <Button type="link" size="small" onClick={() => handleViewDetail(record)}>
              详情
            </Button>
            {isDraft && (
              <PermissionButton
                permission="order:sales:edit"
                type="link"
                size="small"
                onClick={() => handleEdit(record)}
              >
                编辑
              </PermissionButton>
            )}
            {isPendingApproval && (
              <PermissionButton
                permission="order:sales:approve"
                type="link"
                size="small"
                onClick={() => handleApprove(record)}
              >
                审核
              </PermissionButton>
            )}
            {canCancel && (
              <PermissionButton
                permission="order:sales:cancel"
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
        scroll={{ x: 1600 }}
        toolbar={
          <PermissionButton
            permission="order:sales:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => navigate('/order/sales/create')}
          >
            新增订单
          </PermissionButton>
        }
      />
    </div>
  );
};

export default SalesOrderList;
