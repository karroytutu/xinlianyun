import React, { useState, useCallback } from 'react';
import { Modal, message, Space, Button, Form, Input, Select, Card, Typography } from 'antd';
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
import type { Complaint, ComplaintQuery, CreateComplaintParams } from '@/types/crm';
import {
  ComplaintTypeEnum,
  ComplaintCategoryEnum,
  ComplaintPriorityEnum,
  ComplaintStatusEnum,
} from '@/types/crm';
import { pageComplaints, createComplaint, getComplaint, handleComplaint } from '@/api/crm/complaintApi';

const { TextArea } = Input;
const { Text } = Typography;

// 投诉类型映射
const complaintTypeMap: Record<number, { text: string; color: string }> = {
  [ComplaintTypeEnum.PRODUCT_QUALITY]: { text: '产品质量', color: 'orange' },
  [ComplaintTypeEnum.SERVICE_QUALITY]: { text: '服务质量', color: 'blue' },
};

// 投诉分类映射
const complaintCategoryMap: Record<number, { text: string; color: string }> = {
  [ComplaintCategoryEnum.PRODUCT_DAMAGED]: { text: '商品损坏', color: 'error' },
  [ComplaintCategoryEnum.DELIVERY_DELAY]: { text: '配送延迟', color: 'warning' },
  [ComplaintCategoryEnum.WRONG_PRODUCT]: { text: '发错商品', color: 'error' },
  [ComplaintCategoryEnum.SERVICE_ATTITUDE]: { text: '服务态度', color: 'orange' },
  [ComplaintCategoryEnum.OTHER]: { text: '其他', color: 'default' },
};

// 投诉优先级映射
const complaintPriorityMap: Record<number, { text: string; color: string }> = {
  [ComplaintPriorityEnum.LOW]: { text: '低', color: 'default' },
  [ComplaintPriorityEnum.MEDIUM]: { text: '中', color: 'warning' },
  [ComplaintPriorityEnum.HIGH]: { text: '高', color: 'error' },
};

// 投诉状态映射
const complaintStatusMap: Record<number, { text: string; color: string }> = {
  [ComplaintStatusEnum.PENDING]: { text: '待处理', color: 'error' },
  [ComplaintStatusEnum.PROCESSING]: { text: '处理中', color: 'processing' },
  [ComplaintStatusEnum.PROCESSED]: { text: '已处理', color: 'success' },
  [ComplaintStatusEnum.CLOSED]: { text: '已关闭', color: 'default' },
};

/**
 * 投诉建议页面
 */
const ComplaintList: React.FC = () => {
  const [form] = Form.useForm();
  const [handleForm] = Form.useForm();
  // hasPermission is used by PermissionButton component
  const [detailOpen, setDetailOpen] = useState(false);
  const [currentComplaint, setCurrentComplaint] = useState<Complaint | null>(null);
  const [handleModalOpen, setHandleModalOpen] = useState(false);
  const [handleLoading, setHandleLoading] = useState(false);

  // 表格配置
  const table = useTable<Complaint, ComplaintQuery>({
    fetchApi: pageComplaints,
    defaultPageSize: 10,
  });

  // 表单配置
  const formModal = useForm({
    createTitle: '新增投诉',
    onSubmitCreate: async (values) => {
      await createComplaint(values as CreateComplaintParams);
      message.success('投诉创建成功');
    },
    onSuccess: () => {
      table.refresh();
    },
  });

  // 搜索字段配置
  const searchFields: SearchField[] = [
    { name: 'customerName', label: '客户名称', type: 'input' },
    {
      name: 'complaintType',
      label: '投诉类型',
      type: 'select',
      options: [
        { label: '产品质量', value: ComplaintTypeEnum.PRODUCT_QUALITY },
        { label: '服务质量', value: ComplaintTypeEnum.SERVICE_QUALITY },
      ],
    },
    {
      name: 'status',
      label: '处理状态',
      type: 'select',
      options: [
        { label: '待处理', value: ComplaintStatusEnum.PENDING },
        { label: '处理中', value: ComplaintStatusEnum.PROCESSING },
        { label: '已处理', value: ComplaintStatusEnum.PROCESSED },
        { label: '已关闭', value: ComplaintStatusEnum.CLOSED },
      ],
    },
    { name: 'createdAt', label: '创建时间', type: 'rangePicker' },
  ];

  // 表格列定义
  const columns = [
    { title: '投诉编号', dataIndex: 'complaintNo', width: 150 },
    { title: '客户名称', dataIndex: 'customerName', width: 180 },
    {
      title: '投诉类型',
      dataIndex: 'complaintType',
      width: 100,
      render: (type: ComplaintTypeEnum) => (
        <StatusTag status={type} statusMap={complaintTypeMap} />
      ),
    },
    {
      title: '投诉内容',
      dataIndex: 'title',
      width: 200,
      ellipsis: true,
    },
    {
      title: '优先级',
      dataIndex: 'priority',
      width: 80,
      render: (priority: ComplaintPriorityEnum) => (
        <StatusTag status={priority} statusMap={complaintPriorityMap} />
      ),
    },
    {
      title: '处理状态',
      dataIndex: 'status',
      width: 100,
      render: (status: ComplaintStatusEnum) => (
        <StatusTag status={status} statusMap={complaintStatusMap} />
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
      render: (_: unknown, record: Complaint) => (
        <Space size="small">
          <Button type="link" size="small" onClick={() => handleViewDetail(record)}>
            详情
          </Button>
          {record.status === ComplaintStatusEnum.PENDING && (
            <PermissionButton
              permission="crm:complaint:handle"
              type="link"
              size="small"
              onClick={() => openHandleModal(record)}
            >
              处理
            </PermissionButton>
          )}
        </Space>
      ),
    },
  ];

  // 处理查看详情
  const handleViewDetail = useCallback(async (record: Complaint) => {
    try {
      const detail = await getComplaint(record.id);
      setCurrentComplaint(detail);
      setDetailOpen(true);
    } catch {
      message.error('获取详情失败');
    }
  }, []);

  // 打开处理弹窗
  const openHandleModal = useCallback((record: Complaint) => {
    setCurrentComplaint(record);
    handleForm.resetFields();
    setHandleModalOpen(true);
  }, [handleForm]);

  // 提交处理
  const submitHandle = useCallback(async (values: { handleResult: string }) => {
    if (!currentComplaint) return;
    setHandleLoading(true);
    try {
      await handleComplaint(currentComplaint.id, values);
      message.success('处理成功');
      setHandleModalOpen(false);
      table.refresh();
    } catch {
      message.error('处理失败');
    } finally {
      setHandleLoading(false);
    }
  }, [currentComplaint, table]);

  // 详情抽屉配置
  const detailItems: DetailItem[] = currentComplaint ? [
    { label: '投诉编号', value: currentComplaint.complaintNo },
    { label: '客户名称', value: currentComplaint.customerName },
    { label: '联系人', value: currentComplaint.contactName },
    { label: '联系电话', value: currentComplaint.contactPhone },
    {
      label: '投诉类型',
      value: currentComplaint.complaintType,
      render: (v) => <StatusTag status={v} statusMap={complaintTypeMap} />,
    },
    {
      label: '投诉分类',
      value: currentComplaint.complaintCategory,
      render: (v) => <StatusTag status={v} statusMap={complaintCategoryMap} />,
    },
    {
      label: '优先级',
      value: currentComplaint.priority,
      render: (v) => <StatusTag status={v} statusMap={complaintPriorityMap} />,
    },
    {
      label: '状态',
      value: currentComplaint.status,
      render: (v) => <StatusTag status={v} statusMap={complaintStatusMap} />,
    },
    { label: '投诉标题', value: currentComplaint.title, span: 2 },
    { label: '投诉内容', value: currentComplaint.content, span: 2 },
    { label: '关联订单号', value: currentComplaint.orderNo },
    { label: '关联商品', value: currentComplaint.productName },
    {
      label: '创建时间',
      value: currentComplaint.createdAt,
      render: (v) => v ? dayjs(v).format('YYYY-MM-DD HH:mm:ss') : '-',
    },
    { label: '处理人', value: currentComplaint.handlerName },
    {
      label: '处理时间',
      value: currentComplaint.handleTime,
      render: (v) => v ? dayjs(v).format('YYYY-MM-DD HH:mm:ss') : '-',
    },
    { label: '处理结果', value: currentComplaint.handleResult, span: 2 },
    { label: '备注', value: currentComplaint.remark, span: 2 },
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
        scroll={{ x: 1300 }}
        toolbar={
          <PermissionButton
            permission="crm:complaint:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => formModal.openCreate()}
          >
            新增投诉
          </PermissionButton>
        }
      />

      {/* 新增投诉弹窗 */}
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
          <Form.Item
            name="customerId"
            label="客户"
            rules={[{ required: true, message: '请选择客户' }]}
          >
            <Select showSearch placeholder="请选择客户" filterOption={false} />
          </Form.Item>
          <Form.Item name="contactName" label="联系人">
            <Input placeholder="请输入联系人姓名" maxLength={50} />
          </Form.Item>
          <Form.Item name="contactPhone" label="联系电话">
            <Input placeholder="请输入联系电话" maxLength={20} />
          </Form.Item>
          <Form.Item
            name="complaintType"
            label="投诉类型"
            rules={[{ required: true, message: '请选择投诉类型' }]}
          >
            <Select placeholder="请选择投诉类型">
              <Select.Option value={ComplaintTypeEnum.PRODUCT_QUALITY}>产品质量</Select.Option>
              <Select.Option value={ComplaintTypeEnum.SERVICE_QUALITY}>服务质量</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item name="complaintCategory" label="投诉分类">
            <Select placeholder="请选择投诉分类">
              <Select.Option value={ComplaintCategoryEnum.PRODUCT_DAMAGED}>商品损坏</Select.Option>
              <Select.Option value={ComplaintCategoryEnum.DELIVERY_DELAY}>配送延迟</Select.Option>
              <Select.Option value={ComplaintCategoryEnum.WRONG_PRODUCT}>发错商品</Select.Option>
              <Select.Option value={ComplaintCategoryEnum.SERVICE_ATTITUDE}>服务态度</Select.Option>
              <Select.Option value={ComplaintCategoryEnum.OTHER}>其他</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="priority"
            label="优先级"
            rules={[{ required: true, message: '请选择优先级' }]}
          >
            <Select placeholder="请选择优先级">
              <Select.Option value={ComplaintPriorityEnum.LOW}>低</Select.Option>
              <Select.Option value={ComplaintPriorityEnum.MEDIUM}>中</Select.Option>
              <Select.Option value={ComplaintPriorityEnum.HIGH}>高</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="title"
            label="投诉标题"
            rules={[{ required: true, message: '请输入投诉标题' }]}
          >
            <Input placeholder="请输入投诉标题" maxLength={100} />
          </Form.Item>
          <Form.Item
            name="content"
            label="投诉内容"
            rules={[{ required: true, message: '请输入投诉内容' }]}
          >
            <TextArea placeholder="请输入投诉内容" rows={4} maxLength={2000} />
          </Form.Item>
          <Form.Item name="orderNo" label="关联订单号">
            <Input placeholder="请输入关联订单号" maxLength={50} />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <TextArea placeholder="请输入备注" rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </FormModal>

      {/* 处理弹窗 */}
      <Modal
        open={handleModalOpen}
        title="处理投诉"
        onOk={() => handleForm.submit()}
        onCancel={() => setHandleModalOpen(false)}
        confirmLoading={handleLoading}
        width={500}
      >
        <Form form={handleForm} layout="vertical" onFinish={submitHandle}>
          {currentComplaint && (
            <Card size="small" style={{ marginBottom: 16 }}>
              <Text strong>投诉编号：</Text>{currentComplaint.complaintNo}
              <br />
              <Text strong>客户：</Text>{currentComplaint.customerName}
              <br />
              <Text strong>投诉内容：</Text>{currentComplaint.title}
            </Card>
          )}
          <Form.Item
            name="handleResult"
            label="处理结果"
            rules={[{ required: true, message: '请输入处理结果' }]}
          >
            <TextArea placeholder="请输入处理结果" rows={4} maxLength={1000} />
          </Form.Item>
        </Form>
      </Modal>

      {/* 详情抽屉 */}
      <DetailDrawer
        open={detailOpen}
        title="投诉详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setCurrentComplaint(null);
        }}
        width={640}
        extra={
          currentComplaint?.status === ComplaintStatusEnum.PENDING && (
            <PermissionButton
              permission="crm:complaint:handle"
              type="primary"
              size="small"
              onClick={() => {
                setDetailOpen(false);
                openHandleModal(currentComplaint!);
              }}
            >
              处理
            </PermissionButton>
          )
        }
      />
    </div>
  );
};

export default ComplaintList;
