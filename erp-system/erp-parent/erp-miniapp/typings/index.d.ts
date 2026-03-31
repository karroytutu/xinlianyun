/// <reference path="./wx/index.d.ts" />

/**
 * 全局数据类型定义
 */
interface IAppOption {
  globalData: {
    token: string | null;
    refreshToken: string | null;
    customerInfo: ICustomerInfo | null;
    isLoggedIn: boolean;
    cartCount: number;
    cartData: ICartItem[];
    systemInfo: WechatMiniprogram.SystemInfo | null;
    isIphoneX: boolean;
    defaultAddress: IAddress | null;
    lastOrderTime: number | null;
  };
  updateCartCount(): void;
  setCartBadge(count: number): void;
}

/**
 * 客户信息
 */
interface ICustomerInfo {
  id: number | string;
  customerCode: string;
  customerName: string;
  phone: string;
  avatar?: string;
  status: number;
  availableCredit: number;
}

/**
 * 购物车商品
 */
interface ICartItem {
  skuId: number | string;
  skuCode: string;
  skuName: string;
  productId: number | string;
  productCode: string;
  productName: string;
  mainImage: string;
  spec: string;
  unit: string;
  salePrice: number;
  quantity: number;
  selected: boolean;
  stockQty: number;
  addedAt: number;
}

/**
 * 收货地址
 */
interface IAddress {
  id: number | string;
  contactName: string;
  contactPhone: string;
  province: string;
  city: string;
  district: string;
  detailAddress: string;
  isDefault: boolean;
  fullAddress?: string;
}

/**
 * API 响应结构
 */
interface IApiResponse<T = any> {
  code: number;
  message: string;
  data: T;
  timestamp: string;
}

/**
 * 分页数据结构
 */
interface IPageResult<T = any> {
  records: T[];
  total: number;
  size: number;
  current: number;
  pages: number;
}

/**
 * 商品分类
 */
interface ICategory {
  id: number | string;
  categoryCode: string;
  categoryName: string;
  parentId: number | string | null;
  sortOrder: number;
  iconUrl?: string;
  children?: ICategory[];
}

/**
 * 商品 SKU
 */
interface IProductSku {
  skuId: number | string;
  skuCode: string;
  skuName: string;
  spec: string;
  unit: string;
  salePrice: number;
  stockQty: number;
  mainImage?: string;
}

/**
 * 商品信息
 */
interface IProduct {
  productId: number | string;
  productCode: string;
  productName: string;
  categoryId: number | string;
  categoryName: string;
  brandName?: string;
  mainImage: string;
  images?: string[];
  description?: string;
  minPrice: number;
  maxPrice: number;
  skuList?: IProductSku[];
}

/**
 * 订单商品项
 */
interface IOrderItem {
  skuId: number | string;
  skuCode: string;
  skuName: string;
  spec: string;
  unit: string;
  quantity: number;
  salePrice: number;
  totalAmount: number;
  mainImage: string;
}

/**
 * 订单信息
 */
interface IOrder {
  orderId: number | string;
  orderNo: string;
  orderStatus: number;
  orderStatusText: string;
  totalAmount: number;
  discountAmount: number;
  payableAmount: number;
  contactName: string;
  contactPhone: string;
  deliveryAddress: string;
  remark?: string;
  createdAt: string;
  items: IOrderItem[];
}

/**
 * 订单数量统计
 */
interface IOrderCount {
  allCount: number;
  pendingCount: number;
  confirmedCount: number;
  deliveringCount: number;
  completedCount: number;
}

/**
 * 省市区数据项
 */
interface IAreaItem {
  code: string;
  name: string;
}
