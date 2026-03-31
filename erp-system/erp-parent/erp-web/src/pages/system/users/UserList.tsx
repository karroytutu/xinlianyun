/**
 * 用户管理页面
 * 功能：用户的查询、新增、编辑、删除、重置密码、启用/禁用
 */
import React, { useState, useCallback } from 'react';
import {
  Form,
  Input,
  Select,
  Modal,
  message,
  Space,
  Divider,
} from 'antd';
import {
  PlusOutlined,
  LockOutlined,
} from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import dayjs from 'dayjs';

import {
  SearchForm,
  DataTable,
  FormModal,
  StatusTag,
  PermissionButton,
  TreeSelector,
} from '@/components/common';
import { useTable, useForm } from '@/composables';
import {
  pageUsers,
  createUser,
  updateUser,
  deleteUser,
  updateUserStatus,
  resetPassword,
} from '@/api/system/userApi';
import { listAllRoles } from '@/api/system/roleApi';
import type { SysUser, SysUserQuery } from '@/types/system';
import { StatusType } from '@/types/common';

import type { SearchField } from '@/components/common/SearchForm';

// 搜索字段配置
const searchFields: SearchField[] = [
  { name: 'username', label: '用户名', type: 'input' },
  { name: 'realName', label: '姓名', type: 'input' },
  { name: 'phone', label: '手机号', type: 'input' },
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

const UserList: React.FC = () => {
  const [roleOptions, setRoleOptions] = useState<{ label: string; value: string }[]>([]);
  const [resetPwdOpen, setResetPwdOpen] = useState(false);
  const [resetPwdUserId, setResetPwdUserId] = useState<string>('');
  const [resetPwdLoading, setResetPwdLoading] = useState(false);
  const [resetPwdForm] = Form.useForm();

  // 表格 Hook
  const {
    dataSource,
    loading,
    pagination,
    search,
    reset,
    refresh,
  } = useTable<SysUser, SysUserQuery>({
    fetchApi: async (params) => {
      const result = await pageUsers(params);
      return result;
    },
  });

  // 加载角色列表
  const loadRoles = useCallback(async () => {
    try {
      const roles = await listAllRoles();
      setRoleOptions(roles.map((r) => ({ label: r.roleName, value: r.id })));
    } catch {
      // 忽略
    }
  }, []);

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
    createTitle: '新增用户',
    editTitle: '编辑用户',
    onSubmitCreate: async (values) => {
      await createUser(values as any);
      message.success('用户创建成功');
    },
    onSubmitEdit: async (id, values) => {
      await updateUser(id, { ...values, id, version: initialValues?.version ?? 0 } as any);
      message.success('用户更新成功');
    },
    onSuccess: refresh,
  });

  // 打开新增
  const handleCreate = useCallback(() => {
    loadRoles();
    openCreate();
  }, [loadRoles, openCreate]);

  // 打开编辑
  const handleEdit = useCallback((record: SysUser) => {
    loadRoles();
    openEdit(record.id, record);
  }, [loadRoles, openEdit]);

  // 删除
  const handleDelete = useCallback((record: SysUser) => {
    Modal.confirm({
      title: '确认删除',
      content: `确认删除用户「${record.realName}」吗？此操作不可恢复。`,
      okText: '确认',
      okType: 'danger',
      cancelText: '取消',
      onOk: async () => {
        try {
          await deleteUser(record.id);
          message.success('删除成功');
          refresh();
        } catch {
          message.error('删除失败');
        }
      },
    });
  }, [refresh]);

  // 启用/禁用
  const handleToggleStatus = useCallback((record: SysUser) => {
    const newStatus = record.status === StatusType.ENABLED ? StatusType.DISABLED : StatusType.ENABLED;
    const action = newStatus === StatusType.ENABLED ? '启用' : '禁用';
    Modal.confirm({
      title: `确认${action}`,
      content: `确认${action}用户「${record.realName}」吗？`,
      okText: '确认',
      cancelText: '取消',
      onOk: async () => {
        try {
          await updateUserStatus(record.id, newStatus);
          message.success(`${action}成功`);
          refresh();
        } catch {
          message.error(`${action}失败`);
        }
      },
    });
  }, [refresh]);

  // 打开重置密码弹窗
  const handleOpenResetPwd = useCallback((record: SysUser) => {
    setResetPwdUserId(record.id);
    setResetPwdOpen(true);
    resetPwdForm.resetFields();
  }, [resetPwdForm]);

  // 提交重置密码
  const handleResetPwd = useCallback(async () => {
    try {
      const values = await resetPwdForm.validateFields();
      setResetPwdLoading(true);
      await resetPassword(resetPwdUserId, {
        userId: resetPwdUserId,
        newPassword: values.newPassword,
      });
      message.success('密码重置成功');
      setResetPwdOpen(false);
    } catch (err: any) {
      if (!err?.errorFields) {
        message.error(err?.message || '密码重置失败');
      }
    } finally {
      setResetPwdLoading(false);
    }
  }, [resetPwdForm, resetPwdUserId]);

  // 表格列定义
  const columns: ColumnsType<SysUser> = [
    {
      title: '用户名',
      dataIndex: 'username',
      width: 120,
      ellipsis: true,
    },
    {
      title: '姓名',
      dataIndex: 'realName',
      width: 100,
      ellipsis: true,
    },
    {
      title: '手机号',
      dataIndex: 'phone',
      width: 130,
    },
    {
      title: '邮箱',
      dataIndex: 'email',
      width: 180,
      ellipsis: true,
    },
    {
      title: '所属组织',
      dataIndex: 'orgName',
      width: 160,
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
      width: 260,
      render: (_, record) => (
        <Space size={0} split={<Divider type="vertical" />}>
          <PermissionButton
            permission="system:user:edit"
            type="link"
            size="small"
            onClick={() => handleEdit(record)}
          >
            编辑
          </PermissionButton>
          <PermissionButton
            permission="system:user:reset-password"
            type="link"
            size="small"
            icon={<LockOutlined />}
            onClick={() => handleOpenResetPwd(record)}
          >
            重置密码
          </PermissionButton>
          <PermissionButton
            permission="system:user:edit"
            type="link"
            size="small"
            onClick={() => handleToggleStatus(record)}
          >
            {record.status === StatusType.ENABLED ? '禁用' : '启用'}
          </PermissionButton>
          <PermissionButton
            permission="system:user:delete"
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
        onSearch={(values) => search(values as Partial<SysUserQuery>)}
        onReset={reset}
        loading={loading}
      />

      {/* 数据表格 */}
      <DataTable<SysUser>
        columns={columns}
        dataSource={dataSource}
        loading={loading}
        pagination={pagination}
        rowKey="id"
        scroll={{ x: 1100 }}
        toolbar={
          <PermissionButton
            permission="system:user:create"
            type="primary"
            icon={<PlusOutlined />}
            onClick={handleCreate}
          >
            新增用户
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
        width={680}
      >
        <Form.Item
          name="username"
          label="用户名"
          rules={[{ required: true, message: '请输入用户名' }]}
        >
          <Input placeholder="请输入用户名" disabled={formMode === 'edit'} />
        </Form.Item>
        {formMode === 'create' && (
          <Form.Item
            name="password"
            label="密码"
            rules={[
              { required: true, message: '请输入密码' },
              { min: 6, message: '密码不能少于6位' },
            ]}
          >
            <Input.Password placeholder="请输入密码" />
          </Form.Item>
        )}
        <Form.Item
          name="realName"
          label="姓名"
          rules={[{ required: true, message: '请输入姓名' }]}
        >
          <Input placeholder="请输入姓名" />
        </Form.Item>
        <Form.Item name="phone" label="手机号">
          <Input placeholder="请输入手机号" />
        </Form.Item>
        <Form.Item name="email" label="邮箱">
          <Input placeholder="请输入邮箱" />
        </Form.Item>
        <Form.Item name="orgId" label="所属组织">
          <TreeSelector placeholder="请选择所属组织" />
        </Form.Item>
        <Form.Item name="roleIds" label="角色">
          <Select
            mode="multiple"
            placeholder="请选择角色"
            options={roleOptions}
            allowClear
          />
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

      {/* 重置密码弹窗 */}
      <Modal
        open={resetPwdOpen}
        title="重置密码"
        onOk={handleResetPwd}
        onCancel={() => setResetPwdOpen(false)}
        confirmLoading={resetPwdLoading}
        okText="确认重置"
        cancelText="取消"
        destroyOnClose
      >
        <Form form={resetPwdForm} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item
            name="newPassword"
            label="新密码"
            rules={[
              { required: true, message: '请输入新密码' },
              { min: 6, message: '密码不能少于6位' },
            ]}
          >
            <Input.Password placeholder="请输入新密码" />
          </Form.Item>
          <Form.Item
            name="confirmPassword"
            label="确认密码"
            dependencies={['newPassword']}
            rules={[
              { required: true, message: '请确认新密码' },
              ({ getFieldValue }) => ({
                validator(_, value) {
                  if (!value || getFieldValue('newPassword') === value) {
                    return Promise.resolve();
                  }
                  return Promise.reject(new Error('两次输入的密码不一致'));
                },
              }),
            ]}
          >
            <Input.Password placeholder="请再次输入新密码" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default UserList;
