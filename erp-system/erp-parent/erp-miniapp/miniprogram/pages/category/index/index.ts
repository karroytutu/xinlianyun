import Toast from '@vant/weapp/toast/toast';
import { getCategories, getProducts } from '../../api/product';
import { addToCart, getCartCount } from '../../utils/cart';

Page({
  data: {
    categories: [] as ICategory[],
    activeCategory: null as ICategory | null,
    activeNavId: '',
    products: [] as IProduct[],
    productLoading: false,
    refreshing: false,
    noMore: false,
    page: 1,
    pageSize: 15,
  },

  onLoad() {
    this.loadCategories();
  },

  onShow() {
    // 检查是否有来自首页的待跳转分类
    const pendingId = wx.getStorageSync('pending_category_id');
    if (pendingId) {
      wx.removeStorageSync('pending_category_id');
      const categories = this.data.categories;
      if (categories.length > 0) {
        const target = categories.find((c: ICategory) => String(c.id) === String(pendingId));
        if (target) {
          this.switchCategory(target);
        }
      } else {
        // 分类还未加载，先存起来等加载完再跳
        (this as any)._pendingCategoryId = pendingId;
      }
    }
  },

  /** 加载分类列表 */
  async loadCategories() {
    try {
      const res = await getCategories();
      const allCategories: ICategory[] = res.data || [];
      // 取一级分类
      const categories = allCategories.filter((c) => !c.parentId);
      this.setData({ categories });

      // 默认选中第一个
      if (categories.length > 0) {
        const pendingId = (this as any)._pendingCategoryId;
        if (pendingId) {
          (this as any)._pendingCategoryId = null;
          const target = categories.find((c: ICategory) => String(c.id) === String(pendingId));
          this.switchCategory(target || categories[0]);
        } else {
          this.switchCategory(categories[0]);
        }
      }
    } catch (e) {
      console.error('加载分类失败', e);
    }
  },

  /** 切换分类 */
  switchCategory(category: ICategory) {
    this.setData({
      activeCategory: category,
      activeNavId: `nav-${category.id}`,
      products: [],
      page: 1,
      noMore: false,
    });
    this.loadProducts(true);
  },

  /** 加载商品列表 */
  async loadProducts(reset = false) {
    if (this.data.productLoading) return;
    if (!reset && this.data.noMore) return;

    const { activeCategory, page, pageSize } = this.data;
    if (!activeCategory) return;

    this.setData({ productLoading: true });
    try {
      const res = await getProducts({
        categoryId: activeCategory.id,
        page: reset ? 1 : page,
        size: pageSize,
      });
      const { records = [], total = 0 } = res.data || {};
      const currentPage = reset ? 1 : page;
      const newProducts = reset ? records : [...this.data.products, ...records];
      const noMore = newProducts.length >= total;

      this.setData({
        products: newProducts,
        page: currentPage + 1,
        noMore,
      });
    } catch (e) {
      console.error('加载商品失败', e);
    } finally {
      this.setData({ productLoading: false, refreshing: false });
    }
  },

  /** 点击左侧分类 */
  handleCategoryTap(e: WechatMiniprogram.TouchEvent) {
    const item: ICategory = e.currentTarget.dataset.item;
    const activeCategory = this.data.activeCategory;
    if (activeCategory && activeCategory.id === item.id) return;
    this.switchCategory(item);
  },

  /** 下拉刷新 */
  handleRefresh() {
    this.setData({ refreshing: true });
    this.loadProducts(true);
  },

  /** 上拉加载更多 */
  handleLoadMore() {
    if (!this.data.noMore && !this.data.productLoading) {
      this.loadProducts(false);
    }
  },

  /** 点击商品 */
  handleProductTap(e: WechatMiniprogram.TouchEvent) {
    const { id } = e.currentTarget.dataset;
    wx.navigateTo({ url: `/pages/product/detail?id=${id}` });
  },

  /** 加入购物车 */
  handleAddCart(e: WechatMiniprogram.TouchEvent) {
    const item: IProduct = e.currentTarget.dataset.item;
    if (!item) return;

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

    Toast.success({ message: '已加入购物车', duration: 1500 });
  },
});
