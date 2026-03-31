import React, { useState, useCallback, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Card,
  Form,
  Select,
  Input,
  Button,
  Space,
  Table,
  InputNumber,
  Typography,
  Divider,
  message,
  Row,
  Col,
} from 'antd';
import { PlusOutlined, DeleteOutlined, SaveOutlined, SendOutlined } from '@ant-design/icons';
import { PermissionButton } from '@/components/common';
import type { CreateSalesOrderParams } from '@/types/order';
import { createSalesOrder } from '@/api/order/salesOrderApi';

const { Text, Title } = Typography;
const { TextArea } = Input;

// 订单明细项类型
interface OrderItem {
  key: string;
  skuId: string;
  skuCode: string;
  skuName: string;
  unit: string;
  quantity: number;
  unitPrice: number;
  discountAmount: number;
  amount: number;
}

/**
 * 销售订单创建页面
 */
const SalesOrderCreate: React.FC = () => {
  const navigate = useNavigate();
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [items, setItems] = useState<OrderItem[]>([]);
  const [customerOptions] = useState<{ label: string; value: string }[]>([]);
  const [warehouseOptions] = useState<{ label: string; value: string }[]>([]);
  const [skuOptions] = useState<{ label: string; value: string; skuCode: string; unit: string; price: number }[]>([]);

  // 生成唯一key
  const generateKey = () => `item_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`;

  // 计算合计
  const summary = useMemo(() => {
    const totalAmount = items.reduce((sum, item) => sum + item.amount, 0);
    const discountAmount = items.reduce((sum, item) => sum + (item.discountAmount || 0), 0);
    const orderAmount = totalAmount - discountAmount;
    return { totalAmount, discountAmount, orderAmount };
  }, [items]);

  // 添加明细行
  const handleAddItem = useCallback(() => {
    setItems([
      ...items,
      {
        key: generateKey(),
        skuId: '',
        skuCode: '',
        skuName: '',
        unit: '',
        quantity: 1,
        unitPrice: 0,
        discountAmount: 0,
        amount: 0,
      },
    ]);
  }, [items]);

  // 删除明细行
  const handleRemoveItem = useCallback((key: string) => {
    setItems(items.filter((item) => item.key !== key));
  }, [items]);

  // 更新明细行
  const handleUpdateItem = useCallback((key: string, field: string, value: any) => {
    setItems(items.map((item) => {
      if (item.key !== key) return item;

      const updated = { ...item, [field]: value };

      // 如果选择SKU，更新相关信息
      if (field === 'skuId' && value) {
        const selectedSku = skuOptions.find((s) => s.value === value);
        if (selectedSku) {
          updated.skuCode = selectedSku.skuCode;
          updated.skuName = selectedSku.label;
          updated.unit = selectedSku.unit;
          updated.unitPrice = selectedSku.price;
        }
      }

      // 计算行金额
      const qty = field === 'quantity' ? value : updated.quantity;
      const price = field === 'unitPrice' ? value : updated.unitPrice;
      const discount = field === 'discountAmount' ? value : updated.discountAmount;
      updated.amount = qty * price - (discount || 0);

      return updated;
    }));
  }, [items, skuOptions]);

  // 提交订单
  const handleSubmit = useCallback(async (submitType: 'draft' | 'submit') => {
    try {
      const values = await form.validateFields();

      // 验证明细
      if (items.length === 0) {
        message.error('请添加订单明细');
        return;
      }

      const invalidItems = items.filter((item) => !item.skuId || item.quantity <= 0);
      if (invalidItems.length > 0) {
        message.error('请完善订单明细信息');
        return;
      }

      setLoading(true);

      const params: CreateSalesOrderParams = {
        customerId: values.customerId,
        warehouseId: values.warehouseId,
        deliveryAddress: values.deliveryAddress,
        receiverName: values.receiverName,
        receiverPhone: values.receiverPhone,
        remark: values.remark,
        items: items.map((item) => ({
          skuId: item.skuId,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
          remark: '',
        })),
      };

      await createSalesOrder(params);
      message.success(submitType === 'draft' ? '订单已保存为草稿' : '订单已提交');
      navigate('/order/sales');
    } catch (error) {
      console.error('提交订单失败:', error);
    } finally {
      setLoading(false);
    }
  }, [form, items, navigate]);

  // 明细表格列定义
  const itemColumns = [
    {
      title: '商品SKU',
      dataIndex: 'skuId',
      width: 250,
      render: (value: string, record: OrderItem) => (
        <Select
          showSearch
          value={value || undefined}
          placeholder="请选择商品SKU"
          style={{ width: '100%' }}
          options={skuOptions}
          filterOption={(input, option) =>
            (option?.label ?? '').toLowerCase().includes(input.toLowerCase()) ||
            (option?.skuCode ?? '').toLowerCase().includes(input.toLowerCase())
          }
          onChange={(val) => handleUpdateItem(record.key, 'skuId', val)}
        />
      ),
    },
    {
      title: 'SKU编码',
      dataIndex: 'skuCode',
      width: 120,
    },
    {
      title: '单位',
      dataIndex: 'unit',
      width: 60,
    },
    {
      title: '数量',
      dataIndex: 'quantity',
      width: 100,
      render: (value: number, record: OrderItem) => (
        <InputNumber
          min={1}
          value={value}
          onChange={(val) => handleUpdateItem(record.key, 'quantity', val || 1)}
          style={{ width: '100%' }}
        />
      ),
    },
    {
      title: '单价',
      dataIndex: 'unitPrice',
      width: 120,
      render: (value: number, record: OrderItem) => (
        <InputNumber
          min={0}
          precision={2}
          value={value}
          onChange={(val) => handleUpdateItem(record.key, 'unitPrice', val || 0)}
          style={{ width: '100%' }}
          formatter={(v) => `¥${v}`}
          parser={(v) => v?.replace(/¥\s?|(,*)/g, '') as any}
        />
      ),
    },
    {
      title: '优惠金额',
      dataIndex: 'discountAmount',
      width: 120,
      render: (value: number, record: OrderItem) => (
        <InputNumber
          min={0}
          precision={2}
          value={value}
          onChange={(val) => handleUpdateItem(record.key, 'discountAmount', val || 0)}
          style={{ width: '100%' }}
          formatter={(v) => `¥${v}`}
          parser={(v) => v?.replace(/¥\s?|(,*)/g, '') as any}
        />
      ),
    },
    {
      title: '行金额',
      dataIndex: 'amount',
      width: 120,
      align: 'right' as const,
      render: (value: number) => <Text strong>¥{value.toFixed(2)}</Text>,
    },
    {
      title: '操作',
      key: 'action',
      width: 60,
      render: (_: unknown, record: OrderItem) => (
        <Button
          type="text"
          danger
          icon={<DeleteOutlined />}
          onClick={() => handleRemoveItem(record.key)}
        />
      ),
    },
  ];

  return (
    <div>
      <Card title="创建销售订单">
        <Form form={form} layout="vertical">
          {/* 订单头信息 */}
          <Row gutter={24}>
            <Col span={8}>
              <Form.Item
                name="customerId"
                label="客户"
                rules={[{ required: true, message: '请选择客户' }]}
              >
                <Select
                  showSearch
                  placeholder="请选择客户"
                  filterOption={false}
                  options={customerOptions}
                  loading={false}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="warehouseId" label="仓库">
                <Select
                  placeholder="请选择仓库"
                  options={warehouseOptions}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="receiverName" label="收货人">
                <Input placeholder="请输入收货人姓名" maxLength={50} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={24}>
            <Col span={8}>
              <Form.Item name="receiverPhone" label="收货电话">
                <Input placeholder="请输入收货人电话" maxLength={20} />
              </Form.Item>
            </Col>
            <Col span={16}>
              <Form.Item name="deliveryAddress" label="配送地址">
                <Input placeholder="请输入配送地址" maxLength={200} />
              </Form.Item>
            </Col>
          </Row>
        </Form>

        <Divider />

        {/* 订单明细 */}
        <div style={{ marginBottom: 16, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <Title level={5} style={{ margin: 0 }}>订单明细</Title>
          <Button type="dashed" icon={<PlusOutlined />} onClick={handleAddItem}>
            添加商品
          </Button>
        </div>

        <Table
          columns={itemColumns}
          dataSource={items}
          rowKey="key"
          pagination={false}
          scroll={{ x: 1000 }}
          locale={{ emptyText: '暂无商品，请点击"添加商品"按钮添加' }}
          summary={() =>
            items.length > 0 ? (
              <Table.Summary fixed>
                <Table.Summary.Row>
                  <Table.Summary.Cell index={0} colSpan={5} align="right">
                    <Text strong>合计：</Text>
                  </Table.Summary.Cell>
                  <Table.Summary.Cell index={1} align="right">
                    <Text type="danger" strong>
                      ¥{summary.discountAmount.toFixed(2)}
                    </Text>
                  </Table.Summary.Cell>
                  <Table.Summary.Cell index={2} align="right">
                    <Text type="danger" strong style={{ fontSize: 16 }}>
                      ¥{summary.totalAmount.toFixed(2)}
                    </Text>
                  </Table.Summary.Cell>
                  <Table.Summary.Cell index={3} />
                </Table.Summary.Row>
              </Table.Summary>
            ) : null
          }
        />

        {/* 合计信息 */}
        <Divider />
        <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: 24 }}>
          <Space size="large">
            <div>
              <Text type="secondary">商品总金额：</Text>
              <Text strong style={{ fontSize: 16 }}>¥{summary.totalAmount.toFixed(2)}</Text>
            </div>
            <div>
              <Text type="secondary">优惠总额：</Text>
              <Text type="danger" strong style={{ fontSize: 16 }}>
                -¥{summary.discountAmount.toFixed(2)}
              </Text>
            </div>
            <div>
              <Text type="secondary">应付金额：</Text>
              <Text type="danger" strong style={{ fontSize: 20 }}>
                ¥{summary.orderAmount.toFixed(2)}
              </Text>
            </div>
          </Space>
        </div>

        {/* 备注 */}
        <Form.Item label="备注">
          <TextArea
            placeholder="请输入备注信息"
            rows={3}
            maxLength={500}
            onChange={(e) => form.setFieldValue('remark', e.target.value)}
          />
        </Form.Item>

        {/* 操作按钮 */}
        <Divider />
        <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
          <Space>
            <Button onClick={() => navigate('/order/sales')}>取消</Button>
            <PermissionButton
              permission="order:sales:create"
              icon={<SaveOutlined />}
              loading={loading}
              onClick={() => handleSubmit('draft')}
            >
              保存草稿
            </PermissionButton>
            <PermissionButton
              permission="order:sales:create"
              type="primary"
              icon={<SendOutlined />}
              loading={loading}
              onClick={() => handleSubmit('submit')}
            >
              提交审核
            </PermissionButton>
          </Space>
        </div>
      </Card>
    </div>
  );
};

export default SalesOrderCreate;
