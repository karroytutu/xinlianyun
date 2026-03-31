import React, { useState, useCallback } from 'react';
import { message, Space, Button, Form, Input, Select, DatePicker, InputNumber } from 'antd';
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
import type { Visit, VisitQuery, CreateVisitParams } from '@/types/crm';
import { VisitTypeEnum, VisitPurposeEnum } from '@/types/crm';
import { pageVisits, createVisit, updateVisit, getVisit } from '@/api/crm/visitApi';

const { TextArea } = Input;

// 拜访类型映射
const visitTypeMap: Record<number, { text: string; color: string }> = {
  [VisitTypeEnum.ON_SITE]: { text: '上门拜访', color: 'blue' },
  [VisitTypeEnum.PHONE]: { text: '电话沟通', color: 'green' },
  [VisitTypeEnum.WECHAT]: { text: '微信沟通', color: 'cyan' },
};

// 拜访目的映射
const visitPurposeMap: Record<number, { text: string; color: string }> = {
  [VisitPurposeEnum.ROUTINE]: { text: '日常维护', color: 'default' },
  [VisitPurposeEnum.NEW_PRODUCT]: { text: '新品推介', color: 'blue' },
  [VisitPurposeEnum.COMPLAINT]: { text: '投诉处理', color: 'orange' },
  [VisitPurposeEnum.COLLECTION]: { text: '催款回款', color: 'purple' },
  [VisitPurposeEnum.OTHER]: { text: '其他', color: 'default' },
};

/**
 * 拜访记录页面
 */
const VisitList: React.FC = () => {
  const [form] = Form.useForm();
  // hasPermission is used by PermissionButton component
  const [detailOpen, setDetailOpen] = useState(false);
  const [currentVisit, setCurrentVisit] = useState<Visit | null>(null);

  // 表格配置
  const table = useTable<Visit, VisitQuery>({
    fetchApi: pageVisits,
    defaultPageSize: 10,
  });

  // 表单配置
  const formModal = useForm({
    createTitle: '新增拜访记录',
    editTitle: '编辑拜访记录',
    onSubmitCreate: async (values) => {
      await createVisit({
        ...values,
        visitTime: values.visitTime?.format('YYYY-MM-DD HH:mm:ss'),
        nextVisitTime: values.nextVisitTime?.format('YYYY-MM-DD HH:mm:ss'),
      } as CreateVisitParams);
      message.success('拜访记录创建成功');
    },
    onSubmitEdit: async (id, values) => {
      await updateVisit(id, {
        ...values,
        visitTime: values.visitTime?.format('YYYY-MM-DD HH:mm:ss'),
        nextVisitTime: values.nextVisitTime?.format('YYYY-MM-DD HH:mm:ss'),
      });
      message.success('拜访记录更新成功');
    },
    onSuccess: () => {
      table.refresh();
    },
  });

  // 搜索字段配置
  const searchFields: SearchField[] = [
    { name: 'customerName', label: '客户名称', type: 'input' },
    { name: 'salespersonName', label: '拜访人', type: 'input' },
    { name: 'visitTime', label: '拜访日期', type: 'rangePicker' },
  ];

  // 表格列定义
  const columns = [
    { title: '客户名称', dataIndex: 'customerName', width: 180 },
    { title: '拜访人', dataIndex: 'salespersonName', width: 100 },
    {
      title: '拜访类型',
      dataIndex: 'visitType',
      width: 100,
      render: (type: VisitTypeEnum) => (
        <StatusTag status={type} statusMap={visitTypeMap} />
      ),
    },
    {
      title: '拜访日期',
      dataIndex: 'visitTime',
      width: 160,
      render: (time: string) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '拜访目的',
      dataIndex: 'visitPurpose',
      width: 100,
      render: (purpose: VisitPurposeEnum) => (
        <StatusTag status={purpose} statusMap={visitPurposeMap} />
      ),
    },
    {
      title: '拜访结果',
      dataIndex: 'result',
      width: 200,
      ellipsis: true,
    },
    {
      title: '下次拜访日期',
      dataIndex: 'nextVisitTime',
      width: 120,
      render: (time: string) => time ? dayjs(time).format('YYYY-MM-DD') : '-',
    },
    {
      title: '操作',
      key: 'action',
      width: 150,
      fixed: 'right' as const,
      render: (_: unknown, record: Visit) => (
        <Space size="small">
          <Button type="link" size="small" onClick={() => handleViewDetail(record)}>
            详情
          </Button>
          <PermissionButton
            permission="crm:visit:edit"
            type="link"
            size="small"
            onClick={() => handleEdit(record)}
          >
            编辑
          </PermissionButton>
        </Space>
      ),
    },
  ];

  // 处理编辑
  const handleEdit = useCallback((record: Visit) => {
    formModal.openEdit(record.id, {
      ...record,
      visitTime: record.visitTime ? dayjs(record.visitTime) : null,
      nextVisitTime: record.nextVisitTime ? dayjs(record.nextVisitTime) : null,
    });
  }, [formModal]);

  // 处理查看详情
  const handleViewDetail = useCallback(async (record: Visit) => {
    try {
      const detail = await getVisit(record.id);
      setCurrentVisit(detail);
      setDetailOpen(true);
    } catch {
      message.error('获取详情失败');
    }
  }, []);

  // 详情抽屉配置
  const detailItems: DetailItem[] = currentVisit ? [
    { label: '客户名称', value: currentVisit.customerName },
    { label: '拜访人', value: currentVisit.salespersonName },
    {
      label: '拜访类型',
      value: currentVisit.visitType,
      render: (v) => <StatusTag status={v} statusMap={visitTypeMap} />,
    },
    {
      label: '拜访时间',
      value: currentVisit.visitTime,
      render: (v) => v ? dayjs(v).format('YYYY-MM-DD HH:mm:ss') : '-',
    },
    {
      label: '拜访时长',
      value: currentVisit.visitDuration,
      render: (v) => v ? `${v} 分钟` : '-',
    },
    {
      label: '拜访目的',
      value: currentVisit.visitPurpose,
      render: (v) => <StatusTag status={v} statusMap={visitPurposeMap} />,
    },
    { label: '拜访内容', value: currentVisit.content, span: 2 },
    { label: '拜访结果', value: currentVisit.result, span: 2 },
    { label: '下次行动计划', value: currentVisit.nextAction, span: 2 },
    {
      label: '下次拜访时间',
      value: currentVisit.nextVisitTime,
      render: (v) => v ? dayjs(v).format('YYYY-MM-DD') : '-',
    },
    { label: '位置信息', value: currentVisit.location },
    { label: '备注', value: currentVisit.remark, span: 2 },
    {
      label: '创建时间',
      value: currentVisit.createdAt,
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
        scroll={{ x: 1300 }}
        toolbar={
          <PermissionButton
            permission="crm:visit:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => formModal.openCreate()}
          >
            新增拜访记录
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
        width={640}
      >
        <Form form={form} layout="vertical">
          <Form.Item
            name="customerId"
            label="客户"
            rules={[{ required: true, message: '请选择客户' }]}
          >
            <Select
              showSearch
              placeholder="请选择客户"
              filterOption={false}
            />
          </Form.Item>
          <Form.Item
            name="visitType"
            label="拜访类型"
            rules={[{ required: true, message: '请选择拜访类型' }]}
          >
            <Select placeholder="请选择拜访类型">
              <Select.Option value={VisitTypeEnum.ON_SITE}>上门拜访</Select.Option>
              <Select.Option value={VisitTypeEnum.PHONE}>电话沟通</Select.Option>
              <Select.Option value={VisitTypeEnum.WECHAT}>微信沟通</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item
            name="visitTime"
            label="拜访日期"
            rules={[{ required: true, message: '请选择拜访日期' }]}
          >
            <DatePicker showTime style={{ width: '100%' }} placeholder="请选择拜访日期" />
          </Form.Item>
          <Form.Item name="visitDuration" label="拜访时长(分钟)">
            <InputNumber min={0} placeholder="拜访时长" style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="visitPurpose" label="拜访目的">
            <Select placeholder="请选择拜访目的">
              <Select.Option value={VisitPurposeEnum.ROUTINE}>日常维护</Select.Option>
              <Select.Option value={VisitPurposeEnum.NEW_PRODUCT}>新品推介</Select.Option>
              <Select.Option value={VisitPurposeEnum.COMPLAINT}>投诉处理</Select.Option>
              <Select.Option value={VisitPurposeEnum.COLLECTION}>催款回款</Select.Option>
              <Select.Option value={VisitPurposeEnum.OTHER}>其他</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item name="content" label="拜访内容">
            <TextArea placeholder="请输入拜访内容" rows={3} maxLength={1000} />
          </Form.Item>
          <Form.Item name="result" label="拜访结果">
            <TextArea placeholder="请输入拜访结果" rows={3} maxLength={1000} />
          </Form.Item>
          <Form.Item name="nextAction" label="下次行动计划">
            <Input placeholder="请输入下次行动计划" maxLength={200} />
          </Form.Item>
          <Form.Item name="nextVisitTime" label="下次拜访日期">
            <DatePicker style={{ width: '100%' }} placeholder="请选择下次拜访日期" />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <TextArea placeholder="请输入备注" rows={2} maxLength={500} />
          </Form.Item>
        </Form>
      </FormModal>

      {/* 详情抽屉 */}
      <DetailDrawer
        open={detailOpen}
        title="拜访记录详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setCurrentVisit(null);
        }}
        width={640}
      />
    </div>
  );
};

export default VisitList;
