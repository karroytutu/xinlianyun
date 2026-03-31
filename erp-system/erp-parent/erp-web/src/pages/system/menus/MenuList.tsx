/**
 * 菜单管理页面
 * 功能：菜单树形展示、新增/编辑/删除菜单，支持目录/菜单/按钮三种类型
 */
import React, { useState, useCallback, useEffect } from 'react';
import {
  Form,
  Input,
  Select,
  Modal,
  message,
  Space,
  Divider,
  TreeSelect,
  InputNumber,
  Radio,
  Card,
  Button,
  Spin,
} from 'antd';
import {
  PlusOutlined,
  PlusCircleOutlined,
  ReloadOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
// import type { DefaultOptionType } from 'antd/lib/tree-select';
type DefaultOptionType = any;
import Table from 'antd/es/table';

import {
  FormModal,
  StatusTag,
  PermissionButton,
} from '@/components/common';
import { useForm } from '@/composables';
import {
  getMenuTree,
  createMenu,
  updateMenu,
  deleteMenu,
} from '@/api/system/menuApi';
import type { SysMenu, MenuTreeNode, CreateMenuParams } from '@/types/system';
import { StatusType, MenuType } from '@/types/common';

// 状态映射
const statusMap = {
  1: { text: '启用', color: 'success' },
  0: { text: '禁用', color: 'default' },
};

// 可见性映射
const visibleMap = {
  1: { text: '显示', color: 'success' },
  0: { text: '隐藏', color: 'default' },
};

// 将菜单列表转换为 TreeSelect 数据
function buildMenuTreeSelectData(menus: MenuTreeNode[]): DefaultOptionType[] {
  return menus.map((m) => ({
    value: m.id,
    title: m.menuName,
    children: m.children ? buildMenuTreeSelectData(m.children) : undefined,
  }));
}

const MenuList: React.FC = () => {
  const [menuTreeData, setMenuTreeData] = useState<MenuTreeNode[]>([]);
  const [treeSelectData, setTreeSelectData] = useState<DefaultOptionType[]>([]);
  const [treeLoading, setTreeLoading] = useState(false);
  const [currentMenuType, setCurrentMenuType] = useState<MenuType>(MenuType.MENU);

  // 加载菜单树
  const loadMenuTree = useCallback(async () => {
    setTreeLoading(true);
    try {
      const data = await getMenuTree();
      setMenuTreeData(data as MenuTreeNode[]);
      setTreeSelectData(buildMenuTreeSelectData(data as MenuTreeNode[]));
    } catch {
      message.error('加载菜单数据失败');
    } finally {
      setTreeLoading(false);
    }
  }, []);

  useEffect(() => {
    loadMenuTree();
  }, [loadMenuTree]);

  // 表单 Hook
  const {
    formOpen,
    formMode,
    formTitle,
    initialValues,
    loading: formLoading,
    openCreate,
    openEdit,
    closeForm,
    handleSubmit,
  } = useForm({
    createTitle: '新增菜单',
    editTitle: '编辑菜单',
    onSubmitCreate: async (values) => {
      const params: CreateMenuParams = {
        ...values,
        menuType: values.menuType ?? MenuType.MENU,
        status: values.status ?? StatusType.ENABLED,
        visible: values.visible ?? 1,
      };
      await createMenu(params);
      message.success('菜单创建成功');
    },
    onSubmitEdit: async (id, values) => {
      await updateMenu(id, { ...values, id, version: initialValues?.version ?? 0 } as any);
      message.success('菜单更新成功');
    },
    onSuccess: loadMenuTree,
  });

  // 打开新增（可传入父级ID）
  const handleCreate = useCallback((parentId?: string) => {
    setCurrentMenuType(MenuType.MENU);
    openCreate(undefined, parentId ? { parentId } : undefined);
  }, [openCreate]);

  // 打开编辑
  const handleEdit = useCallback((record: SysMenu) => {
    setCurrentMenuType(record.menuType);
    openEdit(record.id, record);
  }, [openEdit]);

  // 关闭弹窗（重置菜单类型）
  const handleCloseForm = useCallback(() => {
    setCurrentMenuType(MenuType.MENU);
    closeForm();
  }, [closeForm]);

  // 删除
  const handleDelete = useCallback((record: SysMenu) => {
    Modal.confirm({
      title: '确认删除',
      content: `确认删除菜单「${record.menuName}」吗？如有子菜单也将一并删除，此操作不可恢复。`,
      okText: '确认',
      okType: 'danger',
      cancelText: '取消',
      onOk: async () => {
        try {
          await deleteMenu(record.id);
          message.success('删除成功');
          loadMenuTree();
        } catch {
          message.error('删除失败');
        }
      },
    });
  }, [loadMenuTree]);

  // 菜单类型标签
  const menuTypeMap: Record<MenuType, { text: string; color: string }> = {
    [MenuType.DIRECTORY]: { text: '目录', color: 'blue' },
    [MenuType.MENU]: { text: '菜单', color: 'green' },
    [MenuType.BUTTON]: { text: '按钮', color: 'orange' },
  };

  // 表格列定义
  const columns: ColumnsType<MenuTreeNode> = [
    {
      title: '菜单名称',
      dataIndex: 'menuName',
      width: 220,
      ellipsis: true,
    },
    {
      title: '菜单编码',
      dataIndex: 'menuCode',
      width: 180,
      ellipsis: true,
    },
    {
      title: '类型',
      dataIndex: 'menuType',
      width: 80,
      render: (val: MenuType) => {
        const item = menuTypeMap[val];
        return item ? (
          <StatusTag status={val} statusMap={menuTypeMap} />
        ) : '-';
      },
    },
    {
      title: '路径',
      dataIndex: 'path',
      width: 180,
      ellipsis: true,
      render: (val) => val || '-',
    },
    {
      title: '图标',
      dataIndex: 'icon',
      width: 100,
      render: (val) => val || '-',
    },
    {
      title: '排序',
      dataIndex: 'sortOrder',
      width: 70,
    },
    {
      title: '可见',
      dataIndex: 'visible',
      width: 80,
      render: (val) => <StatusTag status={val} statusMap={visibleMap} />,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (val) => <StatusTag status={val} statusMap={statusMap} />,
    },
    {
      title: '权限标识',
      dataIndex: 'permissionCode',
      width: 180,
      ellipsis: true,
      render: (val) => val || '-',
    },
    {
      title: '操作',
      key: 'action',
      fixed: 'right',
      width: 220,
      render: (_, record) => (
        <Space size={0} split={<Divider type="vertical" />}>
          <PermissionButton
            permission="system:menu:edit"
            type="link"
            size="small"
            onClick={() => handleEdit(record)}
          >
            编辑
          </PermissionButton>
          {record.menuType !== MenuType.BUTTON && (
            <PermissionButton
              permission="system:menu:create"
              type="link"
              size="small"
              icon={<PlusCircleOutlined />}
              onClick={() => handleCreate(record.id)}
            >
              新增子菜单
            </PermissionButton>
          )}
          <PermissionButton
            permission="system:menu:delete"
            type="link"
            size="small"
            danger
            onClick={() => handleDelete(record)}
          >
            删除
          </PermissionButton>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Card
        bodyStyle={{ padding: 0 }}
      >
        <div style={{ padding: '16px 16px 0', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <Space>
            <PermissionButton
              permission="system:menu:create"
              type="primary"
              icon={<PlusOutlined />}
              onClick={() => handleCreate()}
            >
              新增菜单
            </PermissionButton>
            <Button
              icon={<ReloadOutlined />}
              onClick={loadMenuTree}
              loading={treeLoading}
            >
              刷新
            </Button>
          </Space>
        </div>

        <Spin spinning={treeLoading}>
          <Table<MenuTreeNode>
            columns={columns}
            dataSource={menuTreeData}
            rowKey="id"
            pagination={false}
            scroll={{ x: 1200 }}
            expandable={{
              defaultExpandAllRows: true,
            }}
            style={{ marginTop: 8 }}
          />
        </Spin>
      </Card>

      {/* 新增/编辑弹窗 */}
      <FormModal
        open={formOpen}
        title={formTitle}
        mode={formMode}
        initialValues={initialValues}
        onSubmit={handleSubmit}
        onCancel={handleCloseForm}
        loading={formLoading}
        width={680}
      >
        <Form.Item name="parentId" label="上级菜单">
          <TreeSelect
            placeholder="请选择上级菜单（不选则为顶级菜单）"
            allowClear
            treeData={treeSelectData}
            treeDefaultExpandAll
            showSearch
            filterTreeNode={(input, node) =>
              String(node.title || '').toLowerCase().includes(input.toLowerCase())
            }
            style={{ width: '100%' }}
          />
        </Form.Item>
        <Form.Item
          name="menuType"
          label="菜单类型"
          initialValue={MenuType.MENU}
          rules={[{ required: true, message: '请选择菜单类型' }]}
        >
          <Radio.Group
            onChange={(e) => setCurrentMenuType(e.target.value)}
          >
            <Radio value={MenuType.DIRECTORY}>目录</Radio>
            <Radio value={MenuType.MENU}>菜单</Radio>
            <Radio value={MenuType.BUTTON}>按钮</Radio>
          </Radio.Group>
        </Form.Item>
        <Form.Item
          name="menuName"
          label="菜单名称"
          rules={[{ required: true, message: '请输入菜单名称' }]}
        >
          <Input placeholder="请输入菜单名称" />
        </Form.Item>
        <Form.Item
          name="menuCode"
          label="菜单编码"
          rules={[{ required: true, message: '请输入菜单编码' }]}
        >
          <Input placeholder="请输入菜单编码" />
        </Form.Item>
        {/* 仅菜单类型显示路径 */}
        {currentMenuType === MenuType.MENU && (
          <Form.Item name="path" label="路由路径">
            <Input placeholder="请输入路由路径，如：/system/users" />
          </Form.Item>
        )}
        {/* 目录和菜单显示图标 */}
        {currentMenuType !== MenuType.BUTTON && (
          <Form.Item name="icon" label="菜单图标">
            <Input placeholder="请输入图标名称，如：UserOutlined" />
          </Form.Item>
        )}
        <Form.Item name="sortOrder" label="排序号" initialValue={0}>
          <InputNumber min={0} style={{ width: '100%' }} placeholder="请输入排序号" />
        </Form.Item>
        {/* 仅按钮类型显示权限标识 */}
        {currentMenuType === MenuType.BUTTON && (
          <Form.Item name="permissionCode" label="权限标识">
            <Input placeholder="请输入权限标识，如：system:user:create" />
          </Form.Item>
        )}
        {currentMenuType !== MenuType.BUTTON && (
          <Form.Item name="visible" label="是否可见" initialValue={1}>
            <Radio.Group>
              <Radio value={1}>显示</Radio>
              <Radio value={0}>隐藏</Radio>
            </Radio.Group>
          </Form.Item>
        )}
        <Form.Item name="status" label="状态" initialValue={StatusType.ENABLED}>
          <Select
            options={[
              { label: '启用', value: StatusType.ENABLED },
              { label: '禁用', value: StatusType.DISABLED },
            ]}
          />
        </Form.Item>
        <Form.Item name="remark" label="备注">
          <Input.TextArea rows={2} placeholder="请输入备注" />
        </Form.Item>
      </FormModal>
    </div>
  );
};

export default MenuList;
