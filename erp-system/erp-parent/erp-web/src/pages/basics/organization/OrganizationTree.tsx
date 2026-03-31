/**
 * 组织架构管理页面
 * 左侧组织树 + 右侧组织详情编辑
 */
import React, { useState, useEffect, useCallback } from 'react';
import { Row, Col, Card, Tree, Button, Space, Modal, message, Descriptions, Form, Input, InputNumber, Select, TreeSelect, Empty } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined, ApartmentOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';

import { FormModal, StatusTag, PermissionButton } from '@/components/common';
import { useForm } from '@/composables';
import {
  getOrganizationTree,
  getOrganization,
  createOrganization,
  updateOrganization,
  deleteOrganization,
} from '@/api/basics/organizationApi';
import type { Organization, CreateOrganizationParams, UpdateOrganizationParams } from '@/types/basics';
import { defaultStatusMaps } from '@/components/common/StatusTag';
import { OrgTypeEnum } from '@/types/basics';

// 组织状态映射
const orgStatusMap = defaultStatusMaps.enabled;

// 组织类型选项
const orgTypeOptions = [
  { label: '公司', value: OrgTypeEnum.COMPANY },
  { label: '部门', value: OrgTypeEnum.DEPARTMENT },
  { label: '小组', value: OrgTypeEnum.GROUP },
];

const OrganizationTree: React.FC = () => {
  const [form] = Form.useForm();

  // 组织树数据
  const [treeData, setTreeData] = useState<Organization[]>([]);
  const [loading, setLoading] = useState(false);
  const [selectedNode, setSelectedNode] = useState<Organization | null>(null);

  // 加载组织树
  const loadTree = useCallback(async () => {
    setLoading(true);
    try {
      const tree = await getOrganizationTree();
      setTreeData(tree);
    } catch (error) {
      console.error('加载组织树失败:', error);
      message.error('加载组织树失败');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadTree();
  }, [loadTree]);

  // 表单管理
  const {
    formOpen,
    formMode,
    formTitle,
    editingId,
    initialValues,
    loading: formLoading,
    openCreate,
    openEdit,
    closeForm,
    handleSubmit,
  } = useForm({
    createTitle: '新增组织',
    editTitle: '编辑组织',
    onSubmitCreate: async (values) => {
      const params: CreateOrganizationParams = {
        orgCode: values.orgCode,
        orgName: values.orgName,
        parentId: values.parentId,
        orgType: values.orgType,
        leaderName: values.leaderName,
        phone: values.phone,
        email: values.email,
        sortOrder: values.sortOrder || 0,
        remark: values.remark,
      };
      await createOrganization(params);
      message.success('创建成功');
    },
    onSubmitEdit: async (id, values) => {
      const params: UpdateOrganizationParams = {
        orgName: values.orgName,
        parentId: values.parentId,
        orgType: values.orgType,
        leaderName: values.leaderName,
        phone: values.phone,
        email: values.email,
        sortOrder: values.sortOrder,
        remark: values.remark,
        version: values.version,
      };
      await updateOrganization(id, params);
      message.success('更新成功');
    },
    onSuccess: () => {
      loadTree();
      if (formMode === 'edit' && selectedNode) {
        // 刷新选中的节点详情
        loadNodeDetail(selectedNode.id);
      }
    },
  });

  // 加载节点详情
  const loadNodeDetail = async (id: string) => {
    try {
      const org = await getOrganization(id);
      setSelectedNode(org);
    } catch (error) {
      console.error('加载组织详情失败:', error);
      message.error('加载组织详情失败');
    }
  };

  // 处理树节点选择
  const handleSelect = (selectedKeys: React.Key[]) => {
    if (selectedKeys.length > 0) {
      const id = selectedKeys[0] as string;
      loadNodeDetail(id);
    } else {
      setSelectedNode(null);
    }
  };

  // 新增子组织
  const handleAddChild = () => {
    if (!selectedNode) {
      message.warning('请先选择一个组织');
      return;
    }
    openCreate('新增子组织', {
      parentId: selectedNode.id,
      parentName: selectedNode.orgName,
    });
  };

  // 编辑当前组织
  const handleEdit = () => {
    if (!selectedNode) return;
    openEdit(selectedNode.id, {
      ...selectedNode,
      parentName: selectedNode.parentId ? undefined : undefined,
    });
  };

  // 删除当前组织
  const handleDelete = () => {
    if (!selectedNode) return;
    
    // 检查是否有子组织
    if (selectedNode.children && selectedNode.children.length > 0) {
      message.warning('该组织下存在子组织，无法删除');
      return;
    }

    Modal.confirm({
      title: '确认删除',
      content: `确定要删除组织"${selectedNode.orgName}"吗？此操作不可恢复。`,
      okType: 'danger',
      onOk: async () => {
        try {
          await deleteOrganization(selectedNode.id);
          message.success('删除成功');
          setSelectedNode(null);
          loadTree();
        } catch (error) {
          message.error('删除失败');
        }
      },
    });
  };

  // 转换组织树为 Tree 组件格式
  const convertToTreeData = (orgs: Organization[]): any[] => {
    return orgs.map((org) => ({
      key: org.id,
      title: (
        <span>
          <ApartmentOutlined style={{ marginRight: 4 }} />
          {org.orgName}
          <StatusTag 
            status={org.status} 
            statusMap={orgStatusMap} 
            style={{ marginLeft: 8, fontSize: 12 }}
          />
        </span>
      ),
      children: org.children ? convertToTreeData(org.children as Organization[]) : undefined,
    }));
  };

  // 转换组织树为 TreeSelect 组件格式（用于上级组织选择）
  const convertToTreeSelectData = (orgs: Organization[], excludeId?: string): any[] => {
    return orgs
      .filter((org) => org.id !== excludeId)
      .map((org) => ({
        value: org.id,
        title: org.orgName,
        disabled: org.status !== 1,
        children: org.children 
          ? convertToTreeSelectData(org.children as Organization[], excludeId) 
          : undefined,
      }));
  };

  // 组织类型名称
  const getOrgTypeName = (type: number) => {
    return orgTypeOptions.find(o => o.value === type)?.label || '-';
  };

  return (
    <Row gutter={16} style={{ height: '100%' }}>
      {/* 左侧组织树 */}
      <Col span={8}>
        <Card
          title="组织架构"
          size="small"
          extra={
            <Space>
              <PermissionButton
                permission="basics:organization:create"
                type="text"
                size="small"
                icon={<PlusOutlined />}
                onClick={() => openCreate('新增顶级组织')}
              >
                新增
              </PermissionButton>
              <Button
                type="text"
                size="small"
                icon={<ReloadOutlined />}
                onClick={loadTree}
                loading={loading}
              >
                刷新
              </Button>
            </Space>
          }
          style={{ height: '100%', overflow: 'auto' }}
          bodyStyle={{ padding: '12px 0' }}
        >
          {treeData.length > 0 ? (
            <Tree
              showLine
              defaultExpandAll
              selectedKeys={selectedNode ? [selectedNode.id] : []}
              treeData={convertToTreeData(treeData)}
              onSelect={handleSelect}
              style={{ padding: '0 12px' }}
            />
          ) : (
            <Empty description="暂无组织数据" style={{ padding: 24 }} />
          )}
        </Card>
      </Col>

      {/* 右侧组织详情 */}
      <Col span={16}>
        <Card
          title={selectedNode ? selectedNode.orgName : '组织详情'}
          size="small"
          extra={
            selectedNode && (
              <Space>
                <PermissionButton
                  permission="basics:organization:create"
                  icon={<PlusOutlined />}
                  onClick={handleAddChild}
                >
                  新增子组织
                </PermissionButton>
                <PermissionButton
                  permission="basics:organization:edit"
                  icon={<EditOutlined />}
                  onClick={handleEdit}
                >
                  编辑
                </PermissionButton>
                <PermissionButton
                  permission="basics:organization:delete"
                  danger
                  icon={<DeleteOutlined />}
                  onClick={handleDelete}
                >
                  删除
                </PermissionButton>
              </Space>
            )
          }
          style={{ height: '100%' }}
        >
          {selectedNode ? (
            <Descriptions
              bordered
              column={2}
              size="small"
              labelStyle={{ width: 100 }}
            >
              <Descriptions.Item label="组织编码">
                {selectedNode.orgCode}
              </Descriptions.Item>
              <Descriptions.Item label="组织名称">
                {selectedNode.orgName}
              </Descriptions.Item>
              <Descriptions.Item label="组织类型">
                {getOrgTypeName(selectedNode.orgType)}
              </Descriptions.Item>
              <Descriptions.Item label="状态">
                <StatusTag status={selectedNode.status} statusMap={orgStatusMap} />
              </Descriptions.Item>
              <Descriptions.Item label="负责人">
                {selectedNode.leaderName || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="联系电话">
                {selectedNode.phone || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="邮箱">
                {selectedNode.email || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="排序号">
                {selectedNode.sortOrder}
              </Descriptions.Item>
              <Descriptions.Item label="层级深度">
                第 {selectedNode.level} 级
              </Descriptions.Item>
              <Descriptions.Item label="创建时间">
                {selectedNode.createdAt 
                  ? dayjs(selectedNode.createdAt).format('YYYY-MM-DD HH:mm:ss') 
                  : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="备注" span={2}>
                {selectedNode.remark || '-'}
              </Descriptions.Item>
            </Descriptions>
          ) : (
            <Empty
              description="请在左侧选择一个组织节点"
              style={{ padding: 48 }}
            />
          )}
        </Card>
      </Col>

      {/* 新增/编辑表单弹窗 */}
      <FormModal
        open={formOpen}
        title={formTitle}
        mode={formMode}
        initialValues={initialValues}
        onSubmit={handleSubmit}
        onCancel={closeForm}
        loading={formLoading}
        width={560}
        form={form}
      >
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item
              name="orgCode"
              label="组织编码"
              rules={[{ required: true, message: '请输入组织编码' }]}
            >
              <Input placeholder="请输入组织编码" disabled={formMode === 'edit'} />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="orgName"
              label="组织名称"
              rules={[{ required: true, message: '请输入组织名称' }]}
            >
              <Input placeholder="请输入组织名称" />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="parentId" label="上级组织">
              <TreeSelect
                placeholder="请选择上级组织（不选为顶级）"
                treeData={convertToTreeSelectData(treeData, editingId || undefined)}
                treeDefaultExpandAll
                allowClear
                showSearch
                treeNodeFilterProp="title"
              />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item
              name="orgType"
              label="组织类型"
              rules={[{ required: true, message: '请选择组织类型' }]}
            >
              <Select placeholder="请选择组织类型" options={orgTypeOptions} />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="leaderName" label="负责人">
              <Input placeholder="请输入负责人姓名" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="sortOrder" label="排序号" initialValue={0}>
              <InputNumber
                placeholder="请输入排序号"
                min={0}
                style={{ width: '100%' }}
              />
            </Form.Item>
          </Col>
        </Row>
        <Row gutter={16}>
          <Col span={12}>
            <Form.Item name="phone" label="联系电话">
              <Input placeholder="请输入联系电话" />
            </Form.Item>
          </Col>
          <Col span={12}>
            <Form.Item name="email" label="邮箱">
              <Input placeholder="请输入邮箱" />
            </Form.Item>
          </Col>
        </Row>
        <Form.Item name="remark" label="备注">
          <Input.TextArea rows={2} placeholder="请输入备注" />
        </Form.Item>
        <Form.Item name="parentName" hidden>
          <Input />
        </Form.Item>
        <Form.Item name="version" hidden>
          <Input />
        </Form.Item>
      </FormModal>
    </Row>
  );
};

export default OrganizationTree;
