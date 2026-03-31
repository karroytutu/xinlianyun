import Toast from '@vant/weapp/toast/toast';
import { getProductDetail } from '../../api/product';
import { addToCart, getCartCount } from '../../utils/cart';

Page({
  data: {
    loading: true,
    product: null as IProduct | null,
    displayImages: [] as string[],
    currentImageIndex: 0,
    selectedSku: null as IProductSku | null,
    quantity: 1,
    cartCount: 0,
    skuPanelVisible: false,
    addingCart: false,
    // 操作类型：'addcart' | 'buynow' | ''
    pendingAction: '' as string,
  },

  onLoad(options: { id?: string; action?: string }) {
    const { id, action } = options;
    if (!id) {
      wx.showToast({ title: '商品不存在', icon: 'none' });
      return;
    }
    if (action) {
      this.setData({ pendingAction: action });
    }
    this.loadProduct(id);
  },

  onShow() {
    const count = getCartCount();
    this.setData({ cartCount: count });
  },

  /** 加载商品详情 */
  async loadProduct(id: string) {
    this.setData({ loading: true });
    try {
      const res = await getProductDetail(id);
      const product: IProduct = res.data;
      if (!product) {
        wx.showToast({ title: '商品不存在', icon: 'none' });
        return;
      }

      // 构建展示图片列表（mainImage + images）
      const images: string[] = [];
      if (product.mainImage) images.push(product.mainImage);
      if (product.images) {
        product.images.forEach((img) => {
          if (img && img !== product.mainImage) images.push(img);
        });
      }
      const displayImages = images.length > 0 ? images : [product.mainImage];

      // 默认选中第一个 SKU
      const firstSku = product.skuList && product.skuList.length === 1 ? product.skuList[0] : null;

      this.setData({
        product,
        displayImages,
        selectedSku: firstSku,
        loading: false,
      });

      wx.setNavigationBarTitle({ title: product.productName });

      // 如果有待执行操作（如直接加入购物车），打开 SKU 面板
      if (this.data.pendingAction) {
        this.setData({ skuPanelVisible: true });
      }
    } catch (e) {
      console.error('加载商品详情失败', e);
      this.setData({ loading: false });
    }
  },

  /** 图片轮播切换 */
  handleImageChange(e: WechatMiniprogram.SwiperChange) {
    this.setData({ currentImageIndex: e.detail.current });
  },

  /** 打开 SKU 面板 */
  handleOpenSkuPanel() {
    this.setData({ skuPanelVisible: true, pendingAction: '' });
  },

  /** 关闭 SKU 面板 */
  handleCloseSkuPanel() {
    this.setData({ skuPanelVisible: false });
  },

  /** 选择 SKU */
  handleSelectSku(e: WechatMiniprogram.TouchEvent) {
    const sku: IProductSku = e.currentTarget.dataset.sku;
    if (sku.stockQty <= 0) {
      Toast.fail('该规格已售罄');
      return;
    }
    this.setData({
      selectedSku: sku,
      quantity: 1,
    });
  },

  /** 数量变更 */
  handleQuantityChange(e: WechatMiniprogram.CustomEvent) {
    this.setData({ quantity: Number(e.detail) });
  },

  /** 底部栏：加入购物车（直接触发，多SKU时弹面板） */
  handleAddCart() {
    const { product, selectedSku } = this.data;
    if (!product) return;

    const skuList = product.skuList || [];
    if (skuList.length > 1 && !selectedSku) {
      // 需要选规格
      this.setData({ skuPanelVisible: true, pendingAction: 'addcart' });
      return;
    }

    const sku = selectedSku || skuList[0];
    if (!sku) return;

    this._doAddCart(product, sku, this.data.quantity);
    this.setData({ skuPanelVisible: false });
  },

  /** 底部栏：立即购买 */
  handleBuyNow() {
    const { product, selectedSku } = this.data;
    if (!product) return;

    const skuList = product.skuList || [];
    if (skuList.length > 1 && !selectedSku) {
      this.setData({ skuPanelVisible: true, pendingAction: 'buynow' });
      return;
    }

    const sku = selectedSku || skuList[0];
    if (!sku) return;

    this._doBuyNow(product, sku, this.data.quantity);
    this.setData({ skuPanelVisible: false });
  },

  /** 面板确认加入购物车 */
  handleConfirmAddCart() {
    const { product, selectedSku, quantity } = this.data;
    if (!product || !selectedSku) {
      Toast.fail('请先选择规格');
      return;
    }
    this._doAddCart(product, selectedSku, quantity);
    this.setData({ skuPanelVisible: false });
  },

  /** 面板确认立即购买 */
  handleConfirmBuyNow() {
    const { product, selectedSku, quantity } = this.data;
    if (!product || !selectedSku) {
      Toast.fail('请先选择规格');
      return;
    }
    this._doBuyNow(product, selectedSku, quantity);
    this.setData({ skuPanelVisible: false });
  },

  /** 执行加入购物车 */
  _doAddCart(product: IProduct, sku: IProductSku, quantity: number) {
    addToCart({
      skuId: sku.skuId,
      skuCode: sku.skuCode,
      skuName: sku.skuName,
      productId: product.productId,
      productCode: product.productCode,
      productName: product.productName,
      mainImage: sku.mainImage || product.mainImage,
      spec: sku.spec,
      unit: sku.unit,
      salePrice: sku.salePrice,
      stockQty: sku.stockQty,
    }, quantity);

    const count = getCartCount();
    this.setData({ cartCount: count });
    Toast.success({ message: '已加入购物车', duration: 1500 });
  },

  /** 执行立即购买 */
  _doBuyNow(product: IProduct, sku: IProductSku, quantity: number) {
    const orderItem = {
      skuId: sku.skuId,
      skuCode: sku.skuCode,
      skuName: sku.skuName,
      spec: sku.spec,
      unit: sku.unit,
      quantity,
      salePrice: sku.salePrice,
      totalAmount: sku.salePrice * quantity,
      mainImage: sku.mainImage || product.mainImage,
      productName: product.productName,
    };
    const params = encodeURIComponent(JSON.stringify([orderItem]));
    wx.navigateTo({ url: `/pages/order/create?items=${params}` });
  },

  /** 跳转购物车 */
  handleGoCart() {
    wx.switchTab({ url: '/pages/cart/index' });
  },
});
