/**
 * 通用详情抽屉组件
 * 基于 Ant Design Drawer + Descriptions
 */
import React from 'react';
import { Drawer, Descriptions, Tag } from 'antd';

// 详情项配置接口
export interface DetailItem {
  label: string;
  value: any;
  span?: number; // 占据的列数，默认1
  render?: (value: any) => React.ReactNode; // 自定义渲染
}

// 组件 Props 定义
export interface DetailDrawerProps {
  open: boolean;
  title: string;
  items: DetailItem[];
  onClose: () => void;
  width?: number;
  extra?: React.ReactNode; // 抽屉顶部额外操作按钮
  children?: React.ReactNode; // 抽屉内容区域额外内容
  className?: string;
  style?: React.CSSProperties;
  layout?: 'horizontal' | 'vertical'; // Descriptions 布局
  column?: number; // 每行显示的列数
  bordered?: boolean;
  size?: 'default' | 'middle' | 'small';
}

const DetailDrawer: React.FC<DetailDrawerProps> = ({
  open,
  title,
  items,
  onClose,
  width = 640,
  extra,
  children,
  className,
  style,
  layout = 'horizontal',
  column = 2,
  bordered = true,
  size = 'default',
}) => {
  // 渲染值
  const renderValue = (item: DetailItem): React.ReactNode => {
    if (item.render) {
      return item.render(item.value);
    }

    // 默认空值处理
    if (item.value === null || item.value === undefined || item.value === '') {
      return '-';
    }

    // 布尔值处理
    if (typeof item.value === 'boolean') {
      return item.value ? (
        <Tag color="success">是</Tag>
      ) : (
        <Tag color="default">否</Tag>
      );
    }

    // 数组处理
    if (Array.isArray(item.value)) {
      if (item.value.length === 0) {
        return '-';
      }
      return (
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 4 }}>
          {item.value.map((v, index) => (
            <Tag key={index}>{String(v)}</Tag>
          ))}
        </div>
      );
    }

    // 对象处理（简单展示）
    if (typeof item.value === 'object') {
      return <pre style={{ margin: 0 }}>{JSON.stringify(item.value, null, 2)}</pre>;
    }

    return String(item.value);
  };

  return (
    <Drawer
      open={open}
      title={title}
      width={width}
      onClose={onClose}
      extra={extra}
      className={className}
      style={style}
      destroyOnClose={false}
    >
      <Descriptions
        layout={layout}
        column={column}
        bordered={bordered}
        size={size}
      >
        {items.map((item, index) => (
          <Descriptions.Item
            key={index}
            label={item.label}
            span={item.span}
          >
            {renderValue(item)}
          </Descriptions.Item>
        ))}
      </Descriptions>
      {children}
    </Drawer>
  );
};

export default DetailDrawer;
