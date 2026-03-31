import React, { useState, useCallback } from 'react';
import { Modal, message, Space, Button, Form, Input, Select, Table, Typography } from 'antd';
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
import type { ReturnOrder, ReturnOrderQuery, CreateReturnOrderParams } from '@/types/order';
import { ReturnStatusEnum, ReturnTypeEnum, RefundStatusEnum } from '@/types/order';
import { pageReturnOrders, createReturnOrder, getReturnOrder, approveReturnOrder } from '@/api/order/returnOrderApi';

const { Text } = Typography;

// 退货状态映射
const returnStatusMap: Record<number, { text: string; color: string }> = {
  [ReturnStatusEnum.DRAFT]: { text: '草稿', color: 'default' },
  [ReturnStatusEnum.SUBMITTED]: { text: '已提交', color: 'processing' },
  [ReturnStatusEnum.CONFIRMED]: { text: '已确认', color: 'cyan' },
  [ReturnStatusEnum.RECEIVED]: { text: '已收货', color: 'blue' },
  [ReturnStatusEnum.PROCESSED]: { text: '已处理', color: 'warning' },
  [ReturnStatusEnum.COMPLETED]: { text: '已完成', color: 'success' },
  [ReturnStatusEnum.CANCELLED]: { text: '已取消', color: 'error' },
};

// 退货类型映射
const returnTypeMap: Record<number, { text: string; color: string }> = {
  [ReturnTypeEnum.RETURN]: { text: '退货', color: 'orange' },
  [ReturnTypeEnum.EXCHANGE]: { text: '换货', color: 'blue' },
};

// 退款状态映射
const refundStatusMap: Record<number, { text: string; color: string }> = {
  [RefundStatusEnum.NO_REFUND]: { text: '未退款', color: 'default' },
  [RefundStatusEnum.REFUNDED]: { text: '已退款', color: 'success' },
};

/**
 * 退换货管理页面
 */
const ReturnOrderList: React.FC = () => {
  const [form] = Form.useForm();
  const [detailOpen, setDetailOpen] = useState(false);
  const [currentOrder, setCurrentOrder] = useState<ReturnOrder | null>(null);

  // 表格配置
  const table = useTable<ReturnOrder, ReturnOrderQuery>({
    fetchApi: pageReturnOrders,
    defaultPageSize: 10,
  });

  // 表单配置
  const formModal = useForm({
    createTitle: '新增退货单',
    onSubmitCreate: async (values) => {
      await createReturnOrder(values as CreateReturnOrderParams);
      message.success('退货单创建成功');
    },
    onSuccess: () => {
      table.refresh();
    },
  });

  // 搜索字段配置
  const searchFields: SearchField[] = [
    { name: 'returnOrderNo', label: '退货编号', type: 'input' },
    { name: 'orderNo', label: '原订单编号', type: 'input' },
    { name: 'customerName', label: '客户名称', type: 'input' },
    {
      name: 'status',
      label: '状态',
      type: 'select',
      options: [
        { label: '草稿', value: ReturnStatusEnum.DRAFT },
        { label: '已提交', value: ReturnStatusEnum.SUBMITTED },
        { label: '已确认', value: ReturnStatusEnum.CONFIRMED },
        { label: '已收货', value: ReturnStatusEnum.RECEIVED },
        { label: '已处理', value: ReturnStatusEnum.PROCESSED },
        { label: '已完成', value: ReturnStatusEnum.COMPLETED },
        { label: '已取消', value: ReturnStatusEnum.CANCELLED },
      ],
    },
  ];

  // 处理查看详情
  const handleViewDetail = useCallback(async (record: ReturnOrder) => {
    try {
      const detail = await getReturnOrder(record.id);
      setCurrentOrder(detail);
      setDetailOpen(true);
    } catch {
      message.error('获取详情失败');
    }
  }, []);

  // 处理审核
  const handleApprove = useCallback((record: ReturnOrder) => {
    Modal.confirm({
      title: '确认审核',
      content: `确定要审核通过退货单"${record.returnOrderNo}"吗？`,
      okText: '确定',
      cancelText: '取消',
      onOk: async () => {
        await approveReturnOrder(record.id);
        message.success('审核成功');
        table.refresh();
      },
    });
  }, [table]);

  // 表格列定义
  const columns = [
    { title: '退货编号', dataIndex: 'returnOrderNo', width: 150 },
    { title: '原订单编号', dataIndex: 'orderNo', width: 150 },
    { title: '客户名称', dataIndex: 'customerName', width: 180 },
    {
      title: '退货类型',
      dataIndex: 'returnType',
      width: 80,
      render: (type: ReturnTypeEnum) => (
        <StatusTag status={type} statusMap={returnTypeMap} />
      ),
    },
    {
      title: '退货原因',
      dataIndex: 'reason',
      width: 180,
      ellipsis: true,
    },
    {
      title: '退货金额',
      dataIndex: 'totalAmount',
      width: 120,
      align: 'right' as const,
      render: (value: number) => `¥${(value || 0).toFixed(2)}`,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (status: ReturnStatusEnum) => (
        <StatusTag status={status} statusMap={returnStatusMap} />
      ),
    },
    {
      title: '退款状态',
      dataIndex: 'refundStatus',
      width: 100,
      render: (status: RefundStatusEnum) => (
        status ? <StatusTag status={status} statusMap={refundStatusMap} /> : '-'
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
      width: 150,
      fixed: 'right' as const,
      render: (_: unknown, record: ReturnOrder) => {
        const isPendingApproval = record.status === ReturnStatusEnum.SUBMITTED;

        return (
          <Space size="small">
            <Button type="link" size="small" onClick={() => handleViewDetail(record)}>
              详情
            </Button>
            {isPendingApproval && (
              <PermissionButton
                permission="order:return:approve"
                type="link"
                size="small"
                onClick={() => handleApprove(record)}
              >
                审核
              </PermissionButton>
            )}
          </Space>
        );
      },
    },
  ];

  // 详情抽屉配置
  const detailItems: DetailItem[] = currentOrder ? [
    { label: '退货编号', value: currentOrder.returnOrderNo },
    { label: '原订单编号', value: currentOrder.orderNo },
    { label: '客户名称', value: currentOrder.customerName },
    { label: '仓库', value: currentOrder.warehouseName },
    {
      label: '退货类型',
      value: currentOrder.returnType,
      render: (v) => <StatusTag status={v} statusMap={returnTypeMap} />,
    },
    {
      label: '状态',
      value: currentOrder.status,
      render: (v) => <StatusTag status={v} statusMap={returnStatusMap} />,
    },
    {
      label: '退款状态',
      value: currentOrder.refundStatus,
      render: (v) => v ? <StatusTag status={v} statusMap={refundStatusMap} /> : '-',
    },
    {
      label: '退货金额',
      value: currentOrder.totalAmount,
      render: (v) => `¥${(v || 0).toFixed(2)}`,
    },
    {
      label: '实退金额',
      value: currentOrder.refundAmount,
      render: (v) => v ? `¥${v.toFixed(2)}` : '-',
    },
    { label: '退货原因', value: currentOrder.reason, span: 2 },
    { label: '处理人', value: currentOrder.handlerName },
    {
      label: '处理时间',
      value: currentOrder.handledAt,
      render: (v) => v ? dayjs(v).format('YYYY-MM-DD HH:mm:ss') : '-',
    },
    { label: '处理备注', value: currentOrder.handleRemark, span: 2 },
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
        scroll={{ x: 1500 }}
        toolbar={
          <PermissionButton
            permission="order:return:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => formModal.openCreate()}
          >
            新增退货单
          </PermissionButton>
        }
      />

      {/* 新增表单弹窗 */}
      <FormModal
        open={formModal.formOpen}
        title={formModal.formTitle}
        mode="create"
        initialValues={formModal.initialValues}
        onSubmit={formModal.handleSubmit}
        onCancel={formModal.closeForm}
        loading={formModal.loading}
        width={640}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="orderNo" label="原订单编号">
            <Input placeholder="请输入原订单编号（可搜索选择）" maxLength={50} />
          </Form.Item>
          <Form.Item
            name="customerId"
            label="客户"
            rules={[{ required: true, message: '请选择客户' }]}
          >
            <Select showSearch placeholder="请选择客户" filterOption={false} />
          </Form.Item>
          <Form.Item name="warehouseId" label="退货仓库">
            <Select placeholder="请选择退货仓库" />
          </Form.Item>
          <Form.Item
            name="returnType"
            label="退货类型"
            rules={[{ required: true, message: '请选择退货类型' }]}
          >
            <Select placeholder="请选择退货类型">
              <Select.Option value={ReturnTypeEnum.RETURN}>退货</Select.Option>
              <Select.Option value={ReturnTypeEnum.EXCHANGE}>换货</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="reason"
            label="退货原因"
            rules={[{ required: true, message: '请输入退货原因' }]}
          >
            <Input.TextArea placeholder="请输入退货原因" rows={3} maxLength={500} />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea placeholder="请输入备注" rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </FormModal>

      {/* 详情抽屉 */}
      <DetailDrawer
        open={detailOpen}
        title="退货单详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setCurrentOrder(null);
        }}
        width={720}
      >
        {currentOrder?.items && currentOrder.items.length > 0 && (
          <div style={{ marginTop: 16 }}>
            <Text strong style={{ marginBottom: 8, display: 'block' }}>退货明细</Text>
            <Table
              columns={[
                { title: 'SKU编码', dataIndex: 'skuCode', width: 120 },
                { title: '商品名称', dataIndex: 'skuName', width: 180 },
                { title: '单位', dataIndex: 'unit', width: 60 },
                { title: '退货数量', dataIndex: 'quantity', width: 100 },
                {
                  title: '单价',
                  dataIndex: 'unitPrice',
                  width: 100,
                  render: (v) => `¥${v.toFixed(2)}`,
                },
                {
                  title: '金额',
                  dataIndex: 'amount',
                  width: 120,
                  render: (v) => `¥${v.toFixed(2)}`,
                },
                { title: '退货原因', dataIndex: 'reason', width: 150 },
              ]}
              dataSource={currentOrder.items}
              rowKey="id"
              pagination={false}
              size="small"
              scroll={{ x: 900 }}
              summary={() => (
                <Table.Summary fixed>
                  <Table.Summary.Row>
                    <Table.Summary.Cell index={0} colSpan={5} align="right">
                      <Text strong>合计：</Text>
                    </Table.Summary.Cell>
                    <Table.Summary.Cell index={1} align="right" colSpan={2}>
                      <Text strong>
                        ¥{(currentOrder.items || []).reduce((sum, item) => sum + item.amount, 0).toFixed(2)}
                      </Text>
                    </Table.Summary.Cell>
                  </Table.Summary.Row>
                </Table.Summary>
              )}
            />
          </div>
        )}
      </DetailDrawer>
    </div>
  );
};

export default ReturnOrderList;
