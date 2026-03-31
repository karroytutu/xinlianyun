import { get } from '../utils/request';
import config from '../config/index';

/** 商品列表查询参数 */
interface ProductListParams {
  categoryId?: number | string;
  keyword?: string;
  page?: number;
  size?: number;
  sortField?: string;
  sortOrder?: 'asc' | 'desc';
}

/** 推荐商品查询参数 */
interface RecommendParams {
  type: 'hot' | 'new' | 'promotion';
  size?: number;
}

/** 获取商品分类列表（树形结构） */
export function getCategories() {
  return get<ICategory[]>('/categories');
}

/** 获取商品列表（分页） */
export function getProducts(params: ProductListParams = {}) {
  return get<IPageResult<IProduct>>('/products', {
    page: params.page ?? 1,
    size: params.size ?? config.defaultPageSize,
    ...params,
  });
}

/** 获取商品详情 */
export function getProductDetail(productId: number | string) {
  return get<IProduct>(`/products/${productId}`);
}

/** 获取推荐商品列表 */
export function getRecommendProducts(params: RecommendParams) {
  return get<IProduct[]>('/products/recommend', params);
}

/** 获取首页轮播图 */
export function getBanners() {
  return get<Array<{
    id: number | string;
    imageUrl: string;
    linkType: string;
    linkValue: string;
    title: string;
  }>>('/banners');
}

/** 搜索商品 */
export function searchProducts(keyword: string, page = 1, size = config.defaultPageSize) {
  return get<IPageResult<IProduct>>('/products', { keyword, page, size });
}
