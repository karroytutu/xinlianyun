import { createBrowserRouter, Navigate } from 'react-router-dom';
import type { RouteObject } from 'react-router-dom';
import AuthGuard from './guards/AuthGuard';
import MainLayout from '@/layouts/MainLayout';
import Login from '@/pages/login/Login';
import Dashboard from '@/pages/dashboard/Dashboard';

/**
 * 路由配置
 * 公开路由：/login
 * 受保护路由（需要AuthGuard）：/ -> MainLayout包裹
 */
const routes: RouteObject[] = [
  // 公开路由 - 登录页
  {
    path: '/login',
    element: <Login />,
  },
  // 受保护路由 - 需要认证
  {
    element: <AuthGuard />,
    children: [
      {
        path: '/',
        element: <MainLayout />,
        children: [
          // 默认首页 - 仪表板
          {
            index: true,
            element: <Navigate to="/dashboard" replace />,
          },
          {
            path: 'dashboard',
            element: <Dashboard />,
          },
          // 系统管理模块
          {
            path: 'system/users',
            element: <div>用户管理（开发中）</div>,
          },
          {
            path: 'system/roles',
            element: <div>角色管理（开发中）</div>,
          },
          {
            path: 'system/menus',
            element: <div>菜单管理（开发中）</div>,
          },
          // 基础资料模块
          {
            path: 'basics/products',
            element: <div>商品管理（开发中）</div>,
          },
          {
            path: 'basics/suppliers',
            element: <div>供应商管理（开发中）</div>,
          },
          {
            path: 'basics/warehouses',
            element: <div>仓库管理（开发中）</div>,
          },
          // 客户关系模块
          {
            path: 'crm/customers',
            element: <div>客户管理（开发中）</div>,
          },
          {
            path: 'crm/contacts',
            element: <div>联系人管理（开发中）</div>,
          },
          // 订单管理模块
          {
            path: 'order/sales',
            element: <div>销售订单（开发中）</div>,
          },
          {
            path: 'order/purchase',
            element: <div>采购订单（开发中）</div>,
          },
          // 仓储物流模块
          {
            path: 'wms/inbound',
            element: <div>入库管理（开发中）</div>,
          },
          {
            path: 'wms/outbound',
            element: <div>出库管理（开发中）</div>,
          },
          {
            path: 'wms/inventory',
            element: <div>库存管理（开发中）</div>,
          },
          // 财务管理模块
          {
            path: 'finance/receivable',
            element: <div>应收管理（开发中）</div>,
          },
          {
            path: 'finance/payable',
            element: <div>应付管理（开发中）</div>,
          },
          // 营销管理模块
          {
            path: 'marketing/promotions',
            element: <div>促销活动（开发中）</div>,
          },
          {
            path: 'marketing/coupons',
            element: <div>优惠券管理（开发中）</div>,
          },
          // 数据报表模块
          {
            path: 'report/sales',
            element: <div>销售报表（开发中）</div>,
          },
          {
            path: 'report/inventory',
            element: <div>库存报表（开发中）</div>,
          },
          // 404页面
          {
            path: '*',
            element: <div style={{ padding: 24, textAlign: 'center' }}>404 - 页面不存在</div>,
          },
        ],
      },
    ],
  },
];

// 创建路由实例
const router = createBrowserRouter(routes);

export default router;
