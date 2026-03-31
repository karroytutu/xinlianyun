/**
 * 应收管理页面
 * 功能：应收列表、收款登记、查看详情、逾期高亮
 */
import React, { useState, useCallback } from 'react';
import { Form, Input, Select, DatePicker, Button, Space, message, Modal, Table, Tag } from 'antd';
import { EyeOutlined, MoneyCollectOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import {
  SearchForm,
  DataTable,
  FormModal,
  DetailDrawer,
  StatusTag,
  PermissionButton,
} from '@/components/common';
import { useTable, useForm } from '@/composables';
import {
  pageReceivables,
  getReceivable,
  createReceipt,
} from '@/api/finance/receivableApi';
import type {
  Receivable,
  ReceivableQuery,
  CreateReceiptParams,
} from '@/types/finance';
import {
  ReceivableStatusEnum,
  ReceiptMethodEnum,
} from '@/types/finance';

const { RangePicker } = DatePicker;

// 应收状态选项
const receivableStatusOptions = [
  { label: '待收款', value: ReceivableStatusEnum.PENDING },
  { label: '部分收款', value: ReceivableStatusEnum.PARTIAL },
  { label: '已完成', value: ReceivableStatusEnum.COMPLETED },
  { label: '已逾期', value: ReceivableStatusEnum.OVERDUE },
  { label: '已核销', value: ReceivableStatusEnum.WRITTEN_OFF },
];

// 收款方式选项
const receiptMethodOptions = [
  { label: '现金', value: ReceiptMethodEnum.CASH },
  { label: '银行转账', value: ReceiptMethodEnum.BANK_TRANSFER },
  { label: '微信', value: ReceiptMethodEnum.WECHAT },
  { label: '支付宝', value: ReceiptMethodEnum.ALIPAY },
  { label: '支票', value: ReceiptMethodEnum.CHECK },
];

// 状态映射
const statusMap: Record<number, { text: string; color: string }> = {
  [ReceivableStatusEnum.PENDING]: { text: '待收款', color: 'warning' },
  [ReceivableStatusEnum.PARTIAL]: { text: '部分收款', color: 'processing' },
  [ReceivableStatusEnum.COMPLETED]: { text: '已完成', color: 'success' },
  [ReceivableStatusEnum.OVERDUE]: { text: '已逾期', color: 'error' },
  [ReceivableStatusEnum.WRITTEN_OFF]: { text: '已核销', color: 'default' },
};

const ReceivableList: React.FC = () => {
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailData, setDetailData] = useState<Receivable | null>(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [receiptModalOpen, setReceiptModalOpen] = useState(false);
  const [currentReceivable, setCurrentReceivable] = useState<Receivable | null>(null);
  const [receiptForm] = Form.useForm();

  // 表格数据管理
  const {
    dataSource,
    loading,
    pagination,
    searchParams,
    search,
    reset,
    refresh,
  } = useTable<Receivable, ReceivableQuery>({
    fetchApi: pageReceivables,
    defaultParams: { page: 1, size: 10 },
  });

  // 搜索字段配置
  const searchFields = [
    { name: 'receivableNo', label: '应收单号', type: 'input' as const, placeholder: '请输入应收单号' },
    { name: 'keyword', label: '客户名称', type: 'input' as const, placeholder: '请输入客户名称' },
    {
      name: 'status',
      label: '状态',
      type: 'select' as const,
      options: receivableStatusOptions,
    },
    { name: 'dateRange', label: '到期日期', type: 'rangePicker' as const },
  ];

  // 处理搜索
  const handleSearch = useCallback((values: Record<string, any>) => {
    const { dateRange, ...rest } = values;
    search({
      ...rest,
      startDate: dateRange?.[0],
      endDate: dateRange?.[1],
    });
  }, [search]);

  // 查看详情
  const handleViewDetail = useCallback(async (record: Receivable) => {
    setDetailLoading(true);
    setDetailOpen(true);
    try {
      const data = await getReceivable(record.id);
      setDetailData(data);
    } catch (error) {
      message.error('获取详情失败');
    } finally {
      setDetailLoading(false);
    }
  }, []);

  // 打开收款登记弹窗
  const handleOpenReceipt = useCallback((record: Receivable) => {
    setCurrentReceivable(record);
    receiptForm.setFieldsValue({
      receivableId: record.id,
      totalAmount: record.remainingAmount,
    });
    setReceiptModalOpen(true);
  }, [receiptForm]);

  // 提交收款
  const handleSubmitReceipt = useCallback(async (values: any) => {
    if (!currentReceivable) return;
    try {
      const params: CreateReceiptParams = {
        customerId: currentReceivable.customerId,
        receiptType: 1, // 销售收款
        receiptMethod: values.receiptMethod,
        totalAmount: values.totalAmount,
        receiptDate: values.receiptDate.format('YYYY-MM-DD'),
        remark: values.remark,
        receivableIds: [currentReceivable.id],
      };
      await createReceipt(params);
      message.success('收款登记成功');
      setReceiptModalOpen(false);
      receiptForm.resetFields();
      refresh();
    } catch (error) {
      message.error('收款登记失败');
    }
  }, [currentReceivable, receiptForm, refresh]);

  // 判断是否为逾期
  const isOverdue = (record: Receivable) => {
    if (record.status === ReceivableStatusEnum.OVERDUE) return true;
    if (record.dueDate) {
      return dayjs(record.dueDate).isBefore(dayjs(), 'day');
    }
    return false;
  };

  // 表格列配置
  const columns: any[] = [
    { title: '应收单号', dataIndex: 'receivableNo', width: 160 },
    { title: '客户名称', dataIndex: 'customerName', width: 160 },
    { title: '关联订单号', dataIndex: 'orderNo', width: 160 },
    {
      title: '原始金额',
      dataIndex: 'originalAmount',
      width: 120,
      align: 'right' as const,
      render: (val: number) => `¥${val?.toFixed(2) || '0.00'}`,
    },
    {
      title: '已收金额',
      dataIndex: 'receivedAmount',
      width: 120,
      align: 'right' as const,
      render: (val: number) => `¥${val?.toFixed(2) || '0.00'}`,
    },
    {
      title: '剩余金额',
      dataIndex: 'remainingAmount',
      width: 120,
      align: 'right' as const,
      render: (val: number, record: Receivable) => (
        <span style={{ color: isOverdue(record) ? '#ff4d4f' : 'inherit', fontWeight: 500 }}>
          ¥{val?.toFixed(2) || '0.00'}
        </span>
      ),
    },
    {
      title: '到期日期',
      dataIndex: 'dueDate',
      width: 120,
      render: (val: string, record: Receivable) => (
        <span style={{ color: isOverdue(record) ? '#ff4d4f' : 'inherit' }}>
          {val ? dayjs(val).format('YYYY-MM-DD') : '-'}
        </span>
      ),
    },
    {
      title: '逾期天数',
      dataIndex: 'overdueDays',
      width: 100,
      render: (val: number, record: Receivable) => {
        const days = val || 0;
        if (days > 0 || isOverdue(record)) {
          return <Tag color="error">{days || dayjs().diff(dayjs(record.dueDate), 'day')}天</Tag>;
        }
        return '-';
      },
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (status: number, record: Receivable) => {
        const displayStatus = isOverdue(record) && status !== ReceivableStatusEnum.OVERDUE
          ? ReceivableStatusEnum.OVERDUE
          : status;
        return <StatusTag status={displayStatus} statusMap={statusMap} />;
      },
    },
    {
      title: '操作',
      key: 'action',
      width: 180,
      fixed: 'right',
      render: (_: any, record: Receivable) => (
        <Space>
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => handleViewDetail(record)}
          >
            详情
          </Button>
          {(record.status === ReceivableStatusEnum.PENDING ||
            record.status === ReceivableStatusEnum.PARTIAL) && (
            <PermissionButton
              type="link"
              size="small"
              icon={<MoneyCollectOutlined />}
              permission="finance:receivable:receipt"
              onClick={() => handleOpenReceipt(record)}
            >
              收款
            </PermissionButton>
          )}
        </Space>
      ),
    },
  ];

  // 详情项配置
  const detailItems = detailData
    ? [
        { label: '应收单号', value: detailData.receivableNo },
        { label: '客户名称', value: detailData.customerName },
        { label: '关联订单号', value: detailData.orderNo || '-' },
        { label: '关联出库单号', value: detailData.outboundNo || '-' },
        { label: '应收类型', value: detailData.receivableTypeName },
        {
          label: '状态',
          value: <StatusTag status={detailData.status} statusMap={statusMap} />,
        },
        {
          label: '原始金额',
          value: `¥${detailData.originalAmount?.toFixed(2)}`,
        },
        {
          label: '已收金额',
          value: `¥${detailData.receivedAmount?.toFixed(2)}`,
        },
        {
          label: '剩余金额',
          value: `¥${detailData.remainingAmount?.toFixed(2)}`,
        },
        {
          label: '折扣金额',
          value: detailData.discountAmount ? `¥${detailData.discountAmount.toFixed(2)}` : '-',
        },
        {
          label: '开票日期',
          value: detailData.billingDate
            ? dayjs(detailData.billingDate).format('YYYY-MM-DD')
            : '-',
        },
        {
          label: '到期日期',
          value: detailData.dueDate
            ? dayjs(detailData.dueDate).format('YYYY-MM-DD')
            : '-',
        },
        {
          label: '逾期天数',
          value: detailData.overdueDays ? `${detailData.overdueDays}天` : '-',
        },
        { label: '备注', value: detailData.remark || '-' },
        {
          label: '创建时间',
          value: detailData.createdAt
            ? dayjs(detailData.createdAt).format('YYYY-MM-DD HH:mm:ss')
            : '-',
        },
      ]
    : [];

  return (
    <div className="page-container">
      {/* 搜索表单 */}
      <SearchForm
        fields={searchFields}
        onSearch={handleSearch}
        onReset={reset}
        loading={loading}
      />

      {/* 数据表格 */}
      <DataTable
        columns={columns}
        dataSource={dataSource}
        loading={loading}
        pagination={pagination}
        rowKey="id"
        scroll={{ x: 1300 }}
      />

      {/* 详情抽屉 */}
      <DetailDrawer
        open={detailOpen}
        title="应收单详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setDetailData(null);
        }}
        width={720}
      />

      {/* 收款登记弹窗 */}
      <FormModal
        open={receiptModalOpen}
        title="收款登记"
        mode="create"
        onSubmit={handleSubmitReceipt}
        onCancel={() => {
          setReceiptModalOpen(false);
          receiptForm.resetFields();
        }}
        width={560}
      >
        <Form form={receiptForm} layout="vertical">
          <Form.Item
            name="receivableId"
            label="应收单号"
          >
            <Input disabled value={currentReceivable?.receivableNo} />
          </Form.Item>
          <Form.Item
            name="customerName"
            label="客户名称"
          >
            <Input disabled value={currentReceivable?.customerName} />
          </Form.Item>
          <Form.Item
            name="receiptMethod"
            label="收款方式"
            rules={[{ required: true, message: '请选择收款方式' }]}
          >
            <Select
              placeholder="请选择收款方式"
              options={receiptMethodOptions}
            />
          </Form.Item>
          <Form.Item
            name="totalAmount"
            label="收款金额"
            rules={[{ required: true, message: '请输入收款金额' }]}
          >
            <Input type="number" placeholder="请输入收款金额" prefix="¥" />
          </Form.Item>
          <Form.Item
            name="receiptDate"
            label="收款日期"
            rules={[{ required: true, message: '请选择收款日期' }]}
            initialValue={dayjs()}
          >
            <DatePicker style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item
            name="remark"
            label="备注"
          >
            <Input.TextArea rows={2} placeholder="请输入备注" />
          </Form.Item>
        </Form>
      </FormModal>
    </div>
  );
};

export default ReceivableList;
