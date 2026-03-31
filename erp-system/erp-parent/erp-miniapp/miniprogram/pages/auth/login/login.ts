import { wxLogin } from '../../../api/auth';
import { setToken, setRefreshToken, setCustomerInfo } from '../../../utils/auth';

/** 登录页面 */
Page({
  data: {
    /** 是否正在登录 */
    loading: false,
    /** 重定向地址 */
    redirectUrl: '',
    /** 应用名称 */
    appName: 'ERP商城',
  },

  onLoad(options: Record<string, string>) {
    // 获取重定向地址
    if (options.redirect) {
      this.setData({ redirectUrl: decodeURIComponent(options.redirect) });
    }
  },

  /**
   * 微信授权登录
   */
  async handleWxLogin() {
    if (this.data.loading) return;

    this.setData({ loading: true });

    try {
      // 1. 调用 wx.login 获取 code
      const loginRes = await wx.login();
      if (!loginRes.code) {
        throw new Error('微信登录失败：code 为空');
      }

      // 2. 调用后端接口登录
      const res = await wxLogin({ code: loginRes.code });
      const { token, refreshToken, customerInfo } = res.data;

      // 3. 保存 Token 和客户信息
      setToken(token);
      setRefreshToken(refreshToken);
      setCustomerInfo(customerInfo);

      // 4. 更新全局数据
      const app = getApp<IAppOption>();
      if (app) {
        app.globalData.token = token;
        app.globalData.refreshToken = refreshToken;
        app.globalData.customerInfo = customerInfo;
        app.globalData.isLoggedIn = true;
      }

      // 5. 显示成功提示
      wx.showToast({ title: '登录成功', icon: 'success' });

      // 6. 跳转页面
      setTimeout(() => {
        this.navigateBack();
      }, 500);
    } catch (error: any) {
      console.error('登录失败', error);
      wx.showToast({
        title: error?.message || '登录失败，请重试',
        icon: 'none',
        duration: 2000,
      });
    } finally {
      this.setData({ loading: false });
    }
  },

  /**
   * 获取用户头像昵称（微信新版API）
   * 注意：由于微信小程序 getUserProfile 已废弃，这里仅作示例
   * 实际项目中如需要头像昵称，需要使用头像昵称填写能力
   */
  async handleGetUserProfile() {
    // 微信新版 API 已废弃 getUserProfile
    // 如需获取头像昵称，需使用 <button open-type="chooseAvatar"> 和 <input type="nickname">
    // 此处直接调用登录
    await this.handleWxLogin();
  },

  /**
   * 跳转回原页面或首页
   */
  navigateBack() {
    const { redirectUrl } = this.data;
    
    if (redirectUrl) {
      // 如果有重定向地址，尝试跳转
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      
      // 判断是否是 TabBar 页面
      const tabBarPages = ['pages/index/index', 'pages/category/index', 'pages/cart/index', 'pages/user/index'];
      const isTabBarPage = tabBarPages.some(p => redirectUrl.includes(p));
      
      if (isTabBarPage) {
        wx.switchTab({ url: `/${redirectUrl.replace(/^\//, '')}` });
      } else {
        wx.redirectTo({ url: `/${redirectUrl.replace(/^\//, '')}` });
      }
    } else {
      // 默认跳转到首页
      wx.switchTab({ url: '/pages/index/index' });
    }
  },

  /**
   * 查看用户协议
   */
  handleViewAgreement() {
    wx.showModal({
      title: '用户协议',
      content: '欢迎使用ERP商城小程序，使用前请阅读并同意用户协议。',
      showCancel: false,
    });
  },

  /**
   * 查看隐私政策
   */
  handleViewPrivacy() {
    wx.showModal({
      title: '隐私政策',
      content: '我们重视您的隐私，详细内容请查看隐私政策。',
      showCancel: false,
    });
  },
});
