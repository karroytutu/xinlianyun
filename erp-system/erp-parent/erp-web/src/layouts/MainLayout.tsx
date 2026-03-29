import { useState } from 'react';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import {
  Layout,
  Menu,
  Button,
  Avatar,
  Dropdown,
  Space,
  Typography,
  theme,
} from 'antd';
import {
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  DashboardOutlined,
  SettingOutlined,
  DatabaseOutlined,
  TeamOutlined,
  ShoppingCartOutlined,
  ShopOutlined,
  DollarOutlined,
  GiftOutlined,
  BarChartOutlined,
  UserOutlined,
  LogoutOutlined,
  DownOutlined,
} from '@ant-design/icons';
import type { MenuProps } from 'antd';
import type { RootState } from '@/store';
import { logout } from '@/store/modules/authSlice';

const { Header, Sider, Content } = Layout;
const { Title, Text } = Typography;

// 菜单项配置
const menuItems: MenuProps['items'] = [
  {
    key: '/dashboard',
    icon: <DashboardOutlined />,
    label: '首页仪表板',
  },
  {
    key: 'system',
    icon: <SettingOutlined />,
    label: '系统管理',
    children: [
      { key: '/system/users', label: '用户管理' },
      { key: '/system/roles', label: '角色管理' },
      { key: '/system/menus', label: '菜单管理' },
    ],
  },
  {
    key: 'basics',
    icon: <DatabaseOutlined />,
    label: '基础资料',
    children: [
      { key: '/basics/products', label: '商品管理' },
      { key: '/basics/suppliers', label: '供应商管理' },
      { key: '/basics/warehouses', label: '仓库管理' },
    ],
  },
  {
    key: 'crm',
    icon: <TeamOutlined />,
    label: '客户关系',
    children: [
      { key: '/crm/customers', label: '客户管理' },
      { key: '/crm/contacts', label: '联系人管理' },
    ],
  },
  {
    key: 'order',
    icon: <ShoppingCartOutlined />,
    label: '订单管理',
    children: [
      { key: '/order/sales', label: '销售订单' },
      { key: '/order/purchase', label: '采购订单' },
    ],
  },
  {
    key: 'wms',
    icon: <ShopOutlined />,
    label: '仓储物流',
    children: [
      { key: '/wms/inbound', label: '入库管理' },
      { key: '/wms/outbound', label: '出库管理' },
      { key: '/wms/inventory', label: '库存管理' },
    ],
  },
  {
    key: 'finance',
    icon: <DollarOutlined />,
    label: '财务管理',
    children: [
      { key: '/finance/receivable', label: '应收管理' },
      { key: '/finance/payable', label: '应付管理' },
    ],
  },
  {
    key: 'marketing',
    icon: <GiftOutlined />,
    label: '营销管理',
    children: [
      { key: '/marketing/promotions', label: '促销活动' },
      { key: '/marketing/coupons', label: '优惠券管理' },
    ],
  },
  {
    key: 'report',
    icon: <BarChartOutlined />,
    label: '数据报表',
    children: [
      { key: '/report/sales', label: '销售报表' },
      { key: '/report/inventory', label: '库存报表' },
    ],
  },
];

/**
 * 主布局组件
 * - 左侧Sider：可折叠侧边栏，显示菜单
 * - 顶部Header：显示系统名称、用户信息、退出登录
 * - 中间Content：渲染子路由
 */
const MainLayout: React.FC = () => {
  const [collapsed, setCollapsed] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();
  const dispatch = useDispatch();
  const { userInfo } = useSelector((state: RootState) => state.auth);

  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken();

  // 处理菜单点击
  const handleMenuClick: MenuProps['onClick'] = (e) => {
    navigate(e.key);
  };

  // 处理退出登录
  const handleLogout = () => {
    dispatch(logout());
    navigate('/login');
  };

  // 用户下拉菜单
  const userMenuItems: MenuProps['items'] = [
    {
      key: 'profile',
      icon: <UserOutlined />,
      label: '个人中心',
    },
    {
      key: 'settings',
      icon: <SettingOutlined />,
      label: '系统设置',
    },
    {
      type: 'divider',
    },
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
      danger: true,
      onClick: handleLogout,
    },
  ];

  return (
    <Layout style={{ minHeight: '100vh' }}>
      {/* 左侧侧边栏 */}
      <Sider
        trigger={null}
        collapsible
        collapsed={collapsed}
        theme="light"
        style={{
          boxShadow: '2px 0 8px rgba(0,0,0,0.05)',
        }}
      >
        {/* Logo区域 */}
        <div
          style={{
            height: 64,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            borderBottom: '1px solid #f0f0f0',
          }}
        >
          {collapsed ? (
            <Title level={4} style={{ margin: 0, color: '#1890ff' }}>
              ERP
            </Title>
          ) : (
            <Title level={5} style={{ margin: 0, color: '#1890ff' }}>
              快消品供应链ERP
            </Title>
          )}
        </div>

        {/* 菜单 */}
        <Menu
          mode="inline"
          selectedKeys={[location.pathname]}
          openKeys={collapsed ? [] : undefined}
          items={menuItems}
          onClick={handleMenuClick}
          style={{ borderRight: 0 }}
        />
      </Sider>

      <Layout>
        {/* 顶部Header */}
        <Header
          style={{
            padding: '0 24px',
            background: colorBgContainer,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            boxShadow: '0 2px 8px rgba(0,0,0,0.05)',
          }}
        >
          {/* 左侧：折叠按钮 */}
          <Button
            type="text"
            icon={collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
            onClick={() => setCollapsed(!collapsed)}
            style={{
              fontSize: '16px',
              width: 64,
              height: 64,
            }}
          />

          {/* 右侧：用户信息 */}
          <Dropdown menu={{ items: userMenuItems }} placement="bottomRight">
            <Space style={{ cursor: 'pointer' }}>
              <Avatar icon={<UserOutlined />} />
              <Text>{userInfo?.realName || userInfo?.username || '管理员'}</Text>
              <DownOutlined style={{ fontSize: 12 }} />
            </Space>
          </Dropdown>
        </Header>

        {/* 内容区域 */}
        <Content
          style={{
            margin: 24,
            padding: 24,
            background: colorBgContainer,
            borderRadius: borderRadiusLG,
            minHeight: 280,
            overflow: 'auto',
          }}
        >
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
};

export default MainLayout;
