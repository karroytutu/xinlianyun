import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Card,
  Descriptions,
  Table,
  Button,
  Space,
  Modal,
  Input,
  message,
  Typography,
  Spin,
} from 'antd';
import { ArrowLeftOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { StatusTag, PermissionButton } from '@/components/common';
import { usePermission } from '@/composables';
import type { SalesOrder } from '@/types/order';
import { OrderStatusEnum, ApprovalStatusEnum, PaymentStatusEnum } from '@/types/order';
import { getSalesOrder, approveSalesOrder, rejectSalesOrder, cancelSalesOrder } from '@/api/order/salesOrderApi';

const { Text } = Typography;
const { TextArea } = Input;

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

// 支付状态映射
const paymentStatusMap: Record<number, { text: string; color: string }> = {
  [PaymentStatusEnum.UNPAID]: { text: '未支付', color: 'default' },
  [PaymentStatusEnum.PARTIAL]: { text: '部分支付', color: 'warning' },
  [PaymentStatusEnum.PAID]: { text: '已支付', color: 'success' },
};

/**
 * 销售订单详情页面
 */
const SalesOrderDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const [loading, setLoading] = useState(true);
  const [order, setOrder] = useState<SalesOrder | null>(null);
  const [rejectModalOpen, setRejectModalOpen] = useState(false);
  const [cancelModalOpen, setCancelModalOpen] = useState(false);
  const [rejectReason, setRejectReason] = useState('');
  const [cancelReason, setCancelReason] = useState('');
  const [actionLoading, setActionLoading] = useState(false);

  // 加载订单详情
  useEffect(() => {
    const fetchOrder = async () => {
      if (!id) return;
      setLoading(true);
      try {
        const data = await getSalesOrder(id);
        setOrder(data);
      } catch {
        message.error('获取订单详情失败');
        navigate('/order/sales');
      } finally {
        setLoading(false);
      }
    };
    fetchOrder();
  }, [id, navigate]);

  // 处理审核
  const handleApprove = useCallback(async () => {
    if (!order) return;
    setActionLoading(true);
    try {
      await approveSalesOrder(order.id);
      message.success('审核成功');
      const data = await getSalesOrder(order.id);
      setOrder(data);
    } catch {
      message.error('审核失败');
    } finally {
      setActionLoading(false);
    }
  }, [order]);

  // 处理驳回
  const handleReject = useCallback(async () => {
    if (!order || !rejectReason.trim()) {
      message.error('请输入驳回原因');
      return;
    }
    setActionLoading(true);
    try {
      await rejectSalesOrder(order.id, { reason: rejectReason });
      message.success('已驳回');
      setRejectModalOpen(false);
      const data = await getSalesOrder(order.id);
      setOrder(data);
    } catch {
      message.error('驳回失败');
    } finally {
      setActionLoading(false);
    }
  }, [order, rejectReason]);

  // 处理取消
  const handleCancel = useCallback(async () => {
    if (!order || !cancelReason.trim()) {
      message.error('请输入取消原因');
      return;
    }
    setActionLoading(true);
    try {
      await cancelSalesOrder(order.id, { reason: cancelReason });
      message.success('订单已取消');
      setCancelModalOpen(false);
      const data = await getSalesOrder(order.id);
      setOrder(data);
    } catch {
      message.error('取消失败');
    } finally {
      setActionLoading(false);
    }
  }, [order, cancelReason]);

  // 明细表格列定义
  const itemColumns = [
    { title: 'SKU编码', dataIndex: 'skuCode', width: 120 },
    { title: '商品名称', dataIndex: 'productName', width: 200 },
    { title: 'SKU名称', dataIndex: 'skuName', width: 150 },
    { title: '单位', dataIndex: 'unit', width: 60 },
    {
      title: '数量',
      dataIndex: 'quantity',
      width: 80,
      align: 'right' as const,
    },
    {
      title: '单价',
      dataIndex: 'unitPrice',
      width: 100,
      align: 'right' as const,
      render: (v: number) => `¥${(v || 0).toFixed(2)}`,
    },
    {
      title: '优惠',
      dataIndex: 'discountAmount',
      width: 100,
      align: 'right' as const,
      render: (v: number) => v ? `¥${v.toFixed(2)}` : '-',
    },
    {
      title: '行金额',
      dataIndex: 'amount',
      width: 120,
      align: 'right' as const,
      render: (v: number) => (
        <Text strong>¥{(v || 0).toFixed(2)}</Text>
      ),
    },
  ];

  // 计算合计
  const summary = {
    totalAmount: order?.totalAmount || 0,
    discountAmount: order?.discountAmount || 0,
    orderAmount: order?.orderAmount || 0,
  };

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: 100 }}>
        <Spin size="large" />
      </div>
    );
  }

  if (!order) {
    return null;
  }

  const isPendingApproval = order.approvalStatus === ApprovalStatusEnum.PENDING;
  const canCancel = order.status < OrderStatusEnum.SHIPPED;

  return (
    <div>
      {/* 顶部操作栏 */}
      <div style={{ marginBottom: 16 }}>
        <Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/order/sales')}>
          返回列表
        </Button>
      </div>

      {/* 订单基本信息 */}
      <Card title="订单信息" style={{ marginBottom: 16 }}>
        <Descriptions column={4} bordered size="small">
          <Descriptions.Item label="订单编号">{order.orderNo}</Descriptions.Item>
          <Descriptions.Item label="客户名称">{order.customerName}</Descriptions.Item>
          <Descriptions.Item label="销售员">{order.salespersonName || '-'}</Descriptions.Item>
          <Descriptions.Item label="仓库">{order.warehouseName || '-'}</Descriptions.Item>
          <Descriptions.Item label="订单状态">
            <StatusTag status={order.status} statusMap={orderStatusMap} />
          </Descriptions.Item>
          <Descriptions.Item label="审批状态">
            {order.approvalStatus ? (
              <StatusTag status={order.approvalStatus} statusMap={approvalStatusMap} />
            ) : '-'}
          </Descriptions.Item>
          <Descriptions.Item label="支付状态">
            <StatusTag status={order.paymentStatus} statusMap={paymentStatusMap} />
          </Descriptions.Item>
          <Descriptions.Item label="订单来源">
            {order.orderSource === 1 ? 'PC端' : order.orderSource === 2 ? '移动端' : order.orderSource === 3 ? '小程序' : 'API'}
          </Descriptions.Item>
          <Descriptions.Item label="收货人">{order.receiverName || '-'}</Descriptions.Item>
          <Descriptions.Item label="收货电话">{order.receiverPhone || '-'}</Descriptions.Item>
          <Descriptions.Item label="配送地址" span={2}>{order.deliveryAddress || '-'}</Descriptions.Item>
          <Descriptions.Item label="要求送达时间">
            {order.requestDeliveryTime ? dayjs(order.requestDeliveryTime).format('YYYY-MM-DD HH:mm') : '-'}
          </Descriptions.Item>
          <Descriptions.Item label="实际送达时间">
            {order.actualDeliveryTime ? dayjs(order.actualDeliveryTime).format('YYYY-MM-DD HH:mm') : '-'}
          </Descriptions.Item>
          <Descriptions.Item label="审批人">{order.approvedByName || '-'}</Descriptions.Item>
          <Descriptions.Item label="审批时间">
            {order.approvedAt ? dayjs(order.approvedAt).format('YYYY-MM-DD HH:mm:ss') : '-'}
          </Descriptions.Item>
          {order.rejectReason && (
            <Descriptions.Item label="驳回原因" span={2}>
              <Text type="danger">{order.rejectReason}</Text>
            </Descriptions.Item>
          )}
          {order.cancelReason && (
            <Descriptions.Item label="取消原因" span={2}>
              <Text type="warning">{order.cancelReason}</Text>
            </Descriptions.Item>
          )}
          <Descriptions.Item label="备注" span={2}>{order.remark || '-'}</Descriptions.Item>
          <Descriptions.Item label="创建时间">
            {order.createdAt ? dayjs(order.createdAt).format('YYYY-MM-DD HH:mm:ss') : '-'}
          </Descriptions.Item>
          <Descriptions.Item label="更新时间">
            {order.updatedAt ? dayjs(order.updatedAt).format('YYYY-MM-DD HH:mm:ss') : '-'}
          </Descriptions.Item>
        </Descriptions>
      </Card>

      {/* 订单明细 */}
      <Card title="订单明细" style={{ marginBottom: 16 }}>
        <Table
          columns={itemColumns}
          dataSource={order.items || []}
          rowKey="id"
          pagination={false}
          scroll={{ x: 1000 }}
          summary={() => (
            <Table.Summary fixed>
              <Table.Summary.Row>
                <Table.Summary.Cell index={0} colSpan={7} align="right">
                  <Text strong>合计：</Text>
                </Table.Summary.Cell>
                <Table.Summary.Cell index={1} align="right">
                  <Text strong>¥{summary.totalAmount.toFixed(2)}</Text>
                </Table.Summary.Cell>
              </Table.Summary.Row>
            </Table.Summary>
          )}
        />
      </Card>

      {/* 合计信息 */}
      <Card>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div style={{ display: 'flex', gap: 32 }}>
            <div>
              <Text type="secondary">商品总金额：</Text>
              <Text strong>¥{summary.totalAmount.toFixed(2)}</Text>
            </div>
            <div>
              <Text type="secondary">优惠金额：</Text>
              <Text type="danger" strong>-¥{summary.discountAmount.toFixed(2)}</Text>
            </div>
            <div>
              <Text type="secondary">应付金额：</Text>
              <Text type="danger" strong style={{ fontSize: 18 }}>
                ¥{summary.orderAmount.toFixed(2)}
              </Text>
            </div>
          </div>

          {/* 操作按钮 */}
          <Space>
            {isPendingApproval && (
              <>
                <PermissionButton
                  permission="order:sales:approve"
                  type="primary"
                  loading={actionLoading}
                  onClick={handleApprove}
                >
                  审核通过
                </PermissionButton>
                <PermissionButton
                  permission="order:sales:approve"
                  danger
                  loading={actionLoading}
                  onClick={() => setRejectModalOpen(true)}
                >
                  驳回
                </PermissionButton>
              </>
            )}
            {canCancel && (
              <PermissionButton
                permission="order:sales:cancel"
                danger
                loading={actionLoading}
                onClick={() => setCancelModalOpen(true)}
              >
                取消订单
              </PermissionButton>
            )}
          </Space>
        </div>
      </Card>

      {/* 驳回弹窗 */}
      <Modal
        open={rejectModalOpen}
        title="驳回订单"
        onOk={handleReject}
        onCancel={() => {
          setRejectModalOpen(false);
          setRejectReason('');
        }}
        confirmLoading={actionLoading}
        okText="确定驳回"
        okButtonProps={{ danger: true }}
      >
        <div style={{ marginBottom: 8 }}>请输入驳回原因：</div>
        <TextArea
          value={rejectReason}
          onChange={(e) => setRejectReason(e.target.value)}
          placeholder="请输入驳回原因"
          rows={4}
          maxLength={200}
        />
      </Modal>

      {/* 取消弹窗 */}
      <Modal
        open={cancelModalOpen}
        title="取消订单"
        onOk={handleCancel}
        onCancel={() => {
          setCancelModalOpen(false);
          setCancelReason('');
        }}
        confirmLoading={actionLoading}
        okText="确定取消"
        okButtonProps={{ danger: true }}
      >
        <div style={{ marginBottom: 8 }}>请输入取消原因：</div>
        <TextArea
          value={cancelReason}
          onChange={(e) => setCancelReason(e.target.value)}
          placeholder="请输入取消原因"
          rows={4}
          maxLength={200}
        />
      </Modal>
    </div>
  );
};

export default SalesOrderDetail;
