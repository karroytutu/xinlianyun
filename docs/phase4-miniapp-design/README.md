# 小程序设计文档

> **文档版本**：V1.0
> **编制日期**：2026-04-01
> **适用范围**：快消品供应链ERP系统微信小程序商城

---

## 文档目录

| 文档 | 说明 |
|------|------|
| [c-end-api-spec.md](./c-end-api-spec.md) | C端API接口规范，包含认证、商品、客户、订单、营销等接口定义 |
| [miniapp-pages-spec.md](./miniapp-pages-spec.md) | 小程序页面与交互规范，包含页面路由、TabBar配置、交互流程、存储规范 |

---

## 设计概要

### C端API设计

- **路径隔离**：所有C端API使用 `/app/` 路径前缀
- **认证隔离**：C端使用微信授权登录，独立JWT Token
- **错误码规范**：C端专用错误码段 11xxxx
- **数据变更**：新增 `crm_customer_address` 和 `sys_wx_user_binding` 表

### 小程序技术方案

- **框架**：原生微信小程序
- **UI组件**：Vant Weapp
- **状态管理**：App实例globalData
- **本地存储**：购物车数据、Token、客户信息

### 主要功能模块

1. **首页**：轮播图、快捷入口、推荐商品
2. **分类**：商品分类浏览、搜索
3. **购物车**：商品管理、结算
4. **我的**：客户中心、订单入口
5. **订单**：订单查询、创建、取消、确认收货
6. **地址**：收货地址管理
7. **优惠券**：领取、使用

---

## 与现有系统对接

### 服务依赖

| 服务 | C端接口 |
|------|---------|
| system-svc | 微信登录、Token管理 |
| basics-svc | 商品浏览、分类、搜索 |
| crm-svc | 客户信息、收货地址 |
| order-svc | 订单创建、查询、操作 |
| marketing-svc | 促销活动、优惠券 |

### 网关路由

C端请求通过网关路由到各服务：

```
/api/app/auth/**     → system-svc
/api/app/products/** → basics-svc
/api/app/customer/** → crm-svc
/api/app/orders/**   → order-svc
/api/app/promotions/** → marketing-svc
```

---

## 参考文档

- [架构规范文档](../../.qoder/rules/erp-architecture-spec.md)
- [Phase3 服务设计](../phase3-service-design/)
- [微信小程序官方文档](https://developers.weixin.qq.com/miniprogram/dev/framework/)
- [Vant Weapp组件库](https://vant-contrib.gitee.io/vant-weapp/)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-04-01 | Qoder | 初始版本 |
