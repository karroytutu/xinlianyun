import { lazy, Suspense } from 'react';
import { createBrowserRouter, Navigate } from 'react-router-dom';
import type { RouteObject } from 'react-router-dom';
import { Spin } from 'antd';
import AuthGuard from './guards/AuthGuard';
import MainLayout from '@/layouts/MainLayout';
import Login from '@/pages/login/Login';
import Dashboard from '@/pages/dashboard/Dashboard';

// ========== 系统管理模块 ==========
const UserList = lazy(() => import('@/pages/system/users/UserList'));
const RoleList = lazy(() => import('@/pages/system/roles/RoleList'));
const MenuList = lazy(() => import('@/pages/system/menus/MenuList'));
const LogList = lazy(() => import('@/pages/system/logs/LogList'));

// ========== 基础资料模块 ==========
const ProductList = lazy(() => import('@/pages/basics/products/ProductList'));
const SkuList = lazy(() => import('@/pages/basics/products/SkuList'));
const SupplierList = lazy(() => import('@/pages/basics/suppliers/SupplierList'));
const WarehouseList = lazy(() => import('@/pages/basics/warehouses/WarehouseList'));
const OrganizationTree = lazy(() => import('@/pages/basics/organization/OrganizationTree'));

// ========== 客户关系模块 ==========
const CustomerList = lazy(() => import('@/pages/crm/customers/CustomerList'));
const ContactList = lazy(() => import('@/pages/crm/contacts/ContactList'));
const VisitList = lazy(() => import('@/pages/crm/visits/VisitList'));
const ComplaintList = lazy(() => import('@/pages/crm/complaints/ComplaintList'));

// ========== 订单管理模块 ==========
const SalesOrderList = lazy(() => import('@/pages/order/sales/SalesOrderList'));
const SalesOrderCreate = lazy(() => import('@/pages/order/sales/SalesOrderCreate'));
const SalesOrderDetail = lazy(() => import('@/pages/order/sales/SalesOrderDetail'));
const PurchaseOrderList = lazy(() => import('@/pages/order/purchase/PurchaseOrderList'));
const ReturnOrderList = lazy(() => import('@/pages/order/returns/ReturnOrderList'));

// ========== 仓储物流模块 ==========
const InboundList = lazy(() => import('@/pages/wms/inbound/InboundList'));
const OutboundList = lazy(() => import('@/pages/wms/outbound/OutboundList'));
const InventoryList = lazy(() => import('@/pages/wms/inventory/InventoryList'));

// ========== 财务管理模块 ==========
const ReceivableList = lazy(() => import('@/pages/finance/receivable/ReceivableList'));
const PayableList = lazy(() => import('@/pages/finance/payable/PayableList'));

// ========== 营销管理模块 ==========
const PromotionList = lazy(() => import('@/pages/marketing/promotions/PromotionList'));
const CouponList = lazy(() => import('@/pages/marketing/coupons/CouponList'));

// ========== 数据报表模块 ==========
const SalesReport = lazy(() => import('@/pages/report/sales/SalesReport'));
const InventoryReport = lazy(() => import('@/pages/report/inventory/InventoryReport'));

/**
 * 懒加载包装组件
 * 使用 Ant Design 的 Spin 组件作为 loading 状态
 */
const lazyLoad = (Component: React.LazyExoticComponent<React.FC>) => (
  <Suspense
    fallback={
      <div style={{ padding: 24, textAlign: 'center' }}>
        <Spin size="large" tip="页面加载中..." />
      </div>
    }
  >
    <Component />
  </Suspense>
);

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
          // ========== 系统管理模块 ==========
          {
            path: 'system/users',
            element: lazyLoad(UserList),
          },
          {
            path: 'system/roles',
            element: lazyLoad(RoleList),
          },
          {
            path: 'system/menus',
            element: lazyLoad(MenuList),
          },
          {
            path: 'system/logs',
            element: lazyLoad(LogList),
          },
          // ========== 基础资料模块 ==========
          {
            path: 'basics/products',
            element: lazyLoad(ProductList),
          },
          {
            path: 'basics/products/:productId/skus',
            element: lazyLoad(SkuList),
          },
          {
            path: 'basics/suppliers',
            element: lazyLoad(SupplierList),
          },
          {
            path: 'basics/warehouses',
            element: lazyLoad(WarehouseList),
          },
          {
            path: 'basics/organization',
            element: lazyLoad(OrganizationTree),
          },
          // ========== 客户关系模块 ==========
          {
            path: 'crm/customers',
            element: lazyLoad(CustomerList),
          },
          {
            path: 'crm/contacts',
            element: lazyLoad(ContactList),
          },
          {
            path: 'crm/visits',
            element: lazyLoad(VisitList),
          },
          {
            path: 'crm/complaints',
            element: lazyLoad(ComplaintList),
          },
          // ========== 订单管理模块 ==========
          {
            path: 'order/sales',
            element: lazyLoad(SalesOrderList),
          },
          {
            path: 'order/sales/create',
            element: lazyLoad(SalesOrderCreate),
          },
          {
            path: 'order/sales/:id',
            element: lazyLoad(SalesOrderDetail),
          },
          {
            path: 'order/sales/:id/edit',
            element: lazyLoad(SalesOrderCreate),
          },
          {
            path: 'order/purchase',
            element: lazyLoad(PurchaseOrderList),
          },
          {
            path: 'order/returns',
            element: lazyLoad(ReturnOrderList),
          },
          // ========== 仓储物流模块 ==========
          {
            path: 'wms/inbound',
            element: lazyLoad(InboundList),
          },
          {
            path: 'wms/outbound',
            element: lazyLoad(OutboundList),
          },
          {
            path: 'wms/inventory',
            element: lazyLoad(InventoryList),
          },
          // ========== 财务管理模块 ==========
          {
            path: 'finance/receivable',
            element: lazyLoad(ReceivableList),
          },
          {
            path: 'finance/payable',
            element: lazyLoad(PayableList),
          },
          // ========== 营销管理模块 ==========
          {
            path: 'marketing/promotions',
            element: lazyLoad(PromotionList),
          },
          {
            path: 'marketing/coupons',
            element: lazyLoad(CouponList),
          },
          // ========== 数据报表模块 ==========
          {
            path: 'report/sales',
            element: lazyLoad(SalesReport),
          },
          {
            path: 'report/inventory',
            element: lazyLoad(InventoryReport),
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
