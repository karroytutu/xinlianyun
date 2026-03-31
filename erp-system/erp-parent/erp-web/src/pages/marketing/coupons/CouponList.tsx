/**
 * 优惠券管理页面
 * 功能：优惠券列表、新增/编辑、发放、删除、查看详情
 */
import React, { useState, useCallback } from 'react';
import { Form, Input, Select, DatePicker, Button, Space, message, Modal, Radio, InputNumber } from 'antd';
import { PlusOutlined, EditOutlined, EyeOutlined, DeleteOutlined, GiftOutlined } from '@ant-design/icons';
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
  pageCoupons,
  createCoupon,
  updateCoupon,
  deleteCoupon,
  issueCoupon,
  getCoupon,
} from '@/api/marketing/couponApi';
import type {
  Coupon,
  CouponQuery,
  CreateCouponParams,
  UpdateCouponParams,
  IssueCouponParams,
} from '@/types/marketing';
import {
  CouponTypeEnum,
  CouponStatusEnum,
} from '@/types/marketing';

const { RangePicker } = DatePicker;
const { TextArea } = Input;

// 优惠券类型选项
const couponTypeOptions = [
  { label: '满减券', value: CouponTypeEnum.FULL_REDUCTION },
  { label: '折扣券', value: CouponTypeEnum.DISCOUNT },
  { label: '现金券', value: CouponTypeEnum.CASH },
  { label: '赠品券', value: CouponTypeEnum.GIFT },
];

// 优惠券状态选项
const couponStatusOptions = [
  { label: '草稿', value: CouponStatusEnum.DRAFT },
  { label: '待审批', value: CouponStatusEnum.PENDING },
  { label: '已审批', value: CouponStatusEnum.APPROVED },
  { label: '发放中', value: CouponStatusEnum.RELEASING },
  { label: '已发完', value: CouponStatusEnum.EXHAUSTED },
];

// 状态映射
const statusMap: Record<string, { text: string; color: string }> = {
  [CouponStatusEnum.DRAFT]: { text: '草稿', color: 'default' },
  [CouponStatusEnum.PENDING]: { text: '待审批', color: 'warning' },
  [CouponStatusEnum.APPROVED]: { text: '已审批', color: 'processing' },
  [CouponStatusEnum.RELEASING]: { text: '发放中', color: 'success' },
  [CouponStatusEnum.ISSUED]: { text: '已发放完', color: 'default' },
  [CouponStatusEnum.EXHAUSTED]: { text: '已发完', color: 'default' },
  [CouponStatusEnum.REJECTED]: { text: '已拒绝', color: 'error' },
};

const CouponList: React.FC = () => {
  const [detailOpen, setDetailOpen] = useState(false);
  const [detailData, setDetailData] = useState<Coupon | null>(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [issueModalOpen, setIssueModalOpen] = useState(false);
  const [currentCoupon, setCurrentCoupon] = useState<Coupon | null>(null);
  const [issueForm] = Form.useForm();

  // 表格数据管理
  const {
    dataSource,
    loading,
    pagination,
    searchParams,
    search,
    reset,
    refresh,
  } = useTable<Coupon, CouponQuery>({
    fetchApi: pageCoupons,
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
      const params: CreateCouponParams = {
        couponName: values.couponName,
        couponType: values.couponType,
        discountValue: values.discountValue,
        minOrderAmount: values.minOrderAmount,
        maxDiscountAmount: values.maxDiscountAmount,
        validType: values.validType,
        validStartDate: values.validDateRange?.[0]?.format('YYYY-MM-DD'),
        validEndDate: values.validDateRange?.[1]?.format('YYYY-MM-DD'),
        validDays: values.validDays,
        totalQuantity: values.totalQuantity,
        perLimit: values.perLimit,
        applyScope: values.applyScope,
        issueStartTime: values.issueDateRange?.[0]?.format('YYYY-MM-DD HH:mm:ss'),
        issueEndTime: values.issueDateRange?.[1]?.format('YYYY-MM-DD HH:mm:ss'),
        remark: values.remark,
      };
      await createCoupon(params);
      message.success('创建优惠券成功');
    },
    onSubmitEdit: async (id, values) => {
      const params: UpdateCouponParams = {
        id,
        couponName: values.couponName,
        description: values.description,
        discountValue: values.discountValue,
        minOrderAmount: values.minOrderAmount,
        maxDiscountAmount: values.maxDiscountAmount,
        validType: values.validType,
        validStartDate: values.validDateRange?.[0]?.format('YYYY-MM-DD'),
        validEndDate: values.validDateRange?.[1]?.format('YYYY-MM-DD'),
        validDays: values.validDays,
        totalQuantity: values.totalQuantity,
        perLimit: values.perLimit,
        applyScope: values.applyScope,
        issueStartTime: values.issueDateRange?.[0]?.format('YYYY-MM-DD HH:mm:ss'),
        issueEndTime: values.issueDateRange?.[1]?.format('YYYY-MM-DD HH:mm:ss'),
        remark: values.remark,
        version: values.version,
      };
      await updateCoupon(id, params);
      message.success('更新优惠券成功');
    },
    onSuccess: () => {
      refresh();
    },
  });

  // 搜索字段配置
  const searchFields = [
    { name: 'couponName', label: '优惠券名称', type: 'input' as const, placeholder: '请输入优惠券名称' },
    {
      name: 'couponType',
      label: '类型',
      type: 'select' as const,
      options: couponTypeOptions,
    },
    {
      name: 'status',
      label: '状态',
      type: 'select' as const,
      options: couponStatusOptions,
    },
  ];

  // 处理搜索
  const handleSearch = useCallback((values: Record<string, any>) => {
    search(values);
  }, [search]);

  // 查看详情
  const handleViewDetail = useCallback(async (record: Coupon) => {
    setDetailLoading(true);
    setDetailOpen(true);
    try {
      const data = await getCoupon(record.id);
      setDetailData(data);
    } catch (error) {
      message.error('获取详情失败');
    } finally {
      setDetailLoading(false);
    }
  }, []);

  // 编辑
  const handleEdit = useCallback((record: Coupon) => {
    openEdit(record.id, {
      ...record,
      validDateRange: record.validStartDate && record.validEndDate
        ? [dayjs(record.validStartDate), dayjs(record.validEndDate)]
        : undefined,
      issueDateRange: record.issueStartTime && record.issueEndTime
        ? [dayjs(record.issueStartTime), dayjs(record.issueEndTime)]
        : undefined,
    }, '编辑优惠券');
  }, [openEdit]);

  // 删除
  const handleDelete = useCallback((record: Coupon) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定删除优惠券 "${record.couponName}" 吗？`,
      okText: '删除',
      okType: 'danger',
      onOk: async () => {
        try {
          await deleteCoupon(record.id);
          message.success('删除成功');
          refresh();
        } catch (error) {
          message.error('删除失败');
        }
      },
    });
  }, [refresh]);

  // 打开发放弹窗
  const handleOpenIssue = useCallback((record: Coupon) => {
    setCurrentCoupon(record);
    issueForm.resetFields();
    setIssueModalOpen(true);
  }, [issueForm]);

  // 提交发放
  const handleSubmitIssue = useCallback(async (values: any) => {
    if (!currentCoupon) return;
    try {
      const params: IssueCouponParams = {
        targetType: values.targetType,
        targetIds: values.targetIds?.split(',').map((id: string) => id.trim()) || [],
        quantity: values.quantity,
      };
      await issueCoupon(currentCoupon.id, params);
      message.success('优惠券发放成功');
      setIssueModalOpen(false);
      issueForm.resetFields();
      refresh();
    } catch (error) {
      message.error('发放失败');
    }
  }, [currentCoupon, issueForm, refresh]);

  // 格式化优惠值显示
  const formatDiscountValue = (record: Coupon) => {
    if (record.couponType === CouponTypeEnum.DISCOUNT) {
      return `${record.discountValue}折`;
    }
    return `¥${record.discountValue}`;
  };

  // 表格列配置
  const columns: any[] = [
    { title: '优惠券名称', dataIndex: 'couponName', width: 200 },
    {
      title: '类型',
      dataIndex: 'couponType',
      width: 100,
      render: (type: string) => {
        const option = couponTypeOptions.find(o => o.value === type);
        return option?.label || type;
      },
    },
    {
      title: '面值/折扣',
      key: 'discountValue',
      width: 100,
      render: (_: any, record: Coupon) => formatDiscountValue(record),
    },
    {
      title: '使用条件',
      key: 'condition',
      width: 140,
      render: (_: any, record: Coupon) => (
        <span>满¥{record.minOrderAmount || 0}可用</span>
      ),
    },
    {
      title: '有效期',
      key: 'validPeriod',
      width: 200,
      render: (_: any, record: Coupon) => (
        <span>
          {record.validStartDate && record.validEndDate
            ? `${dayjs(record.validStartDate).format('MM-DD')} ~ ${dayjs(record.validEndDate).format('MM-DD')}`
            : record.validDays
              ? `领取后${record.validDays}天有效`
              : '-'}
        </span>
      ),
    },
    {
      title: '已发放/已使用',
      key: 'usage',
      width: 140,
      render: (_: any, record: Coupon) => (
        <span>{record.issuedQuantity || 0} / {record.usedQuantity || 0}</span>
      ),
    },
    {
      title: '总量',
      dataIndex: 'totalQuantity',
      width: 100,
      render: (val: number) => val || '不限',
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 100,
      render: (status: string) => <StatusTag status={status} statusMap={statusMap} />,
    },
    {
      title: '操作',
      key: 'action',
      width: 260,
      fixed: 'right',
      render: (_: any, record: Coupon) => (
        <Space>
          <PermissionButton
            type="link"
            size="small"
            icon={<EditOutlined />}
            permission="marketing:coupon:edit"
            onClick={() => handleEdit(record)}
          >
            编辑
          </PermissionButton>
          <PermissionButton
            type="link"
            size="small"
            icon={<GiftOutlined />}
            permission="marketing:coupon:issue"
            onClick={() => handleOpenIssue(record)}
            disabled={record.status !== CouponStatusEnum.RELEASING && record.status !== CouponStatusEnum.APPROVED}
          >
            发放
          </PermissionButton>
          <Button
            type="link"
            size="small"
            icon={<EyeOutlined />}
            onClick={() => handleViewDetail(record)}
          >
            详情
          </Button>
          <PermissionButton
            type="link"
            size="small"
            danger
            icon={<DeleteOutlined />}
            permission="marketing:coupon:delete"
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
        { label: '优惠券编号', value: detailData.couponNo },
        { label: '优惠券名称', value: detailData.couponName },
        {
          label: '优惠券类型',
          value: couponTypeOptions.find(o => o.value === detailData.couponType)?.label || detailData.couponType,
        },
        {
          label: '状态',
          value: <StatusTag status={detailData.status} statusMap={statusMap} />,
        },
        {
          label: '优惠值',
          value: formatDiscountValue(detailData),
        },
        {
          label: '最低订单金额',
          value: `¥${detailData.minOrderAmount || 0}`,
        },
        {
          label: '最大优惠金额',
          value: detailData.maxDiscountAmount ? `¥${detailData.maxDiscountAmount}` : '-',
        },
        {
          label: '有效期',
          value: detailData.validStartDate && detailData.validEndDate
            ? `${dayjs(detailData.validStartDate).format('YYYY-MM-DD')} ~ ${dayjs(detailData.validEndDate).format('YYYY-MM-DD')}`
            : detailData.validDays
              ? `领取后${detailData.validDays}天有效`
              : '-',
        },
        {
          label: '发放时间',
          value: detailData.issueStartTime && detailData.issueEndTime
            ? `${dayjs(detailData.issueStartTime).format('YYYY-MM-DD HH:mm')} ~ ${dayjs(detailData.issueEndTime).format('YYYY-MM-DD HH:mm')}`
            : '-',
        },
        { label: '发行总量', value: detailData.totalQuantity || '不限' },
        { label: '已发放数量', value: detailData.issuedQuantity || 0 },
        { label: '已使用数量', value: detailData.usedQuantity || 0 },
        { label: '每人限领', value: detailData.perLimit || '不限' },
        { label: '适用范围', value: detailData.applyScope || '全部' },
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
            permission="marketing:coupon:create"
            onClick={() => openCreate('新增优惠券')}
          >
            新增优惠券
          </PermissionButton>
        }
        scroll={{ x: 1300 }}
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
        width={720}
      >
        <Form.Item
          name="couponName"
          label="优惠券名称"
          rules={[{ required: true, message: '请输入优惠券名称' }]}
        >
          <Input placeholder="请输入优惠券名称" maxLength={100} />
        </Form.Item>
        <Form.Item
          name="couponType"
          label="优惠券类型"
          rules={[{ required: true, message: '请选择优惠券类型' }]}
        >
          <Select
            placeholder="请选择优惠券类型"
            options={couponTypeOptions}
            disabled={formMode === 'edit'}
          />
        </Form.Item>
        <Form.Item
          name="discountValue"
          label="优惠值"
          rules={[{ required: true, message: '请输入优惠值' }]}
          extra="满减券/现金券填写金额，折扣券填写折扣率（如8.5折填8.5）"
        >
          <InputNumber
            style={{ width: '100%' }}
            placeholder="请输入优惠值"
            min={0}
            precision={2}
          />
        </Form.Item>
        <Form.Item
          name="minOrderAmount"
          label="使用门槛金额"
        >
          <InputNumber
            style={{ width: '100%' }}
            placeholder="请输入最低订单金额"
            min={0}
            precision={2}
            prefix="¥"
          />
        </Form.Item>
        <Form.Item
          name="maxDiscountAmount"
          label="最大优惠金额"
          extra="折扣券专用，限制最高优惠金额"
        >
          <InputNumber
            style={{ width: '100%' }}
            placeholder="请输入最大优惠金额"
            min={0}
            precision={2}
            prefix="¥"
          />
        </Form.Item>
        <Form.Item
          name="validType"
          label="有效期类型"
          initialValue="FIXED"
        >
          <Radio.Group>
            <Radio value="FIXED">固定日期</Radio>
            <Radio value="RELATIVE">领取后N天</Radio>
          </Radio.Group>
        </Form.Item>
        <Form.Item
          noStyle
          shouldUpdate={(prev, curr) => prev.validType !== curr.validType}
        >
          {({ getFieldValue }) => {
            const validType = getFieldValue('validType');
            return validType === 'FIXED' ? (
              <Form.Item
                name="validDateRange"
                label="有效期范围"
                rules={[{ required: true, message: '请选择有效期范围' }]}
              >
                <RangePicker style={{ width: '100%' }} />
              </Form.Item>
            ) : (
              <Form.Item
                name="validDays"
                label="有效天数"
                rules={[{ required: true, message: '请输入有效天数' }]}
              >
                <InputNumber
                  style={{ width: '100%' }}
                  placeholder="请输入领取后有效天数"
                  min={1}
                  addonAfter="天"
                />
              </Form.Item>
            );
          }}
        </Form.Item>
        <Form.Item
          name="issueDateRange"
          label="发放时间范围"
        >
          <RangePicker
            showTime
            format="YYYY-MM-DD HH:mm:ss"
            style={{ width: '100%' }}
          />
        </Form.Item>
        <Form.Item
          name="totalQuantity"
          label="发放总量"
          extra="留空表示不限"
        >
          <InputNumber
            style={{ width: '100%' }}
            placeholder="请输入发放总量"
            min={1}
          />
        </Form.Item>
        <Form.Item
          name="perLimit"
          label="每人限领"
          extra="留空表示不限"
        >
          <InputNumber
            style={{ width: '100%' }}
            placeholder="请输入每人限领数量"
            min={1}
          />
        </Form.Item>
        <Form.Item
          name="applyScope"
          label="适用范围"
        >
          <Select
            placeholder="请选择适用范围"
            options={[
              { label: '全部商品', value: 'ALL' },
              { label: '指定商品', value: 'SPECIFIC' },
              { label: '指定分类', value: 'CATEGORY' },
            ]}
          />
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
        title="优惠券详情"
        items={detailItems}
        onClose={() => {
          setDetailOpen(false);
          setDetailData(null);
        }}
        width={640}
      />

      {/* 发放弹窗 */}
      <FormModal
        open={issueModalOpen}
        title="发放优惠券"
        mode="create"
        onSubmit={handleSubmitIssue}
        onCancel={() => {
          setIssueModalOpen(false);
          issueForm.resetFields();
        }}
        width={560}
      >
        <Form form={issueForm} layout="vertical">
          <Form.Item
            label="优惠券"
          >
            <Input disabled value={currentCoupon?.couponName} />
          </Form.Item>
          <Form.Item
            name="targetType"
            label="发放对象类型"
            rules={[{ required: true, message: '请选择发放对象类型' }]}
            initialValue="SPECIFIC"
          >
            <Radio.Group>
              <Radio value="SPECIFIC">指定客户</Radio>
              <Radio value="ALL">全部客户</Radio>
              <Radio value="LEVEL">指定等级客户</Radio>
            </Radio.Group>
          </Form.Item>
          <Form.Item
            noStyle
            shouldUpdate={(prev, curr) => prev.targetType !== curr.targetType}
          >
            {({ getFieldValue }) => {
              const targetType = getFieldValue('targetType');
              return targetType === 'SPECIFIC' ? (
                <Form.Item
                  name="targetIds"
                  label="客户ID列表"
                  rules={[{ required: true, message: '请输入客户ID' }]}
                  extra="多个客户ID用逗号分隔"
                >
                  <TextArea rows={3} placeholder="请输入客户ID，多个用逗号分隔" />
                </Form.Item>
              ) : targetType === 'LEVEL' ? (
                <Form.Item
                  name="targetIds"
                  label="客户等级"
                  rules={[{ required: true, message: '请选择客户等级' }]}
                >
                  <Select
                    mode="multiple"
                    placeholder="请选择客户等级"
                    options={[
                      { label: '普通会员', value: 'NORMAL' },
                      { label: '银卡会员', value: 'SILVER' },
                      { label: '金卡会员', value: 'GOLD' },
                      { label: '钻石会员', value: 'DIAMOND' },
                    ]}
                  />
                </Form.Item>
              ) : null;
            }}
          </Form.Item>
          <Form.Item
            name="quantity"
            label="发放数量"
            rules={[{ required: true, message: '请输入发放数量' }]}
            initialValue={1}
          >
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入每人发放数量"
              min={1}
              max={currentCoupon?.perLimit || 999}
            />
          </Form.Item>
        </Form>
      </FormModal>
    </div>
  );
};

export default CouponList;
