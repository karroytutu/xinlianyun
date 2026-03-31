/**
 * 通用搜索表单组件
 * 支持多种字段类型：input、select、datePicker、rangePicker、treeSelect、inputNumber
 */
import React, { useState, useCallback } from 'react';
import {
  Form,
  Row,
  Col,
  Input,
  Select,
  DatePicker,
  TreeSelect,
  InputNumber,
  Button,
  Space,
} from 'antd';
import { SearchOutlined, ReloadOutlined, DownOutlined, UpOutlined } from '@ant-design/icons';
import type { FormInstance } from 'antd/es/form';
import type { Dayjs } from 'dayjs';

const { RangePicker } = DatePicker;

// 搜索字段类型定义
export interface SearchField {
  name: string;
  label: string;
  type: 'input' | 'select' | 'datePicker' | 'rangePicker' | 'treeSelect' | 'inputNumber';
  placeholder?: string;
  options?: { label: string; value: any }[]; // select 用
  treeData?: any[]; // treeSelect 用
  props?: Record<string, any>; // 透传给具体组件的额外props
  span?: number; // 单个字段的栅格宽度，默认6
}

// 组件 Props 定义
export interface SearchFormProps {
  fields: SearchField[];
  onSearch: (values: Record<string, any>) => void;
  onReset?: () => void;
  loading?: boolean;
  defaultCollapsed?: boolean; // 默认是否折叠，默认 true
  collapsedRows?: number; // 折叠时显示的行数，默认 1
  form?: FormInstance;
  className?: string;
  style?: React.CSSProperties;
}

const SearchForm: React.FC<SearchFormProps> = ({
  fields,
  onSearch,
  onReset,
  loading = false,
  defaultCollapsed = true,
  collapsedRows = 1,
  form: externalForm,
  className,
  style,
}) => {
  const [internalForm] = Form.useForm();
  const form = externalForm || internalForm;
  const [collapsed, setCollapsed] = useState(defaultCollapsed);

  // 计算每行可以显示的字段数（默认每行4个，即span=6）
  const fieldsPerRow = 4;
  const visibleFieldCount = collapsed ? collapsedRows * fieldsPerRow : fields.length;
  const visibleFields = fields.slice(0, visibleFieldCount);
  const hiddenFieldCount = fields.length - visibleFieldCount;

  // 处理搜索
  const handleSearch = useCallback(() => {
    const values = form.getFieldsValue();
    // 处理日期范围字段
    const processedValues: Record<string, any> = {};
    Object.entries(values).forEach(([key, value]) => {
      if (Array.isArray(value) && value.length === 2) {
        // 处理 dayjs 对象数组（RangePicker）
        const field = fields.find((f) => f.name === key);
        if (field?.type === 'rangePicker') {
          const [start, end] = value as [Dayjs, Dayjs];
          processedValues[`${key}Start`] = start?.format('YYYY-MM-DD HH:mm:ss');
          processedValues[`${key}End`] = end?.format('YYYY-MM-DD HH:mm:ss');
        } else {
          processedValues[key] = value;
        }
      } else if (value && typeof value === 'object' && 'format' in value) {
        // 处理单个 dayjs 对象（DatePicker）
        processedValues[key] = (value as Dayjs).format('YYYY-MM-DD HH:mm:ss');
      } else {
        processedValues[key] = value;
      }
    });
    onSearch(processedValues);
  }, [form, fields, onSearch]);

  // 处理重置
  const handleReset = useCallback(() => {
    form.resetFields();
    if (onReset) {
      onReset();
    } else {
      onSearch({});
    }
  }, [form, onReset, onSearch]);

  // 渲染单个字段
  const renderField = (field: SearchField) => {
    const { type, placeholder, options, treeData, props = {} } = field;

    switch (type) {
      case 'input':
        return (
          <Input
            placeholder={placeholder || `请输入${field.label}`}
            allowClear
            {...props}
          />
        );
      case 'select':
        return (
          <Select
            placeholder={placeholder || `请选择${field.label}`}
            allowClear
            options={options}
            style={{ width: '100%' }}
            {...props}
          />
        );
      case 'datePicker':
        return (
          <DatePicker
            placeholder={placeholder || `请选择${field.label}`}
            style={{ width: '100%' }}
            {...props}
          />
        );
      case 'rangePicker':
        return (
          <RangePicker
            placeholder={placeholder ? (placeholder.split(',') as [string, string]) : ['开始时间', '结束时间']}
            style={{ width: '100%' }}
            {...props}
          />
        );
      case 'treeSelect':
        return (
          <TreeSelect
            placeholder={placeholder || `请选择${field.label}`}
            allowClear
            treeData={treeData}
            treeDefaultExpandAll
            style={{ width: '100%' }}
            {...props}
          />
        );
      case 'inputNumber':
        return (
          <InputNumber
            placeholder={placeholder || `请输入${field.label}`}
            style={{ width: '100%' }}
            {...props}
          />
        );
      default:
        return null;
    }
  };

  return (
    <Form
      form={form}
      className={className}
      style={{ marginBottom: 16, ...style }}
      onFinish={handleSearch}
    >
      <Row gutter={16} align="middle">
        {visibleFields.map((field) => (
          <Col key={field.name} span={field.span || 6}>
            <Form.Item
              name={field.name}
              label={field.label}
              style={{ marginBottom: collapsed ? 0 : 16 }}
            >
              {renderField(field)}
            </Form.Item>
          </Col>
        ))}
        <Col span={6} style={{ textAlign: 'right' }}>
          <Space>
            <Button
              type="primary"
              htmlType="submit"
              icon={<SearchOutlined />}
              loading={loading}
            >
              搜索
            </Button>
            <Button icon={<ReloadOutlined />} onClick={handleReset}>
              重置
            </Button>
            {fields.length > fieldsPerRow * collapsedRows && (
              <Button
                type="link"
                onClick={() => setCollapsed(!collapsed)}
                icon={collapsed ? <DownOutlined /> : <UpOutlined />}
              >
                {collapsed ? '展开' : '收起'}
                {hiddenFieldCount > 0 && collapsed && `(${hiddenFieldCount})`}
              </Button>
            )}
          </Space>
        </Col>
      </Row>
      {!collapsed && fields.length > visibleFieldCount && (
        <Row gutter={16}>
          {fields.slice(visibleFieldCount).map((field) => (
            <Col key={field.name} span={field.span || 6}>
              <Form.Item name={field.name} label={field.label}>
                {renderField(field)}
              </Form.Item>
            </Col>
          ))}
        </Row>
      )}
    </Form>
  );
};

export default SearchForm;
