import Toast from '@vant/weapp/toast/toast';
import Dialog from '@vant/weapp/dialog/dialog';
import {
  getCart,
  setCart,
  updateQuantity,
  removeFromCart,
  toggleSelect,
  toggleSelectAll,
  getSelectedItems,
  calculateTotalAmount,
  getCartCount,
} from '../../../utils/cart';
import { formatPrice } from '../../../utils/util';
import { isLoggedIn } from '../../../utils/auth';

/** 购物车页面（TabBar页面） */
Page({
  data: {
    /** 购物车数据 */
    cartItems: [] as ICartItem[],
    /** 是否全选 */
    isAllSelected: false,
    /** 已选数量 */
    selectedCount: 0,
    /** 合计金额 */
    totalAmount: 0,
    /** 是否编辑模式 */
    isEditMode: false,
    /** 是否登录 */
    isLoggedIn: false,
    /** 是否加载中 */
    loading: false,
  },

  /**
   * 页面显示时触发（TabBar页面使用onShow刷新数据）
   */
  onShow() {
    this.setData({ isLoggedIn: isLoggedIn() });
    this.loadCartData();
  },

  /**
   * 加载购物车数据
   */
  loadCartData() {
    const cartItems = getCart();
    const { isAllSelected, selectedCount, totalAmount } = this.calculateCart(cartItems);
    this.setData({
      cartItems,
      isAllSelected,
      selectedCount,
      totalAmount,
    });
  },

  /**
   * 计算购物车统计信息
   */
  calculateCart(cartItems: ICartItem[]) {
    const selectedItems = cartItems.filter((item) => item.selected);
    const isAllSelected = cartItems.length > 0 && selectedItems.length === cartItems.length;
    const selectedCount = selectedItems.reduce((sum, item) => sum + item.quantity, 0);
    const totalAmount = selectedItems.reduce((sum, item) => sum + item.salePrice * item.quantity, 0);
    return { isAllSelected, selectedCount, totalAmount };
  },

  /**
   * 切换编辑模式
   */
  toggleEditMode() {
    this.setData({
      isEditMode: !this.data.isEditMode,
    });
  },

  /**
   * 商品数量变化
   */
  handleStepperChange(e: WechatMiniprogram.TouchEvent) {
    const { skuId } = e.currentTarget.dataset;
    const { detail: quantity } = e;
    const cartItems = updateQuantity(skuId, quantity);
    this.updateCartData(cartItems);
  },

  /**
   * 切换单个商品选中状态
   */
  handleItemSelect(e: WechatMiniprogram.TouchEvent) {
    const { skuId } = e.currentTarget.dataset;
    const cartItems = toggleSelect(skuId);
    this.updateCartData(cartItems);
  },

  /**
   * 全选/取消全选
   */
  handleSelectAll() {
    const newSelected = !this.data.isAllSelected;
    const cartItems = toggleSelectAll(newSelected);
    this.updateCartData(cartItems);
  },

  /**
   * 更新购物车数据
   */
  updateCartData(cartItems: ICartItem[]) {
    const { isAllSelected, selectedCount, totalAmount } = this.calculateCart(cartItems);
    this.setData({
      cartItems,
      isAllSelected,
      selectedCount,
      totalAmount,
    });
  },

  /**
   * 左滑删除
   */
  handleSwipeDelete(e: WechatMiniprogram.TouchEvent) {
    const { skuId } = e.currentTarget.dataset;
    Dialog.confirm({
      title: '提示',
      message: '确定删除该商品吗？',
    }).then(() => {
      const cartItems = removeFromCart(skuId);
      this.updateCartData(cartItems);
      Toast.success('删除成功');
    }).catch(() => {
      // 取消删除
    });
  },

  /**
   * 批量删除选中商品
   */
  handleBatchDelete() {
    const selectedItems = getSelectedItems();
    if (selectedItems.length === 0) {
      Toast.fail('请选择要删除的商品');
      return;
    }
    Dialog.confirm({
      title: '提示',
      message: `确定删除选中的 ${selectedItems.length} 种商品吗？`,
    }).then(() => {
      const cart = getCart();
      const newCart = cart.filter((item) => !item.selected);
      setCart(newCart);
      this.updateCartData(newCart);
      Toast.success('删除成功');
    }).catch(() => {
      // 取消删除
    });
  },

  /**
   * 去结算
   */
  handleSubmit() {
    if (!this.data.isLoggedIn) {
      wx.showModal({
        title: '提示',
        content: '请先登录',
        confirmText: '去登录',
        success: (res) => {
          if (res.confirm) {
            wx.navigateTo({
              url: '/pages/auth/login?redirect=pages/cart/index',
            });
          }
        },
      });
      return;
    }

    const selectedItems = getSelectedItems();
    if (selectedItems.length === 0) {
      Toast.fail('请选择要结算的商品');
      return;
    }

    // 将选中商品信息存储到全局变量，供订单确认页使用
    const app = getApp<IAppOption>();
    if (app) {
      app.globalData.cartData = getCart();
    }

    // 跳转到订单确认页，传递选中商品的skuId列表
    const skuIds = selectedItems.map((item) => item.skuId).join(',');
    wx.navigateTo({
      url: `/pages/order/create?skuIds=${encodeURIComponent(skuIds)}`,
    });
  },

  /**
   * 去逛逛（空购物车状态）
   */
  handleGoShopping() {
    wx.switchTab({ url: '/pages/index/index' });
  },

  /**
   * 点击商品跳转详情
   */
  handleItemTap(e: WechatMiniprogram.TouchEvent) {
    const { productId } = e.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/product/detail?id=${productId}`,
    });
  },

  /**
   * 格式化价格
   */
  formatPrice(price: number): string {
    return formatPrice(price);
  },
});
