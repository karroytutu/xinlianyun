/**
 * 库存报表页面
 * 功能：库存统计卡片、库存明细表格、低库存预警列表
 */
import React, { useState, useCallback } from 'react';
import { Card, Row, Col, Statistic, Button, Space, Table, Tag, Tabs, Alert, message } from 'antd';
import { DownloadOutlined, ReloadOutlined, WarningOutlined, InboxOutlined, DollarOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import {
  SearchForm,
  DataTable,
  PermissionButton,
} from '@/components/common';
import { useTable } from '@/composables';
import { getInventoryReport } from '@/api/report/reportApi';
import { listAllWarehouses } from '@/api/basics/warehouseApi';
import type { InventoryReport, InventoryReportParams, InventoryReportItem } from '@/types/report';
import type { Warehouse } from '@/types/basics';

const { TabPane } = Tabs;

// 预警级别颜色
const alertLevelColors: Record<string, string> = {
  warning: 'orange',
  critical: 'red',
};

const InventoryReportPage: React.FC = () => {
  const [warehouses, setWarehouses] = useState<Warehouse[]>([]);
  const [reportData, setReportData] = useState<InventoryReport | null>(null);
  const [activeTab, setActiveTab] = useState('summary');

  // 加载仓库列表
  const loadWarehouses = useCallback(async () => {
    try {
      const data = await listAllWarehouses();
      setWarehouses(data);
    } catch (error) {
      console.error('加载仓库列表失败:', error);
    }
  }, []);

  // 组件挂载时加载仓库
  React.useEffect(() => {
    loadWarehouses();
  }, [loadWarehouses]);

  // 表格数据管理
  const {
    dataSource,
    loading,
    pagination,
    searchParams,
    search,
    reset,
    refresh,
  } = useTable<InventoryReportItem, InventoryReportParams>({
    fetchApi: async (params) => {
      const result = await getInventoryReport(params);
      setReportData(result);
      return {
        records: result.items || [],
        total: result.items?.length || 0,
        current: params.page || 1,
        size: params.size || 10,
        pages: Math.ceil((result.items?.length || 0) / (params.size || 10)),
      };
    },
    defaultParams: {
      page: 1,
      size: 10,
    },
  });

  // 搜索字段配置
  const searchFields = [
    {
      name: 'warehouseId',
      label: '仓库',
      type: 'select' as const,
      options: warehouses.map(w => ({ label: w.warehouseName, value: w.id })),
    },
    {
      name: 'categoryId',
      label: '商品分类',
      type: 'input' as const,
      placeholder: '请输入商品分类ID',
    },
    {
      name: 'dateRange',
      label: '日期范围',
      type: 'rangePicker' as const,
    },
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

  // 处理导出
  const handleExport = useCallback(() => {
    message.info('导出功能开发中...');
  }, []);

  // 统计摘要
  const summary = reportData?.summary || {
    totalSkus: 0,
    totalQuantity: 0,
    totalAmount: 0,
    alertCount: 0,
  };

  // 低库存预警数据
  const lowStockItems = dataSource.filter(item => item.alertType === 'low' || (item.currentQuantity || 0) < (item.safetyStock || 0));

  // 库存明细表格列
  const detailColumns = [
    { title: '商品名称', dataIndex: 'productName', width: 200 },
    { title: 'SKU编码', dataIndex: 'skuCode', width: 140 },
    { title: '仓库', dataIndex: 'warehouseName', width: 140 },
    { title: '分类', dataIndex: 'categoryName', width: 120 },
    {
      title: '当前库存',
      dataIndex: 'currentQuantity',
      width: 100,
      align: 'right' as const,
      render: (val: number) => (
        <span style={{ fontWeight: 500 }}>{val || 0}</span>
      ),
    },
    {
      title: '安全库存',
      dataIndex: 'safetyStock',
      width: 100,
      align: 'right' as const,
    },
    {
      title: '库存金额',
      dataIndex: 'inventoryAmount',
      width: 140,
      align: 'right' as const,
      render: (val: number) => `¥${val?.toFixed(2) || '0.00'}`,
    },
    {
      title: '周转天数',
      dataIndex: 'turnoverDays',
      width: 100,
      align: 'right' as const,
      render: (val: number) => val ? `${val.toFixed(1)}天` : '-',
    },
    {
      title: '库存状态',
      key: 'status',
      width: 100,
      render: (_: any, record: InventoryReportItem) => {
        const isLow = (record.currentQuantity || 0) < (record.safetyStock || 0);
        if (isLow) {
          return <Tag color="error">库存不足</Tag>;
        }
        if (record.turnoverDays && record.turnoverDays > 90) {
          return <Tag color="warning">周转慢</Tag>;
        }
        return <Tag color="success">正常</Tag>;
      },
    },
  ];

  // 预警列表表格列
  const alertColumns = [
    {
      title: '预警级别',
      dataIndex: 'alertLevel',
      width: 100,
      render: (level: string) => (
        <Tag color={alertLevelColors[level] || 'orange'}>
          {level === 'critical' ? '严重' : '警告'}
        </Tag>
      ),
    },
    { title: '商品名称', dataIndex: 'productName', width: 200 },
    { title: 'SKU编码', dataIndex: 'skuCode', width: 140 },
    { title: '仓库', dataIndex: 'warehouseName', width: 140 },
    {
      title: '当前库存',
      dataIndex: 'currentQuantity',
      width: 100,
      align: 'right' as const,
      render: (val: number) => (
        <span style={{ color: '#ff4d4f', fontWeight: 500 }}>{val || 0}</span>
      ),
    },
    {
      title: '安全库存',
      dataIndex: 'safetyStock',
      width: 100,
      align: 'right' as const,
    },
    {
      title: '缺货数量',
      dataIndex: 'shortageQuantity',
      width: 100,
      align: 'right' as const,
      render: (val: number) => (
        <span style={{ color: '#ff4d4f' }}>{val || 0}</span>
      ),
    },
    {
      title: '建议采购',
      dataIndex: 'suggestedPurchaseQty',
      width: 100,
      align: 'right' as const,
      render: (val: number) => (
        <span style={{ color: '#52c41a', fontWeight: 500 }}>{val || 0}</span>
      ),
    },
    {
      title: '日均销量',
      dataIndex: 'dailySalesAvg',
      width: 100,
      align: 'right' as const,
      render: (val: number) => val?.toFixed(2) || '-',
    },
  ];

  return (
    <div className="page-container">
      {/* 搜索表单 */}
      <SearchForm
        fields={searchFields}
        onSearch={handleSearch}
        onReset={reset}
        loading={loading}
      />

      {/* 统计卡片区 */}
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card>
            <Statistic
              title="SKU总数"
              value={summary.totalSkus}
              valueStyle={{ color: '#1890ff' }}
              suffix={<InboxOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="总库存量"
              value={summary.totalQuantity}
              valueStyle={{ color: '#52c41a' }}
              suffix={<InboxOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="库存总金额"
              value={summary.totalAmount}
              precision={2}
              prefix="¥"
              valueStyle={{ color: '#722ed1' }}
              suffix={<DollarOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="预警商品数"
              value={summary.alertCount || lowStockItems.length}
              valueStyle={{ color: summary.alertCount > 0 ? '#ff4d4f' : '#52c41a' }}
              suffix={<WarningOutlined />}
            />
          </Card>
        </Col>
      </Row>

      {/* 低库存预警提示 */}
      {(summary.alertCount > 0 || lowStockItems.length > 0) && (
        <Alert
          message="库存预警"
          description={`当前有 ${summary.alertCount || lowStockItems.length} 个商品库存低于安全库存，请及时补货。`}
          type="warning"
          showIcon
          style={{ marginBottom: 24 }}
        />
      )}

      {/* 标签页切换 */}
      <Tabs activeKey={activeTab} onChange={setActiveTab}>
        <TabPane tab="库存明细" key="summary">
          <DataTable
            columns={detailColumns}
            dataSource={dataSource}
            loading={loading}
            pagination={pagination}
            rowKey="skuId"
            toolbar={
              <Space>
                <PermissionButton
                  type="primary"
                  icon={<DownloadOutlined />}
                  permission="report:inventory:export"
                  onClick={handleExport}
                >
                  导出报表
                </PermissionButton>
                <Button icon={<ReloadOutlined />} onClick={refresh}>
                  刷新
                </Button>
              </Space>
            }
            scroll={{ x: 1100 }}
          />
        </TabPane>
        <TabPane
          tab={
            <span>
              <ExclamationCircleOutlined />
              库存预警 ({lowStockItems.length})
            </span>
          }
          key="alert"
        >
          <DataTable
            columns={alertColumns}
            dataSource={lowStockItems}
            loading={loading}
            pagination={{ ...pagination, total: lowStockItems.length }}
            rowKey="skuId"
            toolbar={
              <Space>
                <PermissionButton
                  type="primary"
                  icon={<DownloadOutlined />}
                  permission="report:inventory:export"
                  onClick={handleExport}
                >
                  导出预警清单
                </PermissionButton>
                <Button icon={<ReloadOutlined />} onClick={refresh}>
                  刷新
                </Button>
              </Space>
            }
            scroll={{ x: 1100 }}
          />
        </TabPane>
      </Tabs>
    </div>
  );
};

export default InventoryReportPage;
