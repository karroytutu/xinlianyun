/**
 * 促销活动管理页面
 * 功能：促销列表、新增/编辑促销、启用/停用、删除、查看详情
 */
import React, { useState, useCallback } from 'react';
import { Form, Input, Select, DatePicker, Button, Space, message, Modal, Switch } from 'antd';
import { PlusOutlined, EditOutlined, EyeOutlined, DeleteOutlined, PoweroffOutlined } from '@ant-design/icons';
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
  pagePromotions,
  createPromotion,
  updatePromotion,
  deletePromotion,
  updatePromotionStatus,
  getPromotion,
} from '@/api/marketing/promotionApi';
import type {
  Promotion,
  PromotionQuery,
  CreatePromotionParams,
  UpdatePromotionParams,
} from '@/types/marketing';
import {
  PromotionTypeEnum,
  PromotionStatusEnum,
} from '@/types/marketing';

const { RangePicker } = DatePicker;
const { TextArea } = Input;

// 促销类型选项
const promotionTypeOptions = [
  { label: '特价促销', value: PromotionTypeEnum.SPECIAL_PRICE },
  { label: '满减促销', value: PromotionTypeEnum.FULL_REDUCTION },
  { label: '满赠促销', value: PromotionTypeEnum.FULL_GIFT },
];

// 促销状态选项
const promotionStatusOptions = [
  { label: '草稿', value: PromotionStatusEnum.DRAFT },
  { label: '待审批', value: PromotionStatusEnum.PENDING },
  { label: '已审批', value: PromotionStatusEnum.APPROVED },
  { label: '生效中', value: PromotionStatusEnum.ACTIVE },
  { label: '已暂停', value: PromotionStatusEnum.SUSPENDED },
  { label: '已结束', value: PromotionStatusEnum.FINISHED },
];

// 状态映射
const statusMap: Record<string, { text: string; color: string }> = {
  [PromotionStatusEnum.DRAFT]: { text: '草稿', color: 'default' },
  [PromotionStatusEnum.PENDING]: { text: '待审批', color: 'warning' },
  [PromotionStatusEnum.APPROVED]: { text: '已审批', color: 'processing' },
  [PromotionStatusEnum.ACTIVE]: { text: '生效中', color: 'success' },
  [PromotionStatusEnum.SUSPENDED]: { text: '已暂停', color: 'orange' },
  [PromotionStatusEnum.FINISHED]: { text: '已结束', color: 'default' },
  [PromotionStatusEnum.REJECTED]: { text: '已拒绝', color: 'error' },
};

const PromotionList: React.FC = () => {
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailData, setDetailData] = useState<Promotion | null>(null);
  const [detailLoading, setDetailLoading] = useState(false);

  // 表格数据管理
  const {
    dataSource,
    loading,
    pagination,
    searchParams,
    search,
    reset,
    refresh,
  } = useTable<Promotion, PromotionQuery>({
    fetchApi: pagePromotions,
    defaultParams: { page: 1, size: 10 },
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
    onSubmitCreate: async (values) => {
      const params: CreatePromotionParams = {
        promotionName: values.promotionName,
        promotionType: values.promotionType,
        description: values.description,
        startTime: values.timeRange?.[0]?.format('YYYY-MM-DD HH:mm:ss'),
        endTime: values.timeRange?.[1]?.format('YYYY-MM-DD HH:mm:ss'),
        applicableScope: values.applicableScope,
        priority: values.priority,
        maxUsageCount: values.maxUsageCount,
        remark: values.remark,
      };
      await createPromotion(params);
      message.success('创建促销活动成功');
    },
    onSubmitEdit: async (id, values) => {
      const params: UpdatePromotionParams = {
        id,
        promotionName: values.promotionName,
        description: values.description,
        startTime: values.timeRange?.[0]?.format('YYYY-MM-DD HH:mm:ss'),
        endTime: values.timeRange?.[1]?.format('YYYY-MM-DD HH:mm:ss'),
        applicableScope: values.applicableScope,
        priority: values.priority,
        maxUsageCount: values.maxUsageCount,
        remark: values.remark,
        version: values.version || 0,
      };
      await updatePromotion(id, params);
      message.success('更新促销活动成功');
    },
    onSuccess: () => {
      refresh();
    },
  });

  // 搜索字段配置
  const searchFields = [
    { name: 'promotionName', label: '促销名称', type: 'input' as const, placeholder: '请输入促销名称' },
    {
      name: 'promotionType',
      label: '促销类型',
      type: 'select' as const,
      options: promotionTypeOptions,
    },
    {
      name: 'status',
      label: '状态',
      type: 'select' as const,
      options: promotionStatusOptions,
    },
    { name: 'timeRange', label: '有效期', type: 'rangePicker' as const },
  ];

  // 处理搜索
  const handleSearch = useCallback((values: Record<string, any>) => {
    const { timeRange, ...rest } = values;
    search({
      ...rest,
      startTimeBegin: timeRange?.[0],
      startTimeEnd: timeRange?.[1],
    });
  }, [search]);

  // 查看详情
  const handleViewDetail = useCallback(async (record: Promotion) => {
    setDetailLoading(true);
    setDetailOpen(true);
    try {
      const data = await getPromotion(record.id);
      setDetailData(data);
    } catch (error) {
      message.error('获取详情失败');
    } finally {
      setDetailLoading(false);
    }
  }, []);

  // 编辑
  const handleEdit = useCallback((record: Promotion) => {
    openEdit(record.id, {
      ...record,
      timeRange: record.startTime && record.endTime
        ? [dayjs(record.startTime), dayjs(record.endTime)]
        : undefined,
    }, '编辑促销活动');
  }, [openEdit]);

  // 删除
  const handleDelete = useCallback((record: Promotion) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定删除促销活动 "${record.promotionName}" 吗？`,
      okText: '删除',
      okType: 'danger',
      onOk: async () => {
        try {
          await deletePromotion(record.id);
          message.success('删除成功');
          refresh();
        } catch (error) {
          message.error('删除失败');
        }
      },
    });
  }, [refresh]);

  // 启用/停用
  const handleToggleStatus = useCallback(async (record: Promotion, enable: boolean) => {
    try {
      const newStatus = enable ? PromotionStatusEnum.ACTIVE : PromotionStatusEnum.SUSPENDED;
      await updatePromotionStatus(record.id, 1); // 1=启用
      message.success(enable ? '启用成功' : '停用成功');
      refresh();
    } catch (error) {
      message.error('操作失败');
    }
  }, [refresh]);

  // 表格列配置
  const columns: any[] = [
    { title: '促销名称', dataIndex: 'promotionName', width: 200 },
    {
      title: '类型',
      dataIndex: 'promotionTypeDesc',
      width: 100,
    },
    {
      title: '开始日期',
      dataIndex: 'startTime',
      width: 160,
      render: (val: string) => val ? dayjs(val).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '结束日期',
      dataIndex: 'endTime',
      width: 160,
      render: (val: string) => val ? dayjs(val).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (status: string) => <StatusTag status={status} statusMap={statusMap} />,
    },
    {
      title: '已使用/最大',
      key: 'usage',
      width: 120,
      render: (_: any, record: Promotion) => (
        <span>{record.usedCount || 0} / {record.maxUsageCount || '∞'}</span>
      ),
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
      width: 240,
      fixed: 'right',
      render: (_: any, record: Promotion) => (
        <Space>
          <PermissionButton
            type="link"
            size="small"
            icon={<EditOutlined />}
            permission="marketing:promotion:edit"
            onClick={() => handleEdit(record)}
          >
            编辑
          </PermissionButton>
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => handleViewDetail(record)}
          >
            详情
          </Button>
          {(record.status === PromotionStatusEnum.ACTIVE || record.status === PromotionStatusEnum.SUSPENDED) && (
            <PermissionButton
              type="link"
              size="small"
              icon={<PoweroffOutlined />}
              permission="marketing:promotion:edit"
              onClick={() => handleToggleStatus(record, record.status !== PromotionStatusEnum.ACTIVE)}
            >
              {record.status === PromotionStatusEnum.ACTIVE ? '停用' : '启用'}
            </PermissionButton>
          )}
          <PermissionButton
            type="link"
            size="small"
            danger
            icon={<DeleteOutlined />}
            permission="marketing:promotion:delete"
            onClick={() => handleDelete(record)}
          >
            删除
          </PermissionButton>
        </Space>
      ),
    },
  ];

  // 详情项配置
  const detailItems = detailData
    ? [
        { label: '促销编号', value: detailData.promotionNo },
        { label: '促销名称', value: detailData.promotionName },
        { label: '促销类型', value: detailData.promotionTypeDesc },
        {
          label: '状态',
          value: <StatusTag status={detailData.status} statusMap={statusMap} />,
        },
        {
          label: '开始时间',
          value: detailData.startTime
            ? dayjs(detailData.startTime).format('YYYY-MM-DD HH:mm:ss')
            : '-',
        },
        {
          label: '结束时间',
          value: detailData.endTime
            ? dayjs(detailData.endTime).format('YYYY-MM-DD HH:mm:ss')
            : '-',
        },
        { label: '促销描述', value: detailData.description || '-' },
        { label: '适用范围', value: detailData.applicableScope || '全部' },
        { label: '优先级', value: detailData.priority || 0 },
        { label: '最大使用次数', value: detailData.maxUsageCount || '不限' },
        { label: '已使用次数', value: detailData.usedCount || 0 },
        { label: '关联活动', value: detailData.activityName || '-' },
        { label: '审批人', value: detailData.approvedByName || '-' },
        {
          label: '审批时间',
          value: detailData.approvedAt
            ? dayjs(detailData.approvedAt).format('YYYY-MM-DD HH:mm:ss')
            : '-',
        },
        { label: '备注', value: detailData.remark || '-' },
        {
          label: '创建时间',
          value: detailData.createdAt
            ? dayjs(detailData.createdAt).format('YYYY-MM-DD HH:mm:ss')
            : '-',
        },
        {
          label: '创建人',
          value: detailData.createdByName || '-',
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
            permission="marketing:promotion:create"
            onClick={() => openCreate('新增促销活动')}
          >
            新增促销
          </PermissionButton>
        }
        scroll={{ x: 1200 }}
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
        width={640}
      >
        <Form.Item
          name="promotionName"
          label="促销名称"
          rules={[{ required: true, message: '请输入促销名称' }]}
        >
          <Input placeholder="请输入促销名称" maxLength={100} />
        </Form.Item>
        <Form.Item
          name="promotionType"
          label="促销类型"
          rules={[{ required: true, message: '请选择促销类型' }]}
        >
          <Select
            placeholder="请选择促销类型"
            options={promotionTypeOptions}
            disabled={formMode === 'edit'}
          />
        </Form.Item>
        <Form.Item
          name="timeRange"
          label="有效期"
          rules={[{ required: true, message: '请选择有效期' }]}
        >
          <RangePicker
            showTime
            format="YYYY-MM-DD HH:mm:ss"
            style={{ width: '100%' }}
          />
        </Form.Item>
        <Form.Item
          name="description"
          label="促销规则描述"
        >
          <TextArea rows={3} placeholder="请输入促销规则描述" />
        </Form.Item>
        <Form.Item
          name="applicableScope"
          label="适用范围"
        >
          <Select
            placeholder="请选择适用范围"
            options={[
              { label: '全部商品', value: 'ALL' },
              { label: '指定商品', value: 'SPECIFIC' },
            ]}
          />
        </Form.Item>
        <Form.Item
          name="priority"
          label="优先级"
          extra="数值越大优先级越高"
        >
          <Input type="number" placeholder="请输入优先级" min={0} />
        </Form.Item>
        <Form.Item
          name="maxUsageCount"
          label="最大使用次数"
          extra="留空表示不限"
        >
          <Input type="number" placeholder="请输入最大使用次数" min={1} />
        </Form.Item>
        <Form.Item
          name="remark"
          label="备注"
        >
          <TextArea rows={2} placeholder="请输入备注" />
        </Form.Item>
      </FormModal>

      {/* 详情抽屉 */}
      <DetailDrawer
        open={detailOpen}
        title="促销详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setDetailData(null);
        }}
        width={640}
      />
    </div>
  );
};

export default PromotionList;
