import config from '../config/index';
import { storageGet, storageSet } from './storage';

const CART_DATA_KEY = config.cartDataKey.replace('erp_', '');
const CART_UPDATE_TIME_KEY = config.cartUpdateTimeKey.replace('erp_', '');

/** 保存购物车数据（同步全局和存储） */
function saveCart(cartData: ICartItem[]): void {
  const app = getApp<IAppOption>();
  if (app) {
    app.globalData.cartData = cartData;
    app.updateCartCount();
  }
  storageSet(CART_DATA_KEY, cartData);
  storageSet(CART_UPDATE_TIME_KEY, Date.now());
}

/**
 * 获取购物车数据
 */
export function getCart(): ICartItem[] {
  const app = getApp<IAppOption>();
  // 优先从全局数据取（性能更好）
  if (app && app.globalData.cartData.length > 0) {
    return app.globalData.cartData;
  }
  return storageGet<ICartItem[]>(CART_DATA_KEY) || [];
}

/**
 * 设置购物车数据（完整替换）
 */
export function setCart(cartData: ICartItem[]): void {
  saveCart(cartData);
}

/**
 * 清空购物车
 */
export function clearCart(): void {
  saveCart([]);
}

/**
 * 加入购物车
 * @param item 购物车商品（需包含 skuId 等基本信息）
 * @param quantity 数量，默认 1
 */
export function addToCart(
  item: Omit<ICartItem, 'selected' | 'addedAt'>,
  quantity = 1
): ICartItem[] {
  const cart = getCart();
  const existIndex = cart.findIndex((i) => i.skuId === item.skuId);

  if (existIndex > -1) {
    // 已存在，累加数量
    cart[existIndex].quantity = Math.min(
      cart[existIndex].quantity + quantity,
      config.maxCartItemQty
    );
  } else {
    // 新增
    cart.push({
      ...item,
      quantity,
      selected: true,
      addedAt: Date.now(),
    } as ICartItem);
  }

  saveCart(cart);
  return cart;
}

/**
 * 更新商品数量
 * @param skuId SKU ID
 * @param quantity 新数量，<=0 时删除该商品
 */
export function updateQuantity(
  skuId: number | string,
  quantity: number
): ICartItem[] {
  const cart = getCart();
  const index = cart.findIndex((i) => i.skuId === skuId);

  if (index > -1) {
    if (quantity <= 0) {
      cart.splice(index, 1);
    } else {
      cart[index].quantity = Math.min(quantity, config.maxCartItemQty);
    }
    saveCart(cart);
  }

  return cart;
}

/**
 * 从购物车移除商品
 */
export function removeFromCart(skuId: number | string): ICartItem[] {
  const cart = getCart();
  const index = cart.findIndex((i) => i.skuId === skuId);

  if (index > -1) {
    cart.splice(index, 1);
    saveCart(cart);
  }

  return cart;
}

/**
 * 切换商品选中状态
 */
export function toggleSelect(skuId: number | string): ICartItem[] {
  const cart = getCart();
  const index = cart.findIndex((i) => i.skuId === skuId);

  if (index > -1) {
    cart[index].selected = !cart[index].selected;
    saveCart(cart);
  }

  return cart;
}

/**
 * 全选 / 取消全选
 */
export function toggleSelectAll(selected: boolean): ICartItem[] {
  const cart = getCart();
  cart.forEach((item) => {
    item.selected = selected;
  });
  saveCart(cart);
  return cart;
}

/**
 * 获取选中的商品
 */
export function getSelectedItems(): ICartItem[] {
  return getCart().filter((item) => item.selected);
}

/**
 * 计算购物车商品总数量（不区分是否选中）
 */
export function getCartCount(): number {
  return getCart().reduce((sum, item) => sum + item.quantity, 0);
}

/**
 * 计算选中商品总金额
 */
export function calculateTotalAmount(): number {
  const selectedItems = getSelectedItems();
  return selectedItems.reduce(
    (total, item) => total + item.salePrice * item.quantity,
    0
  );
}
