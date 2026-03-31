import Toast from '@vant/weapp/toast/toast';
import { getBanners, getCategories, getRecommendProducts } from '../../api/product';
import { addToCart, getCartCount } from '../../utils/cart';
import { formatPrice } from '../../utils/util';

interface IBanner {
  id: number | string;
  imageUrl: string;
  linkType: string;
  linkValue: string;
  title: string;
}

Page({
  data: {
    loading: true,
    banners: [] as IBanner[],
    categories: [] as ICategory[],
    products: [] as IProduct[],
    cartCount: 0,
  },

  onLoad() {
    this.loadData();
  },

  onShow() {
    // 每次显示时刷新购物车数量
    const count = getCartCount();
    this.setData({ cartCount: count });
  },

  onPullDownRefresh() {
    this.loadData().finally(() => {
      wx.stopPullDownRefresh();
    });
  },

  /** 加载首页所有数据 */
  async loadData() {
    this.setData({ loading: true });
    try {
      const [bannersRes, categoriesRes, productsRes] = await Promise.allSettled([
        getBanners(),
        getCategories(),
        getRecommendProducts({ type: 'hot', size: 10 }),
      ]);

      const banners = bannersRes.status === 'fulfilled' ? bannersRes.value.data || [] : [];
      const categoriesRaw = categoriesRes.status === 'fulfilled' ? categoriesRes.value.data || [] : [];
      // 只取一级分类
      const categories = categoriesRaw.filter((c: ICategory) => !c.parentId);
      const products = productsRes.status === 'fulfilled' ? productsRes.value.data || [] : [];

      this.setData({ banners, categories, products });
    } catch (e) {
      console.error('首页数据加载失败', e);
    } finally {
      this.setData({ loading: false });
    }
  },

  /** 点击搜索栏跳转搜索页 */
  handleSearchTap() {
    wx.navigateTo({ url: '/pages/search/index' });
  },

  /** 点击 Banner */
  handleBannerTap(e: WechatMiniprogram.TouchEvent) {
    const item: IBanner = e.currentTarget.dataset.item;
    if (!item) return;
    if (item.linkType === 'product') {
      wx.navigateTo({ url: `/pages/product/detail?id=${item.linkValue}` });
    } else if (item.linkType === 'category') {
      wx.switchTab({ url: '/pages/category/index' });
    }
  },

  /** 点击分类跳转 */
  handleCategoryTap(e: WechatMiniprogram.TouchEvent) {
    const { id } = e.currentTarget.dataset;
    wx.switchTab({ url: '/pages/category/index' });
    // 将分类ID存储供分类页使用
    wx.setStorageSync('pending_category_id', id);
  },

  /** 点击商品跳转详情 */
  handleProductTap(e: WechatMiniprogram.TouchEvent) {
    const { id } = e.currentTarget.dataset;
    wx.navigateTo({ url: `/pages/product/detail?id=${id}` });
  },

  /** 加入购物车 */
  handleAddCart(e: WechatMiniprogram.TouchEvent) {
    const item: IProduct = e.currentTarget.dataset.item;
    if (!item) return;

    // 若有多个SKU则跳转详情选择
    if (item.skuList && item.skuList.length > 1) {
      wx.navigateTo({ url: `/pages/product/detail?id=${item.productId}&action=addcart` });
      return;
    }

    const sku = item.skuList && item.skuList[0];
    if (!sku) {
      wx.navigateTo({ url: `/pages/product/detail?id=${item.productId}` });
      return;
    }

    addToCart({
      skuId: sku.skuId,
      skuCode: sku.skuCode,
      skuName: sku.skuName,
      productId: item.productId,
      productCode: item.productCode,
      productName: item.productName,
      mainImage: sku.mainImage || item.mainImage,
      spec: sku.spec,
      unit: sku.unit,
      salePrice: sku.salePrice,
      stockQty: sku.stockQty,
    }, 1);

    const count = getCartCount();
    this.setData({ cartCount: count });

    Toast.success({ message: '已加入购物车', duration: 1500 });
  },
});
