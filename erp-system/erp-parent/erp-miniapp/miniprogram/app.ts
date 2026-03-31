import { getToken, getCustomerInfo, isLoggedIn } from './utils/auth';
import { getCart } from './utils/cart';

// eslint-disable-next-line @typescript-eslint/no-empty-interface
interface IApp extends IAppOption {}

const app: IApp = {
  globalData: {
    token: null,
    refreshToken: null,
    customerInfo: null,
    isLoggedIn: false,
    cartCount: 0,
    cartData: [],
    systemInfo: null,
    isIphoneX: false,
    defaultAddress: null,
    lastOrderTime: null,
  },

  onLaunch() {
    // 初始化系统信息
    this.initSystemInfo();
    // 检查登录状态
    this.checkLoginStatus();
    // 加载购物车数据
    this.loadCartData();
  },

  /** 初始化系统信息 */
  initSystemInfo(this: WechatMiniprogram.App.Instance<IApp>) {
    try {
      const systemInfo = wx.getSystemInfoSync();
      this.globalData.systemInfo = systemInfo;
      this.globalData.isIphoneX =
        /iPhone X|iPhone 11|iPhone 12|iPhone 13|iPhone 14|iPhone 15/.test(
          systemInfo.model || ''
        );
    } catch (e) {
      console.error('获取系统信息失败', e);
    }
  },

  /** 检查登录状态 */
  checkLoginStatus(this: WechatMiniprogram.App.Instance<IApp>) {
    const token = getToken();
    const customerInfo = getCustomerInfo();

    if (token && customerInfo) {
      this.globalData.token = token;
      this.globalData.customerInfo = customerInfo;
      this.globalData.isLoggedIn = true;
    }
  },

  /** 加载购物车数据 */
  loadCartData(this: WechatMiniprogram.App.Instance<IApp>) {
    const cartData = getCart();
    this.globalData.cartData = cartData;
    this.updateCartCount();
  },

  /** 更新购物车数量 */
  updateCartCount(this: WechatMiniprogram.App.Instance<IApp>) {
    const count = this.globalData.cartData.reduce(
      (sum: number, item: ICartItem) => sum + item.quantity,
      0
    );
    this.globalData.cartCount = count;
    this.setCartBadge(count);
  },

  /** 设置 TabBar 角标 */
  setCartBadge(count: number) {
    if (count > 0) {
      wx.setTabBarBadge({
        index: 2,
        text: count > 99 ? '99+' : String(count),
      });
    } else {
      wx.removeTabBarBadge({ index: 2 });
    }
  },
};

App(app);
