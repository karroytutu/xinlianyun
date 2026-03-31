/**
 * 通用数据表格组件
 * 集成分页、排序、行选择、工具栏
 */
import React from 'react';
import { Table, Card, Empty, type TableProps } from 'antd';
import type { ColumnsType } from 'antd/es/table';
import type { TablePaginationConfig } from 'antd/es/table';

// 分页配置接口
export interface PaginationConfig {
  current: number;
  pageSize: number;
  total: number;
  onChange: (page: number, pageSize: number) => void;
}

// 组件 Props 定义
export interface DataTableProps<T = any> extends Omit<TableProps<T>, 'pagination' | 'rowSelection'> {
  columns: ColumnsType<T>;
  dataSource: T[];
  loading?: boolean;
  pagination?: PaginationConfig | false;
  rowKey?: string | ((record: T) => string);
  rowSelection?: boolean; // 是否开启行选择
  selectedRowKeys?: React.Key[];
  onSelectionChange?: (keys: React.Key[], rows: T[]) => void;
  toolbar?: React.ReactNode; // 表格上方工具栏
  scroll?: { x?: number | string; y?: number | string };
  className?: string;
  style?: React.CSSProperties;
}

const DataTable = <T extends Record<string, any> = any>({
  columns,
  dataSource,
  loading = false,
  pagination,
  rowKey = 'id',
  rowSelection = false,
  selectedRowKeys = [],
  onSelectionChange,
  toolbar,
  scroll,
  className,
  style,
  ...restProps
}: DataTableProps<T>) => {
  // 构建分页配置
  const tablePagination: TablePaginationConfig | false = pagination === false
    ? false
    : {
        current: pagination?.current,
        pageSize: pagination?.pageSize,
        total: pagination?.total,
        showSizeChanger: true,
        showQuickJumper: true,
        showTotal: (total) => `共 ${total} 条记录`,
        pageSizeOptions: [10, 20, 50, 100],
        onChange: pagination?.onChange,
      };

  // 构建行选择配置
  const tableRowSelection = rowSelection
    ? {
        selectedRowKeys,
        onChange: (keys: React.Key[], rows: T[]) => {
          onSelectionChange?.(keys, rows);
        },
        preserveSelectedRowKeys: true,
      }
    : undefined;

  // 处理空状态
  const locale = {
    emptyText: <Empty description="暂无数据" />,
  };

  return (
    <Card
      className={className}
      style={{ ...style }}
      bodyStyle={{ padding: toolbar ? undefined : 0 }}
    >
      {toolbar && (
        <div style={{ marginBottom: 16, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          {toolbar}
        </div>
      )}
      <Table<T>
        columns={columns}
        dataSource={dataSource}
        loading={loading}
        pagination={tablePagination}
        rowKey={rowKey}
        rowSelection={tableRowSelection}
        scroll={scroll || { x: 'max-content' }}
        locale={locale}
        {...restProps}
      />
    </Card>
  );
};

export default DataTable;
