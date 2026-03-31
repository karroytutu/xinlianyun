/**
 * 角色管理页面
 * 功能：角色的查询、新增、编辑、删除、权限分配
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
  Drawer,
  Tree,
  Button,
  Typography,
  Checkbox,
} from 'antd';
import { PlusOutlined, SafetyCertificateOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import type { DataNode } from 'antd/es/tree';
import dayjs from 'dayjs';

import {
  SearchForm,
  DataTable,
  FormModal,
  StatusTag,
  PermissionButton,
} from '@/components/common';
import { useTable, useForm } from '@/composables';
import {
  pageRoles,
  createRole,
  updateRole,
  deleteRole,
  assignPermissions,
} from '@/api/system/roleApi';
import { listAllPermissions } from '@/api/system/permissionApi';
import type { SysRole, SysRoleQuery, SysPermission } from '@/types/system';
import { StatusType, DataScope } from '@/types/common';
import type { SearchField } from '@/components/common/SearchForm';

const { Text } = Typography;

// 搜索字段配置
const searchFields: SearchField[] = [
  { name: 'roleName', label: '角色名称', type: 'input' },
  { name: 'roleCode', label: '角色编码', type: 'input' },
  {
    name: 'status',
    label: '状态',
    type: 'select',
    options: [
      { label: '启用', value: 1 },
      { label: '禁用', value: 0 },
    ],
  },
];

// 状态映射
const statusMap = {
  1: { text: '启用', color: 'success' },
  0: { text: '禁用', color: 'default' },
};

// 数据权限选项
const dataScopeOptions = [
  { label: '全部数据', value: DataScope.ALL },
  { label: '本组织数据', value: DataScope.ORGANIZATION },
  { label: '本人数据', value: DataScope.SELF },
];

// 将权限列表转换为 Tree 节点
function buildPermissionTree(permissions: SysPermission[]): DataNode[] {
  const map = new Map<string, DataNode & { children?: DataNode[] }>();
  const roots: DataNode[] = [];

  permissions.forEach((p) => {
    map.set(p.id, {
      key: p.id,
      title: `${p.permissionName}（${p.permissionCode}）`,
      children: [],
    });
  });

  permissions.forEach((p) => {
    const node = map.get(p.id)!;
    if (p.parentId && map.has(p.parentId)) {
      map.get(p.parentId)!.children!.push(node);
    } else {
      roots.push(node);
    }
  });

  // 清理空 children
  const cleanup = (nodes: DataNode[]): DataNode[] =>
    nodes.map((n) => ({
      ...n,
      children: (n as any).children?.length ? cleanup((n as any).children) : undefined,
    }));

  return cleanup(roots);
}

// 获取所有权限ID（递归）
function getAllPermissionIds(permissions: SysPermission[]): string[] {
  return permissions.map((p) => p.id);
}

const RoleList: React.FC = () => {
  // 权限分配抽屉状态
  const [permDrawerOpen, setPermDrawerOpen] = useState(false);
  const [currentRole, setCurrentRole] = useState<SysRole | null>(null);
  const [permTreeData, setPermTreeData] = useState<DataNode[]>([]);
  const [allPermIds, setAllPermIds] = useState<string[]>([]);
  const [checkedKeys, setCheckedKeys] = useState<string[]>([]);
  const [permLoading, setPermLoading] = useState(false);
  const [savingPerm, setSavingPerm] = useState(false);

  // 表格 Hook
  const {
    dataSource,
    loading,
    pagination,
    search,
    reset,
    refresh,
  } = useTable<SysRole, SysRoleQuery>({
    fetchApi: pageRoles,
  });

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
    createTitle: '新增角色',
    editTitle: '编辑角色',
    onSubmitCreate: async (values) => {
      await createRole(values as any);
      message.success('角色创建成功');
    },
    onSubmitEdit: async (id, values) => {
      await updateRole(id, { ...values, id, version: initialValues?.version ?? 0 } as any);
      message.success('角色更新成功');
    },
    onSuccess: refresh,
  });

  // 删除
  const handleDelete = useCallback((record: SysRole) => {
    Modal.confirm({
      title: '确认删除',
      content: `确认删除角色「${record.roleName}」吗？此操作不可恢复。`,
      okText: '确认',
      okType: 'danger',
      cancelText: '取消',
      onOk: async () => {
        try {
          await deleteRole(record.id);
          message.success('删除成功');
          refresh();
        } catch {
          message.error('删除失败');
        }
      },
    });
  }, [refresh]);

  // 加载权限树
  const loadPermissions = useCallback(async () => {
    setPermLoading(true);
    try {
      const perms = await listAllPermissions();
      setPermTreeData(buildPermissionTree(perms));
      setAllPermIds(getAllPermissionIds(perms));
    } catch {
      message.error('加载权限列表失败');
    } finally {
      setPermLoading(false);
    }
  }, []);

  // 打开权限分配
  const handleAssignPerm = useCallback(async (record: SysRole) => {
    setCurrentRole(record);
    setPermDrawerOpen(true);
    // 重置选中（实际应加载已有权限，这里简化处理）
    setCheckedKeys([]);
    await loadPermissions();
  }, [loadPermissions]);

  // 全选/取消全选
  const handleSelectAll = useCallback((checked: boolean) => {
    setCheckedKeys(checked ? [...allPermIds] : []);
  }, [allPermIds]);

  // 保存权限分配
  const handleSavePerm = useCallback(async () => {
    if (!currentRole) return;
    setSavingPerm(true);
    try {
      await assignPermissions(currentRole.id, checkedKeys);
      message.success('权限分配成功');
      setPermDrawerOpen(false);
    } catch {
      message.error('权限分配失败');
    } finally {
      setSavingPerm(false);
    }
  }, [currentRole, checkedKeys]);

  // 关闭抽屉
  const handleClosePermDrawer = useCallback(() => {
    setPermDrawerOpen(false);
    setCurrentRole(null);
  }, []);

  // 表格列定义
  const columns: ColumnsType<SysRole> = [
    {
      title: '角色名称',
      dataIndex: 'roleName',
      width: 150,
      ellipsis: true,
    },
    {
      title: '角色编码',
      dataIndex: 'roleCode',
      width: 150,
      ellipsis: true,
    },
    {
      title: '数据权限',
      dataIndex: 'dataScope',
      width: 120,
      render: (val) => {
        const opt = dataScopeOptions.find((o) => o.value === val);
        return opt?.label || '-';
      },
    },
    {
      title: '备注',
      dataIndex: 'remark',
      ellipsis: true,
      render: (val) => val || '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (val) => <StatusTag status={val} statusMap={statusMap} />,
    },
    {
      title: '创建时间',
      dataIndex: 'createdAt',
      width: 160,
      render: (val) => (val ? dayjs(val).format('YYYY-MM-DD HH:mm:ss') : '-'),
    },
    {
      title: '操作',
      key: 'action',
      fixed: 'right',
      width: 220,
      render: (_, record) => (
        <Space size={0} split={<Divider type="vertical" />}>
          <PermissionButton
            permission="system:role:edit"
            type="link"
            size="small"
            onClick={() => openEdit(record.id, record)}
          >
            编辑
          </PermissionButton>
          <PermissionButton
            permission="system:role:assign"
            type="link"
            size="small"
            icon={<SafetyCertificateOutlined />}
            onClick={() => handleAssignPerm(record)}
          >
            权限分配
          </PermissionButton>
          <PermissionButton
            permission="system:role:delete"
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
      {/* 搜索区 */}
      <SearchForm
        fields={searchFields}
        onSearch={(values) => search(values as Partial<SysRoleQuery>)}
        onReset={reset}
        loading={loading}
      />

      {/* 数据表格 */}
      <DataTable<SysRole>
        columns={columns}
        dataSource={dataSource}
        loading={loading}
        pagination={pagination}
        rowKey="id"
        scroll={{ x: 1000 }}
        toolbar={
          <PermissionButton
            permission="system:role:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={() => openCreate()}
          >
            新增角色
          </PermissionButton>
        }
      />

      {/* 新增/编辑弹窗 */}
      <FormModal
        open={formOpen}
        title={formTitle}
        mode={formMode}
        initialValues={initialValues}
        onSubmit={handleSubmit}
        onCancel={closeForm}
        loading={formLoading}
        width={560}
      >
        <Form.Item
          name="roleName"
          label="角色名称"
          rules={[{ required: true, message: '请输入角色名称' }]}
        >
          <Input placeholder="请输入角色名称" />
        </Form.Item>
        <Form.Item
          name="roleCode"
          label="角色编码"
          rules={[{ required: true, message: '请输入角色编码' }]}
        >
          <Input placeholder="请输入角色编码，如：ADMIN" disabled={formMode === 'edit'} />
        </Form.Item>
        <Form.Item name="dataScope" label="数据权限" initialValue={DataScope.ALL}>
          <Select options={dataScopeOptions} />
        </Form.Item>
        <Form.Item name="sortOrder" label="排序号">
          <Input type="number" placeholder="请输入排序号" />
        </Form.Item>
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

      {/* 权限分配抽屉 */}
      <Drawer
        open={permDrawerOpen}
        title={`权限分配 - ${currentRole?.roleName ?? ''}`}
        width={480}
        onClose={handleClosePermDrawer}
        extra={
          <Space>
            <Button onClick={handleClosePermDrawer}>取消</Button>
            <Button type="primary" loading={savingPerm} onClick={handleSavePerm}>
              保存
            </Button>
          </Space>
        }
      >
        <div style={{ marginBottom: 12, display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          <Text strong>权限列表</Text>
          <Checkbox
            checked={checkedKeys.length === allPermIds.length && allPermIds.length > 0}
            indeterminate={checkedKeys.length > 0 && checkedKeys.length < allPermIds.length}
            onChange={(e) => handleSelectAll(e.target.checked)}
          >
            全选
          </Checkbox>
        </div>
        {permLoading ? (
          <div style={{ textAlign: 'center', padding: '20px' }}>加载中...</div>
        ) : (
          <Tree
            checkable
            checkedKeys={checkedKeys}
            onCheck={(checked) => {
              const keys = Array.isArray(checked) ? checked : checked.checked;
              setCheckedKeys(keys as string[]);
            }}
            treeData={permTreeData}
            style={{ maxHeight: 'calc(100vh - 200px)', overflow: 'auto' }}
          />
        )}
      </Drawer>
    </div>
  );
};

export default RoleList;
