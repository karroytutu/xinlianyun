import Toast from '@vant/weapp/toast/toast';
import Dialog from '@vant/weapp/dialog/dialog';
import { getOrders, cancelOrder, confirmReceipt, getOrderCount } from '../../../api/order';
import { formatPrice, formatDate, getOrderStatusText } from '../../../utils/util';
import { isLoggedIn } from '../../../utils/auth';
import config from '../../../config/index';

/** 订单状态Tab定义 */
const ORDER_TABS = [
  { key: 'ALL', name: '全部' },
  { key: 'PENDING', name: '待确认' },
  { key: 'CONFIRMED', name: '待配送' },
  { key: 'DELIVERING', name: '配送中' },
  { key: 'COMPLETED', name: '已完成' },
];

/** 订单列表响应数据 */
interface IOrderListItem {
  id: number | string;
  orderNo: string;
  orderDate: string;
  orderStatus: number;
  orderStatusName: string;
  itemCount: number;
  totalQuantity: number;
  orderAmount: number;
  discountAmount: number;
  actualAmount: number;
  receiverName: string;
  receiverPhone: string;
  receiverAddress: string;
  createdAt: string;
  items: Array<{
    skuId: number | string;
    skuCode: string;
    skuName: string;
    mainImage: string;
    spec: string;
    unit: string;
    quantity: number;
    unitPrice: number;
    amount: number;
  }>;
}

/** 订单列表页面 */
Page({
  data: {
    /** Tab列表 */
    tabs: ORDER_TABS,
    /** 当前Tab索引 */
    activeTab: 0,
    /** 订单列表 */
    orders: [] as IOrderListItem[],
    /** 是否加载中 */
    loading: false,
    /** 是否还有更多数据 */
    hasMore: true,
    /** 当前页码 */
    page: 1,
    /** 订单数量统计 */
    orderCount: {
      pendingCount: 0,
      confirmedCount: 0,
      deliveringCount: 0,
      completedCount: 0,
    },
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
            url: '/pages/auth/login?redirect=pages/user/index',
          });
        },
      });
      return;
    }

    // 从参数获取默认Tab
    const status = (options.status as string) || '';
    const tabIndex = ORDER_TABS.findIndex((t) => t.key === status);
    this.setData({
      activeTab: tabIndex >= 0 ? tabIndex : 0,
    });

    this.loadOrders();
    this.loadOrderCount();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.setData({ page: 1, hasMore: true });
    this.loadOrders().finally(() => {
      wx.stopPullDownRefresh();
    });
    this.loadOrderCount();
  },

  /**
   * 上拉加载更多
   */
  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadMore();
    }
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
   * 加载订单列表
   */
  async loadOrders() {
    const { activeTab, tabs } = this.data;
    const status = tabs[activeTab].key;
    const statusParam = status === 'ALL' ? undefined : status;

    this.setData({ loading: true });

    try {
      const res = await getOrders({
        status: statusParam,
        page: 1,
        size: config.defaultPageSize,
      });

      this.setData({
        orders: res.data.records || [],
        page: 1,
        hasMore: (res.data.records?.length || 0) < res.data.total,
      });
    } catch (error) {
      console.error('加载订单列表失败', error);
    } finally {
      this.setData({ loading: false });
    }
  },

  /**
   * 加载更多
   */
  async loadMore() {
    const { activeTab, tabs, orders, page } = this.data;
    const status = tabs[activeTab].key;
    const statusParam = status === 'ALL' ? undefined : status;
    const nextPage = page + 1;

    this.setData({ loading: true });

    try {
      const res = await getOrders({
        status: statusParam,
        page: nextPage,
        size: config.defaultPageSize,
      });

      const newOrders = res.data.records || [];
      this.setData({
        orders: [...orders, ...newOrders],
        page: nextPage,
        hasMore: newOrders.length >= config.defaultPageSize,
      });
    } catch (error) {
      console.error('加载更多失败', error);
    } finally {
      this.setData({ loading: false });
    }
  },

  /**
   * Tab切换
   */
  handleTabChange(e: WechatMiniprogram.TouchEvent) {
    const { index } = e.detail;
    if (index !== this.data.activeTab) {
      this.setData({
        activeTab: index,
        orders: [],
        page: 1,
        hasMore: true,
      });
      this.loadOrders();
    }
  },

  /**
   * 跳转订单详情
   */
  handleOrderTap(e: WechatMiniprogram.TouchEvent) {
    const { id } = e.currentTarget.dataset;
    wx.navigateTo({
      url: `/pages/order/detail?id=${id}`,
    });
  },

  /**
   * 取消订单
   */
  handleCancelOrder(e: WechatMiniprogram.TouchEvent) {
    const { id, orderNo } = e.currentTarget.dataset;

    Dialog.confirm({
      title: '取消订单',
      message: `确定取消订单 ${orderNo} 吗？`,
    }).then(async () => {
      try {
        await cancelOrder(id, '用户主动取消');
        Toast.success('取消成功');
        this.loadOrders();
        this.loadOrderCount();
      } catch (error) {
        console.error('取消订单失败', error);
      }
    }).catch(() => {
      // 取消操作
    });
  },

  /**
   * 确认收货
   */
  handleConfirmReceipt(e: WechatMiniprogram.TouchEvent) {
    const { id, orderNo } = e.currentTarget.dataset;

    Dialog.confirm({
      title: '确认收货',
      message: `确定已收到订单 ${orderNo} 的商品吗？`,
    }).then(async () => {
      try {
        await confirmReceipt(id);
        Toast.success('确认成功');
        this.loadOrders();
        this.loadOrderCount();
      } catch (error) {
        console.error('确认收货失败', error);
      }
    }).catch(() => {
      // 取消操作
    });
  },

  /**
   * 再次购买
   */
  handleReorder(e: WechatMiniprogram.TouchEvent) {
    const { id } = e.currentTarget.dataset;
    // 跳转到商品详情页或购物车，这里简化为跳转首页
    Toast.success('功能开发中');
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
  formatDate(date: string): string {
    return formatDate(date, 'YYYY-MM-DD HH:mm');
  },

  /**
   * 获取订单状态文本
   */
  getOrderStatusText(status: number): string {
    return getOrderStatusText(status);
  },

  /**
   * 获取订单状态样式类
   */
  getStatusClass(status: number): string {
    const classMap: Record<number, string> = {
      1: 'status-pending',
      2: 'status-cancelled',
      3: 'status-confirmed',
      4: 'status-delivering',
      5: 'status-completed',
    };
    return classMap[status] || '';
  },
});
