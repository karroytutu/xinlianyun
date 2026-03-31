# 小程序页面与交互规范

> **文档版本**：V1.0
> **编制日期**：2026-04-01
> **适用范围**：快消品供应链ERP系统微信小程序商城

---

## 1. 技术方案

### 1.1 技术栈选型

| 技术项 | 选型 | 版本 | 说明 |
|--------|------|------|------|
| 小程序框架 | 原生微信小程序 | - | 性能最优，无额外学习成本 |
| UI组件库 | Vant Weapp | 1.11.x | 轻量、可靠的小程序UI组件库 |
| 状态管理 | 小程序全局数据 | - | 利用App实例的globalData |
| 请求封装 | 自定义封装 | - | 基于wx.request封装 |
| 构建工具 | 微信开发者工具 | 最新版 | 官方IDE |

### 1.2 项目目录结构

```
miniprogram/
├── app.js                      # 小程序入口
├── app.json                    # 小程序全局配置
├── app.wxss                    # 全局样式
├── sitemap.json                # 站点地图配置
│
├── components/                 # 公共组件
│   ├── cart-bar/               # 购物车栏组件
│   ├── product-card/           # 商品卡片组件
│   ├── order-card/             # 订单卡片组件
│   ├── empty-state/            # 空状态组件
│   ├── loading/                # 加载组件
│   └── search-bar/             # 搜索栏组件
│
├── pages/                      # 页面
│   ├── index/                  # 首页
│   ├── category/               # 分类页
│   ├── cart/                   # 购物车页
│   ├── user/                   # 我的页面
│   ├── product/                # 商品详情
│   ├── order/                  # 订单相关
│   ├── address/                # 地址管理
│   └── coupon/                 # 优惠券相关
│
├── utils/                      # 工具函数
│   ├── request.js              # 请求封装
│   ├── auth.js                 # 认证相关
│   ├── cart.js                 # 购物车操作
│   ├── util.js                 # 通用工具
│   └── validator.js            # 数据校验
│
├── config/                     # 配置文件
│   ├── index.js                # 配置入口
│   ├── api.js                  # API地址配置
│   └── constants.js            # 常量定义
│
├── assets/                     # 静态资源
│   ├── images/                 # 图片资源
│   └── icons/                  # 图标资源
│
└── miniprogram_npm/            # npm包（构建后）
    └── @vant/weapp/
```

### 1.3 依赖配置

**project.config.json：**

```json
{
  "setting": {
    "packNpmManually": true,
    "packNpmRelationList": [
      {
        "packageJsonPath": "./package.json",
        "miniprogramNpmDistDir": "./miniprogram/"
      }
    ],
    "es6": true,
    "enhance": true,
    "postcss": true,
    "minified": true
  },
  "compileType": "miniprogram",
  "libVersion": "3.3.4",
  "appid": "wxXXXXXXXXXXXXXXXX",
  "projectname": "erp-miniapp"
}
```

**package.json：**

```json
{
  "name": "erp-miniapp",
  "version": "1.0.0",
  "dependencies": {
    "@vant/weapp": "^1.11.8"
  }
}
```

---

## 2. 页面路由表

### 2.1 页面清单

| 序号 | 页面路径 | 页面名称 | 是否TabBar | 功能说明 |
|------|----------|----------|------------|----------|
| 1 | pages/index/index | 首页 | 是 | 商品推荐、轮播图、快捷入口 |
| 2 | pages/category/index | 分类页 | 是 | 商品分类浏览、搜索 |
| 3 | pages/cart/index | 购物车 | 是 | 购物车管理、结算 |
| 4 | pages/user/index | 我的 | 是 | 个人中心、订单入口 |
| 5 | pages/product/detail | 商品详情 | 否 | 商品信息、SKU选择、加购 |
| 6 | pages/product/list | 商品列表 | 否 | 商品搜索、筛选、排序 |
| 7 | pages/order/list | 订单列表 | 否 | 订单查询、状态筛选 |
| 8 | pages/order/detail | 订单详情 | 否 | 订单详细信息 |
| 9 | pages/order/create | 确认订单 | 否 | 下单确认、地址选择 |
| 10 | pages/address/list | 地址列表 | 否 | 收货地址管理 |
| 11 | pages/address/edit | 地址编辑 | 否 | 新增/编辑地址 |
| 12 | pages/coupon/list | 优惠券列表 | 否 | 可领取优惠券 |
| 13 | pages/coupon/mine | 我的优惠券 | 否 | 已领取优惠券 |
| 14 | pages/auth/login | 登录授权 | 否 | 微信授权登录 |
| 15 | pages/customer/profile | 客户资料 | 否 | 客户信息查看/编辑 |

### 2.2 app.json 配置

```json
{
  "pages": [
    "pages/index/index",
    "pages/category/index",
    "pages/cart/index",
    "pages/user/index",
    "pages/product/detail",
    "pages/product/list",
    "pages/order/list",
    "pages/order/detail",
    "pages/order/create",
    "pages/address/list",
    "pages/address/edit",
    "pages/coupon/list",
    "pages/coupon/mine",
    "pages/auth/login",
    "pages/customer/profile"
  ],
  "window": {
    "backgroundTextStyle": "light",
    "navigationBarBackgroundColor": "#1890ff",
    "navigationBarTitleText": "ERP商城",
    "navigationBarTextStyle": "white"
  },
  "tabBar": {
    "color": "#999999",
    "selectedColor": "#1890ff",
    "backgroundColor": "#ffffff",
    "borderStyle": "black",
    "list": [
      {
        "pagePath": "pages/index/index",
        "text": "首页",
        "iconPath": "assets/icons/home.png",
        "selectedIconPath": "assets/icons/home-active.png"
      },
      {
        "pagePath": "pages/category/index",
        "text": "分类",
        "iconPath": "assets/icons/category.png",
        "selectedIconPath": "assets/icons/category-active.png"
      },
      {
        "pagePath": "pages/cart/index",
        "text": "购物车",
        "iconPath": "assets/icons/cart.png",
        "selectedIconPath": "assets/icons/cart-active.png"
      },
      {
        "pagePath": "pages/user/index",
        "text": "我的",
        "iconPath": "assets/icons/user.png",
        "selectedIconPath": "assets/icons/user-active.png"
      }
    ]
  },
  "usingComponents": {
    "van-button": "@vant/weapp/button/index",
    "van-cell": "@vant/weapp/cell/index",
    "van-cell-group": "@vant/weapp/cell-group/index",
    "van-icon": "@vant/weapp/icon/index",
    "van-image": "@vant/weapp/image/index",
    "van-loading": "@vant/weapp/loading/index",
    "van-nav-bar": "@vant/weapp/nav-bar/index",
    "van-tab": "@vant/weapp/tab/index",
    "van-tabs": "@vant/weapp/tabs/index",
    "van-tag": "@vant/weapp/tag/index",
    "van-toast": "@vant/weapp/toast/index",
    "van-dialog": "@vant/weapp/dialog/index",
    "van-action-sheet": "@vant/weapp/action-sheet/index",
    "van-stepper": "@vant/weapp/stepper/index",
    "van-submit-bar": "@vant/weapp/submit-bar/index",
    "van-card": "@vant/weapp/card/index",
    "van-empty": "@vant/weapp/empty/index",
    "van-field": "@vant/weapp/field/index",
    "van-area": "@vant/weapp/area/index",
    "van-popup": "@vant/weapp/popup/index",
    "van-picker": "@vant/weapp/picker/index",
    "van-swipe-cell": "@vant/weapp/swipe-cell/index",
    "van-count-down": "@vant/weapp/count-down/index"
  },
  "permission": {
    "scope.userLocation": {
      "desc": "您的位置信息将用于获取配送范围"
    }
  },
  "requiredPrivateInfos": [
    "chooseAddress",
    "getLocation"
  ]
}
```

---

## 3. TabBar 配置

### 3.1 TabBar 样式规范

| 属性 | 值 | 说明 |
|------|------|------|
| 背景色 | #ffffff | 白色背景 |
| 默认文字色 | #999999 | 灰色 |
| 选中文字色 | #1890ff | 主题蓝色 |
| 图标尺寸 | 24px × 24px | 推荐尺寸 |
| 文字大小 | 10px | 固定大小 |
| 高度 | 50px | 默认高度 |

### 3.2 TabBar 图标

| Tab | 图标 | 选中图标 | 说明 |
|-----|------|----------|------|
| 首页 | home.png | home-active.png | 房屋图标 |
| 分类 | category.png | category-active.png | 四宫格图标 |
| 购物车 | cart.png | cart-active.png | 购物车图标 |
| 我的 | user.png | user-active.png | 用户图标 |

### 3.3 购物车角标

购物车TabBar需要显示角标，数量为购物车中商品总数量：

```javascript
// 设置TabBar角标
setCartBadge(count) {
  if (count > 0) {
    wx.setTabBarBadge({
      index: 2, // 购物车TabBar索引
      text: count > 99 ? '99+' : String(count)
    });
  } else {
    wx.removeTabBarBadge({
      index: 2
    });
  }
}
```

---

## 4. 页面交互流程

### 4.1 登录流程

```
┌─────────────────────────────────────────────────────────────────┐
│                        登录流程图                                │
└─────────────────────────────────────────────────────────────────┘

┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
│ 启动小程序 │───▶│检查Token │───▶│ Token有效│───▶│ 进入首页 │
└─────────┘    └────┬────┘    └─────────┘    └─────────┘
                    │
                    │ Token无效/过期
                    ▼
               ┌─────────┐
               │ 显示授权 │
               │  登录页面 │
               └────┬────┘
                    │
                    │ 点击授权登录
                    ▼
               ┌─────────┐    ┌─────────────┐
               │wx.login │───▶│ 获取code    │
               │获取code  │    └──────┬──────┘
               └─────────┘           │
                                     │ 调用后端接口
                                     ▼
                              ┌─────────────┐
                              │POST /app/auth│
                              │  /wx-login   │
                              └──────┬──────┘
                                     │
                    ┌────────────────┴────────────────┐
                    │                                  │
                    ▼                                  ▼
               ┌─────────┐                      ┌─────────┐
               │ 登录成功 │                      │ 登录失败 │
               │ 保存Token│                      │ 提示错误 │
               └────┬────┘                      └─────────┘
                    │
                    ▼
               ┌─────────┐
               │ 进入首页 │
               └─────────┘
```

**登录页面交互说明：**

1. 用户打开小程序，自动检查本地Token
2. Token有效：直接进入首页
3. Token无效/过期：显示登录授权页
4. 用户点击「微信授权登录」按钮
5. 调用wx.login()获取code
6. 将code发送到后端进行登录
7. 登录成功：保存Token，进入首页
8. 登录失败：显示错误提示，引导重试

### 4.2 下单流程

```
┌─────────────────────────────────────────────────────────────────┐
│                        下单流程图                                │
└─────────────────────────────────────────────────────────────────┘

┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│  浏览商品    │───▶│ 加入购物车   │───▶│ 购物车页面   │
│  选择SKU    │    │             │    │             │
└─────────────┘    └─────────────┘    └──────┬──────┘
                                             │
                                             │ 选择商品结算
                                             ▼
                                      ┌─────────────┐
                                      │  确认订单页  │
                                      └──────┬──────┘
                                             │
                    ┌────────────────────────┴────────────────────────┐
                    │                                                  │
                    ▼                                                  ▼
               ┌─────────────┐                                   ┌─────────────┐
               │ 选择收货地址 │                                   │ 选择优惠券  │
               └──────┬──────┘                                   └──────┬──────┘
                      │                                                  │
                      └─────────────────────┬────────────────────────────┘
                                            │
                                            ▼
                                      ┌─────────────┐
                                      │  提交订单    │
                                      └──────┬──────┘
                                             │
                    ┌────────────────────────┴────────────────────────┐
                    │                                                  │
                    ▼                                                  ▼
               ┌─────────────┐                                   ┌─────────────┐
               │  下单成功    │                                   │  下单失败    │
               │  显示订单号  │                                   │  显示错误    │
               └──────┬──────┘                                   └─────────────┘
                      │
                      ▼
               ┌─────────────┐
               │ 订单详情页  │
               └─────────────┘
```

**确认订单页面交互说明：**

1. 从购物车选择商品，点击「结算」进入确认订单页
2. 显示已选商品列表、收货地址、优惠券选择
3. 用户可修改收货地址（点击地址区域跳转地址选择页）
4. 用户可选择优惠券（点击优惠券区域跳转优惠券选择页）
5. 计算并显示订单金额：商品金额 + 运费 - 优惠
6. 点击「提交订单」按钮
7. 校验：地址是否选择、库存是否充足
8. 校验通过：提交订单，跳转订单详情
9. 校验失败：提示错误信息

### 4.3 购物车流程

```
┌─────────────────────────────────────────────────────────────────┐
│                        购物车流程图                              │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                         购物车页面                               │
│  ┌───────────────────────────────────────────────────────────┐  │
│  │ [全选]  编辑                                              │  │
│  ├───────────────────────────────────────────────────────────┤  │
│  │ ☑ 商品1                              [ - ]  2  [ + ]      │  │
│  │   图片  名称规格                   ¥3.50           删除   │  │
│  ├───────────────────────────────────────────────────────────┤  │
│  │ ☐ 商品2                              [ - ]  1  [ + ]      │  │
│  │   图片  名称规格                   ¥6.00           删除   │  │
│  ├───────────────────────────────────────────────────────────┤  │
│  │ 合计: ¥13.00                          结算(2)            │  │
│  └───────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
```

**购物车操作说明：**

| 操作 | 交互 | 说明 |
|------|------|------|
| 添加商品 | 点击「加入购物车」 | 商品添加成功，Toast提示，TabBar角标+1 |
| 修改数量 | 点击加减按钮 | 实时更新金额，同步本地存储 |
| 删除商品 | 左滑删除/点击删除 | 二次确认后删除，更新角标 |
| 全选/取消 | 点击全选框 | 批量选中/取消选中 |
| 编辑模式 | 点击「编辑」 | 显示删除按钮，隐藏结算按钮 |
| 结算 | 点击「结算」 | 校验选中商品，跳转确认订单 |

---

## 5. 本地存储规范

### 5.1 存储Key规范

| Key | 类型 | 说明 | 过期时间 |
|-----|------|------|----------|
| token | String | JWT Token | 随Token过期 |
| refreshToken | String | 刷新Token | 30天 |
| customerInfo | Object | 客户基本信息 | 7天 |
| cartData | Array | 购物车数据 | 永久 |
| cartUpdateTime | Number | 购物车更新时间戳 | - |
| searchHistory | Array | 搜索历史 | 30天 |
| userSettings | Object | 用户设置 | 永久 |

### 5.2 存储数据结构

**customerInfo：**

```json
{
  "id": 1234567890123456789,
  "customerCode": "C202604010001",
  "customerName": "幸福超市",
  "phone": "13800138000",
  "avatar": "https://xxx.com/avatar.png",
  "status": 2,
  "availableCredit": 38000.00
}
```

**cartData：**

```json
[
  {
    "skuId": 3000000000000001,
    "skuCode": "P001-500ml",
    "skuName": "可口可乐500ml",
    "productId": 2000000000000001,
    "productCode": "P001",
    "productName": "可口可乐",
    "mainImage": "https://xxx.com/coke.png",
    "spec": "500ml/瓶",
    "unit": "瓶",
    "salePrice": 3.50,
    "quantity": 2,
    "selected": true,
    "stockQty": 1000,
    "addedAt": 1712000000000
  }
]
```

**searchHistory：**

```json
["可口可乐", "雪碧", "方便面"]
```

### 5.3 存储工具函数

```javascript
// utils/storage.js

const STORAGE_PREFIX = 'erp_';

/**
 * 设置存储
 */
function set(key, value, expireDays = 0) {
  const data = {
    value: value,
    expireTime: expireDays > 0 ? Date.now() + expireDays * 24 * 60 * 60 * 1000 : 0
  };
  wx.setStorageSync(STORAGE_PREFIX + key, JSON.stringify(data));
}

/**
 * 获取存储
 */
function get(key) {
  const dataStr = wx.getStorageSync(STORAGE_PREFIX + key);
  if (!dataStr) return null;
  
  try {
    const data = JSON.parse(dataStr);
    // 检查是否过期
    if (data.expireTime && data.expireTime < Date.now()) {
      wx.removeStorageSync(STORAGE_PREFIX + key);
      return null;
    }
    return data.value;
  } catch (e) {
    return null;
  }
}

/**
 * 移除存储
 */
function remove(key) {
  wx.removeStorageSync(STORAGE_PREFIX + key);
}

/**
 * 清空所有存储
 */
function clear() {
  const res = wx.getStorageInfoSync();
  res.keys.forEach(key => {
    if (key.startsWith(STORAGE_PREFIX)) {
      wx.removeStorageSync(key);
    }
  });
}

module.exports = {
  set,
  get,
  remove,
  clear
};
```

---

## 6. 全局状态管理

### 6.1 App实例全局数据

```javascript
// app.js

App({
  globalData: {
    // 认证相关
    token: null,
    refreshToken: null,
    customerInfo: null,
    isLoggedIn: false,
    
    // 购物车相关
    cartCount: 0,
    cartData: [],
    
    // 系统配置
    systemInfo: null,
    isIphoneX: false,
    
    // 业务数据
    defaultAddress: null,
    lastOrderTime: null
  },

  onLaunch() {
    // 初始化系统信息
    this.initSystemInfo();
    
    // 检查登录状态
    this.checkLoginStatus();
    
    // 加载购物车数据
    this.loadCartData();
  },

  // 初始化系统信息
  initSystemInfo() {
    const systemInfo = wx.getSystemInfoSync();
    this.globalData.systemInfo = systemInfo;
    this.globalData.isIphoneX = /iPhone X|iPhone 11|iPhone 12|iPhone 13|iPhone 14/.test(systemInfo.model);
  },

  // 检查登录状态
  checkLoginStatus() {
    const token = storage.get('token');
    const customerInfo = storage.get('customerInfo');
    
    if (token && customerInfo) {
      this.globalData.token = token;
      this.globalData.customerInfo = customerInfo;
      this.globalData.isLoggedIn = true;
    }
  },

  // 加载购物车数据
  loadCartData() {
    const cartData = storage.get('cartData') || [];
    this.globalData.cartData = cartData;
    this.updateCartCount();
  },

  // 更新购物车数量
  updateCartCount() {
    const count = this.globalData.cartData.reduce((sum, item) => sum + item.quantity, 0);
    this.globalData.cartCount = count;
    this.setCartBadge(count);
  },

  // 设置TabBar角标
  setCartBadge(count) {
    if (count > 0) {
      wx.setTabBarBadge({
        index: 2,
        text: count > 99 ? '99+' : String(count)
      });
    } else {
      wx.removeTabBarBadge({ index: 2 });
    }
  }
});
```

### 6.2 页面获取全局数据

```javascript
// 页面中获取全局数据
const app = getApp();

Page({
  data: {
    isLoggedIn: false,
    cartCount: 0
  },

  onShow() {
    this.setData({
      isLoggedIn: app.globalData.isLoggedIn,
      cartCount: app.globalData.cartCount
    });
  }
});
```

### 6.3 全局数据更新通知

使用页面生命周期函数监听全局数据变化：

```javascript
// 页面监听全局数据变化
Page({
  onShow() {
    // 每次页面显示时重新获取最新数据
    const app = getApp();
    this.setData({
      cartCount: app.globalData.cartCount
    });
  }
});
```

---

## 7. 页面详细设计

### 7.1 首页（pages/index/index）

**页面结构：**

```
┌─────────────────────────────────────┐
│          搜索栏（跳转搜索页）          │
├─────────────────────────────────────┤
│                                     │
│        轮播图（自动播放）              │
│                                     │
├─────────────────────────────────────┤
│  ┌───────┐ ┌───────┐ ┌───────┐     │
│  │ 快捷1 │ │ 快捷2 │ │ 快捷3 │ ... │
│  │ 新品  │ │ 特价  │ │ 热销  │     │
│  └───────┘ └───────┘ └───────┘     │
├─────────────────────────────────────┤
│          热销推荐                    │
│  ┌─────────┐ ┌─────────┐           │
│  │ 商品卡片 │ │ 商品卡片 │           │
│  │ 图片+名称│ │ 图片+名称│           │
│  │ +价格   │ │ +价格   │           │
│  └─────────┘ └─────────┘           │
│  ┌─────────┐ ┌─────────┐           │
│  │ 商品卡片 │ │ 商品卡片 │           │
│  └─────────┘ └─────────┘           │
├─────────────────────────────────────┤
│          新品推荐                    │
│  ... 同上 ...                       │
└─────────────────────────────────────┘
```

**页面功能：**

| 功能 | 说明 |
|------|------|
| 搜索栏 | 点击跳转商品搜索页 |
| 轮播图 | 展示促销活动，点击跳转对应页面 |
| 快捷入口 | 新品、特价、热销、优惠券等快捷入口 |
| 热销推荐 | 展示热销商品列表 |
| 新品推荐 | 展示新品商品列表 |

**API调用：**

| API | 说明 |
|-----|------|
| GET /app/banners | 获取轮播图 |
| GET /app/products/recommend?type=hot | 获取热销推荐 |
| GET /app/products/recommend?type=new | 获取新品推荐 |

---

### 7.2 分类页（pages/category/index）

**页面结构：**

```
┌─────────────────────────────────────┐
│          搜索栏                      │
├──────────────┬──────────────────────┤
│              │                      │
│   分类列表    │      商品列表        │
│              │                      │
│  ┌────────┐  │  ┌────────────────┐  │
│  │ 饮料   │◀─│  │ 商品卡片       │  │
│  └────────┘  │  │ 图片+名称+价格 │  │
│  ┌────────┐  │  └────────────────┘  │
│  │ 零食   │  │  ┌────────────────┐  │
│  └────────┘  │  │ 商品卡片       │  │
│  ┌────────┐  │  └────────────────┘  │
│  │ 日用品 │  │                      │
│  └────────┘  │                      │
│     ...      │         ...          │
│              │                      │
└──────────────┴──────────────────────┘
```

**页面功能：**

| 功能 | 说明 |
|------|------|
| 分类导航 | 左侧显示分类列表，点击切换右侧商品 |
| 商品列表 | 右侧显示选中分类的商品列表 |
| 搜索 | 点击搜索栏跳转搜索页 |
| 加入购物车 | 商品卡片显示加购按钮 |

**API调用：**

| API | 说明 |
|-----|------|
| GET /app/categories | 获取分类树 |
| GET /app/products?categoryId={id} | 获取分类下商品 |

---

### 7.3 购物车页（pages/cart/index）

**页面结构：**

```
┌─────────────────────────────────────┐
│  购物车(3)                    编辑   │
├─────────────────────────────────────┤
│                                     │
│  ☑ ┌─────────────────────────────┐ │
│    │ 图片  可口可乐500ml          │ │
│    │       规格: 500ml/瓶         │ │
│    │       ¥3.50      [-]2[+]  删 │ │
│    └─────────────────────────────┘ │
│                                     │
│  ☑ ┌─────────────────────────────┐ │
│    │ 图片  百事可乐500ml          │ │
│    │       规格: 500ml/瓶         │ │
│    │       ¥3.00      [-]1[+]  删 │ │
│    └─────────────────────────────┘ │
│                                     │
├─────────────────────────────────────┤
│  ☑ 全选      合计: ¥10.00   结算(3) │
└─────────────────────────────────────┘
```

**页面功能：**

| 功能 | 说明 |
|------|------|
| 商品列表 | 显示购物车中所有商品 |
| 数量修改 | 点击加减按钮修改数量 |
| 删除商品 | 左滑或点击删除按钮删除 |
| 全选/取消 | 批量选择商品 |
| 结算 | 选中商品后点击结算 |

**交互规则：**

| 场景 | 行为 |
|------|------|
| 购物车为空 | 显示空状态，引导去购物 |
| 商品库存不足 | 灰色显示，提示「库存不足」 |
| 商品已下架 | 灰色显示，提示「已下架」 |
| 数量修改 | 实时更新合计金额，本地存储 |
| 结算校验 | 未选中商品提示「请选择商品」 |

---

### 7.4 我的页面（pages/user/index）

**页面结构：**

```
┌─────────────────────────────────────┐
│  ┌─────────────────────────────────┐│
│  │  头像      幸福超市              ││
│  │           客户编码: C2026...     ││
│  │           信用额度: ¥38,000可用  ││
│  └─────────────────────────────────┘│
├─────────────────────────────────────┤
│         ┌─────┬─────┬─────┐        │
│         │待确认│待配送│已完成│        │
│   订单   │  3  │  5  │  15 │        │
│         └─────┴─────┴─────┘        │
│              全部订单 >              │
├─────────────────────────────────────┤
│  ┌─────────────────────────────────┐│
│  │ 📍  收货地址               >   ││
│  ├─────────────────────────────────┤│
│  │ 🎫  优惠券                 >   ││
│  ├─────────────────────────────────┤│
│  │ 📞  联系客服               >   ││
│  ├─────────────────────────────────┤│
│  │ ⚙️  设置                   >   ││
│  └─────────────────────────────────┘│
└─────────────────────────────────────┘
```

**页面功能：**

| 功能 | 说明 |
|------|------|
| 用户信息 | 显示客户名称、编码、信用额度 |
| 订单入口 | 快捷进入不同状态订单列表 |
| 收货地址 | 管理收货地址 |
| 优惠券 | 查看可领取和已领优惠券 |
| 联系客服 | 拨打客服电话 |
| 设置 | 退出登录等 |

**API调用：**

| API | 说明 |
|-----|------|
| GET /app/auth/profile | 获取客户信息 |
| GET /app/orders/count | 获取订单数量统计 |

---

### 7.5 商品详情页（pages/product/detail）

**页面结构：**

```
┌─────────────────────────────────────┐
│            商品大图轮播              │
│            指示器：1/5               │
├─────────────────────────────────────┤
│  可口可乐                            │
│  ¥3.50 起                            │
│  已售 1500件                         │
├─────────────────────────────────────┤
│  ┌─────────────────────────────────┐│
│  │ 规格                          > ││
│  │   可口可乐500ml                 ││
│  └─────────────────────────────────┘│
├─────────────────────────────────────┤
│  ┌─────────────────────────────────┐│
│  │ 促销                          > ││
│  │   满100减10                     ││
│  └─────────────────────────────────┘│
├─────────────────────────────────────┤
│  商品详情                            │
│  ┌─────────────────────────────────┐│
│  │ 品名: 可口可乐                   ││
│  │ 品牌: Coca-Cola                 ││
│  │ 产地: 中国                       ││
│  │ 规格: 500ml/瓶                   ││
│  │ ...                             ││
│  └─────────────────────────────────┘│
│  [详情图片...]                       │
├─────────────────────────────────────┤
│  [客服] [购物车]   加入购物车  立即购买│
└─────────────────────────────────────┘
```

**页面功能：**

| 功能 | 说明 |
|------|------|
| 商品图片 | 轮播展示商品图片 |
| 商品信息 | 名称、价格、销量 |
| 规格选择 | 点击弹出SKU选择弹窗 |
| 促销信息 | 显示当前有效的促销活动 |
| 商品详情 | 商品参数和详情图片 |
| 底部操作栏 | 客服、购物车、加购、购买 |

**SKU选择弹窗：**

```
┌─────────────────────────────────────┐
│  [图片]  可口可乐                    │
│  ¥3.50     库存: 1000件             │
├─────────────────────────────────────┤
│  规格                                │
│  ┌──────┐ ┌──────┐ ┌──────┐        │
│  │500ml │ │ 1L   │ │ 2L   │        │
│  │(选中)│ │      │ │      │        │
│  └──────┘ └──────┘ └──────┘        │
├─────────────────────────────────────┤
│  购买数量                            │
│           [ - ]  1  [ + ]           │
├─────────────────────────────────────┤
│            确定                      │
└─────────────────────────────────────┘
```

---

### 7.6 订单列表页（pages/order/list）

**页面结构：**

```
┌─────────────────────────────────────┐
│  ┌───────┬───────┬───────┬───────┐ │
│  │ 全部  │待确认 │待配送 │已完成 │ │
│  └───────┴───────┴───────┴───────┘ │
├─────────────────────────────────────┤
│  ┌─────────────────────────────────┐│
│  │ 订单号: SO202604010001          ││
│  │ ┌─────────────────────────────┐ ││
│  │ │ 图片  可口可乐500ml  x50    │ ││
│  │ │       ¥3.50                 │ ││
│  │ └─────────────────────────────┘ ││
│  │ ┌─────────────────────────────┐ ││
│  │ │ 图片  百事可乐500ml  x30    │ ││
│  │ │       ¥3.00                 │ ││
│  │ └─────────────────────────────┘ ││
│  │ 共2件商品   合计: ¥345.00      ││
│  │ 订单状态: 已确认               ││
│  │ [取消订单]         [再次购买]  ││
│  └─────────────────────────────────┘│
│  ...                                │
└─────────────────────────────────────┘
```

**Tab页签：**

| Tab | orderStatus | 说明 |
|-----|-------------|------|
| 全部 | - | 显示所有订单 |
| 待确认 | 1 | 待审核订单 |
| 待配送 | 3 | 已确认待配送 |
| 已完成 | 5 | 已完成订单 |

---

### 7.7 地址管理页（pages/address/list）

**页面结构：**

```
┌─────────────────────────────────────┐
│                        + 新增地址    │
├─────────────────────────────────────┤
│  ┌─────────────────────────────────┐│
│  │ 李四  13900139000         [默认]││
│  │ 浙江省杭州市西湖区文三路100号    ││
│  │                        编辑 删除││
│  └─────────────────────────────────┘│
│  ┌─────────────────────────────────┐│
│  │ 王五  13900139001               ││
│  │ 浙江省杭州市滨江区江南大道200号  ││
│  │             设为默认  编辑 删除 ││
│  └─────────────────────────────────┘│
└─────────────────────────────────────┘
```

**交互操作：**

| 操作 | 说明 |
|------|------|
| 新增 | 点击右上角「新增地址」跳转编辑页 |
| 编辑 | 点击「编辑」跳转编辑页 |
| 删除 | 点击「删除」二次确认后删除 |
| 设为默认 | 点击「设为默认」更新默认地址 |
| 选择 | 从订单确认页进入时，点击选择地址返回 |

---

## 8. 请求封装规范

### 8.1 请求工具封装

```javascript
// utils/request.js

const app = getApp();
const BASE_URL = 'https://erp.example.com/api';

/**
 * 请求封装
 */
function request(options) {
  return new Promise((resolve, reject) => {
    const { url, method = 'GET', data, header = {}, showLoading = true } = options;
    
    // 显示加载提示
    if (showLoading) {
      wx.showLoading({ title: '加载中...', mask: true });
    }
    
    // 添加认证头
    const token = app.globalData.token;
    if (token) {
      header['Authorization'] = `Bearer ${token}`;
    }
    header['Content-Type'] = 'application/json';
    header['X-Client-Type'] = 'miniprogram';
    
    wx.request({
      url: BASE_URL + url,
      method,
      data,
      header,
      success(res) {
        if (showLoading) wx.hideLoading();
        
        // 处理响应
        if (res.statusCode === 200) {
          if (res.data.code === 200) {
            resolve(res.data);
          } else if (res.data.code === 110002 || res.data.code === 110003) {
            // Token失效，跳转登录
            handleTokenExpired();
            reject(res.data);
          } else {
            // 业务错误
            wx.showToast({ title: res.data.message, icon: 'none' });
            reject(res.data);
          }
        } else {
          wx.showToast({ title: '网络错误', icon: 'none' });
          reject(res);
        }
      },
      fail(err) {
        if (showLoading) wx.hideLoading();
        wx.showToast({ title: '网络错误', icon: 'none' });
        reject(err);
      }
    });
  });
}

/**
 * 处理Token过期
 */
function handleTokenExpired() {
  const app = getApp();
  app.globalData.isLoggedIn = false;
  app.globalData.token = null;
  app.globalData.customerInfo = null;
  
  // 清除本地存储
  storage.remove('token');
  storage.remove('refreshToken');
  storage.remove('customerInfo');
  
  // 跳转登录页
  wx.redirectTo({ url: '/pages/auth/login' });
}

/**
 * GET请求
 */
function get(url, params = {}, options = {}) {
  // 构建查询字符串
  const queryString = Object.keys(params)
    .filter(key => params[key] !== undefined && params[key] !== null)
    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
    .join('&');
  
  const fullUrl = queryString ? `${url}?${queryString}` : url;
  
  return request({ url: fullUrl, method: 'GET', ...options });
}

/**
 * POST请求
 */
function post(url, data = {}, options = {}) {
  return request({ url, method: 'POST', data, ...options });
}

/**
 * PUT请求
 */
function put(url, data = {}, options = {}) {
  return request({ url, method: 'PUT', data, ...options });
}

/**
 * DELETE请求
 */
function del(url, options = {}) {
  return request({ url, method: 'DELETE', ...options });
}

module.exports = {
  request,
  get,
  post,
  put,
  del
};
```

### 8.2 API模块化

```javascript
// config/api.js

const api = {
  // 认证相关
  auth: {
    wxLogin: '/app/auth/wx-login',
    refresh: '/app/auth/refresh',
    profile: '/app/auth/profile'
  },
  
  // 商品相关
  product: {
    categories: '/app/categories',
    list: '/app/products',
    detail: '/app/products',
    recommend: '/app/products/recommend',
    banners: '/app/banners'
  },
  
  // 客户相关
  customer: {
    profile: '/app/customer/profile',
    addressList: '/app/customer/addresses',
    addressDetail: '/app/customer/addresses'
  },
  
  // 订单相关
  order: {
    list: '/app/orders',
    detail: '/app/orders',
    create: '/app/orders',
    cancel: '/app/orders', // /{id}/cancel
    confirmReceipt: '/app/orders/confirm-receipt',
    count: '/app/orders/count'
  },
  
  // 营销相关
  marketing: {
    promotions: '/app/promotions',
    couponList: '/app/coupons',
    couponClaim: '/app/coupons', // /{id}/claim
    couponMine: '/app/coupons/mine'
  }
};

module.exports = api;
```

---

## 9. 购物车工具函数

```javascript
// utils/cart.js

const app = getApp();
const storage = require('./storage');

/**
 * 获取购物车数据
 */
function getCart() {
  return app.globalData.cartData || [];
}

/**
 * 保存购物车数据
 */
function saveCart(cartData) {
  app.globalData.cartData = cartData;
  storage.set('cartData', cartData);
  storage.set('cartUpdateTime', Date.now());
  app.updateCartCount();
}

/**
 * 添加商品到购物车
 */
function addItem(item) {
  const cart = getCart();
  const existIndex = cart.findIndex(i => i.skuId === item.skuId);
  
  if (existIndex > -1) {
    // 已存在，增加数量
    cart[existIndex].quantity += item.quantity;
  } else {
    // 不存在，添加新商品
    cart.push({
      ...item,
      selected: true,
      addedAt: Date.now()
    });
  }
  
  saveCart(cart);
  return cart;
}

/**
 * 更新商品数量
 */
function updateQuantity(skuId, quantity) {
  const cart = getCart();
  const index = cart.findIndex(i => i.skuId === skuId);
  
  if (index > -1) {
    if (quantity <= 0) {
      // 数量为0，删除商品
      cart.splice(index, 1);
    } else {
      cart[index].quantity = quantity;
    }
    saveCart(cart);
  }
  
  return cart;
}

/**
 * 删除商品
 */
function removeItem(skuId) {
  const cart = getCart();
  const index = cart.findIndex(i => i.skuId === skuId);
  
  if (index > -1) {
    cart.splice(index, 1);
    saveCart(cart);
  }
  
  return cart;
}

/**
 * 切换商品选中状态
 */
function toggleSelect(skuId) {
  const cart = getCart();
  const index = cart.findIndex(i => i.skuId === skuId);
  
  if (index > -1) {
    cart[index].selected = !cart[index].selected;
    saveCart(cart);
  }
  
  return cart;
}

/**
 * 全选/取消全选
 */
function toggleSelectAll(selected) {
  const cart = getCart();
  cart.forEach(item => {
    item.selected = selected;
  });
  saveCart(cart);
  return cart;
}

/**
 * 获取选中商品
 */
function getSelectedItems() {
  const cart = getCart();
  return cart.filter(item => item.selected);
}

/**
 * 计算选中商品总金额
 */
function calculateTotalAmount() {
  const selectedItems = getSelectedItems();
  return selectedItems.reduce((total, item) => {
    return total + item.salePrice * item.quantity;
  }, 0);
}

/**
 * 清空购物车
 */
function clearCart() {
  saveCart([]);
}

module.exports = {
  getCart,
  saveCart,
  addItem,
  updateQuantity,
  removeItem,
  toggleSelect,
  toggleSelectAll,
  getSelectedItems,
  calculateTotalAmount,
  clearCart
};
```

---

## 10. 参考文档

- [微信小程序官方文档](https://developers.weixin.qq.com/miniprogram/dev/framework/)
- [Vant Weapp组件库](https://vant-contrib.gitee.io/vant-weapp/)
- [C端API接口规范](./c-end-api-spec.md)
- [架构规范文档](../../.qoder/rules/erp-architecture-spec.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-04-01 | Qoder | 初始版本 |
