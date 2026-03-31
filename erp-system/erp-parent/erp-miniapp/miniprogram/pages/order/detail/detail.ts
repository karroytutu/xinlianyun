import Toast from '@vant/weapp/toast/toast';
import Dialog from '@vant/weapp/dialog/dialog';
import { getOrderDetail, cancelOrder, confirmReceipt } from '../../../api/order';
import { formatPrice, formatDate, getOrderStatusText } from '../../../utils/util';
import { isLoggedIn } from '../../../utils/auth';

/** 订单详情响应数据 */
interface IOrderDetail {
  id: number | string;
  orderNo: string;
  customerId: number | string;
  customerName: string;
  orderDate: string;
  orderStatus: number;
  orderStatusName: string;
  paymentStatus: number;
  paymentStatusName: string;
  deliveryStatus: number;
  deliveryStatusName: string;
  warehouseName: string;
  itemCount: number;
  totalQuantity: number;
  orderAmount: number;
  discountAmount: number;
  actualAmount: number;
  paidAmount: number;
  receivableAmount: number;
  deliveryFee: number;
  couponId: number | string;
  couponName: string;
  receiverName: string;
  receiverPhone: string;
  province: string;
  city: string;
  district: string;
  receiverAddress: string;
  expectedDeliveryDate: string;
  source: number;
  sourceName: string;
  remark: string;
  createdAt: string;
  items: Array<{
    id: number | string;
    itemNo: number;
    skuId: number | string;
    skuCode: string;
    skuName: string;
    productId: number | string;
    productCode: string;
    productName: string;
    mainImage: string;
    spec: string;
    unit: string;
    barcode: string;
    quantity: number;
    unitPrice: number;
    amount: number;
    deliveredQuantity: number;
    isGift: number;
  }>;
}

/** 订单详情页面 */
Page({
  data: {
    /** 订单ID */
    orderId: null as number | string | null,
    /** 订单详情 */
    order: null as IOrderDetail | null,
    /** 是否加载中 */
    loading: true,
    /** 是否正在操作 */
    operating: false,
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
            url: '/pages/auth/login',
          });
        },
      });
      return;
    }

    const { id } = options;
    if (!id) {
      Toast.fail('订单不存在');
      setTimeout(() => wx.navigateBack(), 1000);
      return;
    }

    this.setData({ orderId: id });
    this.loadOrderDetail();
  },

  /**
   * 加载订单详情
   */
  async loadOrderDetail() {
    const { orderId } = this.data;
    if (!orderId) return;

    this.setData({ loading: true });

    try {
      const res = await getOrderDetail(orderId);
      this.setData({
        order: res.data,
        loading: false,
      });
    } catch (error) {
      console.error('加载订单详情失败', error);
      this.setData({ loading: false });
    }
  },

  /**
   * 复制订单号
   */
  handleCopyOrderNo() {
    const { order } = this.data;
    if (!order) return;

    wx.setClipboardData({
      data: String(order.orderNo),
      success: () => {
        Toast.success('复制成功');
      },
    });
  },

  /**
   * 取消订单
   */
  handleCancelOrder() {
    const { order, operating } = this.data;
    if (!order || operating) return;

    Dialog.confirm({
      title: '取消订单',
      message: `确定取消订单 ${order.orderNo} 吗？`,
    }).then(async () => {
      this.setData({ operating: true });
      try {
        await cancelOrder(order.id, '用户主动取消');
        Toast.success('取消成功');
        this.loadOrderDetail();
      } catch (error) {
        console.error('取消订单失败', error);
      } finally {
        this.setData({ operating: false });
      }
    }).catch(() => {
      // 取消操作
    });
  },

  /**
   * 确认收货
   */
  handleConfirmReceipt() {
    const { order, operating } = this.data;
    if (!order || operating) return;

    Dialog.confirm({
      title: '确认收货',
      message: `确定已收到订单 ${order.orderNo} 的商品吗？`,
    }).then(async () => {
      this.setData({ operating: true });
      try {
        await confirmReceipt(order.id);
        Toast.success('确认成功');
        this.loadOrderDetail();
      } catch (error) {
        console.error('确认收货失败', error);
      } finally {
        this.setData({ operating: false });
      }
    }).catch(() => {
      // 取消操作
    });
  },

  /**
   * 再次购买
   */
  handleReorder() {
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

  /**
   * 获取状态图标
   */
  getStatusIcon(status: number): string {
    const iconMap: Record<number, string> = {
      1: 'clock',
      2: 'cross',
      3: 'passed',
      4: 'logistics',
      5: 'success',
    };
    return iconMap[status] || 'info';
  },
});
