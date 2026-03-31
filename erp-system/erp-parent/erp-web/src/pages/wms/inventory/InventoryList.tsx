/**
 * 库存查询页面
 * 功能：库存列表查询、只读展示、库存状态标记
 */
import React, { useState, useCallback } from 'react';
import { Tag } from 'antd';
import dayjs from 'dayjs';
import {
  SearchForm,
  DataTable,
} from '@/components/common';
import { useTable } from '@/composables';
import { pageInventory } from '@/api/wms/inventoryApi';
import { listAllWarehouses } from '@/api/basics/warehouseApi';
import type { Inventory, InventoryQuery } from '@/types/wms';
import type { Warehouse } from '@/types/basics';

const InventoryList: React.FC = () => {
  const [warehouses, setWarehouses] = useState<Warehouse[]>([]);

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
  } = useTable<Inventory, InventoryQuery>({
    fetchApi: pageInventory,
    defaultParams: { page: 1, size: 10 },
  });

  // 搜索字段配置
  const searchFields = [
    {
      name: 'warehouseId',
      label: '仓库',
      type: 'select' as const,
      options: warehouses.map(w => ({ label: w.warehouseName, value: w.id })),
    },
    { name: 'skuCode', label: 'SKU编码', type: 'input' as const, placeholder: '请输入SKU编码' },
    { name: 'skuName', label: 'SKU名称', type: 'input' as const, placeholder: '请输入SKU名称' },
  ];

  // 处理搜索
  const handleSearch = useCallback((values: Record<string, any>) => {
    search(values);
  }, [search]);

  // 渲染库存数量（带颜色标记）
  const renderQty = (qty: number, type: 'available' | 'total' | 'zero') => {
    if (type === 'zero' && qty === 0) {
      return <span style={{ color: '#ff4d4f', fontWeight: 500 }}>{qty}</span>;
    }
    if (type === 'available' && qty > 0) {
      return <span style={{ color: '#52c41a', fontWeight: 500 }}>{qty}</span>;
    }
    return qty;
  };

  // 表格列配置
  const columns: any[] = [
    { title: '仓库名称', dataIndex: 'warehouseName', width: 140, fixed: 'left' },
    { title: 'SKU编码', dataIndex: 'skuCode', width: 140 },
    { title: 'SKU名称', dataIndex: 'skuName', width: 200 },
    {
      title: '总库存',
      dataIndex: 'actualQty',
      width: 100,
      align: 'right' as const,
      render: (val: number) => renderQty(val || 0, 'total'),
    },
    {
      title: '已预留',
      dataIndex: 'reservedQty',
      width: 100,
      align: 'right' as const,
    },
    {
      title: '冻结',
      dataIndex: 'frozenQty',
      width: 100,
      align: 'right' as const,
    },
    {
      title: '可用库存',
      dataIndex: 'availableQty',
      width: 100,
      align: 'right' as const,
      render: (val: number) => renderQty(val || 0, 'available'),
    },
    {
      title: '在途库存',
      dataIndex: 'inTransitQty',
      width: 100,
      align: 'right' as const,
      render: (val: number) => val || 0,
    },
    {
      title: '成本价',
      dataIndex: 'costPrice',
      width: 120,
      align: 'right' as const,
      render: (val: number) => val ? `¥${val.toFixed(2)}` : '-',
    },
    {
      title: '库位',
      dataIndex: 'locationCode',
      width: 120,
    },
    {
      title: '库存状态',
      key: 'stockStatus',
      width: 100,
      render: (_: any, record: Inventory) => {
        const availableQty = record.availableQty || 0;
        if (availableQty === 0) {
          return <Tag color="error">缺货</Tag>;
        }
        if (record.isLowStock) {
          return <Tag color="warning">库存不足</Tag>;
        }
        return <Tag color="success">正常</Tag>;
      },
    },
    {
      title: '最后入库',
      dataIndex: 'lastInboundAt',
      width: 160,
      render: (val: string) => val ? dayjs(val).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '最后出库',
      dataIndex: 'lastOutboundAt',
      width: 160,
      render: (val: string) => val ? dayjs(val).format('YYYY-MM-DD HH:mm') : '-',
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

      {/* 数据表格 */}
      <DataTable
        columns={columns}
        dataSource={dataSource}
        loading={loading}
        pagination={pagination}
        rowKey="id"
        scroll={{ x: 1400 }}
      />
    </div>
  );
};

export default InventoryList;
