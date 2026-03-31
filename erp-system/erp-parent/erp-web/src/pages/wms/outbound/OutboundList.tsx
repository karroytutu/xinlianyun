/**
 * 出库管理页面
 * 功能：出库单列表、新增出库单、确认出库、查看详情
 */
import React, { useState, useCallback } from 'react';
import { Form, Input, Select, DatePicker, Button, Space, message, Modal, Table } from 'antd';
import { PlusOutlined, EyeOutlined, CheckOutlined, DeleteOutlined } from '@ant-design/icons';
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
  pageOutboundOrders,
  createOutboundOrder,
  confirmOutbound,
  getOutboundOrder,
} from '@/api/wms/outboundApi';
import { listAllWarehouses } from '@/api/basics/warehouseApi';
import type {
  OutboundOrder,
  OutboundOrderQuery,
  CreateOutboundParams,
} from '@/types/wms';
import {
  OutboundTypeEnum,
  OutboundStatusEnum,
} from '@/types/wms';
import type { Warehouse } from '@/types/basics';

const { RangePicker } = DatePicker;

// 出库类型选项
const outboundTypeOptions = [
  { label: '销售出库', value: OutboundTypeEnum.SALES },
  { label: '调拨出库', value: OutboundTypeEnum.TRANSFER },
  { label: '报损出库', value: OutboundTypeEnum.DAMAGE },
];

// 出库状态选项
const outboundStatusOptions = [
  { label: '草稿', value: OutboundStatusEnum.DRAFT },
  { label: '待拣货', value: OutboundStatusEnum.PENDING_PICK },
  { label: '拣货中', value: OutboundStatusEnum.PICKING },
  { label: '待核对', value: OutboundStatusEnum.PENDING_VERIFY },
  { label: '已发货', value: OutboundStatusEnum.SHIPPED },
  { label: '配送中', value: OutboundStatusEnum.DELIVERING },
  { label: '已送达', value: OutboundStatusEnum.DELIVERED },
  { label: '已取消', value: OutboundStatusEnum.CANCELLED },
];

// 状态映射
const statusMap: Record<number, { text: string; color: string }> = {
  [OutboundStatusEnum.DRAFT]: { text: '草稿', color: 'default' },
  [OutboundStatusEnum.PENDING_PICK]: { text: '待拣货', color: 'warning' },
  [OutboundStatusEnum.PICKING]: { text: '拣货中', color: 'processing' },
  [OutboundStatusEnum.PENDING_VERIFY]: { text: '待核对', color: 'warning' },
  [OutboundStatusEnum.SHIPPED]: { text: '已发货', color: 'blue' },
  [OutboundStatusEnum.DELIVERING]: { text: '配送中', color: 'processing' },
  [OutboundStatusEnum.DELIVERED]: { text: '已送达', color: 'success' },
  [OutboundStatusEnum.CANCELLED]: { text: '已取消', color: 'error' },
};

const OutboundList: React.FC = () => {
  const [warehouses, setWarehouses] = useState<Warehouse[]>([]);
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailData, setDetailData] = useState<OutboundOrder | null>(null);
  const [detailLoading, setDetailLoading] = useState(false);

  // 加载仓库列表
  const loadWarehouses = useCallback(async () => {
    try {
      const data = await listAllWarehouses();
      setWarehouses(data);
    } catch (error) {
      console.error('加载仓库列表失败:', error);
    }
  }, []);

  // 表格数据管理
  const {
    dataSource,
    loading,
    pagination,
    searchParams,
    search,
    reset,
    refresh,
  } = useTable<OutboundOrder, OutboundOrderQuery>({
    fetchApi: pageOutboundOrders,
    defaultParams: { page: 1, size: 10 },
  });

  // 表单管理
  const {
    formOpen,
    formMode,
    formTitle,
    initialValues,
    loading: formLoading,
    openCreate,
    closeForm,
    handleSubmit,
  } = useForm({
    onSubmitCreate: async (values) => {
      const params: CreateOutboundParams = {
        ...values,
        items: values.items?.map((item: any) => ({
          skuId: item.skuId,
          quantity: item.quantity,
        })) || [],
      };
      await createOutboundOrder(params);
      message.success('创建出库单成功');
      refresh();
    },
    onSuccess: () => {
      refresh();
    },
  });

  // 搜索字段配置
  const searchFields = [
    { name: 'outboundNo', label: '出库单号', type: 'input' as const, placeholder: '请输入出库单号' },
    { name: 'orderNo', label: '关联订单号', type: 'input' as const, placeholder: '请输入关联订单号' },
    {
      name: 'warehouseId',
      label: '仓库',
      type: 'select' as const,
      options: warehouses.map(w => ({ label: w.warehouseName, value: w.id })),
    },
    {
      name: 'outboundType',
      label: '出库类型',
      type: 'select' as const,
      options: outboundTypeOptions,
    },
    {
      name: 'status',
      label: '状态',
      type: 'select' as const,
      options: outboundStatusOptions,
    },
    { name: 'dateRange', label: '日期范围', type: 'rangePicker' as const },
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
  const handleViewDetail = useCallback(async (record: OutboundOrder) => {
    setDetailLoading(true);
    setDetailOpen(true);
    try {
      const data = await getOutboundOrder(record.id);
      setDetailData(data);
    } catch (error) {
      message.error('获取详情失败');
    } finally {
      setDetailLoading(false);
    }
  }, []);

  // 确认出库
  const handleConfirm = useCallback((record: OutboundOrder) => {
    Modal.confirm({
      title: '确认出库',
      content: `确认出库单 ${record.outboundNo} 吗？`,
      onOk: async () => {
        try {
          await confirmOutbound(record.id);
          message.success('确认出库成功');
          refresh();
        } catch (error) {
          message.error('确认出库失败');
        }
      },
    });
  }, [refresh]);

  // 打开新增弹窗
  const handleOpenCreate = useCallback(() => {
    loadWarehouses();
    openCreate('新增出库单');
  }, [loadWarehouses, openCreate]);

  // 表格列配置
  const columns: any[] = [
    { title: '出库单号', dataIndex: 'outboundNo', width: 160 },
    { title: '关联订单号', dataIndex: 'orderNo', width: 160 },
    { title: '仓库名称', dataIndex: 'warehouseName', width: 140 },
    {
      title: '出库类型',
      dataIndex: 'outboundTypeName',
      width: 100,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (status: number) => <StatusTag status={status} statusMap={statusMap} />,
    },
    {
      title: '创建时间',
      dataIndex: 'createdAt',
      width: 160,
      render: (val: string) => val ? dayjs(val).format('YYYY-MM-DD HH:mm:ss') : '-',
    },
    {
      title: '操作',
      key: 'action',
      width: 180,
      fixed: 'right',
      render: (_: any, record: OutboundOrder) => (
        <Space>
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => handleViewDetail(record)}
          >
            详情
          </Button>
          {(record.status === OutboundStatusEnum.DRAFT || record.status === OutboundStatusEnum.PENDING_PICK) && (
            <PermissionButton
              type="link"
              size="small"
              icon={<CheckOutlined />}
              permission="wms:outbound:confirm"
              onClick={() => handleConfirm(record)}
            >
              确认
            </PermissionButton>
          )}
        </Space>
      ),
    },
  ];

  // 详情项配置
  const detailItems = detailData
    ? [
        { label: '出库单号', value: detailData.outboundNo },
        { label: '仓库', value: detailData.warehouseName },
        { label: '出库类型', value: detailData.outboundTypeName },
        { label: '关联订单号', value: detailData.orderNo || '-' },
        { label: '客户', value: detailData.customerName || '-' },
        {
          label: '状态',
          value: <StatusTag status={detailData.status} statusMap={statusMap} />,
        },
        { label: '商品总数量', value: detailData.totalQty },
        { label: '已拣货数量', value: detailData.pickedQty },
        { label: '已发货数量', value: detailData.shippedQty },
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
        toolbar={
          <PermissionButton
            type="primary"
            icon={<PlusOutlined />}
            permission="wms:outbound:create"
            onClick={handleOpenCreate}
          >
            新增出库单
          </PermissionButton>
        }
      />

      {/* 新增/编辑弹窗 */}
      <FormModal
        open={formOpen}
        title={formTitle}
        mode={formMode}
        initialValues={initialValues}
        onSubmit={handleSubmit}
        onCancel={closeForm}
        loading={formLoading}
        width={800}
      >
        <Form.Item
          name="orderNo"
          label="关联订单号"
        >
          <Input placeholder="请输入关联订单号" />
        </Form.Item>
        <Form.Item
          name="warehouseId"
          label="仓库"
          rules={[{ required: true, message: '请选择仓库' }]}
        >
          <Select
            placeholder="请选择仓库"
            options={warehouses.map(w => ({ label: w.warehouseName, value: w.id }))}
          />
        </Form.Item>
        <Form.Item
          name="outboundType"
          label="出库类型"
          rules={[{ required: true, message: '请选择出库类型' }]}
        >
          <Select
            placeholder="请选择出库类型"
            options={outboundTypeOptions}
          />
        </Form.Item>
        <Form.Item
          name="remark"
          label="备注"
        >
          <Input.TextArea rows={2} placeholder="请输入备注" />
        </Form.Item>
        <Form.List name="items" initialValue={[{ skuId: '', quantity: 1 }]}>
          {(fields, { add, remove }) => (
            <div>
              <div style={{ marginBottom: 8, fontWeight: 500 }}>出库明细</div>
              {fields.map((field, index) => (
                <Space key={field.key} style={{ display: 'flex', marginBottom: 8 }} align="baseline">
                  <Form.Item
                    {...field}
                    name={[field.name, 'skuId']}
                    rules={[{ required: true, message: '请输入SKU' }]}
                    style={{ marginBottom: 0 }}
                  >
                    <Input placeholder="SKU ID" style={{ width: 200 }} />
                  </Form.Item>
                  <Form.Item
                    {...field}
                    name={[field.name, 'quantity']}
                    rules={[{ required: true, message: '请输入数量' }]}
                    style={{ marginBottom: 0 }}
                  >
                    <Input type="number" placeholder="数量" style={{ width: 100 }} min={1} />
                  </Form.Item>
                  <Button
                    type="link"
                    danger
                    icon={<DeleteOutlined />}
                    onClick={() => remove(field.name)}
                  />
                </Space>
              ))}
              <Button type="dashed" onClick={() => add()} block>
                添加明细行
              </Button>
            </div>
          )}
        </Form.List>
      </FormModal>

      {/* 详情抽屉 */}
      <DetailDrawer
        open={detailOpen}
        title="出库单详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setDetailData(null);
        }}
        width={720}
      >
        {detailData?.items && detailData.items.length > 0 && (
          <div style={{ marginTop: 24 }}>
            <div style={{ fontWeight: 500, marginBottom: 16 }}>出库明细</div>
            <Table
              dataSource={detailData.items}
              rowKey="id"
              pagination={false}
              size="small"
              columns={[
                { title: 'SKU编码', dataIndex: 'skuCode', width: 120 },
                { title: 'SKU名称', dataIndex: 'skuName', width: 180 },
                { title: '单位', dataIndex: 'unit', width: 80 },
                { title: '需求数量', dataIndex: 'quantity', width: 100 },
                { title: '已拣货', dataIndex: 'pickedQty', width: 100 },
                { title: '已发货', dataIndex: 'shippedQty', width: 100 },
              ]}
            />
          </div>
        )}
      </DetailDrawer>
    </div>
  );
};

export default OutboundList;
