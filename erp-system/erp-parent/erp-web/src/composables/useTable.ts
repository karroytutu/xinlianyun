/**
 * 表格数据管理 Hook
 * 封装分页、搜索、刷新、行选择等逻辑
 */
import { useState, useCallback, useEffect, useRef } from 'react';
import type { PageResult, PageParams } from '@/types/api';

// Hook 选项接口
export interface UseTableOptions<T, Q extends PageParams> {
  fetchApi: (params: Q) => Promise<PageResult<T>>; // API 请求函数
  defaultParams?: Partial<Q>; // 默认查询参数
  defaultPageSize?: number; // 默认每页条数，默认10
  immediate?: boolean; // 是否立即加载，默认 true
}

// Hook 返回值接口
export interface UseTableReturn<T, Q extends PageParams> {
  dataSource: T[];
  loading: boolean;
  pagination: {
    current: number;
    pageSize: number;
    total: number;
    onChange: (page: number, pageSize: number) => void;
  };
  searchParams: Q;
  selectedRowKeys: React.Key[];
  selectedRows: T[];
  // 方法
  search: (params?: Partial<Q>) => void; // 搜索（重置到第1页）
  reset: () => void; // 重置搜索条件
  refresh: () => void; // 刷新当前页
  setSelectedRowKeys: (keys: React.Key[]) => void;
  setSelectedRows: (rows: T[]) => void;
  clearSelection: () => void; // 清空选择
}

export function useTable<T extends Record<string, any> = any, Q extends PageParams = PageParams>(
  options: UseTableOptions<T, Q>
): UseTableReturn<T, Q> {
  const {
    fetchApi,
    defaultParams = {} as Partial<Q>,
    defaultPageSize = 10,
    immediate = true,
  } = options;

  // 数据状态
  const [dataSource, setDataSource] = useState<T[]>([]);
  const [loading, setLoading] = useState(false);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(defaultPageSize);
  const [total, setTotal] = useState(0);
  const [searchParams, setSearchParams] = useState<Q>({
    page: 1,
    size: defaultPageSize,
    ...defaultParams,
  } as Q);

  // 选择状态
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [selectedRows, setSelectedRows] = useState<T[]>([]);

  // 使用 ref 保存最新的 searchParams，避免在 useCallback 依赖中造成循环
  const searchParamsRef = useRef(searchParams);
  searchParamsRef.current = searchParams;

  // 获取数据
  const fetchData = useCallback(async (params: Q) => {
    setLoading(true);
    try {
      const result = await fetchApi(params);
      setDataSource(result.records || []);
      setTotal(result.total || 0);
      setCurrent(result.current || 1);
      setPageSize(result.size || defaultPageSize);
    } catch (error) {
      console.error('获取表格数据失败:', error);
      setDataSource([]);
      setTotal(0);
    } finally {
      setLoading(false);
    }
  }, [fetchApi, defaultPageSize]);

  // 搜索（重置到第1页）
  const search = useCallback((params?: Partial<Q>) => {
    const newParams: Q = {
      ...searchParamsRef.current,
      ...params,
      page: 1, // 搜索时重置到第1页
    } as Q;
    setSearchParams(newParams);
    fetchData(newParams);
    // 搜索时清空选择
    setSelectedRowKeys([]);
    setSelectedRows([]);
  }, [fetchData]);

  // 重置搜索条件
  const reset = useCallback(() => {
    const newParams: Q = {
      page: 1,
      size: defaultPageSize,
      ...defaultParams,
    } as Q;
    setSearchParams(newParams);
    fetchData(newParams);
    setSelectedRowKeys([]);
    setSelectedRows([]);
  }, [fetchData, defaultParams, defaultPageSize]);

  // 刷新当前页
  const refresh = useCallback(() => {
    fetchData(searchParamsRef.current);
  }, [fetchData]);

  // 分页变化
  const handlePageChange = useCallback((page: number, newPageSize: number) => {
    const newParams: Q = {
      ...searchParamsRef.current,
      page,
      size: newPageSize,
    } as Q;
    setSearchParams(newParams);
    fetchData(newParams);
  }, [fetchData]);

  // 清空选择
  const clearSelection = useCallback(() => {
    setSelectedRowKeys([]);
    setSelectedRows([]);
  }, []);

  // 立即加载数据
  useEffect(() => {
    if (immediate) {
      fetchData(searchParams);
    }
  }, []); // 只在组件挂载时执行一次

  return {
    dataSource,
    loading,
    pagination: {
      current,
      pageSize,
      total,
      onChange: handlePageChange,
    },
    searchParams,
    selectedRowKeys,
    selectedRows,
    search,
    reset,
    refresh,
    setSelectedRowKeys,
    setSelectedRows,
    clearSelection,
  };
}

export default useTable;
