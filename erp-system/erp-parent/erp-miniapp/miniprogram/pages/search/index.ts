import Toast from '@vant/weapp/toast/toast';
import { searchProducts } from '../../api/product';
import { addToCart } from '../../utils/cart';
import config from '../../config/index';

const HISTORY_KEY = config.searchHistoryKey.replace('erp_', '');

/** 热门搜索词（也可从后端获取） */
const HOT_KEYWORDS = ['可口可乐', '农夫山泉', '矿泉水', '牛奶', '方便面', '卤蛋', '绿茶', '果汁'];

Page({
  data: {
    keyword: '',
    autoFocus: true,
    searchHistory: [] as string[],
    hotKeywords: HOT_KEYWORDS,
    hasSearched: false,
    loading: false,
    loadingMore: false,
    products: [] as IProduct[],
    total: 0,
    page: 1,
    pageSize: 15,
    noMore: false,
  },

  onLoad(options: { keyword?: string }) {
    this.loadHistory();
    // 支持外部传入关键词直接搜索
    if (options.keyword) {
      this.setData({ keyword: options.keyword });
      this.doSearch(options.keyword, true);
    }
  },

  onReachBottom() {
    if (!this.data.noMore && !this.data.loadingMore) {
      this.loadMore();
    }
  },

  /** 加载搜索历史 */
  loadHistory() {
    try {
      const history = wx.getStorageSync(HISTORY_KEY) as string[];
      this.setData({ searchHistory: Array.isArray(history) ? history : [] });
    } catch (e) {
      this.setData({ searchHistory: [] });
    }
  },

  /** 保存搜索历史 */
  saveHistory(keyword: string) {
    if (!keyword.trim()) return;
    let history = [...this.data.searchHistory];
    // 去重，新词放最前面
    history = history.filter((k) => k !== keyword);
    history.unshift(keyword);
    // 最多保留 maxSearchHistory 条
    history = history.slice(0, config.maxSearchHistory);
    this.setData({ searchHistory: history });
    try {
      wx.setStorageSync(HISTORY_KEY, history);
    } catch (e) {
      console.error('保存搜索历史失败', e);
    }
  },

  /** 关键词输入变更 */
  handleKeywordChange(e: WechatMiniprogram.CustomEvent) {
    this.setData({ keyword: e.detail });
  },

  /** 执行搜索 */
  handleSearch(e: WechatMiniprogram.CustomEvent) {
    const keyword = (e.detail as string).trim() || this.data.keyword.trim();
    if (!keyword) return;
    this.setData({ keyword });
    this.doSearch(keyword, true);
  },

  /** 点击历史/热门标签搜索 */
  handleTagSearch(e: WechatMiniprogram.TouchEvent) {
    const keyword: string = e.currentTarget.dataset.keyword;
    this.setData({ keyword });
    this.doSearch(keyword, true);
  },

  /** 清空输入 */
  handleClear() {
    this.setData({
      keyword: '',
      hasSearched: false,
      products: [],
    });
  },

  /** 取消搜索，返回上一页 */
  handleCancel() {
    wx.navigateBack({ delta: 1 });
  },

  /** 清空搜索历史 */
  handleClearHistory() {
    this.setData({ searchHistory: [] });
    try {
      wx.removeStorageSync(HISTORY_KEY);
    } catch (e) {
      console.error('清空历史失败', e);
    }
  },

  /** 执行搜索请求 */
  async doSearch(keyword: string, reset = true) {
    if (!keyword.trim()) return;
    this.saveHistory(keyword);
    this.setData({
      hasSearched: true,
      loading: reset,
      products: reset ? [] : this.data.products,
      page: reset ? 1 : this.data.page,
      noMore: reset ? false : this.data.noMore,
    });

    try {
      const res = await searchProducts(keyword, 1, this.data.pageSize);
      const { records = [], total = 0 } = res.data || {};
      this.setData({
        products: records,
        total,
        page: 2,
        noMore: records.length >= total,
        loading: false,
      });
    } catch (e) {
      console.error('搜索失败', e);
      this.setData({ loading: false });
    }
  },

  /** 加载更多 */
  async loadMore() {
    const { keyword, page, pageSize, noMore } = this.data;
    if (noMore || !keyword) return;

    this.setData({ loadingMore: true });
    try {
      const res = await searchProducts(keyword, page, pageSize);
      const { records = [], total = 0 } = res.data || {};
      const newProducts = [...this.data.products, ...records];
      this.setData({
        products: newProducts,
        page: page + 1,
        noMore: newProducts.length >= total,
        loadingMore: false,
      });
    } catch (e) {
      console.error('加载更多失败', e);
      this.setData({ loadingMore: false });
    }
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
