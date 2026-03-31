/**
 * 销售报表页面
 * 功能：销售统计卡片、销售明细表格、导出功能
 */
import React, { useState, useCallback } from 'react';
import { Card, Row, Col, Statistic, DatePicker, Select, Button, Space, Table, Tag, message } from 'antd';
import { DownloadOutlined, ReloadOutlined, RiseOutlined, FallOutlined, ShoppingCartOutlined, DollarOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import {
  SearchForm,
  DataTable,
  PermissionButton,
} from '@/components/common';
import { useTable } from '@/composables';
import { getSalesReport } from '@/api/report/reportApi';
import { listAllWarehouses } from '@/api/basics/warehouseApi';
import type { SalesReport, SalesReportParams, SalesReportItem, ReportGranularityEnum } from '@/types/report';
import type { Warehouse } from '@/types/basics';

const { RangePicker } = DatePicker;

// 时间粒度选项
const granularityOptions = [
  { label: '按日', value: 'day' },
  { label: '按周', value: 'week' },
  { label: '按月', value: 'month' },
  { label: '按年', value: 'year' },
];

const SalesReportPage: React.FC = () => {
  const [warehouses, setWarehouses] = useState<Warehouse[]>([]);
  const [reportData, setReportData] = useState<SalesReport | null>(null);
  const [summaryLoading, setSummaryLoading] = useState(false);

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
  } = useTable<SalesReportItem, SalesReportParams>({
    fetchApi: async (params) => {
      const result = await getSalesReport(params);
      setReportData(result);
      return {
        records: result.details || [],
        total: result.details?.length || 0,
        current: params.page || 1,
        size: params.size || 10,
        pages: Math.ceil((result.details?.length || 0) / (params.size || 10)),
      };
    },
    defaultParams: {
      page: 1,
      size: 10,
      startDate: dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
      endDate: dayjs().format('YYYY-MM-DD'),
      granularity: 'day' as ReportGranularityEnum,
    },
  });

  // 搜索字段配置
  const searchFields = [
    {
      name: 'dateRange',
      label: '时间范围',
      type: 'rangePicker' as const,
    },
    {
      name: 'granularity',
      label: '统计粒度',
      type: 'select' as const,
      options: granularityOptions,
    },
    {
      name: 'warehouseId',
      label: '仓库',
      type: 'select' as const,
      options: warehouses.map(w => ({ label: w.warehouseName, value: w.id })),
    },
  ];

  // 处理搜索
  const handleSearch = useCallback((values: Record<string, any>) => {
    const { dateRange, ...rest } = values;
    search({
      ...rest,
      startDate: dateRange?.[0] || dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
      endDate: dateRange?.[1] || dayjs().format('YYYY-MM-DD'),
    });
  }, [search]);

  // 处理导出
  const handleExport = useCallback(() => {
    message.info('导出功能开发中...');
  }, []);

  // 统计卡片数据
  const summary = (reportData?.summary || {
    totalSales: 0,
    totalOrders: 0,
    totalReturnAmount: 0,
    netSales: 0,
  }) as {
    totalSales: number;
    totalOrders: number;
    totalReturnAmount: number;
    netSales: number;
    totalAmount?: number;
    orderCount?: number;
    returnAmount?: number;
  };

  // 表格列配置
  const columns: any[] = [
    {
      title: '日期/客户/商品',
      dataIndex: 'dimensionName',
      width: 200,
      render: (val: string, record: SalesReportItem) => (
        <div>
          <div style={{ fontWeight: 500 }}>{val}</div>
          {record.customerName && (
            <div style={{ fontSize: 12, color: '#666' }}>{record.customerName}</div>
          )}
        </div>
      ),
    },
    {
      title: '订单数量',
      dataIndex: 'orderCount',
      width: 100,
      align: 'right' as const,
    },
    {
      title: '销售数量',
      dataIndex: 'totalQuantity',
      width: 100,
      align: 'right' as const,
    },
    {
      title: '销售金额',
      dataIndex: 'totalAmount',
      width: 140,
      align: 'right' as const,
      render: (val: number) => `¥${val?.toFixed(2) || '0.00'}`,
    },
    {
      title: '退货金额',
      dataIndex: 'returnAmount',
      width: 140,
      align: 'right' as const,
      render: (val: number) => (
        <span style={{ color: val > 0 ? '#ff4d4f' : 'inherit' }}>
          ¥{val?.toFixed(2) || '0.00'}
        </span>
      ),
    },
    {
      title: '净销售额',
      dataIndex: 'netAmount',
      width: 140,
      align: 'right' as const,
      render: (val: number, record: SalesReportItem) => {
        const net = val || (record.totalAmount - (record.returnAmount || 0));
        return <span style={{ fontWeight: 500 }}>¥{net.toFixed(2)}</span>;
      },
    },
    {
      title: '平均订单金额',
      dataIndex: 'avgOrderAmount',
      width: 140,
      align: 'right' as const,
      render: (val: number) => `¥${val?.toFixed(2) || '0.00'}`,
    },
    {
      title: '增长率',
      dataIndex: 'growthRate',
      width: 100,
      align: 'right' as const,
      render: (val: number) => {
        if (!val) return '-';
        const isPositive = val >= 0;
        return (
          <Tag color={isPositive ? 'success' : 'error'}>
            {isPositive ? '+' : ''}{val.toFixed(2)}%
          </Tag>
        );
      },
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
              title="总销售额"
              value={summary.totalSales || summary.totalAmount || 0}
              precision={2}
              prefix="¥"
              valueStyle={{ color: '#1890ff' }}
              suffix={<RiseOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="订单总数"
              value={summary.totalOrders || summary.orderCount || 0}
              valueStyle={{ color: '#52c41a' }}
              suffix={<ShoppingCartOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="退货金额"
              value={summary.totalReturnAmount || summary.returnAmount || 0}
              precision={2}
              prefix="¥"
              valueStyle={{ color: '#ff4d4f' }}
              suffix={<FallOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card>
            <Statistic
              title="净销售额"
              value={summary.netSales || ((summary.totalAmount || 0) - (summary.returnAmount || 0)) || 0}
              precision={2}
              prefix="¥"
              valueStyle={{ color: '#722ed1' }}
              suffix={<DollarOutlined />}
            />
          </Card>
        </Col>
      </Row>

      {/* 数据明细表格 */}
      <DataTable
        columns={columns}
        dataSource={dataSource}
        loading={loading}
        pagination={pagination}
        rowKey={(record: any) => `${record.dimensionName || ''}-${record.rank || 0}`}
        toolbar={
          <Space>
            <PermissionButton
              type="primary"
              icon={<DownloadOutlined />}
              permission="report:sales:export"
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
    </div>
  );
};

export default SalesReportPage;
