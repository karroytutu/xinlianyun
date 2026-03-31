/**
 * 树形选择器组件
 * 封装 Ant Design TreeSelect，支持异步加载数据
 */
import React, { useState, useEffect, useCallback } from 'react';
import { TreeSelect, Spin } from 'antd';
import type { TreeSelectProps } from 'antd/es/tree-select';
import type { TreeNode } from '@/types/common';

// 组件 Props 定义
export interface TreeSelectorProps extends Omit<TreeSelectProps, 'treeData'> {
  fetchData?: () => Promise<TreeNode[]>; // 异步获取数据的函数
  treeData?: TreeNode[]; // 静态树数据
  valueField?: string; // 值字段名，默认 'id'
  labelField?: string; // 标签字段名，默认 'name'
  childrenField?: string; // 子节点字段名，默认 'children'
  loading?: boolean;
  className?: string;
  style?: React.CSSProperties;
}

const TreeSelector: React.FC<TreeSelectorProps> = ({
  fetchData,
  treeData: staticTreeData,
  valueField = 'id',
  labelField = 'name',
  childrenField = 'children',
  loading: externalLoading,
  placeholder = '请选择',
  allowClear = true,
  showSearch = true,
  treeDefaultExpandAll = false,
  treeCheckable = false,
  className,
  style,
  ...restProps
}) => {
  const [internalTreeData, setInternalTreeData] = useState<TreeNode[]>([]);
  const [internalLoading, setInternalLoading] = useState(false);

  // 转换树数据为 TreeSelect 需要的格式
  const convertTreeData = useCallback(
    (nodes: TreeNode[]): any[] => {
      return nodes.map((node) => ({
        value: node[valueField as keyof TreeNode],
        title: node[labelField as keyof TreeNode],
        key: node[valueField as keyof TreeNode],
        children: node[childrenField as keyof TreeNode]
          ? convertTreeData(node[childrenField as keyof TreeNode] as TreeNode[])
          : undefined,
        ...node, // 保留原始数据
      }));
    },
    [valueField, labelField, childrenField]
  );

  // 加载数据
  useEffect(() => {
    if (fetchData) {
      setInternalLoading(true);
      fetchData()
        .then((data) => {
          setInternalTreeData(data);
        })
        .catch((error) => {
          console.error('加载树数据失败:', error);
        })
        .finally(() => {
          setInternalLoading(false);
        });
    }
  }, [fetchData]);

  // 使用外部传入的数据或内部加载的数据
  const treeData = staticTreeData !== undefined ? staticTreeData : internalTreeData;
  const loading = externalLoading !== undefined ? externalLoading : internalLoading;

  // 转换后的树数据
  const convertedTreeData = convertTreeData(treeData);

  return (
    <Spin spinning={loading} size="small">
      <TreeSelect
        placeholder={placeholder}
        allowClear={allowClear}
        showSearch={showSearch}
        treeDefaultExpandAll={treeDefaultExpandAll}
        treeCheckable={treeCheckable}
        treeData={convertedTreeData}
        className={className}
        style={{ width: '100%', ...style }}
        filterTreeNode={(input, treeNode) => {
          const title = String(treeNode.title || '').toLowerCase();
          return title.includes(input.toLowerCase());
        }}
        {...restProps}
      />
    </Spin>
  );
};

export default TreeSelector;
