import { getCustomerInfo, isLoggedIn, logout } from '../../../utils/auth';
import { getOrderCount } from '../../../api/order';
import { formatPrice } from '../../../utils/util';

/** 个人中心页面（TabBar页面） */
Page({
  data: {
    /** 是否已登录 */
    isLoggedIn: false,
    /** 客户信息 */
    customerInfo: null as ICustomerInfo | null,
    /** 订单数量统计 */
    orderCount: {
      pendingCount: 0,
      confirmedCount: 0,
      deliveringCount: 0,
      completedCount: 0,
    } as IOrderCount,
    /** 是否正在加载 */
    loading: false,
  },

  /**
   * 页面显示时触发（TabBar页面使用onShow刷新数据）
   */
  onShow() {
    this.checkLoginStatus();
    if (this.data.isLoggedIn) {
      this.loadOrderCount();
    }
  },

  /**
   * 检查登录状态
   */
  checkLoginStatus() {
    const loggedIn = isLoggedIn();
    const customerInfo = getCustomerInfo();
    
    this.setData({
      isLoggedIn: loggedIn,
      customerInfo,
    });
  },

  /**
   * 加载订单数量统计
   */
  async loadOrderCount() {
    try {
      const res = await getOrderCount();
      this.setData({ orderCount: res.data });
    } catch (error) {
      console.error('获取订单数量失败', error);
    }
  },

  /**
   * 跳转登录页
   */
  handleLogin() {
    wx.navigateTo({
      url: '/pages/auth/login?redirect=pages/user/index',
    });
  },

  /**
   * 跳转订单列表
   */
  handleOrderList(e: WechatMiniprogram.TouchEvent) {
    const { status } = e.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/order/list?status=${status || ''}`,
    });
  },

  /**
   * 跳转地址管理
   */
  handleAddressList() {
    if (!this.checkLogin()) return;
    wx.navigateTo({
      url: '/pages/address/list',
    });
  },

  /**
   * 跳转优惠券列表
   */
  handleCouponList() {
    if (!this.checkLogin()) return;
    wx.navigateTo({
      url: '/pages/coupon/list',
    });
  },

  /**
   * 跳转我的优惠券
   */
  handleMyCoupon() {
    if (!this.checkLogin()) return;
    wx.navigateTo({
      url: '/pages/coupon/mine',
    });
  },

  /**
   * 联系客服
   */
  handleContactService() {
    wx.showModal({
      title: '联系客服',
      content: '客服热线：400-888-8888\n工作时间：09:00-18:00',
      confirmText: '拨打电话',
      success: (res) => {
        if (res.confirm) {
          wx.makePhoneCall({
            phoneNumber: '4008888888',
          });
        }
      },
    });
  },

  /**
   * 关于我们
   */
  handleAboutUs() {
    wx.showModal({
      title: '关于我们',
      content: 'ERP商城 - 快消品供应链采购平台\n\n版本：1.0.0\n© 2026 ERP商城 版权所有',
      showCancel: false,
    });
  },

  /**
   * 退出登录
   */
  handleLogout() {
    wx.showModal({
      title: '退出登录',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          logout();
          this.setData({
            isLoggedIn: false,
            customerInfo: null,
            orderCount: {
              pendingCount: 0,
              confirmedCount: 0,
              deliveringCount: 0,
              completedCount: 0,
            },
          });
          wx.showToast({ title: '已退出登录', icon: 'success' });
        }
      },
    });
  },

  /**
   * 检查登录状态，未登录则跳转登录页
   */
  checkLogin(): boolean {
    if (!this.data.isLoggedIn) {
      wx.showModal({
        title: '提示',
        content: '请先登录',
        success: (res) => {
          if (res.confirm) {
            this.handleLogin();
          }
        },
      });
      return false;
    }
    return true;
  },

  /**
   * 格式化价格
   */
  formatPrice(price: number): string {
    return formatPrice(price);
  },
});
