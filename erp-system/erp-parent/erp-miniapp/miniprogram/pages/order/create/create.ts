import Toast from '@vant/weapp/toast/toast';
import { getAddresses, IAddress } from '../../../api/customer';
import { createOrder } from '../../../api/order';
import { getMyCoupons, ICoupon } from '../../../api/marketing';
import { getCart, setCart, getSelectedItems } from '../../../utils/cart';
import { formatPrice, formatDate } from '../../../utils/util';
import { isLoggedIn } from '../../../utils/auth';
import config from '../../../config/index';

/** 订单创建页面 */
Page({
  data: {
    /** 收货地址列表 */
    addresses: [] as IAddress[],
    /** 当前选中的地址 */
    selectedAddress: null as IAddress | null,
    /** 选中的商品列表 */
    items: [] as ICartItem[],
    /** 优惠券列表 */
    coupons: [] as ICoupon[],
    /** 选中的优惠券 */
    selectedCoupon: null as ICoupon | null,
    /** 订单备注 */
    remark: '',
    /** 商品总金额 */
    totalAmount: 0,
    /** 优惠金额 */
    discountAmount: 0,
    /** 运费 */
    deliveryFee: 0,
    /** 实付金额 */
    payableAmount: 0,
    /** 是否显示优惠券选择面板 */
    showCouponPicker: false,
    /** 是否正在提交 */
    submitting: false,
    /** 是否加载中 */
    loading: true,
  },

  /**
   * 页面加载
   */
  onLoad(options: WechatMiniprogram.PageLoadOptions) {
    if (!isLoggedIn()) {
      wx.showModal({
        title: '提示',
        content: '请先登录',
        showCancel: false,
        success: () => {
          wx.redirectTo({
            url: '/pages/auth/login?redirect=pages/cart/index',
          });
        },
      });
      return;
    }

    // 从页面参数获取选中的商品skuIds
    const skuIds = (options.skuIds as string) || '';
    this.loadOrderData(skuIds);
  },

  /**
   * 加载订单数据
   */
  async loadOrderData(skuIds: string) {
    this.setData({ loading: true });
    try {
      // 1. 获取选中的商品
      const cart = getCart();
      const skuIdList = skuIds ? skuIds.split(',') : [];
      const items = cart.filter((item) => skuIdList.includes(String(item.skuId)));
      
      if (items.length === 0) {
        wx.showModal({
          title: '提示',
          content: '没有选中商品',
          showCancel: false,
          success: () => {
            wx.navigateBack();
          },
        });
        return;
      }

      // 2. 并行加载地址和优惠券
      const [addressesRes, couponsRes] = await Promise.allSettled([
        getAddresses(),
        getMyCoupons('UNUSED'), // 获取未使用的优惠券
      ]);

      const addresses = addressesRes.status === 'fulfilled' ? addressesRes.value.data || [] : [];
      const coupons = couponsRes.status === 'fulfilled' ? couponsRes.value.data || [] : [];

      // 选择默认地址
      const selectedAddress = addresses.find((a) => a.isDefault) || addresses[0] || null;

      // 计算商品总金额
      const totalAmount = items.reduce((sum, item) => sum + item.salePrice * item.quantity, 0);

      // 筛选可用优惠券（满足最低订单金额）
      const availableCoupons = coupons.filter((c) => totalAmount >= (c.minOrderAmount || 0));

      this.setData({
        items,
        addresses,
        selectedAddress,
        coupons: availableCoupons,
        totalAmount,
        payableAmount: totalAmount,
        loading: false,
      });
    } catch (error) {
      console.error('加载订单数据失败', error);
      this.setData({ loading: false });
    }
  },

  /**
   * 选择收货地址
   */
  handleSelectAddress() {
    const { addresses } = this.data;
    if (addresses.length === 0) {
      // 没有地址，跳转新增地址页面
      wx.navigateTo({
        url: '/pages/address/edit',
      });
      return;
    }
    // 跳转地址列表页选择
    wx.navigateTo({
      url: '/pages/address/list?selectMode=1',
    });
  },

  /**
   * 显示优惠券选择面板
   */
  handleShowCouponPicker() {
    this.setData({ showCouponPicker: true });
  },

  /**
   * 关闭优惠券选择面板
   */
  handleCloseCouponPicker() {
    this.setData({ showCouponPicker: false });
  },

  /**
   * 选择优惠券
   */
  handleSelectCoupon(e: WechatMiniprogram.TouchEvent) {
    const { coupon } = e.currentTarget.dataset;
    if (this.data.selectedCoupon?.id === coupon.id) {
      // 取消选择
      this.setData({
        selectedCoupon: null,
        discountAmount: 0,
        payableAmount: this.data.totalAmount + this.data.deliveryFee,
      });
    } else {
      // 选择优惠券
      const discountAmount = coupon.discountAmount || 0;
      this.setData({
        selectedCoupon: coupon,
        discountAmount,
        payableAmount: this.data.totalAmount + this.data.deliveryFee - discountAmount,
      });
    }
    this.handleCloseCouponPicker();
  },

  /**
   * 不使用优惠券
   */
  handleNoCoupon() {
    this.setData({
      selectedCoupon: null,
      discountAmount: 0,
      payableAmount: this.data.totalAmount + this.data.deliveryFee,
    });
    this.handleCloseCouponPicker();
  },

  /**
   * 输入订单备注
   */
  handleRemarkChange(e: WechatMiniprogram.Event) {
    this.setData({
      remark: e.detail,
    });
  },

  /**
   * 提交订单
   */
  async handleSubmit() {
    const { selectedAddress, items, selectedCoupon, remark, submitting } = this.data;

    if (submitting) return;

    // 检查地址
    if (!selectedAddress) {
      Toast.fail('请选择收货地址');
      return;
    }

    // 检查商品
    if (items.length === 0) {
      Toast.fail('请选择商品');
      return;
    }

    this.setData({ submitting: true });

    try {
      const orderData = {
        addressId: selectedAddress.id,
        receiverName: selectedAddress.contactName,
        receiverPhone: selectedAddress.contactPhone,
        province: selectedAddress.province,
        city: selectedAddress.city,
        district: selectedAddress.district,
        detailAddress: selectedAddress.detailAddress,
        items: items.map((item) => ({
          skuId: item.skuId,
          quantity: item.quantity,
        })),
        couponId: selectedCoupon?.id,
        remark: remark || undefined,
      };

      const res = await createOrder(orderData);
      
      // 清除购物车中已下单的商品
      const cart = getCart();
      const orderedSkuIds = items.map((item) => String(item.skuId));
      const newCart = cart.filter((item) => !orderedSkuIds.includes(String(item.skuId)));
      setCart(newCart);

      // 更新购物车角标
      const app = getApp<IAppOption>();
      if (app) {
        app.updateCartCount();
      }

      Toast.success('下单成功');

      // 跳转订单详情
      setTimeout(() => {
        wx.redirectTo({
          url: `/pages/order/detail?id=${res.data.orderId}`,
        });
      }, 1000);
    } catch (error) {
      console.error('提交订单失败', error);
      this.setData({ submitting: false });
    }
  },

  /**
   * 格式化价格
   */
  formatPrice(price: number): string {
    return formatPrice(price);
  },

  /**
   * 格式化日期
   */
  formatDate(date: string | number): string {
    return formatDate(date, 'YYYY-MM-DD');
  },

  /**
   * 计算可用优惠券数量
   */
  getAvailableCouponCount(): number {
    return this.data.coupons.filter((c) => this.data.totalAmount >= (c.minOrderAmount || 0)).length;
  },
});
