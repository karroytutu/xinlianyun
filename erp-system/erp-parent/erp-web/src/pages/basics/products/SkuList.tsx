/**
 * SKU管理页面
 * 管理商品的SKU规格信息
 */
import React, { useEffect, useState, useCallback } from 'react';
import { Card, Button, Space, Modal, message, Descriptions, Form, Input, InputNumber, Select, Row, Col } from 'antd';
import { ArrowLeftOutlined, PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import { useNavigate, useParams } from 'react-router-dom';

import { SearchForm, DataTable, FormModal, StatusTag, PermissionButton } from '@/components/common';
import { useTable, useForm } from '@/composables';
import { pageSkus, createSku, updateSku, deleteSku, getProduct } from '@/api/basics/productApi';
import type { Sku, SkuQuery, CreateSkuParams, UpdateSkuParams, Product } from '@/types/basics';
import { defaultStatusMaps } from '@/components/common/StatusTag';

// SKU状态映射
const skuStatusMap = defaultStatusMaps.enabled;

const SkuList: React.FC = () => {
  const navigate = useNavigate();
  const { productId } = useParams<{ productId: string }>();
  const [form] = Form.useForm();

  // 商品信息
  const [productInfo, setProductInfo] = useState<Product | null>(null);

  // 加载商品信息
  const loadProductInfo = useCallback(async () => {
    if (!productId) return;
    try {
      const product = await getProduct(productId);
      setProductInfo(product);
    } catch (error) {
      console.error('加载商品信息失败:', error);
      message.error('加载商品信息失败');
    }
  }, [productId]);

  useEffect(() => {
    loadProductInfo();
  }, [loadProductInfo]);

  // 表格数据
  const {
    dataSource,
    loading,
    pagination,
    search,
    reset,
    refresh,
  } = useTable<Sku, SkuQuery>({
    fetchApi: (params) => pageSkus(productId!, params),
    defaultParams: { size: 10 },
    immediate: !!productId,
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
    createTitle: '新增SKU',
    editTitle: '编辑SKU',
    onSubmitCreate: async (values) => {
      const params: CreateSkuParams = {
        skuCode: values.skuCode,
        skuName: values.skuName,
        productId: productId!,
        spec: values.spec,
        barcode: values.barcode,
        unit: values.unit,
        salePrice: values.salePrice,
        costPrice: values.costPrice,
        isDefault: values.isDefault || 0,
        remark: values.remark,
      };
      await createSku(params);
      message.success('创建成功');
    },
    onSubmitEdit: async (id, values) => {
      const params: UpdateSkuParams = {
        id,
        skuName: values.skuName,
        spec: values.spec,
        barcode: values.barcode,
        unit: values.unit,
        salePrice: values.salePrice,
        costPrice: values.costPrice,
        isDefault: values.isDefault,
        status: values.status,
        remark: values.remark,
        version: values.version,
      };
      await updateSku(id, params);
      message.success('更新成功');
    },
    onSuccess: refresh,
  });

  // 搜索字段配置
  const searchFields = [
    { name: 'skuCode', label: 'SKU编码', type: 'input' as const },
    { name: 'skuName', label: 'SKU名称', type: 'input' as const },
    {
      name: 'status',
      label: '状态',
      type: 'select' as const,
      options: [
        { label: '启用', value: 1 },
        { label: '禁用', value: 0 },
      ],
    },
  ];

  // 表格列配置
  const columns = [
    {
      title: 'SKU编码',
      dataIndex: 'skuCode',
      width: 140,
      fixed: 'left' as const,
    },
    {
      title: 'SKU名称',
      dataIndex: 'skuName',
      width: 180,
      ellipsis: true,
    },
    {
      title: '规格',
      dataIndex: 'spec',
      width: 120,
      ellipsis: true,
    },
    {
      title: '条码',
      dataIndex: 'barcode',
      width: 140,
    },
    {
      title: '单位',
      dataIndex: 'unit',
      width: 60,
    },
    {
      title: '销售价',
      dataIndex: 'salePrice',
      width: 100,
      align: 'right' as const,
      render: (val: number) => val?.toFixed(2),
    },
    {
      title: '成本价',
      dataIndex: 'costPrice',
      width: 100,
      align: 'right' as const,
      render: (val: number) => val ? val.toFixed(2) : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (status: number) => (
        <StatusTag status={status} statusMap={skuStatusMap} />
      ),
    },
    {
      title: '操作',
      key: 'action',
      width: 150,
      fixed: 'right' as const,
      render: (_: unknown, record: Sku) => (
        <Space size="small">
          <PermissionButton
            permission="basics:sku:edit"
            type="link"
            size="small"
            icon={<EditOutlined />}
            onClick={() => openEdit(record.id, record)}
          >
            编辑
          </PermissionButton>
          <PermissionButton
            permission="basics:sku:delete"
            type="link"
            size="small"
            danger
            icon={<DeleteOutlined />}
            onClick={() => handleDelete(record)}
          >
            删除
          </PermissionButton>
        </Space>
      ),
    },
  ];

  // 处理删除
  const handleDelete = (record: Sku) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除SKU"${record.skuName}"吗？此操作不可恢复。`,
      okType: 'danger',
      onOk: async () => {
        try {
          await deleteSku(record.id);
          message.success('删除成功');
          refresh();
        } catch (error) {
          message.error('删除失败');
        }
      },
    });
  };

  // 返回商品列表
  const handleBack = () => {
    navigate('/basics/products');
  };

  return (
    <div>
      {/* 商品信息头部 */}
      <Card size="small" style={{ marginBottom: 16 }}>
        <Space style={{ width: '100%', justifyContent: 'space-between' }}>
          <Space>
            <Button icon={<ArrowLeftOutlined />} onClick={handleBack}>
              返回商品列表
            </Button>
            <span style={{ marginLeft: 16, fontWeight: 500 }}>
              商品：{productInfo?.productName || '-'}
            </span>
            <span style={{ color: '#999' }}>
              编码：{productInfo?.productCode || '-'}
            </span>
          </Space>
          <Space>
            {productInfo && (
              <>
                <span style={{ color: '#666' }}>基本单位：{productInfo.baseUnit}</span>
                <span style={{ color: '#666' }}>
                  默认价格：¥{productInfo.defaultPrice?.toFixed(2)}
                </span>
              </>
            )}
          </Space>
        </Space>
      </Card>

      {/* 搜索表单 */}
      <div style={{ marginBottom: 16 }}>
        <SearchForm
          fields={searchFields}
          onSearch={search}
          onReset={reset}
          loading={loading}
        />
      </div>

      {/* SKU列表 */}
      <DataTable
        columns={columns}
        dataSource={dataSource}
        loading={loading}
        pagination={pagination}
        scroll={{ x: 1100 }}
        toolbar={
          <PermissionButton
            permission="basics:sku:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => openCreate()}
          >
            新增SKU
          </PermissionButton>
        }
        style={{ marginBottom: 0 }}
      />

      {/* 新增/编辑表单弹窗 */}
      <FormModal
        open={formOpen}
        title={formTitle}
        mode={formMode}
        initialValues={initialValues}
        onSubmit={handleSubmit}
        onCancel={closeForm}
        loading={formLoading}
        width={640}
        form={form}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="skuCode"
              label="SKU编码"
              rules={[{ required: true, message: '请输入SKU编码' }]}
            >
              <Input placeholder="请输入SKU编码" disabled={formMode === 'edit'} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="skuName"
              label="SKU名称"
              rules={[{ required: true, message: '请输入SKU名称' }]}
            >
              <Input placeholder="请输入SKU名称" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="spec" label="规格描述">
              <Input placeholder="如：500ml、1kg" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="barcode" label="条形码">
              <Input placeholder="请输入条形码" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={8}>
            <Form.Item
              name="unit"
              label="单位"
              rules={[{ required: true, message: '请输入单位' }]}
            >
              <Input placeholder="如：件、箱" />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item
              name="salePrice"
              label="销售价"
              rules={[{ required: true, message: '请输入销售价' }]}
            >
              <InputNumber
                placeholder="请输入销售价"
                min={0}
                precision={2}
                style={{ width: '100%' }}
              />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="costPrice" label="成本价">
              <InputNumber
                placeholder="请输入成本价"
                min={0}
                precision={2}
                style={{ width: '100%' }}
              />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="isDefault" label="是否默认SKU">
              <Select
                placeholder="请选择"
                options={[
                  { label: '是', value: 1 },
                  { label: '否', value: 0 },
                ]}
              />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="status" label="状态">
              <Select
                placeholder="请选择状态"
                options={[
                  { label: '启用', value: 1 },
                  { label: '禁用', value: 0 },
                ]}
              />
            </Form.Item>
          </Col>
        </Row>
        <Form.Item name="remark" label="备注">
          <Input.TextArea rows={2} placeholder="请输入备注" />
        </Form.Item>
        <Form.Item name="version" hidden>
          <Input />
        </Form.Item>
      </FormModal>
    </div>
  );
};

export default SkuList;
