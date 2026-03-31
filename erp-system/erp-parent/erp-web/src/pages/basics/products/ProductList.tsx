/**
 * 商品管理页面
 * 左侧分类树 + 右侧商品列表
 */
import React, { useState, useEffect, useCallback } from 'react';
import { Row, Col, Card, Tree, Button, Space, Modal, message, TreeSelect, Input, InputNumber, Select, Form } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SettingOutlined, CheckOutlined, StopOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import dayjs from 'dayjs';

import { SearchForm, DataTable, FormModal, StatusTag, PermissionButton } from '@/components/common';
import { useTable, useForm } from '@/composables';
import {
  pageProducts,
  createProduct,
  updateProduct,
  deleteProduct,
  updateProductStatus,
  getCategoryTree,
} from '@/api/basics/productApi';
import type { Product, ProductQuery, ProductCategory, CreateProductParams, UpdateProductParams } from '@/types/basics';
import { defaultStatusMaps } from '@/components/common/StatusTag';

// 商品状态映射
const productStatusMap = defaultStatusMaps.enabled;

// 仓库类型选项
const warehouseTypeOptions = [
  { label: '常温仓', value: 1 },
  { label: '冷藏仓', value: 2 },
  { label: '冷冻仓', value: 3 },
];

const ProductList: React.FC = () => {
  const navigate = useNavigate();
  const [form] = Form.useForm();

  // 分类树数据
  const [categoryTree, setCategoryTree] = useState<ProductCategory[]>([]);
  const [selectedCategoryId, setSelectedCategoryId] = useState<string | null>(null);

  // 加载分类树
  const loadCategoryTree = useCallback(async () => {
    try {
      const tree = await getCategoryTree();
      setCategoryTree(tree);
    } catch (error) {
      console.error('加载分类树失败:', error);
    }
  }, []);

  useEffect(() => {
    loadCategoryTree();
  }, [loadCategoryTree]);

  // 表格数据
  const {
    dataSource,
    loading,
    pagination,
    searchParams,
    search,
    reset,
    refresh,
  } = useTable<Product, ProductQuery>({
    fetchApi: pageProducts,
    defaultParams: { size: 10 },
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
    createTitle: '新增商品',
    editTitle: '编辑商品',
    onSubmitCreate: async (values) => {
      const params: CreateProductParams = {
        productCode: values.productCode,
        productName: values.productName,
        categoryId: values.categoryId,
        brand: values.brand,
        baseUnit: values.baseUnit,
        defaultPrice: values.defaultPrice,
        costPrice: values.costPrice,
        description: values.description,
      };
      await createProduct(params);
      message.success('创建成功');
    },
    onSubmitEdit: async (id, values) => {
      const params: UpdateProductParams = {
        id,
        productName: values.productName,
        categoryId: values.categoryId,
        brand: values.brand,
        baseUnit: values.baseUnit,
        defaultPrice: values.defaultPrice,
        costPrice: values.costPrice,
        description: values.description,
        version: values.version,
      };
      await updateProduct(id, params);
      message.success('更新成功');
    },
    onSuccess: refresh,
  });

  // 搜索字段配置
  const searchFields = [
    { name: 'productCode', label: '商品编码', type: 'input' as const },
    { name: 'productName', label: '商品名称', type: 'input' as const },
    { name: 'brand', label: '品牌', type: 'input' as const },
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
      title: '商品编码',
      dataIndex: 'productCode',
      width: 140,
      fixed: 'left' as const,
    },
    {
      title: '商品名称',
      dataIndex: 'productName',
      width: 200,
      ellipsis: true,
    },
    {
      title: '分类',
      dataIndex: 'categoryName',
      width: 120,
    },
    {
      title: '品牌',
      dataIndex: 'brand',
      width: 100,
    },
    {
      title: '基本单位',
      dataIndex: 'baseUnit',
      width: 80,
    },
    {
      title: '默认价格',
      dataIndex: 'defaultPrice',
      width: 100,
      align: 'right' as const,
      render: (val: number) => val?.toFixed(2),
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (status: number) => (
        <StatusTag status={status} statusMap={productStatusMap} />
      ),
    },
    {
      title: '操作',
      key: 'action',
      width: 200,
      fixed: 'right' as const,
      render: (_: unknown, record: Product) => (
        <Space size="small">
          <PermissionButton
            permission="basics:product:edit"
            type="link"
            size="small"
            icon={<EditOutlined />}
            onClick={() => openEdit(record.id, record)}
          >
            编辑
          </PermissionButton>
          <PermissionButton
            permission="basics:sku:view"
            type="link"
            size="small"
            icon={<SettingOutlined />}
            onClick={() => navigate(`/basics/products/${record.id}/skus`)}
          >
            管理SKU
          </PermissionButton>
          {record.status === 1 ? (
            <PermissionButton
              permission="basics:product:edit"
              type="link"
              size="small"
              danger
              icon={<StopOutlined />}
              onClick={() => handleStatusChange(record, 0)}
            >
              禁用
            </PermissionButton>
          ) : (
            <PermissionButton
              permission="basics:product:edit"
              type="link"
              size="small"
              icon={<CheckOutlined />}
              onClick={() => handleStatusChange(record, 1)}
            >
              启用
            </PermissionButton>
          )}
          <PermissionButton
            permission="basics:product:delete"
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

  // 处理分类树选择
  const handleCategorySelect = (selectedKeys: React.Key[]) => {
    const categoryId = selectedKeys[0] as string;
    setSelectedCategoryId(categoryId);
    search({ categoryId });
  };

  // 处理搜索
  const handleSearch = (values: Record<string, any>) => {
    search({ ...values, categoryId: selectedCategoryId || undefined });
  };

  // 处理重置
  const handleReset = () => {
    setSelectedCategoryId(null);
    reset();
  };

  // 处理状态变更
  const handleStatusChange = (record: Product, status: number) => {
    Modal.confirm({
      title: status === 1 ? '确认启用' : '确认禁用',
      content: status === 1 ? `确定要启用商品"${record.productName}"吗？` : `确定要禁用商品"${record.productName}"吗？`,
      onOk: async () => {
        try {
          await updateProductStatus(record.id, status);
          message.success('操作成功');
          refresh();
        } catch (error) {
          message.error('操作失败');
        }
      },
    });
  };

  // 处理删除
  const handleDelete = (record: Product) => {
    Modal.confirm({
      title: '确认删除',
      content: `确定要删除商品"${record.productName}"吗？此操作不可恢复。`,
      okType: 'danger',
      onOk: async () => {
        try {
          await deleteProduct(record.id);
          message.success('删除成功');
          refresh();
        } catch (error) {
          message.error('删除失败');
        }
      },
    });
  };

  // 转换分类树为 Tree 组件格式
  const convertToTreeData = (categories: ProductCategory[]): any[] => {
    return categories.map((cat) => ({
      key: cat.id,
      title: cat.categoryName,
      children: cat.children ? convertToTreeData(cat.children as ProductCategory[]) : undefined,
    }));
  };

  // 转换分类树为 TreeSelect 组件格式
  const convertToTreeSelectData = (categories: ProductCategory[]): any[] => {
    return categories.map((cat) => ({
      value: cat.id,
      title: cat.categoryName,
      children: cat.children ? convertToTreeSelectData(cat.children as ProductCategory[]) : undefined,
    }));
  };

  return (
    <Row gutter={16} style={{ height: '100%' }}>
      {/* 左侧分类树 */}
      <Col span={5}>
        <Card
          title="商品分类"
          size="small"
          style={{ height: '100%', overflow: 'auto' }}
        >
          <Tree
            showLine
            defaultExpandAll
            selectedKeys={selectedCategoryId ? [selectedCategoryId] : []}
            treeData={convertToTreeData(categoryTree)}
            onSelect={handleCategorySelect}
          />
        </Card>
      </Col>

      {/* 右侧商品列表 */}
      <Col span={19}>
        {/* 搜索表单 */}
        <div style={{ marginBottom: 16 }}>
          <SearchForm
            fields={searchFields}
            onSearch={handleSearch}
            onReset={handleReset}
            loading={loading}
          />
        </div>

        <DataTable
          columns={columns}
          dataSource={dataSource}
          loading={loading}
          pagination={pagination}
          scroll={{ x: 1200 }}
          toolbar={
            <Space>
              <PermissionButton
                permission="basics:product:create"
                type="primary"
                icon={<PlusOutlined />}
                onClick={() => openCreate()}
              >
                新增商品
              </PermissionButton>
            </Space>
          }
          style={{ marginBottom: 0 }}
        />
      </Col>

      {/* 新增/编辑表单弹窗 */}
      <FormModal
        open={formOpen}
        title={formTitle}
        mode={formMode}
        initialValues={initialValues}
        onSubmit={handleSubmit}
        onCancel={closeForm}
        loading={formLoading}
        width={720}
        form={form}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="productCode"
              label="商品编码"
              rules={[{ required: true, message: '请输入商品编码' }]}
            >
              <Input placeholder="请输入商品编码" disabled={formMode === 'edit'} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="productName"
              label="商品名称"
              rules={[{ required: true, message: '请输入商品名称' }]}
            >
              <Input placeholder="请输入商品名称" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="categoryId" label="商品分类">
              <TreeSelect
                placeholder="请选择商品分类"
                treeData={convertToTreeSelectData(categoryTree)}
                treeDefaultExpandAll
                allowClear
              />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="brand" label="品牌">
              <Input placeholder="请输入品牌" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={8}>
            <Form.Item
              name="baseUnit"
              label="基本单位"
              rules={[{ required: true, message: '请输入基本单位' }]}
            >
              <Input placeholder="如：件、箱、瓶" />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item
              name="defaultPrice"
              label="默认价格"
              rules={[{ required: true, message: '请输入默认价格' }]}
            >
              <InputNumber
                placeholder="请输入默认价格"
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
        <Form.Item name="description" label="商品描述">
          <Input.TextArea rows={3} placeholder="请输入商品描述" />
        </Form.Item>
        <Form.Item name="version" hidden>
          <Input />
        </Form.Item>
      </FormModal>
    </Row>
  );
};

export default ProductList;
