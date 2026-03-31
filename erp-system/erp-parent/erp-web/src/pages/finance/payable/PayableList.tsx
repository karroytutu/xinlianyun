/**
 * 应付管理页面
 * 功能：应付列表、付款登记、查看详情、逾期高亮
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
  pagePayables,
  getPayable,
  createPayment,
} from '@/api/finance/payableApi';
import type {
  Payable,
  PayableQuery,
  CreatePaymentParams,
} from '@/types/finance';
import {
  PayableStatusEnum,
  PaymentMethodEnum,
} from '@/types/finance';

const { RangePicker } = DatePicker;

// 应付状态选项
const payableStatusOptions = [
  { label: '待付款', value: PayableStatusEnum.PENDING },
  { label: '部分付款', value: PayableStatusEnum.PARTIAL },
  { label: '已完成', value: PayableStatusEnum.COMPLETED },
  { label: '已逾期', value: PayableStatusEnum.OVERDUE },
  { label: '已核销', value: PayableStatusEnum.WRITTEN_OFF },
];

// 付款方式选项
const paymentMethodOptions = [
  { label: '现金', value: PaymentMethodEnum.CASH },
  { label: '银行转账', value: PaymentMethodEnum.BANK_TRANSFER },
  { label: '支票', value: PaymentMethodEnum.CHECK },
];

// 状态映射
const statusMap: Record<number, { text: string; color: string }> = {
  [PayableStatusEnum.PENDING]: { text: '待付款', color: 'warning' },
  [PayableStatusEnum.PARTIAL]: { text: '部分付款', color: 'processing' },
  [PayableStatusEnum.COMPLETED]: { text: '已完成', color: 'success' },
  [PayableStatusEnum.OVERDUE]: { text: '已逾期', color: 'error' },
  [PayableStatusEnum.WRITTEN_OFF]: { text: '已核销', color: 'default' },
};

const PayableList: React.FC = () => {
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailData, setDetailData] = useState<Payable | null>(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [paymentModalOpen, setPaymentModalOpen] = useState(false);
  const [currentPayable, setCurrentPayable] = useState<Payable | null>(null);
  const [paymentForm] = Form.useForm();

  // 表格数据管理
  const {
    dataSource,
    loading,
    pagination,
    searchParams,
    search,
    reset,
    refresh,
  } = useTable<Payable, PayableQuery>({
    fetchApi: pagePayables,
    defaultParams: { page: 1, size: 10 },
  });

  // 搜索字段配置
  const searchFields = [
    { name: 'payableNo', label: '应付单号', type: 'input' as const, placeholder: '请输入应付单号' },
    { name: 'keyword', label: '供应商名称', type: 'input' as const, placeholder: '请输入供应商名称' },
    {
      name: 'status',
      label: '状态',
      type: 'select' as const,
      options: payableStatusOptions,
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
  const handleViewDetail = useCallback(async (record: Payable) => {
    setDetailLoading(true);
    setDetailOpen(true);
    try {
      const data = await getPayable(record.id);
      setDetailData(data);
    } catch (error) {
      message.error('获取详情失败');
    } finally {
      setDetailLoading(false);
    }
  }, []);

  // 打开付款登记弹窗
  const handleOpenPayment = useCallback((record: Payable) => {
    setCurrentPayable(record);
    paymentForm.setFieldsValue({
      payableId: record.id,
      totalAmount: record.remainingAmount,
    });
    setPaymentModalOpen(true);
  }, [paymentForm]);

  // 提交付款
  const handleSubmitPayment = useCallback(async (values: any) => {
    if (!currentPayable) return;
    try {
      const params: CreatePaymentParams = {
        supplierId: currentPayable.supplierId,
        paymentType: 1, // 采购付款
        paymentMethod: values.paymentMethod,
        totalAmount: values.totalAmount,
        paymentDate: values.paymentDate.format('YYYY-MM-DD'),
        remark: values.remark,
        payableIds: [currentPayable.id],
      };
      await createPayment(params);
      message.success('付款登记成功');
      setPaymentModalOpen(false);
      paymentForm.resetFields();
      refresh();
    } catch (error) {
      message.error('付款登记失败');
    }
  }, [currentPayable, paymentForm, refresh]);

  // 判断是否为逾期
  const isOverdue = (record: Payable) => {
    if (record.status === PayableStatusEnum.OVERDUE) return true;
    if (record.dueDate) {
      return dayjs(record.dueDate).isBefore(dayjs(), 'day');
    }
    return false;
  };

  // 表格列配置
  const columns: any[] = [
    { title: '应付单号', dataIndex: 'payableNo', width: 160 },
    { title: '供应商名称', dataIndex: 'supplierName', width: 160 },
    { title: '关联采购单号', dataIndex: 'purchaseOrderNo', width: 160 },
    {
      title: '原始金额',
      dataIndex: 'originalAmount',
      width: 120,
      align: 'right' as const,
      render: (val: number) => `¥${val?.toFixed(2) || '0.00'}`,
    },
    {
      title: '已付金额',
      dataIndex: 'paidAmount',
      width: 120,
      align: 'right' as const,
      render: (val: number) => `¥${val?.toFixed(2) || '0.00'}`,
    },
    {
      title: '剩余金额',
      dataIndex: 'remainingAmount',
      width: 120,
      align: 'right' as const,
      render: (val: number, record: Payable) => (
        <span style={{ color: isOverdue(record) ? '#ff4d4f' : 'inherit', fontWeight: 500 }}>
          ¥{val?.toFixed(2) || '0.00'}
        </span>
      ),
    },
    {
      title: '到期日期',
      dataIndex: 'dueDate',
      width: 120,
      render: (val: string, record: Payable) => (
        <span style={{ color: isOverdue(record) ? '#ff4d4f' : 'inherit' }}>
          {val ? dayjs(val).format('YYYY-MM-DD') : '-'}
        </span>
      ),
    },
    {
      title: '逾期天数',
      dataIndex: 'overdueDays',
      width: 100,
      render: (val: number, record: Payable) => {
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
      render: (status: number, record: Payable) => {
        const displayStatus = isOverdue(record) && status !== PayableStatusEnum.OVERDUE
          ? PayableStatusEnum.OVERDUE
          : status;
        return <StatusTag status={displayStatus} statusMap={statusMap} />;
      },
    },
    {
      title: '操作',
      key: 'action',
      width: 180,
      fixed: 'right',
      render: (_: any, record: Payable) => (
        <Space>
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => handleViewDetail(record)}
          >
            详情
          </Button>
          {(record.status === PayableStatusEnum.PENDING ||
            record.status === PayableStatusEnum.PARTIAL) && (
            <PermissionButton
              type="link"
              size="small"
              icon={<MoneyCollectOutlined />}
              permission="finance:payable:payment"
              onClick={() => handleOpenPayment(record)}
            >
              付款
            </PermissionButton>
          )}
        </Space>
      ),
    },
  ];

  // 详情项配置
  const detailItems = detailData
    ? [
        { label: '应付单号', value: detailData.payableNo },
        { label: '供应商名称', value: detailData.supplierName },
        { label: '关联采购单号', value: detailData.purchaseOrderNo || '-' },
        { label: '关联入库单号', value: detailData.inboundNo || '-' },
        { label: '应付类型', value: detailData.payableTypeName },
        {
          label: '状态',
          value: <StatusTag status={detailData.status} statusMap={statusMap} />,
        },
        {
          label: '原始金额',
          value: `¥${detailData.originalAmount?.toFixed(2)}`,
        },
        {
          label: '已付金额',
          value: `¥${detailData.paidAmount?.toFixed(2)}`,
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
        title="应付单详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setDetailData(null);
        }}
        width={720}
      />

      {/* 付款登记弹窗 */}
      <FormModal
        open={paymentModalOpen}
        title="付款登记"
        mode="create"
        onSubmit={handleSubmitPayment}
        onCancel={() => {
          setPaymentModalOpen(false);
          paymentForm.resetFields();
        }}
        width={560}
      >
        <Form form={paymentForm} layout="vertical">
          <Form.Item
            name="payableId"
            label="应付单号"
          >
            <Input disabled value={currentPayable?.payableNo} />
          </Form.Item>
          <Form.Item
            name="supplierName"
            label="供应商名称"
          >
            <Input disabled value={currentPayable?.supplierName} />
          </Form.Item>
          <Form.Item
            name="paymentMethod"
            label="付款方式"
            rules={[{ required: true, message: '请选择付款方式' }]}
          >
            <Select
              placeholder="请选择付款方式"
              options={paymentMethodOptions}
            />
          </Form.Item>
          <Form.Item
            name="totalAmount"
            label="付款金额"
            rules={[{ required: true, message: '请输入付款金额' }]}
          >
            <Input type="number" placeholder="请输入付款金额" prefix="¥" />
          </Form.Item>
          <Form.Item
            name="paymentDate"
            label="付款日期"
            rules={[{ required: true, message: '请选择付款日期' }]}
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

export default PayableList;
