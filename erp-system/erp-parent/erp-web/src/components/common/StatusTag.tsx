/**
 * 状态标签组件
 * 根据状态值显示不同颜色的 Tag
 */
import React from 'react';
import { Tag } from 'antd';
import type { TagProps } from 'antd/es/tag';

// 状态映射项
export interface StatusMapItem {
  text: string;
  color: string;
}

// 组件 Props 定义
export interface StatusTagProps extends Omit<TagProps, 'color'> {
  status: string | number;
  statusMap?: Record<string | number, StatusMapItem>;
  defaultText?: string;
  defaultColor?: string;
}

// 预置状态映射
export const defaultStatusMaps = {
  // 启用/禁用状态
  enabled: {
    1: { text: '启用', color: 'success' },
    0: { text: '禁用', color: 'default' },
    'ENABLED': { text: '启用', color: 'success' },
    'DISABLED': { text: '禁用', color: 'default' },
  } as Record<string | number, StatusMapItem>,

  // 审核状态
  approval: {
    1: { text: '无需审批', color: 'default' },
    2: { text: '待审批', color: 'warning' },
    3: { text: '已通过', color: 'success' },
    4: { text: '已拒绝', color: 'error' },
    'PENDING': { text: '待审批', color: 'warning' },
    'APPROVED': { text: '已通过', color: 'success' },
    'REJECTED': { text: '已拒绝', color: 'error' },
  } as Record<string | number, StatusMapItem>,

  // 订单状态
  order: {
    'PENDING': { text: '待处理', color: 'default' },
    'CONFIRMED': { text: '已确认', color: 'processing' },
    'PROCESSING': { text: '处理中', color: 'processing' },
    'SHIPPED': { text: '已发货', color: 'warning' },
    'DELIVERED': { text: '已送达', color: 'success' },
    'COMPLETED': { text: '已完成', color: 'success' },
    'CANCELLED': { text: '已取消', color: 'error' },
    'REFUNDED': { text: '已退款', color: 'error' },
  } as Record<string | number, StatusMapItem>,

  // 支付状态
  payment: {
    'UNPAID': { text: '未支付', color: 'default' },
    'PAID': { text: '已支付', color: 'success' },
    'PARTIAL': { text: '部分支付', color: 'warning' },
    'REFUNDING': { text: '退款中', color: 'processing' },
    'REFUNDED': { text: '已退款', color: 'error' },
  } as Record<string | number, StatusMapItem>,

  // 库存状态
  inventory: {
    'IN_STOCK': { text: '有库存', color: 'success' },
    'LOW_STOCK': { text: '库存不足', color: 'warning' },
    'OUT_OF_STOCK': { text: '缺货', color: 'error' },
  } as Record<string | number, StatusMapItem>,

  // 是/否状态
  yesNo: {
    1: { text: '是', color: 'success' },
    0: { text: '否', color: 'default' },
    true: { text: '是', color: 'success' },
    false: { text: '否', color: 'default' },
    'YES': { text: '是', color: 'success' },
    'NO': { text: '否', color: 'default' },
  } as Record<string | number, StatusMapItem>,

  // 有效/无效状态
  valid: {
    1: { text: '有效', color: 'success' },
    0: { text: '无效', color: 'error' },
    'VALID': { text: '有效', color: 'success' },
    'INVALID': { text: '无效', color: 'error' },
  } as Record<string | number, StatusMapItem>,
};

const StatusTag: React.FC<StatusTagProps> = ({
  status,
  statusMap,
  defaultText = '未知',
  defaultColor = 'default',
  ...tagProps
}) => {
  const mapItem = statusMap?.[status];

  if (!mapItem) {
    return (
      <Tag color={defaultColor} {...tagProps}>
        {defaultText}
      </Tag>
    );
  }

  return (
    <Tag color={mapItem.color} {...tagProps}>
      {mapItem.text}
    </Tag>
  );
};

export default StatusTag;
